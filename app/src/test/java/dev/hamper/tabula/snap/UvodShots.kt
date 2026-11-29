package dev.hamper.tabula.snap

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.hamper.tabula.App
import dev.hamper.tabula.AppState
import dev.hamper.tabula.Nav
import dev.hamper.tabula.Tabula
import dev.hamper.tabula.store
import dev.hamper.tabula.compat.media.ExoClipPlayer
import dev.hamper.tabula.data.Answer
import dev.hamper.tabula.data.CardState
import dev.hamper.tabula.data.Exercise
import dev.hamper.tabula.data.Generators
import dev.hamper.tabula.data.nextType
import dev.hamper.tabula.data.offeredCards
import dev.hamper.tabula.data.testEstimate
import dev.hamper.tabula.data.typeKey
import dev.hamper.tabula.data.warmUp
import dev.hamper.tabula.screens.ClipHost
import dev.hamper.tabula.screens.ExerciseView
import dev.hamper.tabula.screens.Frame
import dev.hamper.tabula.screens.encodeAnswers
import dev.hamper.tabula.state.Attempt
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.ui.LocalStepNav
import dev.hamper.tabula.ui.StepNav
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

/**
 * The home without lessons (screens/Uvod.kt) with a student's record: nothing yet, the warm-up done, many problems;
 * a problem after "Neviem" and a problem done in the series. DML with its test in 5 days, LA1 with its exam period
 * and no day. `-Psnap.test=UvodShots -Psnap.theme=light,dark -Psnap.width=360,411 [-Psnap.only=vela,neviem]`.
 */
class UvodShots : Shots() {
    @Test fun uvod() {
        val only = Snap.get("only")?.split(',')
        fun want(s: String) = only == null || s in only
        for (course in listOf("dml", "la1")) {
            for (stage in listOf("prazdny", "po3", "vela")) if (want(stage)) shoot("uvod-$course-$stage") { Home(course, stage) }
            if (want("priklad")) shoot("priklad-$course") { Home(course, "vela", "priklad:2") }
            if (want("neviem")) shoot("neviem-$course") { InSeries(course, finished = false) }
            if (want("koniec")) shoot("koniec-$course") { InSeries(course, finished = true) }
        }
    }

    @Composable
    private fun Home(course: String, stage: String, route: String? = null) {
        val ctx = LocalContext.current
        val store = remember { Tabula.store(ctx).also { seed(it, course, stage) } }
        val app = remember { AppState().also { a -> route?.let { a.open(it, store) } } }
        val clips = remember { ClipHost(ExoClipPlayer(ctx), onPip = {}) }
        DisposableEffect(clips) { onDispose { clips.release() } }
        dev.hamper.tabula.ui.CourseAccentNow = course
        App(app, store, clips, {}, {})
    }

    /** The problem the series gives after the warm-up, after "Neviem" or done right, as the series draws it. */
    @Composable
    private fun InSeries(course: String, finished: Boolean) {
        val ctx = LocalContext.current
        val store = remember { Tabula.store(ctx).also { seed(it, course, "po3") } }
        val pick = remember { nextType(testEstimate(store)!!)!! }
        val ex = remember { Generators.getValue(pick.gen.removePrefix("gen:"))(Random(11)) }
        val kept = remember {
            if (finished) mutableMapOf("ex.part" to "${ex.parts.size}", "ex.answers" to encodeAnswers(right(ex)))
            else mutableMapOf("ex.neviem" to "1", "ex.solution" to "1", "ex.aided" to "1", "ex.wrong" to "1", "ex.method" to "1", "ex.fit" to "1")
        }
        dev.hamper.tabula.ui.CourseAccentNow = course
        CompositionLocalProvider(LocalStepNav provides Shown(kept)) {
            ExerciseView(ex, solo = false, frame = Frame(0, 0, {}, {}, "Zavrieť"), doneLabel = "Ďalší príklad", heading = "Príklad ${pick.n} na ${store.course.test.acc}", onNew = { _, _ -> }) { _, _ -> }
        }
    }

    /** A screen's state set from outside: what a tap would have left (the screens read it through [StepNav]). */
    private class Shown(private val m: MutableMap<String, String>) : StepNav {
        override val step = "shot"
        override val sub = 0
        override val forward = true
        override fun open(sub: Int) {}
        override fun get(key: String): String? = m[key]
        override fun put(key: String, value: String?) { if (value == null) m.remove(key) else m[key] = value }
        override fun forget(prefix: String) {}
    }

    /** The right answer of every part, each part asked after the ones before it. */
    private fun right(ex: Exercise): List<Any> {
        val out = ArrayList<Any>()
        for (p in ex.parts) out += when (val a = p(out.toList()).answer) {
            is Answer.Choice -> a.correct
            is Answer.Numbers -> a.expected
            is Answer.Pick -> (0 until (1 shl a.options.size)).map { m -> (0 until a.options.size).filter { m shr it and 1 == 1 }.toSet() }.first { it.size in a.count && a.ok(it) }
            is Answer.Vectors -> a.example
            is Answer.Paper -> 1
        }
        return out
    }

    private fun ms(daysAgo: Long, hour: Int = 10) = LocalDate.now().minusDays(daysAgo).atTime(hour, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    private fun day(n: Long) = dev.hamper.tabula.compat.time.LocalDate.parse(LocalDate.now().plusDays(n).toString())
    private fun at(days: Long, h: Int) = dev.hamper.tabula.compat.time.LocalDateTime.parse(LocalDate.now().plusDays(days).atTime(h, 0).toString())

    /**
     * [stage]: "prazdny" nothing done; "po3" the warm-up (one problem of each test problem: right, wrong after
     * "Neviem", right); "vela" every type of the test two or three times, the newest of one wrong, a third of the cards
     * known. DML's test in 5 days, LA1's exam with no day yet.
     */
    private fun seed(s: Store, course: String, stage: String) {
        s.courseId = course
        s.attempts.clear(); s.mistakes.clear(); s.activeDays.clear(); s.mocks.clear(); s.vouched.clear(); s.unwritten.clear()
        s.cards.clear(); s.release = null; s.terms.clear()
        s.statsNoticed = true
        if (course == "dml") s.terms[s.course.test.id] = at(5, 18)
        val e = testEstimate(s)!!
        var t = 30L
        fun answer(gen: String, ok: Boolean, aided: Boolean = false) { s.attempts += Attempt(typeKey(gen), ms(t--), ok, aided) }
        if (stage == "po3") warmUp(e).forEachIndexed { i, w -> answer(w.gen, ok = i != 1, aided = i == 1) }
        if (stage == "vela") {
            val gens = e.counted.flatMap { p -> p.kinds.mapNotNull { it.gen } }.distinctBy(::typeKey)
            gens.forEachIndexed { i, g ->
                answer(g, ok = i % 4 != 1)
                answer(g, ok = true)
                if (i % 5 == 2) answer(g, ok = false, aided = true)
            }
            offeredCards(s.course).forEachIndexed { i, c -> if (i % 3 == 0) s.cards[c.id] = CardState(3, day(1L + i % 5), day(-7)) }
        }
        s.save()
    }
}
