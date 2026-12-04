package dev.hamper.tabula.screens

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import dev.hamper.tabula.App
import dev.hamper.tabula.AppState
import dev.hamper.tabula.Env
import dev.hamper.tabula.Nav
import dev.hamper.tabula.compat.media.SilentPlayer
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.data.NewCardsADay
import dev.hamper.tabula.platform.installJvmAssets
import dev.hamper.tabula.state.MemoryStateFile
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.ui.TabulaTheme
import dev.hamper.tabula.ui.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Kartičky from Dnes: the row says how many, a card turns on a tap, "Viem" keeps it for tomorrow and goes on,
 * "Neviem" brings it back later in the round; leaving keeps what was answered and the row counts what is left.
 */
@OptIn(ExperimentalTestApi::class)
class CardsUiTest {
    @Before fun setUp() {
        Env.install(debug = true, clipsGuestToken = "", versionName = "test")
        installJvmAssets()
        ClipLibrary.load()
    }

    private fun ComposeUiTest.tap(text: String) { onAllNodes(hasText(text) and hasClickAction()).onFirst().performClick(); waitForIdle() }
    /** Turns the card on screen: "Otočiť", or "Odkryť" on a fill-in card (the core comes first, fill-in cards among it). */
    private fun ComposeUiTest.turn() = tap(if (shows("Odkryť")) "Odkryť" else "Otočiť")
    private fun ComposeUiTest.shows(text: String) = onAllNodes(hasText(text, substring = true) or hasContentDescription(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    @Test fun aRoundFromDomov() = runDesktopComposeUiTest(width = 400, height = 1400) {
        val store = Store(MemoryStateFile())
        store.pickCourse("dml")
        store.statsNoticed = true
        store.terms[store.course.test.id] = LocalDate.now().plusDays(30).atStartOfDay()
        val app = AppState()
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        waitForIdle()
        assertTrue("Domov has Kartičky", shows("Kartičky") && shows("$NewCardsADay nových"))
        tap("Kartičky")
        assertTrue("the start, nothing started for the student", app.stack.last() is Nav.CardsStart)
        tap("Začať")
        assertTrue(app.stack.last() is Nav.Cards)
        assertTrue("the first card's front", shows("kartička\u00A01\u00A0z\u00A0$NewCardsADay"))
        turn()
        tap("Viem")
        val first = store.cards.entries.single()
        assertEquals("known: back tomorrow", LocalDate.now().plusDays(1), first.value.due)
        assertTrue("the next card", shows("kartička\u00A02\u00A0z\u00A0$NewCardsADay"))
        turn()
        tap("Neviem")
        assertEquals(2, store.cards.size)
        assertTrue("a missed card comes again in the round", shows("kartička\u00A03\u00A0z\u00A0${NewCardsADay + 1}"))
        // left in the middle: the answers stay, the row counts what is left of today
        onAllNodes(hasContentDescription("Zavrieť kartičky")).onFirst().performClick(); waitForIdle()
        assertTrue("back on the start", app.stack.last() is Nav.CardsStart)
        onAllNodes(hasContentDescription("Späť")).onFirst().performClick(); waitForIdle()
        assertEquals(1, app.stack.size)
        assertTrue("the row counts what is left", shows("${NewCardsADay - 2} nových"))
        assertTrue("card answers are not answers of the record", store.attempts.isEmpty())
    }

    /** Before any lesson the cards are already there: their row stands above the welcome. */
    @Test fun aNewStudent() = runDesktopComposeUiTest(width = 400, height = 1400) {
        val store = Store(MemoryStateFile())
        store.pickCourse("dml")
        store.statsNoticed = true
        store.terms[store.course.test.id] = LocalDate.now().plusDays(30).atStartOfDay()
        val app = AppState()
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        waitForIdle()
        tap("Kartičky")
        tap("Začať")
        assertTrue(app.stack.last() is Nav.Cards)
    }

    @Test fun beforeTheTest() = runDesktopComposeUiTest(width = 400, height = 1400) {
        val store = Store(MemoryStateFile())
        store.pickCourse("dml")
        store.statsNoticed = true
        store.terms[store.course.test.id] = LocalDate.now().plusDays(30).atStartOfDay()
        val app = AppState()
        // the round before the test ("karticky:test", the cards' start offers it)
        app.open("karticky:test", store)
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        waitForIdle()
        val all = dev.hamper.tabula.data.cardsForTest(store.course, store.cards, LocalDate.now()).size
        assertTrue("every card of the test, not ten", all > NewCardsADay && shows("kartička\u00A01\u00A0z\u00A0$all"))
        turn()
        assertTrue("the back has the exact statement or its fold", shows("Celé znenie") || shows("Skriptá"))
        tap("Viem")
        assertTrue(shows("kartička\u00A02\u00A0z\u00A0$all"))
    }

    /**
     * The cards of one problem of the test (Teo, 2. 12.: "kartičky viac previazané s písomkou"): the start lists them by
     * problem; a round holds only cards of the definitions, theorems and proofs that problem's past papers asked, the
     * whole statements and blanks first, and far fewer than the test's chapters.
     */
    @Test fun aProblemsCards() = runDesktopComposeUiTest(width = 400, height = 1400) {
        val store = Store(MemoryStateFile())
        store.pickCourse("dml")
        store.statsNoticed = true
        store.terms[store.course.test.id] = LocalDate.now().plusDays(3).atStartOfDay()
        val app = AppState()
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        waitForIdle()
        tap("Kartičky")
        // the name as drawn holds a one-letter word to the next one (a\u00A0zobrazenia): matched by its start
        assertTrue("the start lists the sets problem", shows("2. príklad: Množiny"))
        onAllNodes(hasText("2. príklad: Množiny", substring = true) and hasClickAction()).onFirst().performClick(); waitForIdle()
        val shape = dev.hamper.tabula.data.testShape(store.course.test.id)!!.first { it.n == 2 }
        val round = dev.hamper.tabula.screens.cardRound(store.course, "priklad:2", store.cards, LocalDate.now())
        assertTrue("a round of its cards", app.stack.last() == Nav.Cards("priklad:2") && shows("kartička\u00A01\u00A0z\u00A0${round.size}"))
        // what the papers linked in this problem, by their own data, not the app's lists
        // a proof the papers ask is learnt on its theorem's cards
        val asked = shape.asked.keys.filter { it.startsWith("concept:") || it.startsWith("theorem:") || it.startsWith("proof:") }
            .flatMap { k -> listOfNotNull(k, dev.hamper.tabula.data.ProofById[k.removePrefix("proof:")]?.takeIf { k.startsWith("proof:") }?.let { p -> dev.hamper.tabula.data.theoremOf(p) }?.let { "theorem:${it.id}" }) }.toSet()
        assertTrue("only cards of items asked in problem 2", round.isNotEmpty() && round.all { it.link in asked })
        val verbatim = round.indexOfLast { it.kind == dev.hamper.tabula.data.CardKind.Whole || it.kind == dev.hamper.tabula.data.CardKind.Fill }
        val other = round.indexOfFirst { it.kind != dev.hamper.tabula.data.CardKind.Whole && it.kind != dev.hamper.tabula.data.CardKind.Fill }
        assertTrue("statements as the papers ask them first", other < 0 || verbatim < other)
        assertTrue("fewer than every card of the test's chapters", round.size < dev.hamper.tabula.data.cardsForTest(store.course, store.cards, LocalDate.now()).size)
    }

    /**
     * The start's other ways: a topic opens whole; a fill-in card fills its blanks in on "Odkryť"; a typed value is
     * judged: wrong, it is a "Neviem" at once and the card comes back in the round; right, "Viem" is the next step.
     */
    @Test fun aTopicAFillInAndATypedValue() = runDesktopComposeUiTest(width = 400, height = 1400) {
        val store = Store(MemoryStateFile())
        store.pickCourse("dml")
        store.statsNoticed = true
        store.terms[store.course.test.id] = LocalDate.now().plusDays(30).atStartOfDay()
        val app = AppState()
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        waitForIdle()
        tap("Kartičky")
        val topic = dev.hamper.tabula.data.cardTopics(store.course, store.cards, LocalDate.now()).first()
        // the name as drawn holds a one-letter word to the next one (a\u00A0Euklidov): matched by its first word
        onAllNodes(hasText(topic.name.substringBefore(' '), substring = true) and hasClickAction()).onFirst().performClick(); waitForIdle()
        assertTrue("a topic whole, not ten", shows("kartička\u00A01\u00A0z\u00A0${topic.all}"))
        onAllNodes(hasContentDescription("Zavrieť kartičky")).onFirst().performClick(); waitForIdle()
        // a fill-in card: blank, then filled in
        app.open("karticky:karta:dml-6-delitelnost-dopln", store); waitForIdle()
        assertTrue(shows("Doplň") && shows("Odkryť"))
        tap("Odkryť")
        assertTrue("filled in, then known or not", shows("Viem") && shows("Neviem"))
        tap("Viem")
        assertEquals(1, store.cards["dml-6-delitelnost-dopln"]?.step)
        // a typed value: wrong first (a "Neviem" at once, and the card comes again), then right
        val typed = dev.hamper.tabula.data.CardDeck.all.first { it.id == "dml-6-zbytek-zaporne" }
        val right = typed.answer!!.values.single()
        app.open("karticky:karta:${typed.id}", store); waitForIdle()
        assertTrue(shows("Skontrolovať"))
        val wrong = ((right.toInt() + 1) % 10).toString()
        tap(wrong); tap("Skontrolovať")
        assertTrue("wrong: no Viem, on to the next", shows("Pokračovať") && !shows("Viem"))
        assertEquals("wrong counts as Neviem", 0, store.cards[typed.id]?.step)
        tap("Pokračovať")
        assertTrue("it comes again", shows("Skontrolovať"))
        right.forEach { tap(it.toString()) }
        tap("Skontrolovať")
        assertTrue("right: Viem next", shows("Správne") && shows("Viem"))
    }
}
