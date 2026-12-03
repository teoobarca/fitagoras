package dev.hamper.tabula.screens

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import dev.hamper.tabula.App
import dev.hamper.tabula.AppState
import dev.hamper.tabula.Env
import dev.hamper.tabula.Nav
import dev.hamper.tabula.compat.media.SilentPlayer
import dev.hamper.tabula.data.Courses
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.data.Step
import dev.hamper.tabula.data.TemplateOf
import dev.hamper.tabula.platform.installJvmAssets
import dev.hamper.tabula.state.MemoryStateFile
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.ui.TabulaTheme
import dev.hamper.tabula.ui.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

/**
 * A new student's way through the app: the warm-up and the first estimate, the series, and grading a mock test on
 * paper (back from its first part, a "Zopakovať" link in the middle of it).
 */
@OptIn(ExperimentalTestApi::class)
class NewStudentUiTest {
    @Before fun setUp() {
        Env.install(debug = true, clipsGuestToken = "", versionName = "test")
        installJvmAssets()
        ClipLibrary.load()
    }

    /**
     * A new student on the home of each course (Teo, 29. 11.): no number yet, the warm-up of one problem per test
     * problem; "Neviem" on each shows the solution and goes on; after the last the home has its estimate and
     * "Počítať príklad N" goes from problem to problem without coming back to the home.
     */
    @Test fun warmUpThenTheEstimateThenTheSeries() {
        for (cid in listOf("la1", "dml")) runDesktopComposeUiTest(width = 400, height = 1600) {
            val store = Store(MemoryStateFile())
            store.pickCourse(cid)
            store.statsNoticed = true
            val app = AppState()
            setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
            waitForIdle()
            fun has(t: String) = onAllNodes(hasText(t, substring = true)).fetchSemanticsNodes().isNotEmpty()
            fun tap(t: String) { onAllNodes(hasText(t, substring = true) and hasClickAction() and isEnabled())[0].performClick(); waitForIdle() }
            // "Neviem" stands with the help above the answer, folded into "Pomoc" when the line is short
            fun dontKnow() { if (!has("Neviem")) tap("Pomoc"); tap("Neviem") }
            assertTrue("$cid: no number before anything is computed", !has("Keby si"))
            shot("home-new-$cid")
            // on a day the test is written the home first asks whether it was (SittingAsk): not yet
            if (has("Písal si už")) tap("Ešte nie")
            tap("Rozcvička")
            var n = 0
            while (app.stack.last() is Nav.Series && n++ < 10) {
                dontKnow()
                assertTrue("$cid: after Neviem the solution is open", has("Pozri si postup"))
                tap(if (has("Ukáž odhad")) "Ukáž odhad" else "Ďalší príklad")
            }
            assertEquals("$cid: back on the home after the warm-up", 1, app.stack.size)
            val warm = store.attempts.size
            assertTrue("$cid: the warm-up recorded its problems as not known ($warm)", warm in 2..4 && store.attempts.all { !it.ok && it.aided })
            assertTrue("$cid: the number is there", has("Keby si"))
            shot("home-after-warm-up-$cid")
            tap("Počítať príklad")
            assertTrue(app.stack.last() is Nav.Series)
            dontKnow(); tap("Ďalší príklad")
            dontKnow()
            assertTrue("$cid: the next problem without the home in between", app.stack.size == 2 && app.stack.last() is Nav.Series)
            // each "Neviem" is recorded when it is said (screens/Steps.kt, JednaOdpoved), not when the next one comes
            assertEquals(warm + 2, store.attempts.size)
        }
    }

    /**
     * A switch of course on the home is a cross-fade: in its first frames the screen is still the old page, whole, with
     * nothing of the new one showing through (emulator, 1.6.2: between the old page's cards the new page showed at full
     * strength, "DMLML" on the tab); at the end it is the other course.
     */
    @Test fun aCourseSwitchStartsAsTheOldPage() = runDesktopComposeUiTest(width = 400, height = 900) {
        val store = Store(MemoryStateFile())
        store.pickCourse("la1")
        store.statsNoticed = true
        val app = AppState()
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        waitForIdle()
        mainClock.autoAdvance = false
        fun frame() = onAllNodes(androidx.compose.ui.test.isRoot()).let { it[it.fetchSemanticsNodes().size - 1] }.captureToImage().toAwtImage()
        val before = frame()
        dev.hamper.tabula.CourseSwitch.ask("dml")
        var n = 0
        while (store.course.id != "dml" && n++ < 20) mainClock.advanceTimeByFrame()
        assertEquals("the course changed under the picture", "dml", store.course.id)
        mainClock.advanceTimeByFrame()
        val first = frame()
        // the page above the bar (the bar is not in the picture, its colour turns on the curve)
        val h = before.height * 3 / 4
        var differ = 0
        for (y in 0 until h) for (x in 0 until before.width) {
            val a = before.getRGB(x, y); val b = first.getRGB(x, y)
            val d = maxOf(kotlin.math.abs((a shr 16 and 255) - (b shr 16 and 255)), kotlin.math.abs((a shr 8 and 255) - (b shr 8 and 255)), kotlin.math.abs((a and 255) - (b and 255)))
            if (d > 24) differ++
        }
        assertTrue("the first frame of the switch is the old page: ${differ} of ${h * before.width} pixels differ", differ < h * before.width / 200)
        mainClock.autoAdvance = true
        mainClock.advanceTimeBy(2_000); waitForIdle()
        assertTrue("at the end it shows the other course", onAllNodes(hasText("písomka", substring = true, ignoreCase = true)).fetchSemanticsNodes().isNotEmpty())
    }

    /** A whole DML mock from the home: start, hand in, "Mám to" at every part, the result. */
    @Test fun wholeMockFromTheHome() = runDesktopComposeUiTest(width = 400, height = 1600) {
        val store = Store(MemoryStateFile())
        store.pickCourse("dml")
        store.statsNoticed = true
        val app = AppState()
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        waitForIdle()
        // the screens set Slovak text with no-break spaces ("4.\u00A012.\u00A02025", ui/Text.kt): matched as plain spaces
        fun loose(t: String) = SemanticsMatcher("text with \"$t\"") { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.replace('\u00A0', ' ').contains(t) } }
        fun tap(t: String) { onAllNodes(loose(t) and hasClickAction() and isEnabled())[0].performClick(); waitForIdle() }
        // the row under the problems: the whole paper on time, straight to its intro
        tap("Celá písomka nanečisto")
        assertTrue("the intro of a whole paper", app.stack.last() is Nav.MockIntro)
        tap("Spustiť")
        assertTrue("the mock runs", app.stack.last() is Nav.MockRun)
        // the clock starts at the paper's whole time with no platform behind it (the web and the desktop start nothing
        // of their own; the web showed 0:00 at once, 19. 11.)
        val full = paperMinutes((app.stack.last() as Nav.MockRun).paper) * 60
        val clock = onAllNodes(SemanticsMatcher("a clock (h:)m:ss") { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { Regex("""\d+(:\d\d){1,2}""").matches(it.text) } }).fetchSemanticsNodes()
            .single().config[SemanticsProperties.Text].single().text.split(':').fold(0) { a, p -> a * 60 + p.toInt() }
        assertTrue("the clock starts at ${full / 60}:00, shows ${clock / 60}:${(clock % 60).toString().padStart(2, '0')}", clock in full - 10..full)
        tap("Odovzdať"); onAllNodes(hasText("Odovzdať") and hasClickAction()).let { it[it.fetchSemanticsNodes().size - 1].performClick() }; waitForIdle()
        assertTrue("grading", app.stack.last() is Nav.MockGrade)
        var guard = 0
        while (app.stack.last() is Nav.MockGrade && guard++ < 200) {
            if (onAllNodes(hasText("Ukázať celé riešenie")).fetchSemanticsNodes().isNotEmpty()) { tap("Ukázať celé riešenie"); continue }
            // one tap for the whole part (Teo, 18. 11.: no ticking line by line)
            val vybrate = onAllNodes(androidx.compose.ui.test.hasAnyDescendant(hasText("Mám to")) and androidx.compose.ui.test.isSelected()).fetchSemanticsNodes().isNotEmpty()
            onAllNodes(hasText("Mám to") and hasClickAction()).let { m -> if (m.fetchSemanticsNodes().isNotEmpty() && !vybrate) { m[0].performScrollTo().performClick(); waitForIdle() } }
            val next = listOf("Ďalšia časť", "Ďalší príklad", "Pozrieť výsledok").first { onAllNodes(hasText(it) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
            tap(next)
        }
        assertTrue("the result", app.stack.last() is Nav.MockResult)
        val r = store.mocks.single()
        assertEquals("every part had: full points (${r.paper}: ${r.got})", r.max, r.total)
        shot("mock-result-dml")
        tap("Hotovo")
        assertTrue("back on the home", app.stack.size == 1)
        shot("mock-home-dml")
    }

    /** The screen as it is now (a dialog: the dialog), left in build/reports for a look. */
    private fun androidx.compose.ui.test.ComposeUiTest.shot(name: String) {
        java.io.File("build/reports").mkdirs()
        javax.imageio.ImageIO.write(onAllNodes(androidx.compose.ui.test.isRoot()).let { it[it.fetchSemanticsNodes().size - 1] }.captureToImage().toAwtImage(), "png", java.io.File("build/reports/$name.png"))
    }

    @Test fun mockGradingKeepsItsPlaceAndAsksBeforeLeaving() = runDesktopComposeUiTest(width = 400, height = 1600) {
        val store = Store(MemoryStateFile())
        store.pickCourse("la1")
        val app = AppState()
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        runOnIdle { app.push(Nav.MockGrade("slon-2024")) }
        waitForIdle()
        fun click(t: String) = onAllNodes(hasText(t, substring = true))[0].performClick()
        // the first part: the whole solution, "Mám to", then its "Zopakovať" link and back
        if (onAllNodes(hasText("Ukázať celé riešenie")).fetchSemanticsNodes().isNotEmpty()) { click("Ukázať celé riešenie"); waitForIdle() }
        onAllNodes(hasText("Mám to") and hasClickAction())[0].performScrollTo().performClick(); waitForIdle()
        click("Zopakovať:"); waitForIdle()
        assertTrue("the link opened something on top of the grading", app.stack.last() !is Nav.MockGrade)
        runOnIdle { app.pop() }
        waitForIdle()
        assertTrue("back on the grading", app.stack.last() is Nav.MockGrade)
        onAllNodes(androidx.compose.ui.test.hasAnyDescendant(hasText("Mám to")) and androidx.compose.ui.test.isSelected()).assertCountEquals(1)
        // back from the first part asks; leaving saves nothing and never shows a result
        onAllNodes(hasContentDescription("Späť"))[0].performClick(); waitForIdle()
        assertTrue("still grading until the student confirms", app.stack.last() is Nav.MockGrade)
        shot("grade-leave-la1")
        onAllNodes(hasText("Prestať"))[0].performClick(); waitForIdle()
        assertEquals(1, app.stack.size)
        assertTrue("nothing saved", store.mocks.isEmpty())
    }

    /** Review 18. 11.: a mock graded without a word about any part loses nothing to review (it was not graded). */
    @Test fun mockWithNothingSaidRecordsNoMistakes() = runDesktopComposeUiTest(width = 400, height = 1600) {
        val store = Store(MemoryStateFile())
        store.pickCourse("la1")
        val app = AppState()
        setContent { TabulaTheme(ThemeMode.Light) { App(app, store, ClipHost(SilentPlayer(), onPip = {}), {}, {}) } }
        runOnIdle { app.push(Nav.MockGrade("slon-2024")) }
        waitForIdle()
        fun loose(t: String) = SemanticsMatcher("text with \"$t\"") { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.replace('\u00A0', ' ').contains(t) } }
        var guard = 0
        while (app.stack.last() is Nav.MockGrade && guard++ < 200) {
            if (onAllNodes(hasText("Ukázať celé riešenie")).fetchSemanticsNodes().isNotEmpty()) { onAllNodes(hasText("Ukázať celé riešenie"))[0].performClick(); waitForIdle(); continue }
            val next = listOf("Ďalšia časť", "Ďalší príklad", "Pozrieť výsledok").first { onAllNodes(loose(it) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
            onAllNodes(loose(next) and hasClickAction() and isEnabled())[0].performClick(); waitForIdle()
        }
        assertTrue("the result", app.stack.last() is Nav.MockResult)
        assertTrue("no mistakes from parts nothing was said about: ${store.mistakes.map { it.key }}", store.mistakes.isEmpty())
        // the result knows they were not graded: nothing lost to review, so no "Zopakovať" link
        assertTrue(store.mocks.single().nehodnotene.all { it.isNotEmpty() })
        assertTrue(onAllNodes(hasText("Zopakovať, čo stálo najviac")).fetchSemanticsNodes().isEmpty())
    }
}
