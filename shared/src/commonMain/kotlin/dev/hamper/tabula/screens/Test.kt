package dev.hamper.tabula.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.withStyle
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

/**
 * The real papers of the current exam the app offers, newest first (no generated sets, no sample from another school,
 * no retake: harder than the regular test, it is never the sample or the default, only a row in the list of papers).
 */
fun realPapers(course: Course): List<TestPaper> {
    val shown = course.shown()
    return course.papersFor(course.test).filter { !it.generated && !it.retake && "marast" !in it.id }.mapNotNull(shown::offered).sortedByDescending(::paperDate)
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

/** How a part of a problem goes, as its mark and words show it. */
internal enum class Tone { Weak, Partly, Good, Open, Absent }

/**
 * One part of a problem as its row shows it: [title] short, [state] its words, [items] what it asks from memory, [last]
 * the newest solution ("9 z 10 b, dnes"). [tick]: what the student ticks off on this row (a part he computes), null where
 * he ticks the items instead (definitions, a proof) or there is nothing to tick.
 */
internal class PartRow(val k: KindEstimate, val title: String, val state: String?, val tone: Tone, val route: String?, val items: List<String>, val writes: Boolean, val last: String? = null, val tick: String? = null) {
    /** "podobnosť a diagonalizácia na prednáške ešte neboli": offered before its lecture, said quietly after the rest. */
    val ahead: String? get() = k.ahead.joinToString(" · ").ifEmpty { null }
}

/** The rows of a problem's parts: a short name where it tells the parts apart, how each goes, where a tap leads. */
internal fun partRows(store: Store, course: Course, e: ProblemEstimate): List<PartRow> {
    // a template's short title names a part unless two parts share it (LA1's four "Parameter a"); then the papers' words
    val names = e.kinds.groupingBy { it.name }.eachCount()
    return e.kinds.map { k ->
        val writes = k.writes(course)
        val items = if (writes) kindItemsByAsked(e.shape, k.kind, course) else emptyList()
        val title = when {
            k.kind.kind == "definition" -> "Definície"
            k.kind.kind == "proof" -> "Dôkaz"
            k.gen != null && names[k.name] == 1 -> k.name
            else -> k.kind.label
        }
        val route = when {
            writes && items.isNotEmpty() -> "teoria:${e.n}:${k.kind.kind}"
            k.gen != null -> "template:" + k.gen.removePrefix("gen:")
            else -> null
        }
        val p = k.pokrok
        // what is written from memory goes item by item: how many go (measured) and how many he ticked off, apart
        if (k.items.isNotEmpty()) {
            val ide = k.items.count { it.second.stav == Stav.Ide }
            val tick = k.items.count { it.second.stav != Stav.Ide && it.second.vlastne.je }
            val n = k.items.size
            val state = when {
                ide == 0 && tick == 0 -> when {
                    k.items.any { it.second.stav == Stav.Ciastocne } -> Stav.Ciastocne.slovo(true)
                    k.items.any { it.second.stav == Stav.Nejde } -> Stav.Nejde.slovo(true)
                    else -> "Ešte si nepísal"
                }
                tick == 0 -> "Ide ti $ide z $n"
                ide == 0 -> "Odškrtnuté $tick z $n"
                else -> "Ide ti $ide z $n · odškrtnuté $tick"
            }
            val tone = when {
                ide == n -> Tone.Good
                k.items.any { it.second.stav == Stav.Nejde } && k.items.none { it.second.stav == Stav.Ciastocne } && ide + tick == 0 -> Tone.Weak
                ide + tick > 0 || k.items.any { it.second.stav != Stav.Nic } -> Tone.Partly
                else -> Tone.Open
            }
            return@map PartRow(k, title, state, tone, route, items, writes)
        }
        val tickable = k.measured != Measured.NotLectured
        val (state, tone) = when {
            k.measured == Measured.NotLectured -> "Ešte nebolo na prednáške" to Tone.Absent
            // what the app has nothing of and nothing was solved: said so, still his to tick off
            k.measured == Measured.Unmeasured && !p.nieco -> (if (items.isEmpty()) "Appka to zatiaľ nemá" else null) to Tone.Absent
            else -> stavRiadku(p, pise = writes) to p.stav.tone()
        }
        PartRow(k, title, state, tone, route, items, writes, naposledy(p), k.ref.takeIf { tickable && !writes })
    }
}

/** "9 definícií", "2 dôkazy, 1 veta": what a part asks from memory, counted. */
internal fun itemsCount(items: List<String>): String = listOf(
    "concept:" to listOf("definícia", "definície", "definícií"), "proof:" to listOf("dôkaz", "dôkazy", "dôkazov"), "theorem:" to listOf("veta", "vety", "viet"),
).mapNotNull { (pre, w) -> items.count { it.startsWith(pre) }.takeIf { it > 0 }?.let { n -> "$n ${slovakPlural(n, w[0], w[1], w[2])}" } }.joinToString(", ")

/** An item's own name: a definition's, a theorem's, a proof's title. */
internal fun itemName(route: String): String {
    val id = route.substringAfter(':')
    return when (route.substringBefore(':')) {
        "concept" -> ConceptById[id]?.name
        "theorem" -> TheoremById[id]?.name
        "proof" -> ProofById[id]?.title
        else -> null
    } ?: route
}

@Composable
internal fun toneInk(t: Tone) = when (t) { Tone.Weak -> T.c.badInk; Tone.Good -> T.c.good; else -> T.c.ink2 }

/** The part's mark, read before its words: full red it does not go, full green it goes, half in between, a ring not yet. */
@Composable
internal fun ToneMark(t: Tone, modifier: Modifier = Modifier) {
    val c = T.c
    val m = modifier.size(12.dp).clip(CircleShape)
    when (t) {
        Tone.Weak -> Box(m.background(c.badInk))
        Tone.Good -> Box(m.background(c.good))
        Tone.Partly -> Box(m.border(1.5.dp, c.ink2, CircleShape)) { Box(Modifier.fillMaxHeight().fillMaxWidth(.5f).background(c.ink2)) }
        Tone.Open -> Box(m.border(1.5.dp, c.ink2, CircleShape))
        Tone.Absent -> Box(m.border(1.dp, c.line, CircleShape))
    }
}

/**
 * One problem of the test: what it is in a sentence, the newest real assignment to write on paper, then what it is made
 * of: the parts written from memory (definitions, a proof) and the parts computed, each with what it was worth on the
 * past papers and how it goes. A part written from memory opens exactly its own definitions or proofs (teoria:<n>:<kind>).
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
    val rows = androidx.compose.runtime.remember(store.version, course.id, n) { partRows(store, course, e) }
    val cards = androidx.compose.runtime.remember(store.version, course.id, n) { val offered = offeredCards(course); problemItems(e.shape, course).flatMap { itemCards(it, offered) }.distinctBy { it.id }.size }
    StepFrame(0, 0, onClose, closeLabel = "Späť", footer = sample?.let { (pp, pr) -> { Cta("Napísať na papier · ${pr.minutes} min", { onRoute("paper:${pp.id}:${pr.n}") }, icon = Res.drawable.ic_write) } }) {
        Label("Príklad ${p.pos.n}" + (if (sure) " · ${p.pos.points} b" else pointsSpan(e.shape)?.let { " · $it" } ?: ""))
        Spacer(Modifier.height(2.dp))
        H1(e.name)
        p.pos.about?.let { Spacer(Modifier.height(4.dp)); Rich(it, style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
        if (sample != null) {
            Spacer(Modifier.height(12.dp))
            SourceCard(sample.first.name) { ProblemBlocks(sample.second, null) }
        }
        Spacer(Modifier.height(20.dp))
        Parts(rows, store, course, cards, n, onRoute)
        Spacer(Modifier.height(10.dp))
        Quiet("Všetky typy príkladov", { onRoute("cvicenia") }, color = c.lesson.text)
        Spacer(Modifier.height(12.dp))
    }
}

/** The heading over a problem's parts and what its points are. */
@Composable
private fun PartsHead(course: Course) {
    val c = T.c
    Text("Z čoho sa skladá", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = c.ink)
    Text("Body: priemer zo starých ${course.test.word.genPl}.", style = MaterialTheme.typography.bodySmall, color = c.ink2)
    Spacer(Modifier.height(6.dp))
}

/** Parts worth this little are folded once the list is long (LA1's skúška has 27 kinds in a problem). */
private const val SmallPart = 0.5

/**
 * What a problem is made of (Teo, 2. 12.: "prehľadnejšie a jasnejšie"): what is written from memory and what is
 * computed as two groups when it has both, each by its points; in each row the mark of how it goes first, a short name,
 * the points in one column. The cards of the problem's items close the group written from memory.
 */
@Composable
private fun Parts(rows: List<PartRow>, store: Store, course: Course, cards: Int, n: Int, onRoute: (String) -> Unit) {
    val c = T.c
    PartsHead(course)
    val (writes, computes) = rows.partition { it.writes }
    val groups = listOf("Píšeš z pamäti" to writes, "Počítaš" to computes).filter { it.second.isNotEmpty() }
        .sortedByDescending { (_, g) -> g.maxOf { it.k.kind.pts } }
    for ((name, g) in groups) {
        if (groups.size > 1) {
            Spacer(Modifier.height(8.dp))
            Text(name, Modifier.semantics { heading() }, style = MaterialTheme.typography.labelLarge, color = c.ink2)
        }
        val big = if (g.size > 6) g.filterIndexed { i, r -> i < 5 || r.k.kind.pts >= SmallPart } else g
        val small = g - big.toSet()
        big.forEach { PartRowView(it, store, onRoute) }
        if (small.isNotEmpty()) {
            val sum = small.sumOf { it.k.kind.pts }
            Unfold("Ďalších ${small.size}, spolu ≈ ${pointsText(sum)} b", "parts-$n-$name", color = c.ink2) { small.forEach { PartRowView(it, store, onRoute) } }
        }
        if (g === writes && cards > 0) CardsLink(cards) { onRoute("karticky:priklad:$n") }
    }
}

/** The cards of the problem's items, under what is written from memory: a quiet row in the column of the parts' names. */
@Composable
private fun CardsLink(n: Int, onClick: () -> Unit) {
    val c = T.c
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp).padding(start = 24.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Kartičky k príkladu · $n", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = c.lesson.text)
        Icon24(Res.drawable.ic_chevron, tint = c.lesson.text, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PartRowView(r: PartRow, store: Store, onRoute: (String) -> Unit) {
    val c = T.c
    val on = r.route != null
    var why by remember { mutableStateOf(false) }
    // the state opens what it stands on; a part written item by item shows that in its list instead
    val explains = r.tick != null
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).then(if (on) Modifier.clickable(role = Role.Button) { onRoute(r.route!!) } else if (explains) Modifier.clickable(role = Role.Button) { why = true } else Modifier)
            .heightIn(min = 48.dp).padding(start = 2.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // the mark sits on the first line of the title, at any font
        val density = androidx.compose.ui.platform.LocalDensity.current
        val line = with(density) { MaterialTheme.typography.bodyLarge.lineHeight.toDp() }
        // from 150 % the points open the line under the title, so the title keeps the width
        val big = density.fontScale >= 1.5f
        val pts = "≈ ${pointsText(r.k.kind.pts)} b"
        Box(Modifier.height(line).width(22.dp), contentAlignment = Alignment.CenterStart) { ToneMark(r.tone) }
        Column(Modifier.weight(1f)) {
            Rich(r.title, style = MaterialTheme.typography.bodyLarge, color = if (on) c.ink else c.ink2)
            // the items by name when two fit, else counted (a definitions row always counts: there are many)
            val what = if (r.items.isEmpty()) null else if (r.items.size <= 2 && r.k.kind.kind != "definition" && density.fontScale < 1.5f) r.items.joinToString(" · ", transform = ::itemName) else itemsCount(r.items)
            // the state in its colour, then the newest solution or what it asks, one line that wraps as words; item names
            // with math go under it (the typesetter draws them, a coloured span cannot hold them). A tap on it opens what
            // the state stands on.
            val ink = toneInk(r.tone)
            val math = what != null && ('§' in what || '$' in what)
            val head = listOfNotNull(if (big) pts else null, r.state, r.last, if (math) null else what, r.ahead)
            if (head.isNotEmpty()) Text(androidx.compose.ui.text.buildAnnotatedString {
                head.forEachIndexed { i, t ->
                    if (i > 0) append(" · ")
                    if (t == r.state) withStyle(androidx.compose.ui.text.SpanStyle(color = ink, fontWeight = FontWeight.SemiBold)) { append(t) } else append(t)
                }
            }, if (explains) Modifier.clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClickLabel = "Z čoho to je") { why = true }.padding(vertical = 4.dp) else Modifier,
                style = MaterialTheme.typography.bodySmall, color = c.ink2)
            if (math) Rich(what!!, style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        if (!big) {
            Spacer(Modifier.width(8.dp))
            Text(pts, Modifier.widthIn(min = 52.dp), style = MaterialTheme.typography.bodyMedium, color = c.ink, softWrap = false, textAlign = androidx.compose.ui.text.style.TextAlign.End)
        }
        // his own tick, apart from the app's mark on the left; a part opened item by item keeps its chevron
        if (r.tick != null) Box(Modifier.offset(y = (-12).dp)) { TickBox(r.k.ticked, r.title) { store.tick(r.tick, !r.k.ticked) } }
        else Box(Modifier.width(22.dp), contentAlignment = Alignment.CenterEnd) { if (on) Icon24(Res.drawable.ic_chevron, tint = c.ink3, modifier = Modifier.size(18.dp)) }
    }
    if (why && r.tick != null) DokazySheet(r.title, r.k.pokrok, r.writes, onTick = { store.tick(r.tick, !r.k.ticked) }) { why = false }
}

/** "3", "1,5", "0,5": points of a kind, to half a point. */
internal fun pointsText(p: Double): String { val h = kotlin.math.round(p * 2).toInt().coerceAtLeast(1); return if (h % 2 == 0) "${h / 2}" else "${h / 2},5" }
