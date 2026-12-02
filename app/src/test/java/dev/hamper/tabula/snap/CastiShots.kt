package dev.hamper.tabula.snap

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.hamper.tabula.App
import dev.hamper.tabula.AppState
import dev.hamper.tabula.Tabula
import dev.hamper.tabula.store
import dev.hamper.tabula.compat.media.ExoClipPlayer
import dev.hamper.tabula.data.CardState
import dev.hamper.tabula.data.itemCards
import dev.hamper.tabula.data.offeredCards
import dev.hamper.tabula.data.problemItems
import dev.hamper.tabula.data.testEstimate
import dev.hamper.tabula.data.typeKey
import dev.hamper.tabula.screens.ClipHost
import dev.hamper.tabula.state.Attempt
import dev.hamper.tabula.state.Store
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * A test problem's parts, its definitions and the cards by problem, for a new student ("novy") and one with mixed
 * states ("mix": types right, wrong and never tried, a definition written wrong, one mastered, some cards known).
 * `-Psnap.test=CastiShots -Psnap.route=priklad:2 -Psnap.course=dml [-Psnap.only=novy,mix]`; routes as in [AppAt]
 * (`teoria:2:definition`, `karticky`, `temy`, `a>b`).
 */
class CastiShots : Shots() {
    @Test fun casti() {
        val course = Snap.get("course") ?: "dml"
        val only = (Snap.get("only") ?: "mix").split(',')
        val stages = only.filter { it == "novy" || it == "mix" }.ifEmpty { listOf("mix") }
        for (route in (Snap.get("route") ?: "priklad:2").split(',')) for (stage in stages) {
            shoot("$course-$stage-${route.replace(':', '_').replace('>', '-')}") { At(course, stage, route) }
        }
    }

    @Composable
    private fun At(course: String, stage: String, route: String) {
        val ctx = LocalContext.current
        val store = remember { Tabula.store(ctx).also { seed(it, course, stage) } }
        val app = remember { AppState().also { a -> route.split('>').forEach { a.open(it.trim(), store) } } }
        val clips = remember { ClipHost(ExoClipPlayer(ctx), onPip = {}) }
        DisposableEffect(clips) { onDispose { clips.release() } }
        dev.hamper.tabula.ui.CourseAccentNow = course
        App(app, store, clips, {}, {})
    }

    private fun ms(daysAgo: Long) = LocalDate.now().minusDays(daysAgo).atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    private fun day(n: Long) = dev.hamper.tabula.compat.time.LocalDate.parse(LocalDate.now().plusDays(n).toString())

    private fun seed(s: Store, course: String, stage: String) {
        s.courseId = course
        s.attempts.clear(); s.mistakes.clear(); s.activeDays.clear(); s.mocks.clear(); s.vouched.clear(); s.unwritten.clear()
        s.cards.clear(); s.release = null; s.terms.clear()
        s.statsNoticed = true
        if (stage == "mix") {
            val e = testEstimate(s)!!
            var t = 30L
            fun answer(key: String, ok: Boolean, aided: Boolean = false) { s.attempts += Attempt(key, ms(t--), ok, aided) }
            // every third type never tried, the others right, one of them wrong last
            e.problems.flatMap { p -> p.kinds.mapNotNull { it.gen } }.map(::typeKey).distinct().forEachIndexed { i, g ->
                if (i % 3 == 2) return@forEachIndexed
                answer(g, true); answer(g, true); if (i % 3 == 1) answer(g, false)
            }
            // of each problem's items: the first written wrong, the second mastered; a third of its cards known
            for (p in e.problems) {
                val items = problemItems(p.shape, s.course).filter { !it.startsWith("theorem:") }
                items.getOrNull(0)?.let { answer(it, false) }
                items.getOrNull(1)?.let { answer(it, true); answer(it, true) }
                problemItems(p.shape, s.course).flatMap { itemCards(it, offeredCards(s.course)) }.forEachIndexed { i, c -> if (i % 3 == 0) s.cards[c.id] = CardState(2, day(2), day(-5)) }
            }
        }
        s.save()
    }
}
