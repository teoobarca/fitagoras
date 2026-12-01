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
        assertTrue("the deduction with its place", shows("Chýba zdôvodnenie kroku") && shows("riadok 2"))
        assertEquals(0.9, podiel!!, 1e-9)
        tap("Ďalší príklad")
        assertEquals(false to false, vysledok)
        assertEquals(1L, (store.strhy["zdovodnenie"] ?: 0).toLong())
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
}
