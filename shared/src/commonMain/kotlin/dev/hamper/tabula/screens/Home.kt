@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package dev.hamper.tabula.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.em
import dev.hamper.tabula.state.dayOf
import androidx.compose.material3.*
import dev.hamper.tabula.ui.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.animation.core.Animatable
import kotlinx.coroutines.delay
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hamper.tabula.res.Res
import dev.hamper.tabula.data.*
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.math.nb
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.platform.LocalPlatform
import org.jetbrains.compose.resources.DrawableResource
import dev.hamper.tabula.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import dev.hamper.tabula.compat.time.Instant
import dev.hamper.tabula.compat.time.LocalDate
import dev.hamper.tabula.compat.time.ZoneOffset
import dev.hamper.tabula.compat.nanoTime
import dev.hamper.tabula.compat.currentTimeMillis
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.res.*

/** "2. test z LA1, streda 18. 11. o 18:00"; "Skúška z LA1, skúškové 4. 1. – 14. 2." while it has no day. */
fun testLine(store: Store, course: Course = store.course): String = "${course.test.short} z ${course.short}, ${testWhen(store, course)}"

/** "streda 18. 11. o 18:00", or "skúškové 4. 1. – 14. 2." for an exam without a day yet ([Store.testWindow]). */
fun testWhen(store: Store, course: Course = store.course): String {
    store.testWindow(course)?.let { return "skúškové ${windowText(it)}" }
    val t = store.testStart(course)
    return "${weekday(t.toLocalDate())} ${t.format(DayFmt)}${atTime(t)}"
}

/** "z testov", "zo skúšok": the preposition before a word that starts with s, z, š, ž and a consonant takes an "o". */
fun zo(w: String) = (if (w.length > 1 && w[0].lowercaseChar() in "szšž" && w[1].lowercaseChar() !in "aáäeéiíoóôuúyý") "zo " else "z ") + w

/** "4. 1. – 14. 2." */
fun windowText(w: Pair<LocalDate, LocalDate>) = "${w.first.format(DayFmt)} – ${w.second.format(DayFmt)}"

/**
 * The exam the student wrote last, for a week after its sitting ("2. test máš za sebou"): the one before the course's
 * current exam among those the app prepares for, by the picked sitting, else its last term. Null otherwise.
 */
fun justWritten(store: Store, course: Course = store.course, now: dev.hamper.tabula.compat.time.LocalDateTime = dev.hamper.tabula.compat.time.LocalDateTime.now()): Exam? {
    val ps = course.exams.filter { it.prepares }
    val e = ps.getOrNull(ps.indexOf(course.test) - 1) ?: return null
    val end = store.terms[e.id]?.plusMinutes((e.minutes ?: 70).toLong()) ?: examOver(e)
    return e.takeIf { end <= now && end.plusDays(7) > now }
}

/**
 * A row on the home: [title], a [fact] about it now (said as a fact, never as a task), [route] it opens, null when the
 * course has nothing there yet.
 */
data class Offer(val title: String, val fact: String, val route: String?, val motif: Motif)

/**
 * Kartičky (screens/Cards.kt): how many come back and how many are new today; done for today, it still opens (the round
 * end offers "Ešte 10"); a course with no card lectured yet says so and opens nothing.
 */
fun cardsOffer(store: Store, course: Course, today: LocalDate): Offer {
    val offered = offeredCards(course)
    if (offered.isEmpty()) return Offer("Kartičky", "Pre ${course.short} zatiaľ nie sú", null, Motif.Card)
    val t = cardsToday(offered, store.cards, today)
    val parts = listOfNotNull(
        t.due.size.takeIf { it > 0 }?.let { "$it\u00A0${slovakPlural(it, "sa vracia", "sa vracajú", "sa vracia")}" },
        t.fresh.size.takeIf { it > 0 }?.let { "$it\u00A0${slovakPlural(it, "nová", "nové", "nových")}" },
    )
    return Offer("Kartičky", parts.joinToString(", ").replaceFirstChar { it.uppercase() }.ifEmpty { "Na dnes hotové" }, "karticky", Motif.Card)
}

/**
 * The courses as tabs and the settings beside them, one row. No date and no days in a row: the marks asked to come
 * back every day, and Domov does not say when to learn (Teo, 28. 11.).
 */
@Composable
internal fun TopLine(store: Store, today: LocalDate, onRoute: (String) -> Unit) {
    val c = T.c
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) { SubjectTabs(store, today) }
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { onRoute("settings") }.semantics { contentDescription = "Nastavenia" }, contentAlignment = Alignment.Center) {
            Icon24(Res.drawable.ic_person, tint = c.ink2)
        }
    }
}

/** Said once, on the first start (Teo, 17. 11.): what the statistics collect, and where they are switched off. */
const val StatsNoticeText = "Appka posiela štatistiky o učení bez mena. Vypneš ich v Nastaveniach."

/**
 * Said once, quietly: one short sentence and no frame, like the backup line; what is sent and why is in Settings
 * (Teo, 18. 11.: "k tomu súkromiu nepíš tam tak dlho exaktne"). The sentence opens Settings, "Rozumiem" puts it away.
 */
@Composable
fun StatsNotice(onOk: () -> Unit, onSettings: () -> Unit) {
    val c = T.c
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            StatsNoticeText,
            Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClickLabel = "Štatistiky v nastaveniach", onClick = onSettings)
                .heightIn(min = 48.dp).padding(horizontal = 2.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodySmall, color = c.ink2,
        )
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier.clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClick = onOk).heightIn(min = 48.dp).padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) { Text("Rozumiem", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = c.lesson.text) }
    }
}

/** "test zajtra o 18:00" for a course whose test is today or tomorrow, else null. */
fun testSoon(store: Store, k: Course, today: LocalDate): String? {
    // an exam without a day yet has no "zajtra": its window's first day is not the student's day
    if (store.testWindow(k) != null || store.testOver(k)) return null
    val t = store.testStart(k)
    return when (daysTo(t.toLocalDate(), today)) { 0 -> "${k.test.word.nom} dnes${atTime(t)}"; 1 -> "${k.test.word.nom} zajtra${atTime(t)}"; else -> null }
}

/**
 * The courses, "important in front" (Teo, 15. 11., option 3): the open course first, beside it only a course that
 * wants something now, with why ("test zajtra o 18:00"), all the others under "+N", which opens the list. Drawn as
 * light tabs on one rule (the style notes 4), the open one underlined in the accent: lighter than the hero card under them,
 * in the dark as in the light (design review 18. 11.: the dark tile of the open course pulled the eye before the hero). The
 * row looks the same with two courses or six.
 */
@Composable
private fun SubjectTabs(store: Store, today: LocalDate) {
    var sheet by remember { mutableStateOf(false) }
    val open = store.course
    val wants = Courses.filter { it != open }.mapNotNull { k -> testSoon(store, k, today)?.let { k to it } }.take(1)
    // the course that wants something first, then the others in their order
    val others = wants.map { it.first } + Courses.filter { it != open && wants.none { w -> w.first == it } }
    CompositionLocalProvider(LocalPalette provides withCourse(T.c)) { CourseRow(open, wants, others, { sheet = true }) { dev.hamper.tabula.CourseSwitch.ask(it.id) } }
    if (sheet) CourseSheet(store, today, { sheet = false }) { id -> sheet = false; if (id != open.id) dev.hamper.tabula.CourseSwitch.ask(id) }
}

/**
 * The row of [SubjectTabs]: [open], then the [others] by name as long as they fit on the line ("LA1  DML"), and only
 * those that do not under "+N", which opens the list (Teo, 18. 11.: "prečo tam je +1, keď tam môžeš dať DML"). The
 * course that [wants] something comes first. Why a course is in front goes on its own line under the row, "Test z LA1
 * zajtra o 18:00": beside the tab it read as a note of its own, not of LA1 (judges, 18. 11., round 5).
 */
@Composable
fun CourseRow(open: Course, wants: List<Pair<Course, String>>, others: List<Course>, onMore: () -> Unit, onPick: (Course) -> Unit) {
    val c = T.c
    val d = LocalDensity.current
    val gap = if (LocalWindowWidth.current < 340.dp) 16.dp else 24.dp
    Box(Modifier.fillMaxWidth()) {
        // the rule the tabs stand on
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(1.dp).background(c.line))
        androidx.compose.ui.layout.SubcomposeLayout(Modifier.fillMaxWidth()) { cs ->
            val loose = cs.copy(minWidth = 0, minHeight = 0)
            val g = gap.roundToPx()
            val first = subcompose("open") { CourseTab(open.short, true, "Predmet ${open.short}, ${open.name}. Zmeniť predmet", "Zmeniť predmet", chevron = true, onClick = onMore) }.map { it.measure(loose) }
            val tabs = others.map { k ->
                val why = wants.firstOrNull { it.first == k }?.second
                subcompose(k.id) { CourseTab(k.short, false, if (why != null) "${k.short}, $why" else "${k.short}, ${k.name}", "Otvoriť ${k.short}") { onPick(k) } }.map { it.measure(loose) }
            }
            fun w(l: List<androidx.compose.ui.layout.Placeable>) = l.maxOfOrNull { it.width } ?: 0
            // as many named as fit; with any left over, room for "+N" too
            var n = others.size
            // a slot is composed once per pass: each "+N" measured once and kept
            val pluses = HashMap<Int, List<androidx.compose.ui.layout.Placeable>>()
            fun plusOf(rest: Int) = pluses.getOrPut(rest) { subcompose("plus$rest") { CourseTab("+$rest", false, "Ďalšie predmety: $rest", "Ďalšie predmety", onClick = onMore) }.map { it.measure(loose) } }
            fun plusW(rest: Int) = if (rest == 0) 0 else g + w(plusOf(rest))
            while (n > 0 && w(first) + tabs.take(n).sumOf { g + w(it) } + plusW(others.size - n) > cs.maxWidth) n--
            val rest = others.size - n
            val plus = if (rest > 0) plusOf(rest) else emptyList()
            // in the courses' own order (LA1, DML), the open one marked where it stands: a switch never swaps their places
            // (the open one first made the two labels cross over in the switch's crossfade; recorded 18. 11.)
            val placed = (listOf(open to first) + others.take(n).zip(tabs.take(n))).sortedBy { (k, _) -> Courses.indexOf(k) }.map { it.second }
            val row = placed + listOfNotNull(plus.ifEmpty { null })
            val h = row.maxOf { l -> l.maxOfOrNull { it.height } ?: 0 }
            layout(cs.maxWidth, h) {
                var x = 0
                for (l in row) { l.forEach { it.place(x, h - it.height) }; x += w(l) + g }
            }
        }
    }
    for ((k, why) in wants) {
        val small = MaterialTheme.typography.bodySmall
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClickLabel = "Otvoriť ${k.short}") { onPick(k) }.padding(start = 2.dp, top = 6.dp, bottom = 6.dp)
                .semantics(mergeDescendants = true) { contentDescription = "${k.short}, $why" },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon24(Res.drawable.ic_alarm, tint = c.ink2, modifier = Modifier.size(with(d) { small.fontSize.toDp() } * 1.2f))
            Spacer(Modifier.width(8.dp))
            // one phrase that names its course, "Test z LA1 zajtra o 18:00", the day and hour set as the fact they are;
            // at a large font it breaks before the day, "Test z LA1" / "zajtra o 18:00", never inside the fact
            Text(
                androidx.compose.ui.text.buildAnnotatedString {
                    append("${k.test.word.nom.replaceFirstChar { it.uppercase() }} z ${k.short} ".nb())
                    pushStyle(androidx.compose.ui.text.SpanStyle(color = c.ink, fontWeight = FontWeight.SemiBold)); append(why.substringAfter(' ').replace(' ', '\u00A0')); pop()
                },
                Modifier.weight(1f), style = small, color = c.ink2,
            )
            // the chevron at the right edge, where every other row that opens something has it, not after the text
            Icon24(Res.drawable.ic_chevron, tint = c.ink3, modifier = Modifier.padding(start = 2.dp).size(20.dp))
        }
    }
}

/** One tab of the course row: the code, the open one in ink and underlined. */
@Composable
private fun CourseTab(code: String, active: Boolean, desc: String, label: String, chevron: Boolean = false, onClick: () -> Unit) {
    val c = T.c
    val d = LocalDensity.current
    val st = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight(if (active) 750 else 600))
    val small = MaterialTheme.typography.labelMedium
    Column(
        Modifier.width(IntrinsicSize.Max).heightIn(min = 48.dp).clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics(mergeDescendants = true) { if (active) selected = true; contentDescription = desc },
        verticalArrangement = Arrangement.Bottom,
    ) {
        Row(Modifier.padding(start = 2.dp, end = 2.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(code, style = st, color = if (active) c.lesson.text else c.ink2, softWrap = false)
            if (chevron) Icon24(Res.drawable.ic_chev_down, tint = c.ink2, modifier = Modifier.padding(start = 2.dp).size(with(d) { st.fontSize.toDp() } * 1.1f))
        }
        Spacer(Modifier.height(9.dp))
        // the open course underlined in its own colour (green LA1, indigo DML): which course is open, at a glance
        Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(1.5.dp)).background(if (active) c.lesson.main else Color.Transparent))
    }
}

/** Every course with what waits in it: tap to open it. */
@Composable
private fun CourseSheet(store: Store, today: LocalDate, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val c = T.c
    ModalBottomSheet(onDismiss, sheetState = rememberModalBottomSheetState(true), containerColor = c.card, contentColor = c.ink, sheetMaxWidth = AppWidth) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding()) {
            Text("Predmety", style = MaterialTheme.typography.headlineSmall, color = c.ink)
            Spacer(Modifier.height(12.dp))
            for (k in Courses) {
                val on = k == store.course
                val t = store.testStart(k)
                val d = daysTo(t.toLocalDate(), today)
                val past = store.testOver(k)
                val window = store.testWindow(k)
                val why = testSoon(store, k, today)
                    ?: ((if (past) "${k.test.short} je za tebou" else if (window != null) "${k.test.short} v skúškovom ${windowText(window)}" else "${k.test.short} ${inDays(d)}, ${t.format(DayFmt)}"))
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(16.dp)).background(if (on) c.sand else c.card)
                        .border(1.dp, c.line, RoundedCornerShape(16.dp)).clickable(role = Role.Button) { onPick(k.id) }
                        .heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 10.dp).semantics { selected = on },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(k.short, Modifier.width(52.dp), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight(750)), color = c.ink)
                    Column(Modifier.weight(1f)) {
                        Text(k.name, style = MaterialTheme.typography.titleMedium, color = c.ink)
                        Text(why, style = MaterialTheme.typography.bodySmall, color = c.ink2)
                    }
                    if (on) Icon24(Res.drawable.ic_check, tint = c.lesson.text)
                }
            }
        }
    }
}

/** Where the progress is: a quiet line, no frame, no logo; Settings say more. */
@Composable
internal fun BackupLine(web: Boolean, onClick: () -> Unit) {
    val c = T.c
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClickLabel = "Záloha postupu v nastaveniach", onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 2.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon24(Res.drawable.ic_phone, tint = c.ink2, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(if (web) "Postup je len v tomto prehliadači." else "Postup je len v tomto telefóne.", Modifier.weight(1f, fill = false), style = MaterialTheme.typography.bodySmall, color = c.ink2)
        Spacer(Modifier.width(6.dp))
        Text("Záloha", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = c.ink)
        Icon24(Res.drawable.ic_chevron, tint = c.ink2, modifier = Modifier.size(18.dp))
    }
}

/** The window's width (the home's margins and tabs tighten under 340 dp). */
val LocalWindowWidth: androidx.compose.runtime.ProvidableCompositionLocal<Dp> = androidx.compose.runtime.compositionLocalOf { 400.dp }


/* ---- every problem type ---------------------------------------------------------------------------------------- */

/**
 * Every problem type of the course, a quiet line under a problem's types (screens/Test.kt): those of the current test
 * and all the others (the past test's, the ones only lessons used to have), the drills, definitions, proofs and clips.
 * The home's series picks from the test's; this is for whoever wants one in particular.
 */
@Composable
fun PracticeScreen(store: Store, onClose: () -> Unit, onRoute: (String) -> Unit) {
    val c = T.c
    @Suppress("UNUSED_VARIABLE") val v = store.version
    StepFrame(0, 0, onClose, closeLabel = "Späť") {
        H1("Všetky typy príkladov")
        Text("Vždy nové čísla, výsledok spočítaný presne.", style = MaterialTheme.typography.bodySmall, color = c.ink2)
        Spacer(Modifier.height(6.dp))
        val course = store.course
        val shown = course.shown()
        shown.templates.forEach { t ->
            Drill(motifFor("gen:${t.gen}"), t.title, t.sub, store.mastered("gen:" + TemplateOf[t.gen])) { onRoute("template:${t.gen}") }
        }
        course.drills.forEach { d -> Drill(motifFor(d.route), m(d.title), d.sub, false) { onRoute(d.route) } }
        Spacer(Modifier.height(16.dp))
        Text("Definície, vety a dôkazy", style = MaterialTheme.typography.titleLarge, color = c.ink)
        Spacer(Modifier.height(6.dp))
        val Concepts = shown.concepts; val Proofs = shown.proofs
        Drill(Motif.Card, "Definície z pamäti", "${Concepts.size} ${slovakPlural(Concepts.size, "definícia", "definície", "definícií")}, tri vrstvy a písanie z pamäti", false) { onRoute("library") }
        Drill(Motif.Proof, "Dôkazy po riadkoch", "${Proofs.size} ${slovakPlural(Proofs.size, "dôkaz", "dôkazy", "dôkazov")}, ${slovakPlural(Proofs.size, "aj ten", "aj tie", "aj tie")} z minulých ${course.test.word.genPl}", false) { onRoute("library:proofs") }
        val clips = shown.clips
        if (clips.isNotEmpty()) {
            val lects = clips.map { it.lecture.substringBefore('.').toIntOrNull() ?: 0 }.filter { it > 0 }
            Drill(Motif.Clip, "Klipy z prednášok", "${clips.size} ${slovakPlural(clips.size, "krátke miesto", "krátke miesta", "krátkych miest")} z ${lects.min()}. až ${lects.max()}. prednášky", false) { onRoute("library:clips") }
        }
        testPage(course.test.id)?.let { page -> Drill(Motif.Card, page.title, pageBlurb(page, course.test.word, types = false), false) { onRoute("temy") } }
    }
}

@Composable
private fun Drill(art: Motif, title: String, sub: String, done: Boolean, onClick: () -> Unit) {
    val c = T.c
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick).heightIn(min = 72.dp).padding(vertical = 6.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (LocalDensity.current.fontScale < 1.5f) MotifTile(art)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Rich(title, style = MaterialTheme.typography.titleMedium, color = c.ink)
            Rich(sub, style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        if (done) Box(Modifier.size(24.dp).clip(CircleShape).background(c.goodTint), contentAlignment = Alignment.Center) { Icon24(Res.drawable.ic_check, tint = c.good, modifier = Modifier.size(16.dp)) }
        else Icon24(Res.drawable.ic_chevron, tint = c.ink3)
    }
}

/* ---- Library ------------------------------------------------------------------------------------------------------ */

@Composable
fun LibraryScreen(store: Store, section: String, onClose: () -> Unit, onRoute: (String) -> Unit) {
    val c = T.c
    StepFrame(0, 0, onClose, closeLabel = "Späť") {
        val course = store.course
        val shown = course.shown()
        val Concepts = shown.concepts; val Theorems = shown.theorems; val Proofs = shown.proofs
        Label(course.libraryLabel)
        Spacer(Modifier.height(4.dp))
        H1("Definície, vety a klipy")
        Spacer(Modifier.height(4.dp))
        Sub("Všetko so zdrojom: číslo v skriptách, dátum ${course.test.word.gen} alebo prednáška.")
        Spacer(Modifier.height(10.dp))
        val order = when (section) { "proofs" -> listOf("proofs", "defs", "thms", "clips"); "clips" -> listOf("clips", "defs", "thms", "proofs"); else -> listOf("defs", "thms", "proofs", "clips") }
        val has = mapOf("defs" to Concepts.isNotEmpty(), "thms" to Theorems.isNotEmpty(), "proofs" to Proofs.isNotEmpty(), "clips" to shown.clips.isNotEmpty())
        for (s in order.filter { has[it] == true }) {
            Spacer(Modifier.height(8.dp))
            when (s) {
                "defs" -> {
                    Text("Definície", style = MaterialTheme.typography.titleLarge, color = c.ink)
                    Concepts.forEach { k -> LibRow(k.name, k.src, store.mastered("concept:${k.id}")) { onRoute("concept:${k.id}") } }
                }
                "thms" -> {
                    Text("Vety, ktoré chce kurz", style = MaterialTheme.typography.titleLarge, color = c.ink)
                    Theorems.forEach { t -> LibRow(t.name, t.src + if (t.proof != null) ", s dôkazom" else "", false) { onRoute("theorem:${t.id}") } }
                }
                "proofs" -> {
                    Text("Dôkazy po riadkoch", style = MaterialTheme.typography.titleLarge, color = c.ink)
                    Proofs.forEach { p -> LibRow(p.title, p.src, store.mastered("proof:${p.id}")) { onRoute("proof:${p.id}") } }
                }
                "clips" -> {
                    Text("Klipy z prednášok", style = MaterialTheme.typography.titleLarge, color = c.ink)
                    shown.clips.forEach { k -> LibRow(k.before, "${lectureName(k)}, ${k.seconds()} s", store.history("clip:${k.id}").lastOrNull()?.ok == true) { onRoute("clip:${k.id}") } }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun LibRow(title: String, sub: String, done: Boolean, onClick: () -> Unit) {
    val c = T.c
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClick = onClick).heightIn(min = 56.dp).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Rich(title, style = MaterialTheme.typography.titleSmall, color = c.ink)
            Rich(sub, style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        if (done) Box(Modifier.size(24.dp).clip(CircleShape).background(c.goodTint), contentAlignment = Alignment.Center) { Icon24(Res.drawable.ic_check, tint = c.good, modifier = Modifier.size(16.dp)) }
        else Icon24(Res.drawable.ic_chevron, tint = c.ink3)
    }
}

/** One item by its route: a problem type, a definition, a theorem, a proof, a clip. */
@Composable
fun RouteItem(route: String, store: Store, clips: ClipHost, frame: Frame, write: Boolean = false, onDone: () -> Unit) {
    val (kind, id) = route.substringBefore(':') to route.substringAfter(':')
    when (kind) {
        "gen" -> {
            val gen = genOf(id) ?: Generators.keys.first()
            var seed by remember(route) { mutableIntStateOf(kotlin.random.Random.nextInt()) }
            val ex = remember(seed) { Generators.getValue(gen)(kotlin.random.Random(seed)) }
            var got by remember(ex) { mutableStateOf<Double?>(null) }
            ExerciseView(ex, solo = true, frame = frame, onScore = { got = it }) { ok, aided -> recordExercise(store, ex, ok, aided, got); onDone() }
        }
        "concept" -> ConceptById[id]?.let { ConceptFlow(it, store, frame, onDone, write = write) } ?: LaunchedEffect(Unit) { onDone() }
        "proof" -> ProofById[id]?.let { ProofFlow(it, store, frame, onDone, write = write) } ?: LaunchedEffect(Unit) { onDone() }
        "theorem" -> TheoremById[id]?.let { TheoremFlow(it, store, frame, onDone) } ?: LaunchedEffect(Unit) { onDone() }
        "clip" -> ClipLibrary.all.firstOrNull { it.id == id }?.let { ClipFlow(it, store, clips, frame, onDone) } ?: LaunchedEffect(Unit) { onDone() }
        else -> LaunchedEffect(Unit) { onDone() }
    }
}

@Composable
fun RoundEndScreen(
    title: String, body: String, next: String?, onNext: (() -> Unit)?, onDone: () -> Unit,
    kicker: String? = null, learn: String? = null, facts: List<Pair<String, String>> = emptyList(), art: Motif? = null, confetti: Boolean = false,
    streak: (() -> Unit)? = null, nextName: String? = null, formula: String? = null, test: TestTeaser? = null,
) {
    val c = T.c
    val hx = rememberHaptics()
    if (SmerNow != Smer.Dnes) {
        LaunchedEffect(Unit) { delay(60); hx.finish(); if (streak != null) { delay(1100); hx.streak(); streak() } }
        EndInSmer(title, body, next, onNext, onDone, kicker, learn, facts, art, confetti, nextName, formula, test)
        return
    }
    // One moment (Teo, 18. 11.: the end "je dosť mid": half the screen empty, three grey lines of one weight, no sense
    // of done): the picture lands, the sound's chord, the phone's click and the title come together. lesson_done peaks
    // 90 ms after it starts (its lead-in is cut, POVOD.md), Buzz.Finish clicks about 120 ms after it starts; both
    // start 60 ms after the screen, the picture's pop and the title rise from 60 and 100 ms, so all four meet around
    // 150 to 200 ms. [streak]: the days in a row grew today, said after the lesson's own sound has ended, never over it.
    LaunchedEffect(Unit) { delay(60); hx.finish(); if (streak != null) { delay(1100); hx.streak(); streak() } }
    var origin by remember { mutableStateOf<Offset?>(null) }
    var box by remember { mutableStateOf(Offset.Zero) }
    val big = LocalDensity.current.fontScale >= 1.5f
    BoxWithConstraints(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().navigationBarsPadding().onGloballyPositioned { box = it.positionInRoot() }) {
        val short = maxHeight < 640.dp || big
        val pic = if (short) 88.dp else if (maxWidth < 340.dp) 112.dp else 128.dp
        // the whole height: the moment in the middle of what is left, the way on at the bottom, where the thumb is
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f).heightIn(min = 8.dp))
            val center = Modifier.onGloballyPositioned { val p = it.positionInRoot(); origin = Offset(p.x + it.size.width / 2f, p.y + it.size.height / 2f) }
            // the reward: the lesson's own sketch at its goal, else Pytagoras (the review's end)
            Box(center.landing()) {
                if (art != null) LessonSketch(art, size = pic, done = true)
                else Pytagoras(if (confetti) Mood.Celebrating else Mood.Pleased, size = pic)
            }
            Spacer(Modifier.height(if (short) 14.dp else 22.dp))
            if (kicker != null) { Text(kicker, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.lesson.text, textAlign = TextAlign.Center, modifier = Modifier.arrive(0, start = 60)); Spacer(Modifier.height(4.dp)) }
            Text(title, style = MaterialTheme.typography.displaySmall, color = c.ink, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() }.arrive(0, start = 100))
            // what the lesson taught, in the words of its plan; from 150 % it steps aside so the buttons stay in view
            if (learn != null && !big) { Spacer(Modifier.height(10.dp)); Rich(learn, Modifier.arrive(1, start = 100), style = MaterialTheme.typography.bodyLarge, color = c.ink2, textAlign = TextAlign.Center) }
            if (facts.isNotEmpty()) {
                Spacer(Modifier.height(if (short) 18.dp else 26.dp))
                // the result as figures, each with what it counts: read at a glance, not three grey lines of one weight
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).arrive(2, start = 100), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for ((value, label) in facts) Column(
                        Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(18.dp)).background(c.card).padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = c.ink, softWrap = false)
                        Spacer(Modifier.height(2.dp))
                        Text(label, style = MaterialTheme.typography.bodySmall, color = c.ink2)
                    }
                }
            }
            if (body.isNotEmpty()) { Spacer(Modifier.height(12.dp)); Rich(body, Modifier.arrive(2, start = 100), style = MaterialTheme.typography.bodySmall, color = c.ink2, textAlign = TextAlign.Center) }
            Spacer(Modifier.weight(1f).heightIn(min = 24.dp))
            Column(Modifier.fillMaxWidth().arrive(3, start = 100), horizontalAlignment = Alignment.CenterHorizontally) {
                if (next != null && onNext != null) {
                    Cta(next, onNext, hue = c.lesson)
                    // what comes next under the button, not in it (Teo: a long label read as a sentence, not a button)
                    if (nextName != null) { Spacer(Modifier.height(6.dp)); Rich(nextName, style = MaterialTheme.typography.bodyMedium, color = c.ink2, textAlign = TextAlign.Center) }
                    Spacer(Modifier.height(12.dp))
                    Second("Hotovo", onDone)
                } else Cta("Hotovo", onDone, hue = c.lesson)
            }
        }
        if (confetti) Burst(origin?.let { it - box }, listOf(c.lesson.main, c.art.glow, c.art.r4, c.art.diskHi, c.edge), Modifier.matchParentSize())
    }
}

/** "Na teste ťa čaká": a problem of a past test the lesson prepared for, its first sentence, where it opens. */
data class TestTeaser(val label: String, val text: String, val route: String)

/**
 * The end of a lesson in directions A, B and C (ui/Smer.kt). The same parts as today's: the moment, what the lesson
 * taught, the result in figures, the way on; each direction sets them its own way. C shows the problem of a past test
 * the lesson prepared for ([test]): the place the proposed structure gives it (NAVRH.md); A and B leave it out.
 */
@Composable
private fun EndInSmer(
    title: String, body: String, next: String?, onNext: (() -> Unit)?, onDone: () -> Unit, kicker: String?, learn: String?,
    facts: List<Pair<String, String>>, art: Motif?, confetti: Boolean, nextName: String?, formula: String?, test: TestTeaser?,
) {
    val base = T.c
    val smer = SmerNow
    val fill = boldFill(base)
    var origin by remember { mutableStateOf<Offset?>(null) }
    var box by remember { mutableStateOf(Offset.Zero) }
    val big = LocalDensity.current.fontScale >= 1.5f
    CompositionLocalProvider(LocalPalette provides (if (smer.bold) solidOn(base, fill) else base)) {
        val c = T.c
        val page = when (smer) {
            Smer.Zosit -> Modifier.background(c.art.paper).squaredPaper(c.art.grid, margin = c.art.margin, marginAt = 28.dp)
            Smer.Odvazna, Smer.CPlus -> Modifier.background(fill)
            else -> Modifier.background(c.bg)
        }
        BoxWithConstraints(Modifier.fillMaxSize().then(page).statusBarsPadding().navigationBarsPadding().onGloballyPositioned { box = it.positionInRoot() }) {
            val short = maxHeight < 640.dp || big
            val center = Modifier.onGloballyPositioned { val p = it.positionInRoot(); origin = Offset(p.x + it.size.width / 2f, p.y + it.size.height / 2f) }
            val align = if (smer == Smer.Sadzba) Alignment.Start else Alignment.CenterHorizontally
            val ta = if (smer == Smer.Sadzba) TextAlign.Start else TextAlign.Center
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(start = if (smer == Smer.Zosit) 40.dp else 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
                horizontalAlignment = align,
            ) {
                Spacer(Modifier.weight(1f).heightIn(min = 8.dp))
                when (smer) {
                    // A: Pytagoras and the lesson's sketch, a stamp across them
                    Smer.Zosit -> Box(center.landing(), contentAlignment = Alignment.Center) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Pytagoras(Mood.Celebrating, size = if (short) 84.dp else 112.dp)
                            if (art != null) { Spacer(Modifier.width(10.dp)); LessonSketch(art, size = if (short) 72.dp else 96.dp, done = true) }
                        }
                        Text("HOTOVO", Modifier.align(Alignment.TopEnd).offset(x = 18.dp, y = (-12).dp).graphicsLayer { rotationZ = -9f }
                            .border(2.dp, c.bad, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 2.sp), color = c.bad)
                    }
                    // B: the rule and the lesson's statement are the picture
                    Smer.Sadzba -> Box(Modifier.fillMaxWidth().height(2.dp).background(c.ink).then(center))
                    // C+: Pytagoras cheering beside the lesson's sketch on its scrap of squared paper
                    // C+: the lesson's sketch alone on the main axis, on its scrap of squared paper (Teo, 18. 11.: Pytagoras
                    // beside it "kus zavadza")
                    Smer.CPlus -> if (art != null) Box(center.landing().clip(RoundedCornerShape(24.dp)).background(base.art.paper).squaredPaper(base.art.grid, 12.dp).padding(6.dp)) {
                        CompositionLocalProvider(LocalPalette provides base) { LessonSketch(art, size = if (short) 88.dp else 128.dp, done = true) }
                    }
                    // no lesson (the review's end): Pytagoras on his own, not on a scrap of paper meant for a drawing
                    else Box(center.landing()) { CompositionLocalProvider(LocalPalette provides base) { Pytagoras(if (confetti) Mood.Celebrating else Mood.Pleased, size = 104.dp, bg = Color.White.copy(alpha = .92f)) } }
                    // C: the sketch on a light tile
                    else -> Box(center.landing().clip(RoundedCornerShape(28.dp)).background(base.art.paper).padding(8.dp)) {
                        CompositionLocalProvider(LocalPalette provides base) { if (art != null) LessonSketch(art, size = if (short) 80.dp else 104.dp, done = true) else Pytagoras(Mood.Celebrating, size = 96.dp) }
                    }
                }
                Spacer(Modifier.height(if (short) 14.dp else 22.dp))
                if (kicker != null) { Text(kicker, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = if (smer.bold) c.ink2 else c.lesson.text, textAlign = ta, modifier = Modifier.arrive(0, start = 60)); Spacer(Modifier.height(4.dp)) }
                Text(title, style = if (smer == Smer.Sadzba) MaterialTheme.typography.displayMedium else MaterialTheme.typography.displaySmall, color = c.ink, textAlign = ta, modifier = Modifier.semantics { heading() }.arrive(0, start = 100))
                if (learn != null && !big) { Spacer(Modifier.height(10.dp)); Rich(learn, Modifier.arrive(1, start = 100), style = MaterialTheme.typography.bodyLarge, color = c.ink2, textAlign = ta) }
                if (smer == Smer.Sadzba && formula != null && !big) {
                    Spacer(Modifier.height(16.dp))
                    Box(Modifier.fillMaxWidth().arrive(1, start = 100).background(c.card).border(1.dp, c.line).padding(horizontal = 12.dp, vertical = 14.dp)) {
                        Rich("$$$formula$$", Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp), color = c.ink)
                    }
                }
                if (facts.isNotEmpty()) {
                    Spacer(Modifier.height(if (short) 18.dp else 24.dp))
                    if (smer == Smer.Sadzba) Column(Modifier.fillMaxWidth().arrive(2, start = 100)) {
                        // B: a ruled table, the figure in the formulas' type on the right
                        for ((value, label) in facts) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(label.replaceFirstChar { it.uppercase() }, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                                Text(value, style = MaterialTheme.typography.headlineSmall, color = c.ink, softWrap = false)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                    } else Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).arrive(2, start = 100), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for ((i, f) in facts.withIndex()) Box(Modifier.weight(1f).fillMaxHeight()) {
                        val (value, label) = f
                        Column(
                            Modifier.fillMaxSize().clip(RoundedCornerShape(if (smer == Smer.Zosit) 6.dp else 18.dp)).background(when (smer) { Smer.Zosit -> c.card.copy(alpha = .9f); Smer.Odvazna, Smer.CPlus -> Color.Black.copy(alpha = .16f); else -> c.card })
                                .then(if (smer == Smer.Zosit) Modifier.border(1.dp, c.line, RoundedCornerShape(6.dp)) else Modifier).padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = c.ink, softWrap = false)
                            Spacer(Modifier.height(2.dp))
                            Text(label, style = MaterialTheme.typography.bodySmall, color = c.ink2)
                        }
                        // C+, variant 1: Pytagoras small on the result's corner, off the main axis, only for a lesson
                        // that went well (cheering "0 z 3" would read as false praise)
                        if (smer == Smer.CPlus && i == 0 && (EndMascot == 2 || EndMascot == 1 && confetti)) CompositionLocalProvider(LocalPalette provides base) {
                            Pytagoras(Mood.Celebrating, Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-14).dp), bg = Color.White, size = 44.dp)
                        }
                        }
                    }
                }
                // C: the problem of a past test the lesson prepared for, a white card on the green
                if (smer == Smer.Odvazna && test != null && !short) {
                    Spacer(Modifier.height(14.dp))
                    val quiet = smer == Smer.CPlus
                    CompositionLocalProvider(LocalPalette provides (if (quiet) c else base)) {
                        val t = T.c
                        Column(Modifier.fillMaxWidth().arrive(2, start = 140).clip(RoundedCornerShape(20.dp)).background(if (quiet) Color.Black.copy(alpha = .16f) else base.card).padding(16.dp)) {
                            Text("Na teste ťa čaká", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if (quiet) t.ink2 else base.lesson.text)
                            Spacer(Modifier.height(2.dp))
                            Text(test.label, style = MaterialTheme.typography.titleMedium, color = t.ink)
                            Spacer(Modifier.height(6.dp))
                            Rich(test.text, style = MaterialTheme.typography.bodyMedium, color = t.ink2)
                        }
                    }
                }
                if (body.isNotEmpty() && smer != Smer.Odvazna) { Spacer(Modifier.height(12.dp)); Rich(body, Modifier.arrive(2, start = 100), style = MaterialTheme.typography.bodySmall, color = c.ink2, textAlign = ta) }
                Spacer(Modifier.weight(1f).heightIn(min = 24.dp))
                Column(Modifier.fillMaxWidth().arrive(3, start = 100), horizontalAlignment = align) {
                    if (next != null && onNext != null) {
                        Cta(next, onNext, hue = c.lesson)
                        if (nextName != null) { Spacer(Modifier.height(6.dp)); Rich(nextName, Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, color = c.ink2, textAlign = TextAlign.Center) }
                        Spacer(Modifier.height(12.dp))
                        Second("Hotovo", onDone)
                    } else Cta("Hotovo", onDone, hue = c.lesson)
                }
            }
            if (confetti && smer != Smer.Sadzba) Burst(origin?.let { it - box }, listOf(base.lesson.main, base.art.glow, base.bad, base.art.diskHi, base.edge, Color.White), Modifier.matchParentSize())
        }
    }
}

/**
 * Pytagoras at the end of a lesson in C+: 0 none, 1 on the result when the lesson went well, 2 always (screenshots).
 * None (18. 11.): on the result's corner he read as a sticker that competed with the drawing, the green is the reward.
 */
var EndMascot = 0

/** The end screen's picture: from nothing to a little too big and back, 60 ms after the screen appears. */
@Composable
private fun Modifier.landing(): Modifier {
    val still = calm()
    val a = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) { if (!still) { delay(60); a.animateTo(1f, Motion.pop()) } }
    return graphicsLayer { scaleX = a.value; scaleY = a.value }
}
