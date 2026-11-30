package dev.hamper.tabula.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.data.*
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.res.*
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.state.dayOf
import dev.hamper.tabula.ui.*

/*
 * A problem of the test one tap below its row on the home: a real assignment to write on paper, its problem types with
 * how each goes and what it was worth, every type of the course one quiet line further. And what the tab "Test" used
 * to ask: whether the test was written.
 */

/** A problem of the test, from the page about the test (files/test/<exam>.json). */
class TestProblem(
    val pos: TestPageData.Position,
    /** What it is about: the page's title, else its definition and proof rows, else its most frequent kind. */
    val name: String,
    /** Its problem types (generator routes), one per template, those the course offers now. */
    val gens: List<String>,
    /** The same problem on the newest real paper of this exam that the app has, offered now. */
    val sample: Pair<TestPaper, PaperProblem>?,
)

private val PaperDate = Regex("""(\d{1,2})\. (\d{1,2})\. (\d{4})""")
private fun paperDate(p: TestPaper) = PaperDate.find(p.name)?.groupValues?.let { (_, d, m, y) -> y.toInt() * 10000 + m.toInt() * 100 + d.toInt() } ?: 0

/** The real papers of the current exam the app offers, newest first (no generated sets, no sample from another school). */
fun realPapers(course: Course): List<TestPaper> {
    val shown = course.shown()
    return course.papersFor(course.test).filter { !it.generated && "marast" !in it.id }.mapNotNull(shown::offered).sortedByDescending(::paperDate)
}

private fun genKey(route: String) = "gen:" + route.removePrefix("gen:").let { TemplateOf[it] ?: it }

fun testProblems(course: Course): List<TestProblem> {
    val page = testPage(course.test.id) ?: return emptyList()
    val shown = course.shown()
    val real = realPapers(course)
    return page.positions.map { pos ->
        val routes = pos.kinds.flatMap { it.routes }
        val gens = routes.filter { it.startsWith("gen:") && shown.offersKey(it) }.distinctBy(::genKey)
        val name = pos.title ?: listOfNotNull(pos.definitions?.row, pos.proofs?.row).joinToString(" + ").ifEmpty { null } ?: pos.kinds.firstOrNull()?.label ?: ""
        val sample = real.firstNotNullOfOrNull { pp -> pp.problems.firstOrNull { it.n == pos.n }?.let { pp to it } }
        TestProblem(pos, name, gens, sample)
    }
}

/** The whole test on time: the newest real paper not written yet, else the list of papers. */
fun wholeTestRoute(store: Store, course: Course = store.course): String =
    realPapers(course).firstOrNull { p -> store.mocks.none { it.paper == p.id } }?.let { "mock:${it.id}" } ?: "papers"

fun wholeTestLabel(course: Course) = when (course.test.word) { TestWord -> "Celý test na čas"; PisomkaWord -> "Celá písomka na čas"; else -> "Celá ${course.test.word.nom} na čas" }

/**
 * Did the student write the test already? Asked while the course's exam has KOS terms, none is picked, at least one is
 * over and another still ahead (LA1 on 19. 11.: 12. and 18. 11. written, 20. 11. to come): without the answer the tab
 * would show the next term as if the test were still ahead. [past] the terms over, [next] the sittings of the first day
 * still ahead (LA1: 20. 11. at 12:45 and at 14:30; "Ešte nie" picking only the first would end the test for the second).
 */
data class SittingQuestion(val past: List<Term>, val next: List<Term>)

fun sittingQuestion(store: Store, course: Course = store.course, now: LocalDateTime = LocalDateTime.now()): SittingQuestion? {
    val e = course.test
    if (e.terms.isEmpty() || store.terms[e.id] != null) return null
    val (past, ahead) = e.terms.sortedBy { it.start }.partition { it.start.plusMinutes(it.minutes.toLong()) <= now }
    return if (past.isEmpty() || ahead.isEmpty()) null else SittingQuestion(past, ahead.filter { it.start.toLocalDate() == ahead.first().start.toLocalDate() })
}

/**
 * "Písal si už 2. test?" in the tab's green block, in place of its one thing: one button per term over ("Áno, 18. 11.")
 * and "Ešte nie" (the next term; one per sitting when that day has several, "Ešte nie, 14:30"). The answer is the sitting the student picks in Settings, so Dnes, Settings and the
 * tab move on together; a sitting over moves the course on to its next exam at once.
 */
@Composable
internal fun SittingAsk(course: Course, q: SittingQuestion, onPick: (Term) -> Unit) {
    val c = T.c
    val e = course.test
    val ps = course.exams.filter { it.prepares }
    val after = ps.getOrNull(ps.indexOf(e) + 1)
    // a day with two sittings over names the time too
    fun label(t: Term) = "Áno, ${t.start.format(DayFmt)}" + if (q.past.count { it.start.toLocalDate() == t.start.toLocalDate() } > 1) " ${t.start.toLocalTime()}" else ""
    val options = q.past.map { label(it) to it } + q.next.map { t -> (if (q.next.size > 1) "Ešte nie, ${t.start.toLocalTime()}" else "Ešte nie") to t }
    val fill = boldFill(c)
    CompositionLocalProvider(LocalPalette provides (if (SmerNow.bold) solidOn(c, fill) else c)) {
        val s = T.c
        Column(Modifier.fillMaxWidth().then(if (SmerNow.bold) Modifier.clip(RoundedCornerShape(28.dp)).background(fill).padding(20.dp) else Modifier.card().padding(18.dp))) {
            Text("Písal si už ${e.acc}?", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = s.ink)
            after?.let { Text("Ak áno, appka prejde na ${it.acc}.", style = MaterialTheme.typography.bodyMedium, color = s.ink2) }
            Spacer(Modifier.height(14.dp))
            options.chunked(2).forEachIndexed { i, row ->
                if (i > 0) Spacer(Modifier.height(10.dp))
                ButtonRow { for ((text, t) in row) Second(text, { onPick(t) }) }
            }
        }
    }
}

/**
 * One problem of the test: the newest real assignment of it to write on paper, then its kinds of task by what they
 * were worth, each with how it goes and a tap to compute it; a definition or a proof opens the library.
 */
@Composable
fun TestProblemScreen(store: Store, n: Int, onClose: () -> Unit, onRoute: (String) -> Unit) {
    val c = T.c
    @Suppress("UNUSED_VARIABLE") val v = store.version
    val course = store.course
    val p = testProblems(course).firstOrNull { it.pos.n == n }
    val e = androidx.compose.runtime.remember(store.version, course.id, course.test.id) { testEstimate(store, course) }?.problems?.firstOrNull { it.n == n }
    if (p == null || e == null) { LaunchedEffect(n) { onClose() }; return }
    val sure = testPage(course.test.id)?.pointsSure != false
    val sample = p.sample
    StepFrame(0, 0, onClose, closeLabel = "Späť", footer = sample?.let { (pp, pr) -> { Cta("Napísať na papier · ${pr.minutes} min", { onRoute("paper:${pp.id}:${pr.n}") }, icon = Res.drawable.ic_write) } }) {
        Label("Príklad ${p.pos.n}" + if (sure) " · ${p.pos.points} b" else "")
        Spacer(Modifier.height(2.dp))
        H1(e.name)
        if (sample != null) {
            Spacer(Modifier.height(12.dp))
            SourceCard(sample.first.name) { ProblemBlocks(sample.second, null) }
        }
        Spacer(Modifier.height(18.dp))
        Text("Čo tam býva", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = c.ink)
        Text("Body pri každom: priemer zo starých ${course.test.word.genPl}.", style = MaterialTheme.typography.bodySmall, color = c.ink2)
        Spacer(Modifier.height(4.dp))
        for (k in e.kinds) {
            val route = when {
                k.gen != null -> "template:" + k.gen.removePrefix("gen:")
                k.keys.any { it.startsWith("proof:") } -> "library:proofs"
                k.keys.any { it.startsWith("concept:") } -> "library"
                else -> null
            }
            val sc = k.score
            val (state, col) = when {
                k.measured == Measured.NotLectured -> "Ešte nebolo na prednáške" to c.ink2
                k.measured == Measured.Unmeasured -> "Appka to zatiaľ nemá" to c.ink2
                sc == null -> (if (k.gen != null) "Ešte si nepočítal" else "Ešte si nepísal") to c.ink2
                sc.weak -> "Nejde ti" to c.badInk
                // a kind of several definitions or proofs goes only once each of them was written
                sc.mean >= 0.8 && k.keys.filter { !it.startsWith("gen:") }.all { key -> store.tried(key) || cardEvidence(store, key).isNotEmpty() } -> "Ide ti" to c.good
                else -> "Čiastočne" to c.ink2
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).then(if (route != null) Modifier.clickable(role = Role.Button) { onRoute(route) } else Modifier)
                    .heightIn(min = 48.dp).padding(horizontal = 2.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Rich(k.kind.label, style = MaterialTheme.typography.bodyLarge, color = if (route != null) c.ink else c.ink2)
                    Text(state, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = col)
                }
                Spacer(Modifier.width(8.dp))
                Text("≈\u00A0${pointsText(k.kind.pts)}\u00A0b", style = MaterialTheme.typography.bodySmall, color = c.ink2, softWrap = false)
                if (route != null) Icon24(Res.drawable.ic_chevron, tint = c.ink3, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Quiet("Všetky typy príkladov", { onRoute("cvicenia") }, color = c.lesson.text)
        Spacer(Modifier.height(12.dp))
    }
}

/** "3", "1,5", "0,5": points of a kind, to half a point. */
private fun pointsText(p: Double): String { val h = kotlin.math.round(p * 2).toInt().coerceAtLeast(1); return if (h % 2 == 0) "${h / 2}" else "${h / 2},5" }
