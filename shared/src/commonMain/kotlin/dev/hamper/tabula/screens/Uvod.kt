package dev.hamper.tabula.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.data.*
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.platform.LocalPlatform
import dev.hamper.tabula.res.*
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.ui.*

/*
 * The home (Teo, 29. 11.: "fitagoras nebude slúžiť na učenie, ale na opakovanie príkladov"; of two proposals he took
 * "Body na písomku"): the next test as its problems with the points the student's record suggests, one button that
 * computes where most points are lost, and two plain rows for what else there is (the cards, the whole test on paper).
 * No tabs, no lessons, no plan for the day. Before there is anything to go on, a warm-up of one problem per test
 * problem instead of a number (data/Estimate.kt).
 */

/** "2. písomka z DML o 5 dní", "Skúška z LA1 od 4. 1.", "2. písomka z DML je za tebou". */
fun testHeader(store: Store, course: Course, today: LocalDate): String {
    val name = "${course.test.short} z ${course.short}"
    if (store.testOver(course)) return "$name je za tebou"
    store.testWindow(course)?.let { return "$name od ${it.first.format(DayFmt)}" }
    val t = store.testStart(course)
    return when (val d = daysTo(t.toLocalDate(), today)) { 0 -> "$name dnes${atTime(t)}"; 1 -> "$name zajtra${atTime(t)}"; else -> "$name o $d ${dayWord(d)}" }
}

/** "ju" or "ho": the test as an object ("keby si ju písal"). */
private fun pron(w: ExamWord) = if (w == TestWord) "ho" else "ju"

/** The whole test on paper: "Celá písomka nanečisto", "Celý test nanečisto", "Celá skúška nanečisto". */
fun wholeTestTitle(course: Course) = when (course.test.word) { TestWord -> "Celý test nanečisto"; PisomkaWord -> "Celá písomka nanečisto"; else -> "Celá ${course.test.word.nom} nanečisto" }

@Composable
fun UvodScreen(store: Store, onRoute: (String) -> Unit) {
    @Suppress("UNUSED_VARIABLE") val v = store.version
    val course = store.course
    val today = rememberCurrentDate()
    val e = remember(store.version, course.id, course.test.id, today) { testEstimate(store, course) }
    val ask = sittingQuestion(store, course)
    val platform = LocalPlatform.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val pad = if (maxWidth < 340.dp) 16.dp else 20.dp
        CompositionLocalProvider(LocalWindowWidth provides maxWidth) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = pad).padding(top = 2.dp, bottom = 32.dp)) {
                TopLine(store, today, onRoute)
                CompositionLocalProvider(LocalPalette provides withCourse(T.c)) {
                    val c = T.c
                    // the test's name opens its page, its format first (Teo, 2. 12.: "Ako vyzerá písomka" from home); the
                    // 48 dp target takes the room the spacing around the name had, so nothing below moves
                    val header = testHeader(store, course, today)
                    val headStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    if (testPage(course.test.id) != null) {
                        Row(
                            Modifier.padding(top = 4.dp).offset(x = (-2).dp).clip(RoundedCornerShape(14.dp))
                                .clickable(role = Role.Button, onClickLabel = "Ako vyzerá ${course.test.word.nom}") { onRoute("temy") }
                                .heightIn(min = 48.dp).padding(horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // a button, not a heading: a heading inside it would hide from a screen reader that it opens something
                            Text(header, Modifier.weight(1f, fill = false), style = headStyle, color = c.lesson.text)
                            Icon24(Res.drawable.ic_chevron, tint = c.lesson.text, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        Spacer(Modifier.height(18.dp))
                        Text(header, Modifier.semantics { heading() }, style = headStyle, color = c.lesson.text)
                        Spacer(Modifier.height(10.dp))
                    }
                    // a mistaken "Áno" in the question below can be taken back while the test's last term is still ahead
                    justWritten(store, course)?.takeIf { x -> store.terms[x.id] != null && examOver(x) > LocalDateTime.now() }?.let { x ->
                        Quiet("Ešte som ${x.acc} nepísal", { store.unpickTerm(x.id); platform.refreshWidget() }, color = c.lesson.text)
                    }
                    if (ask != null) SittingAsk(course, ask) { t -> store.pickTerm(course, t.start); platform.refreshWidget() }
                    else EstimateBlock(e, course, onRoute)
                    if (!store.statsNoticed && dev.hamper.tabula.system.Telemetry.enabled) {
                        Spacer(Modifier.height(8.dp))
                        StatsNotice({ store.statsNoticed = true; store.save() }) { store.statsNoticed = true; store.save(); onRoute("settings") }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (e != null) {
                        val named = mutableSetOf<String>()
                        for (p in e.problems) ProblemRow(p, e.ready, named) { onRoute("priklad:${p.n}") }
                    } else Door("Všetky typy príkladov", "${course.shown().templates.size} druhov, vždy nové čísla") { onRoute("cvicenia") }
                    Spacer(Modifier.height(12.dp))
                    val cards = remember(store.version, course.id, today) { cardsOffer(store, course, today) }
                    cards.route?.let { r -> Door("Kartičky", cards.fact) { onRoute(r) } }
                    val min = course.test.minutes ?: course.shown().mockShape.third
                    // LA1's exam has no real past paper in the app yet: then it is a paper with new numbers
                    val real = remember(course.id, course.test.id) { realPapers(course).isNotEmpty() }
                    Door(wholeTestTitle(course), "${if (real) "Skutočné zadanie" else "Nové čísla"}, $min minút, na papier") { onRoute(wholeTestRoute(store, course)) }
                    Spacer(Modifier.height(20.dp))
                    BackupLine(platform.isWeb) { onRoute("settings") }
                }
            }
        }
    }
}

/**
 * The estimate in the course's block: the number (a range while it is wide) and "Počítať príklad N"; before there is
 * anything to go on, the warm-up. What the number is made of opens on a tap on it.
 */
@Composable
private fun EstimateBlock(e: TestEstimate?, course: Course, onRoute: (String) -> Unit) {
    val c = T.c
    val fill = boldFill(c)
    var why by remember { mutableStateOf(false) }
    CompositionLocalProvider(LocalPalette provides solidOn(c, fill)) {
        val o = T.c
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(fill).padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 22.dp)) {
            when {
                // an exam without a page: no points to estimate, the problems are one tap away
                e == null -> {
                    Text("Príklady na ${course.test.acc}", style = MaterialTheme.typography.titleLarge, color = o.ink)
                    Spacer(Modifier.height(18.dp))
                    Cta("Počítať", { onRoute("cvicenia") })
                }
                !e.ready -> {
                    val warm = warmUp(e)
                    Text("Koľko bodov by si mal, keby si ${pron(course.test.word)} písal dnes?", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = o.ink)
                    Spacer(Modifier.height(6.dp))
                    val n = warm.size
                    Text(
                        if (n == e.counted.size) "Spočítaj $n ${slovakPlural(n, "príklad", "príklady", "príkladov")}, po jednom z každej úlohy, a ukážem odhad."
                        else "Ešte $n ${slovakPlural(n, "príklad", "príklady", "príkladov")} a ukážem odhad.",
                        style = MaterialTheme.typography.bodyMedium, color = o.ink2,
                    )
                    Spacer(Modifier.height(18.dp))
                    Cta(if (n == e.counted.size) "Rozcvička · $n ${slovakPlural(n, "príklad", "príklady", "príkladov")}" else "Pokračovať · ešte $n", { onRoute("rozcvicka") })
                }
                else -> {
                    // the number is the button that explains it
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClickLabel = "Ako sa to počíta") { why = true }) {
                        Text("Keby si ${pron(course.test.word)} písal dnes, mal by si${if (e.sure) " asi" else ""}", style = MaterialTheme.typography.labelLarge, color = o.ink2)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(if (e.sure) "${e.est}" else "${e.lo}–${e.hi}", style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold), color = o.ink)
                            Text(" z ${e.total} bodov", Modifier.padding(bottom = 8.dp).weight(1f, fill = false), style = MaterialTheme.typography.titleLarge, color = o.ink)
                            Spacer(Modifier.width(6.dp))
                            Icon24(Res.drawable.ic_info, tint = o.ink2, modifier = Modifier.padding(bottom = 10.dp).size(20.dp))
                        }
                    }
                    // a problem left out of the total says so on the home, not only after a tap (LA1's eigenvalues)
                    e.left.takeIf { it.isNotEmpty() }?.let { l ->
                        Text(if (l.size == 1) "Bez príkladu ${l[0].n} za ${l[0].points} b, ${if (l[0].notLectured) "ten ešte nebol na prednáške" else "ten appka zatiaľ nemá"}." else "Bez príkladov ${l.joinToString(", ") { "${it.n}" }}, tie appka zatiaľ nemá.", style = MaterialTheme.typography.bodySmall, color = o.ink2)
                    }
                    Spacer(Modifier.height(16.dp))
                    val next = remember(e) { nextType(e) }
                    if (next != null) Cta("Počítať príklad ${next.n}", { onRoute("seria") })
                }
            }
        }
    }
    if (why && e != null) AlertDialog(
        onDismissRequest = { why = false },
        title = { Text("Ako sa to počíta", style = MaterialTheme.typography.headlineSmall) },
        text = { Column { estimateWhy(e, course.test.word).forEach { s -> Rich(s, style = MaterialTheme.typography.bodyMedium, color = c.ink); Spacer(Modifier.height(8.dp)) } } },
        confirmButton = { TextButton({ why = false }) { Text("Rozumiem") } },
        containerColor = c.card, shape = RoundedCornerShape(24.dp), modifier = Modifier.widthIn(max = DialogWidth),
    )
}

/**
 * One problem of the test: its number, what it is about, the points the record suggests of its points, and one thing
 * under it: the type that does not go, else the one never computed. A type named once on the page ([named]).
 */
@Composable
private fun ProblemRow(p: ProblemEstimate, ready: Boolean, named: MutableSet<String>, onClick: () -> Unit) {
    val c = T.c
    val on = p.counted
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick).padding(vertical = 12.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text("${p.n}", Modifier.width(30.dp), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = if (on) c.lesson.text else c.ink3)
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Top) {
                Rich(p.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = if (on) c.ink else c.ink2)
                Spacer(Modifier.width(8.dp))
                val pts = p.pointsNow
                Text(if (ready && on && pts != null) "$pts z ${p.points}" else "${p.points} b", style = MaterialTheme.typography.labelLarge, color = if (on) c.ink else c.ink2, softWrap = false)
            }
            val weak = p.weak?.takeIf { k -> k.keys.none { it in named } }
            val fresh = p.untried?.takeIf { k -> k.keys.none { it in named } }
            val line = when {
                !on -> (if (p.notLectured) "Ešte nebolo na prednáške" else "Appka tieto príklady zatiaľ nemá") to c.ink2
                weak != null -> { named += weak.keys; "Nejde ti: ${weak.name}" to c.badInk }
                fresh != null -> { named += fresh.keys; "Ešte si nepočítal: ${fresh.name}" to c.ink2 }
                else -> null
            }
            line?.let { (t, col) -> Rich(t, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodySmall, color = col) }
        }
    }
}

/** What else there is besides the problems: a plain row, its fact under its name, no frame. */
@Composable
private fun Door(title: String, fact: String, onClick: () -> Unit) {
    val c = T.c
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClick = onClick).heightIn(min = 56.dp).padding(horizontal = 2.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = c.ink)
            Text(fact, style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        Icon24(Res.drawable.ic_chevron, tint = c.ink3)
    }
}

/* ---- the series ---------------------------------------------------------------------------------------------------- */

/**
 * "Počítať príklad N": problem after problem where the most points are lost, each with new numbers; after one the next
 * comes at once, never back to the home. [warm]: the warm-up instead, one problem of each test problem with nothing to
 * go on, then back to the home and its first number.
 */
@Composable
fun SeriesScreen(store: Store, warm: Boolean, onReport: (String) -> Unit, onClose: () -> Unit) {
    val course = store.course
    val start = remember { if (warm) testEstimate(store, course) else null }
    val plan = remember { start?.let(::warmUp).orEmpty() }
    // the count is the whole warm-up, one problem of each test problem: a warm-up left after one goes on as "2 z 3"
    val warmAll = remember { start?.counted?.count { p -> p.kinds.any { it.gen != null } } ?: 0 }
    val warmDone = (warmAll - plan.size).coerceAtLeast(0)
    var round by remember { mutableIntStateOf(0) }
    // a type just answered right is not given again at once
    var skip by remember { mutableStateOf<String?>(null) }
    val pick = remember(round) { if (warm) plan.getOrNull(round) else testEstimate(store, course)?.let { nextType(it, skip) } }
    if (pick == null) { LaunchedEffect(Unit) { onClose() }; return }
    var seed by remember(round) { mutableIntStateOf(kotlin.random.Random.nextInt()) }
    val gen = pick.gen.removePrefix("gen:")
    key(round, seed) {
        val ex = remember { Generators.getValue(gen)(kotlin.random.Random(seed)) }
        val first = remember { !store.tried("gen:${ex.template}") }
        // a scored proof on paper: the share of its points the tutor found (ExerciseView onScore)
        var got by remember { mutableStateOf<Double?>(null) }
        val last = warm && round == plan.lastIndex
        ExerciseView(
            ex, solo = false, frame = Frame(if (warm) warmDone + round + 1 else 0, if (warm) warmDone + plan.size else 0, onClose, onReport, "Zavrieť", unit = "príklad"),
            doneLabel = if (last) "Ukáž odhad" else "Ďalší príklad", firstTime = first,
            heading = if (warm) "Rozcvička, príklad ${pick.n} na ${course.test.acc}" else "Príklad ${pick.n} na ${course.test.acc}",
            onNew = if (warm) null else { ok, aided -> recordExercise(store, ex, ok, aided, got); seed = kotlin.random.Random.nextInt() },
            onScore = { got = it },
            // the warm-up is a quick estimate: its parts typed; the series afterwards is solved on paper first
            naPapier = !warm,
        ) { ok, aided ->
            recordExercise(store, ex, ok, aided, got)
            skip = if (ok && !aided) "gen:${ex.template}" else null
            if (last) onClose() else round++
        }
    }
}

/* ---- the widget and the reminder ---------------------------------------------------------------------------------- */

/**
 * What the home-screen widget and the reminder say, in the home's words: [label] over [value] ("Odhad" and "asi 15 z
 * 30 b"), the button's [action] and the [route] it opens.
 */
data class WidgetNote(val label: String, val value: String, val action: String, val route: String)

fun widgetNote(store: Store, course: Course = store.course): WidgetNote {
    val e = testEstimate(store, course) ?: return WidgetNote("Príklady", "${course.test.short} z ${course.short}", "Počítať", "cvicenia")
    if (!e.ready) {
        val n = warmUp(e).size
        return WidgetNote("Odhad bodov", "po rozcvičke, $n ${slovakPlural(n, "príklad", "príklady", "príkladov")}", "Rozcvička", "rozcvicka")
    }
    val next = nextType(e)
    return WidgetNote("Odhad bodov", if (e.sure) "asi ${e.est} z ${e.total} b" else "${e.lo} až ${e.hi} z ${e.total} b", next?.let { "Príklad ${it.n}" } ?: "Otvoriť", if (next != null) "seria" else "domov")
}
