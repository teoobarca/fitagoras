package dev.hamper.tabula.screens

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.hamper.tabula.Env
import dev.hamper.tabula.data.Generators
import dev.hamper.tabula.platform.installJvmAssets
import dev.hamper.tabula.state.LocalStore
import dev.hamper.tabula.state.MemoryStateFile
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.tutor.LocalTutor
import dev.hamper.tabula.tutor.UkazkovyTutor
import dev.hamper.tabula.ui.TabulaTheme
import dev.hamper.tabula.ui.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runDesktopComposeUiTest
import dev.hamper.tabula.App
import dev.hamper.tabula.AppState
import dev.hamper.tabula.Nav
import dev.hamper.tabula.compat.media.SilentPlayer
import dev.hamper.tabula.state.Odkladisko
import dev.hamper.tabula.state.PametoveOdkladisko
import dev.hamper.tabula.state.SuboroveOdkladisko
import kotlinx.coroutines.runBlocking

/**
 * The whole solution on paper tapped through with a fake model (UkazkovyTutor, the stand-in answer that takes one
 * point) and the real app: a problem offers the photo first, the photo gets points and the next problem counts them;
 * "Zadať výsledky" goes to the parts; a timed test's photos are graded after it is handed in and the points land in
 * the paper's result.
 */
@OptIn(ExperimentalTestApi::class)
class CeleFlowUiTest {
    @Before fun setUp() { Env.install(debug = true, clipsGuestToken = "", versionName = "test"); installJvmAssets() }

    // the app keeps a one-letter word with the next by a no-break space ("z 10 b")
    private fun ComposeUiTest.shows(s: String) = onAllNodes(androidx.compose.ui.test.SemanticsMatcher("text $s") { n ->
        (if (androidx.compose.ui.semantics.SemanticsProperties.Text in n.config) n.config[androidx.compose.ui.semantics.SemanticsProperties.Text] else emptyList()).any { s in it.text.replace('\u00a0', ' ').replace("\u2060", "") }
    }, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun ComposeUiTest.tap(s: String) { onAllNodes(hasText(s) and hasClickAction()).onFirst().performClick(); waitForIdle() }

    @Test fun aPhotoOfTheWholeProblemGetsPointsAndCounts() = runComposeUiTest {
        val ex = Generators.getValue("dml-tc-combo")(Random(1))
        var vysledok: Pair<Boolean, Boolean>? = null
        var podiel: Double? = null
        val store = Store(MemoryStateFile())
        setContent {
            TabulaTheme(ThemeMode.Light) {
                CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false), LocalStore provides store) {
                    ExerciseView(ex, solo = false, frame = Frame(0, 0, {}, {}), onNew = { ok, aided -> vysledok = ok to aided }, onScore = { podiel = it }) { _, _ -> }
                }
            }
        }
        assertTrue("the photo first", shows("Odfotiť riešenie") && shows("Zadať výsledky"))
        tap("Odfotiť riešenie")
        repeat(20) { if (!shows("z 10 b")) { mainClock.advanceTimeBy(500); waitForIdle() } }
        assertTrue(onRoot(useUnmergedTree = true).printToString(), shows("z 10 b"))
        assertTrue("the deduction in the list", shows("Chýba zdôvodnenie kroku"))
        // the paper is the photo: what Pytagoras read is there on demand, collapsed
        assertTrue("the reading collapsed", shows("Čo Pytagoras prečítal") && !shows("Riešenie celého príkladu"))
        assertEquals(0.9, podiel!!, 1e-9)
        tap("Ďalší príklad")
        assertEquals(false to false, vysledok)
        assertEquals(1L, (store.strhy["zdovodnenie"] ?: 0).toLong())
        // the mark on the photo opens its deduction: why, where the rule comes from, a question to Pytagoras
        val znacka = SemanticsMatcher("mark 1") { n -> n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.startsWith("Strhnutie 1:") } }
        // the photo is decoded off the main thread: its marks come with it
        waitUntil(timeoutMillis = 5_000) { onAllNodes(znacka, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        onAllNodes(znacka, useUnmergedTree = true).onFirst().performClick(); waitForIdle()
        assertTrue("the mark opens its deduction", shows("Odkiaľ je pravidlo") && shows("Spýtať sa Pytagora") && shows("Pytagoras tam prečítal"))
    }

    /**
     * Teo, 3. 12.: a point taken for what Pytagoras misread is his to take back, in one tap; the problem stays one answer
     * in the record, with the point back and marked as his correction, and how the type goes follows at once.
     */
    @Test fun aMisreadDeductionIsTakenBackAndTheRecordFollows() = runComposeUiTest {
        val ex = Generators.getValue("dml-tc-combo")(Random(1))
        val store = Store(MemoryStateFile())
        setContent {
            TabulaTheme(ThemeMode.Light) {
                CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false), LocalStore provides store) {
                    ExerciseView(ex, solo = false, frame = Frame(0, 0, {}, {})) { _, _ -> }
                }
            }
        }
        tap("Odfotiť riešenie")
        repeat(20) { if (!shows("z 10 b")) { mainClock.advanceTimeBy(500); waitForIdle() } }
        // recorded with the verdict, before any button: closing the problem now would lose nothing
        val first = store.attempts.single()
        assertEquals(0.9, first.got!!, 1e-9)
        assertEquals(dev.hamper.tabula.state.Via.Photo, first.via)
        onAllNodes(hasText("Chýba zdôvodnenie kroku") and hasClickAction()).onFirst().performScrollTo().performClick(); waitForIdle()
        tap("Na papieri to mám, zle prečítané")
        assertTrue("the verdict says the point is back, as his", shows("si vrátil: zle prečítané") && shows("10"))
        val a = store.attempts.single()
        assertEquals(1.0, a.got!!, 1e-9)
        assertEquals(1, a.fixed)
        val p = dev.hamper.tabula.data.Zaznam.z(store, dev.hamper.tabula.data.Dml, "dml-pisomka2").kluc("gen:dml-tc-combo")
        assertEquals(dev.hamper.tabula.data.Stav.Ide, p.stav)
        assertEquals(1, p.dokazy.single().vratene)
        // and back: one tap puts the deduction back
        tap("Strhnúť znova")
        assertEquals(0.9, store.attempts.single().got!!, 1e-9)
        assertEquals(0, store.attempts.single().fixed)
    }

    /** A problem of a real past paper photographed and closed with "Zavrieť": it counts for the kinds of task it was. */
    @Test fun aPaperProblemPhotographedCountsForItsKindsHoweverItIsLeft() = runComposeUiTest {
        val paper = paperById("dml-2026-r")
        val p = paper.problems.first { it.n == 3 }
        val store = Store(MemoryStateFile())
        var closed = false
        setContent {
            TabulaTheme(ThemeMode.Light) {
                CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false), LocalStore provides store) {
                    val odpoved = androidx.compose.runtime.remember { JednaOdpoved(store, "paper:${paper.id}:${p.n}") { null } }
                    if (!closed) NaCasZFotky(paper, p, store, odpoved, {}, {}) { closed = true }
                }
            }
        }
        repeat(20) { if (!shows("Hotovo")) { mainClock.advanceTimeBy(500); waitForIdle() } }
        onAllNodes(SemanticsMatcher("close") { n -> n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.startsWith("Zavrieť") } } and hasClickAction()).onFirst().performClick()
        waitForIdle()
        assertTrue(closed)
        assertEquals("paper:dml-2026-r:3", store.attempts.single().key)
        val e = dev.hamper.tabula.data.testEstimate(store, dev.hamper.tabula.data.Dml, "dml-pisomka2")!!
        val kinds = e.problems.first { it.n == 3 }.kinds.filter { it.pokrok.dokazy.isNotEmpty() }
        assertTrue("the paper's problem counts for its kind: ${kinds.map { it.kind.kind }}", kinds.isNotEmpty() && kinds.all { it.pokrok.stav != dev.hamper.tabula.data.Stav.Nic })
    }

    @Test fun typingThePartsStaysTheSecondWay() = runComposeUiTest {
        val ex = Generators.getValue("dml-tc-combo")(Random(1))
        setContent {
            TabulaTheme(ThemeMode.Light) {
                CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false)) {
                    ExerciseView(ex, solo = false, frame = Frame(0, 0, {}, {})) { _, _ -> }
                }
            }
        }
        tap("Zadať výsledky")
        assertTrue("the first part asks for its numbers", shows("Skontrolovať") && !shows("Odfotiť riešenie"))
    }

    @Test fun aTimedTestsPhotosAreGradedAfterItIsHandedIn() = runComposeUiTest {
        val paper = paperById("dml-2026-r")
        var got: Map<Int, List<Int>>? = null
        setContent {
            TabulaTheme(ThemeMode.Light) {
                CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false)) {
                    NacvikZFotiek(paper, mapOf(2 to listOf(ByteArray(0))), {}) { got = it }
                }
            }
        }
        repeat(20) { if (!shows("Ďalej: ostatné skontroluješ sám")) { mainClock.advanceTimeBy(500); waitForIdle() } }
        tap("Ďalej: ostatné skontroluješ sám")
        val lines = got!!.getValue(2)
        assertEquals(paper.problems[2].checklist.size.toLong(), lines.size.toLong())
        assertEquals((paper.problems[2].pts - 1).toLong(), lines.sum().toLong())
    }

    /**
     * A photo taken during a timed test outlives the process (Android killed the app, the page was loaded again): after
     * the restart the test comes back with it, and once handed in Pytagoras grades it; graded and saved, nothing of the
     * run is left on the disk.
     */
    @Test fun aTimedTestsPhotoIsGradedAfterTheProcessWasGone() = runDesktopComposeUiTest(width = 400, height = 1600) {
        val dir = kotlin.io.path.createTempDirectory("odlozene").toFile()
        Odkladisko.aktualne = SuboroveOdkladisko(dir)
        try {
            val store = Store(MemoryStateFile())
            store.pickCourse("dml")
            store.statsNoticed = true
            var app = AppState()
            var proces by mutableIntStateOf(0)
            setContent {
                TabulaTheme(ThemeMode.Light) {
                    CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false)) { key(proces) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
                }
            }
            fun loose(t: String) = SemanticsMatcher("text with \"$t\"") { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.replace('\u00A0', ' ').contains(t) } }
            fun has(t: String) = onAllNodes(loose(t), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
            fun tap(t: String) { onAllNodes(loose(t) and hasClickAction() and isEnabled()).let { it[it.fetchSemanticsNodes().size - 1] }.also { n -> runCatching { n.performScrollTo() } }.performClick(); waitForIdle() }
            runOnIdle { app.open("mock:dml-2026-r", store) }
            waitForIdle()
            tap("Spustiť")
            assertTrue("the test runs", app.stack.last() is Nav.MockRun)
            tap("Odfotiť riešenie tohto príkladu")
            assertTrue("the photo is taken", has("Odfotené"))
            runBlocking { FotkyNacviku.zapisane() }

            // the process is gone: nothing in memory, a new app, the same folder
            runOnIdle {
                FotkyNacviku.fotky.clear(); FotkyNacviku.kontroly.clear(); FotkyNacviku.vysledky.clear()
                Odkladisko.aktualne = SuboroveOdkladisko(dir)
                app = AppState(); proces++
            }
            waitForIdle()
            assertTrue("a fresh start is home", app.stack.size == 1 && !has("Odfotené"))
            runBlocking { app.resumeMock(store, run = true) }
            waitForIdle()
            assertTrue("the test came back", app.stack.last() is Nav.MockRun)
            assertTrue("with its photo", has("Odfotené"))

            tap("Odovzdať"); tap("Odovzdať")
            assertTrue("grading", app.stack.last() is Nav.MockGrade)
            repeat(20) { if (!has("Ďalej: ostatné skontroluješ sám")) { mainClock.advanceTimeBy(500); waitForIdle() } }
            assertTrue("the photo got its points", has("z 10 b"))
            tap("Ďalej: ostatné skontroluješ sám")
            var guard = 0
            while (app.stack.last() is Nav.MockGrade && guard++ < 200) {
                if (has("Ukázať celé riešenie")) { tap("Ukázať celé riešenie"); continue }
                val vybrate = onAllNodes(hasAnyDescendant(hasText("Mám to")) and isSelected()).fetchSemanticsNodes().isNotEmpty()
                if (!vybrate && onAllNodes(hasText("Mám to") and hasClickAction()).fetchSemanticsNodes().isNotEmpty()) tap("Mám to")
                tap(listOf("Ďalšia časť", "Ďalší príklad", "Pozrieť výsledok").first { onAllNodes(loose(it) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() })
            }
            assertTrue("the result", app.stack.last() is Nav.MockResult)
            val r = store.mocks.single()
            val paper = paperById("dml-2026-r")
            assertEquals("the photographed problem lost the stand-in's one point", (paper.problems[0].pts - 1).toLong(), r.got[0].sum().toLong())
            runBlocking { FotkyNacviku.zapisane() }
            assertTrue("nothing of the run is left: ${dir.walkTopDown().filter { it.isFile }.toList()}", dir.walkTopDown().none { it.isFile })
        } finally {
            Odkladisko.aktualne = PametoveOdkladisko()
            dir.deleteRecursively()
        }
    }

    /** A test whose time ran out while the app was gone (a reboot resets the clock behind it) comes back at 0:00, to be handed in. */
    @Test fun aRunPastItsEndComesBackToBeHandedIn() = runBlocking {
        Odkladisko.aktualne = PametoveOdkladisko()
        try {
            val teraz = dev.hamper.tabula.compat.currentTimeMillis()
            Odkladisko.aktualne.zapis("nacvik/dml-2026-r/stav", "${teraz - 40 * 60_000L} 0".encodeToByteArray())
            Odkladisko.aktualne.zapis("nacvik/dml-2026-r/1/0", ByteArray(3))
            FotkyNacviku.fotky.clear()
            val app = AppState()
            var notification = false
            app.resumeMock(Store(MemoryStateFile()).also { it.pickCourse("dml") }, run = true) { notification = true }
            assertTrue("back on the test", app.stack.last() is Nav.MockRun)
            assertTrue("its end is over but positive", app.mockEnd in 1..dev.hamper.tabula.compat.SystemClock.elapsedRealtime())
            assertTrue("no notification for a test whose time is up", !notification)
            assertEquals("problem 1's photo is the first problem's", 3L, FotkyNacviku.pre("dml-2026-r")[0]!!.single().size.toLong())
        } finally {
            FotkyNacviku.fotky.clear()
            Odkladisko.aktualne = PametoveOdkladisko()
        }
    }
}
