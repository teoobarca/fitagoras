package dev.hamper.tabula.snap

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.App
import dev.hamper.tabula.AppState
import dev.hamper.tabula.Tabula
import dev.hamper.tabula.compat.media.ExoClipPlayer
import dev.hamper.tabula.data.Generators
import dev.hamper.tabula.data.kindItems
import dev.hamper.tabula.data.testEstimate
import dev.hamper.tabula.data.typeKey
import dev.hamper.tabula.screens.ClipHost
import dev.hamper.tabula.screens.DokazyObsah
import dev.hamper.tabula.screens.StrhDetailObsah
import dev.hamper.tabula.screens.VerdiktNaPapieri
import dev.hamper.tabula.state.Attempt
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.state.Via
import dev.hamper.tabula.store
import dev.hamper.tabula.tutor.over
import dev.hamper.tabula.tutor.prepisCelyZJson
import dev.hamper.tabula.tutor.sudcaZJson
import dev.hamper.tabula.tutor.ulohaCela
import dev.hamper.tabula.tutor.vyhodnot
import dev.hamper.tabula.ui.AppColumn
import dev.hamper.tabula.ui.T
import dev.hamper.tabula.ui.panel
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

/**
 * The progress the student can read and steer (data/Pokrok.kt): his story (a congruence system photographed, a point
 * taken for "=" in place of "≡", taken back as misread: the verdict, the problem after, what its state stands on) and
 * ticking off (a part and a definition ticked by him beside what the app measured).
 * `-Psnap.test=PokrokShots -Psnap.theme=light,dark -Psnap.width=360 [-Psnap.only=pribeh,odskrtnutie]`.
 */
class PokrokShots : Shots() {
    @Test fun pokrok() {
        val only = Snap.get("only")?.split(',')
        fun want(s: String) = only == null || s in only
        if (want("pribeh")) {
            shoot("pribeh-1-verdikt") { Verdikt() }
            shoot("pribeh-2-priklad") { At("pribeh", "priklad:3") }
            shoot("pribeh-3-dokazy") { Dokazy("pribeh", 3) }
            shoot("pribeh-4-uvod") { At("pribeh", "home") }
        }
        if (want("odskrtnutie")) {
            shoot("odskrtnutie-1-priklad") { At("odskrtnutie", "priklad:3") }
            shoot("odskrtnutie-2-definicie") { At("odskrtnutie", "priklad:2>teoria:2:definition") }
            shoot("odskrtnutie-3-dokazy") { Dokazy("odskrtnutie", 3) }
        }
    }

    private val ex get() = Generators.getValue("dml-tc-combo")(Random(1))

    /** His paper graded with the point for "=" taken, its deduction opened, then the verdict after his one tap. */
    @Composable
    private fun Verdikt() {
        val (pred, po, s) = remember {
            val u = ulohaCela(ex, "dml")
            val f = CeleShots()
            val p = prepisCelyZJson(f.prepis, u)!!
            val h = vyhodnot(u, p, over(u, p), sudcaZJson(f.hodnotenie, u))
            val s = h.strhy.first { it.strh.id == "tc.rovnost" }
            Triple(h, h.prepni(s), s)
        }
        AppColumn {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp)) {
                Column(Modifier.fillMaxWidth().panel(18.dp, fill = T.c.card).padding(16.dp)) {
                    StrhDetailObsah(pred, s, 1, 0, {}, onPrepni = {})
                }
                Spacer(Modifier.height(20.dp))
                VerdiktNaPapieri(po, emptyList(), null, emptyMap(), onPrepni = {})
            }
        }
    }

    /** What the state of the problem's first computed part stands on, as its sheet shows it. */
    @Composable
    private fun Dokazy(stage: String, n: Int) {
        val ctx = LocalContext.current
        val store = remember { Tabula.store(ctx).also { seed(it, stage) } }
        val k = remember { testEstimate(store)!!.problems.first { it.n == n }.kinds.first { it.gen != null && (it.pokrok.dokazy.isNotEmpty() || it.ticked) } }
        AppColumn {
            Column(Modifier.padding(20.dp).panel(18.dp, fill = T.c.card).padding(20.dp)) {
                DokazyObsah(k.name, k.pokrok, false, onTick = {})
            }
        }
    }

    @Composable
    private fun At(stage: String, route: String) {
        val ctx = LocalContext.current
        val store = remember { Tabula.store(ctx).also { seed(it, stage) } }
        val app = remember { AppState().also { a -> if (route != "home") route.split('>').forEach { a.open(it.trim(), store) } } }
        val clips = remember { ClipHost(ExoClipPlayer(ctx), onPip = {}) }
        DisposableEffect(clips) { onDispose { clips.release() } }
        dev.hamper.tabula.ui.CourseAccentNow = "dml"
        App(app, store, clips, {}, {})
    }

    private fun ms(daysAgo: Long, hour: Int = 10) = LocalDate.now().minusDays(daysAgo).atTime(hour, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    private fun at(days: Long, h: Int) = dev.hamper.tabula.compat.time.LocalDateTime.parse(LocalDate.now().plusDays(days).atTime(h, 0).toString())

    /**
     * "pribeh": DML's 2nd test tomorrow; a problem of each of the first two done typed, and his congruence system
     * photographed today, 9 of 10, with the point he took back. "odskrtnutie": the same, and in problem 3 a part he
     * ticked off without solving, in problem 2 a definition he ticked off beside one written wrong and one written right.
     */
    private fun seed(s: Store, stage: String) {
        s.courseId = "dml"
        s.attempts.clear(); s.mistakes.clear(); s.activeDays.clear(); s.mocks.clear(); s.vouched.clear(); s.unwritten.clear()
        s.cards.clear(); s.release = null; s.terms.clear(); s.ticks.clear()
        s.statsNoticed = true
        s.terms[s.course.test.id] = at(1, 18)
        val e = testEstimate(s)!!
        val first = e.problems.associate { p -> p.n to p.kinds.filter { it.gen != null } }
        s.attempts += Attempt(typeKey(first[1]!!.first().gen!!), ms(2), true, false, via = Via.Typed)
        s.attempts += Attempt(typeKey(first[2]!!.first().gen!!), ms(1), false, true, via = Via.Typed)
        s.attempts += Attempt(typeKey(first[2]!!.first().gen!!), ms(1, 12), true, false, via = Via.Typed)
        s.attempts += Attempt("gen:dml-tc-combo", ms(0, 14), true, false, got = 1.0, via = Via.Photo, max = 10, fixed = 1)
        if (stage == "odskrtnutie") {
            first[3]!!.first { it.gen != "gen:dml-tc-combo" }.let { s.ticks[it.ref] = ms(0, 9) }
            val defs = e.problems.first { it.n == 2 }.kinds.first { it.kind.kind == "definition" }
            val items = kindItems(defs.kind, s.course).filter { it.startsWith("concept:") }
            items.getOrNull(0)?.let { s.ticks[it] = ms(0, 9) }
            items.getOrNull(1)?.let { s.attempts += Attempt(it, ms(1, 15), false, false) }
            items.getOrNull(2)?.let { s.attempts += Attempt(it, ms(1, 16), true, false) }
        }
        s.save()
    }
}
