package dev.hamper.tabula.snap

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.hamper.tabula.data.Answer
import dev.hamper.tabula.data.Exercise
import dev.hamper.tabula.data.Generators
import dev.hamper.tabula.screens.ClipLibrary
import dev.hamper.tabula.screens.ExerciseView
import dev.hamper.tabula.screens.Frame
import dev.hamper.tabula.screens.encodeAnswers
import dev.hamper.tabula.screens.fingerprint
import dev.hamper.tabula.ui.AnswerTag
import dev.hamper.tabula.ui.LocalStepNav
import dev.hamper.tabula.ui.QuestionLineTag
import dev.hamper.tabula.ui.QuestionTag
import dev.hamper.tabula.ui.StepNav
import dev.hamper.tabula.ui.T
import dev.hamper.tabula.ui.TabulaTheme
import dev.hamper.tabula.ui.ThemeMode
import dev.hamper.tabula.ui.wholeOnScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.robolectric.annotation.Config
import kotlin.random.Random

/**
 * `./gradlew :app:snap -Psnap.test=PhoneHeight*`: at a real phone's height, not a full-height render, every part of
 * every problem type keeps in sight what the student needs to answer it: the question, its first answer field and the
 * way to give up ("Neviem", or "Pomoc" that holds it), with the check button under them. A long exam task gives way
 * (it scrolls inside its card); before 1.7.18 it took the whole screen with the keypad and hid all of these (the web
 * app's warm-up drew LA1's diagonalisation with a given spectrum at 390 × 664 px, iPhone 13 in Safari).
 * Each part is shown as a student reaches it: the earlier parts answered right above it.
 * -Psnap.only=<id part> narrows the types, -Psnap.seeds=<n> the numbers (2 by default).
 */
abstract class PhoneHeight(private val widthDp: Int, private val heightDp: Int, private val where: String) : Shots() {
    @get:Rule val rule = createComposeRule()

    private val seeds = Snap.get("seeds")?.toInt() ?: 2
    private val only = Snap.get("only")

    /** One right answer of [a], as the exercise keeps it. */
    private fun right(a: Answer): Any = when (a) {
        is Answer.Choice -> a.correct
        is Answer.Numbers -> a.expected
        is Answer.Vectors -> a.example
        is Answer.Paper -> 1
        is Answer.Pick -> (0 until (1 shl a.options.size)).map { m -> a.options.indices.filter { m shr it and 1 == 1 }.toSet() }.first { it.size in a.count && a.ok(it) }
    }

    /** The exercise at part [k], the parts before it answered right: a step whose saved state says so. */
    private class AtPart(ex: Exercise, k: Int, before: List<Any>) : StepNav {
        private val m = mutableMapOf("ex.fp" to fingerprint(ex), "ex.part" to "$k", "ex.answers" to encodeAnswers(before))
        override val step = "phone-height"
        override val sub = 0
        override val forward = true
        override fun open(sub: Int) {}
        override fun get(key: String) = m[key]
        override fun put(key: String, value: String?) { if (value == null) m.remove(key) else m[key] = value }
        override fun forget(prefix: String) { m.keys.removeAll { it.startsWith(prefix) } }
    }

    private fun SemanticsNode.text() = config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()

    @Test
    fun answersInSight() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        dev.hamper.tabula.platform.AndroidContext.install(ctx); ClipLibrary.load()
        val frame = Frame(1, 4, {}, {})
        class Item(val name: String, val kind: String, val show: @Composable () -> Unit)
        val items = buildList {
            for ((id, g) in Generators.toSortedMap()) if (only == null || id.contains(only)) for (seed in 0 until seeds) {
                val ex = g(Random(seed * 7919 + id.hashCode()))
                val before = ArrayList<Any>()
                for (k in ex.parts.indices) {
                    val part = ex.parts[k](before.toList())
                    val saved = before.toList()
                    add(Item("gen:$id seed $seed part ${k + 1}/${ex.parts.size}", part.answer::class.simpleName.orEmpty()) {
                        val nav = remember { AtPart(ex, k, saved) }
                        CompositionLocalProvider(LocalStepNav provides nav) { ExerciseView(ex, false, frame, naPapier = false) { _, _ -> } }
                    })
                    before += right(part.answer)
                }
            }
        }
        var current by mutableIntStateOf(0)
        rule.setContent {
            TabulaTheme(ThemeMode.Light) {
                Box(Modifier.size(widthDp.dp, heightDp.dp).clipToBounds().background(T.c.bg)) { key(current) { items[current].show() } }
            }
        }
        val bad = mutableListOf<String>()
        val broken = sortedMapOf<String, Int>()
        for (i in items.indices) {
            rule.runOnIdle { current = i }
            rule.waitForIdle()
            // a later part comes into view by itself after "Ďalšia časť" (screens/Exercise.kt): judged once it has
            rule.mainClock.advanceTimeBy(1500)
            rule.waitForIdle()
            val it = items[i]
            fun whole(tag: String) = rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().let { n -> n.isNotEmpty() && n.all { it.layoutInfo.coordinates.wholeOnScreen() } }
            fun anyWhole(text: String) = rule.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().any { it.layoutInfo.coordinates.wholeOnScreen() }
            val miss = buildList {
                if (!whole(QuestionLineTag) && !whole(QuestionTag)) add("the question")
                // a choice's options are the footer, always in view; every other answer marks its first field
                if (it.kind != "Choice") {
                    val first = rule.onAllNodesWithTag(AnswerTag, useUnmergedTree = true).fetchSemanticsNodes().minByOrNull { n -> n.positionInWindow.y }
                    if (first == null || !first.layoutInfo.coordinates.wholeOnScreen()) add("the first answer field")
                }
                if (!anyWhole("Neviem") && !anyWhole("Pomoc")) add("„Neviem“")
                if (it.kind != "Choice" && it.kind != "Paper" && !anyWhole("Skontrolovať")) add("„Skontrolovať“")
            }
            if (miss.isNotEmpty()) {
                bad += "${it.name} (${it.kind}): ${miss.joinToString(", ")} not in sight"; broken.merge(it.name.substringBefore(" seed"), 1, Int::plus)
                // -Psnap.out: what the student would see, for whoever fixes it
                Snap.get("out")?.let { dir ->
                    val img = rule.onRoot().captureToImage().asAndroidBitmap()
                    java.io.File(dir).apply { mkdirs() }.resolve("$where-${it.name.replace(Regex("[^A-Za-z0-9-]+"), "_")}.png").outputStream().use { o -> img.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o) }
                }
            }
        }
        println("phoneHeight $where: ${items.size} parts, ${bad.size} with something out of sight, types: ${broken.keys.joinToString(", ")}")
        java.io.File("build/phone-height-$where.txt").writeText(bad.joinToString("\n"))
        assertTrue("$where: ${bad.size} of ${items.size} parts hide what the student needs (build/phone-height-$where.txt):\n" + bad.take(60).joinToString("\n"), bad.isEmpty())
    }
}

/** An iPhone 13 in Safari: 390 × 664 CSS px under the browser's bars. */
@Config(qualifiers = "w390dp-h664dp-xxhdpi")
class PhoneHeightSafari : PhoneHeight(390, 664, "safari-390x664")

/** A common Android phone, 360 × 740 dp, less its status bar and gesture bar. */
@Config(qualifiers = "w360dp-h740dp-xxhdpi")
class PhoneHeightAndroid : PhoneHeight(360, 740 - 48, "android-360x740")

/** A small phone, 360 × 640 dp, less its bars. */
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class PhoneHeightSmall : PhoneHeight(360, 640 - 48, "small-360x640")
