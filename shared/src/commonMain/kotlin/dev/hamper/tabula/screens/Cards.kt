package dev.hamper.tabula.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.compat.time.LocalDate
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.data.*
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.ui.*
import dev.hamper.tabula.res.*
import dev.hamper.tabula.res.Res

/*
 * Kartičky (data/Cards.kt). The start: what to go through is the student's pick (Teo, 28. 11.: the app must not
 * dictate): today's cards first, as the obvious choice, then the cards before the test when it is near, then every
 * lectured topic in full. A round: a card, a tap turns it, "Viem" or "Neviem". Nothing else on the screen: no grades,
 * no dialogs, the round can be left at any moment and every answer is already kept. "Neviem" brings the card back a
 * few cards later in the same round. The back says the answer, then the exact statement with its number, and the
 * item's own page. A fill-in card fills its blanks when it turns.
 */

/** Screenshots only: the first card of a round opens turned (app/src/test, LookShots), as LocalUnfoldAll opens folds. */
val LocalCardsTurned = compositionLocalOf { false }

/** How far back in the round a card answered "Neviem" comes again: after this many others (or at the end). */
private const val AgainAfter = 3

/** The test is this close (days): the start offers its cards. */
const val CardsTestNear = 7

/** What a round of [dev.hamper.tabula.Nav.Cards] goes through: "dnes" (due and new), "viac" (the next new ones), "test", "karta:<id>" one card, else a lecture's topic code. */
fun cardRound(course: Course, scope: String, states: Map<String, CardState>, today: LocalDate): List<StudyCard> {
    val offered = offeredCards(course)
    return when {
        scope == "dnes" -> cardsToday(offered, states, today).let { it.due + it.fresh }
        scope == "viac" -> moreCards(offered, states)
        scope == "test" -> cardsForTest(course, states, today)
        scope.startsWith("karta:") -> CardDeck.all.filter { it.id == scope.removePrefix("karta:") && it.course == course.id }
        else -> cardsOfTopic(course, scope, states, today)
    }
}

/** "187 kartičiek · 3 sa vracajú · 12 nových": a topic's cards as facts, nothing to do in them. */
fun cardsFact(all: Int, due: Int, fresh: Int): String = listOfNotNull(
    "$all\u00A0${slovakPlural(all, "kartička", "kartičky", "kartičiek")}",
    due.takeIf { it > 0 }?.let { "$it\u00A0${slovakPlural(it, "sa vracia", "sa vracajú", "sa vracia")}" },
    fresh.takeIf { it > 0 && it < all }?.let { "$it\u00A0${slovakPlural(it, "nová", "nové", "nových")}" },
).joinToString(" · ")

/**
 * The start of Kartičky: "Na dnes" (today's due and new cards) as the obvious first choice and one tap to start it;
 * how much of the core and of the rest has been seen; the cards before the test while it is near; then each lectured
 * topic, whole. No settings and nothing to read first.
 */
@Composable
fun CardsStartScreen(store: Store, onClose: () -> Unit, onStart: (String) -> Unit) {
    val c = T.c
    val course = store.course
    val today = remember { LocalDate.now() }
    val v = store.version
    val offered = remember(course.id, v) { offeredCards(course) }
    val t = remember(course.id, v) { cardsToday(offered, store.cards, today) }
    val more = remember(course.id, v) { moreCards(offered, store.cards).size }
    val topics = remember(course.id, v) { cardTopics(course, store.cards, today) }
    val days = remember(course.id, v) { daysTo(store.testStart(course).toLocalDate(), today) }
    val forTest = remember(course.id, v) { if (days in 0..CardsTestNear && !store.testOver(course)) cardsForTest(course, store.cards, today) else emptyList() }
    StepFrame(0, 0, onClose, closeLabel = "Späť") {
        H1("Kartičky")
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth().card(radius = 24.dp).padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text("Na dnes", style = MaterialTheme.typography.titleLarge, color = c.ink)
            val fact = listOfNotNull(
                t.due.size.takeIf { it > 0 }?.let { "$it\u00A0${slovakPlural(it, "sa vracia", "sa vracajú", "sa vracia")}" },
                t.fresh.size.takeIf { it > 0 }?.let { "$it\u00A0${slovakPlural(it, "nová", "nové", "nových")}" },
            ).joinToString(", ").replaceFirstChar { it.uppercase() }
            Spacer(Modifier.height(2.dp))
            Text(fact.ifEmpty { if (offered.isEmpty()) "Zatiaľ žiadne" else "Hotové" }, style = MaterialTheme.typography.bodyMedium, color = c.ink2)
            Spacer(Modifier.height(14.dp))
            when {
                t.size > 0 -> Cta("Začať", { onStart("dnes") })
                more > 0 -> Second("Ďalších $more ${slovakPlural(more, "nová", "nové", "nových")}", { onStart("viac") })
            }
        }
        val core = offered.count { it.core }
        if (core > 0) {
            Spacer(Modifier.height(14.dp))
            SeenBar("Jadro", offered.count { it.core && it.id in store.cards }, core)
            Spacer(Modifier.height(10.dp))
            SeenBar("Ostatné", offered.count { !it.core && it.id in store.cards }, offered.size - core)
        }
        Spacer(Modifier.height(18.dp))
        if (forTest.isNotEmpty()) {
            // the same facts as a topic's row: all, back by today, never seen
            CardsRow("Na ${course.test.acc}", cardsFact(forTest.size, forTest.count { c0 -> store.cards[c0.id]?.let { it.due <= today } == true }, forTest.count { it.id !in store.cards })) { onStart("test") }
        }
        for (tp in topics) CardsRow(tp.name, cardsFact(tp.all, tp.due, tp.fresh)) { onStart(tp.code) }
    }
}

/** "Jadro … 52 z 180" and a thin bar under it: how many of them have been seen at least once. */
@Composable
private fun SeenBar(name: String, seen: Int, all: Int) {
    val c = T.c
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.ink)
            Text("$seen\u00A0z\u00A0$all", style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.sand)) {
            if (seen > 0) Box(Modifier.fillMaxWidth(seen.toFloat() / maxOf(1, all)).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(c.lesson.main))
        }
    }
}

/** One way in on the start: its name and its cards as facts, the whole row a button. */
@Composable
private fun CardsRow(title: String, sub: String, onClick: () -> Unit) {
    val c = T.c
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick).heightIn(min = 64.dp).padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Rich(title, style = MaterialTheme.typography.titleMedium, color = c.ink)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        Spacer(Modifier.width(8.dp))
        Icon24(Res.drawable.ic_chevron, tint = c.ink3)
    }
}

/** A round of cards of the open course ([scope]: see [cardRound]). [onDone] gets how many cards were turned. */
@Composable
fun CardsScreen(store: Store, scope: String, onReport: (String) -> Unit, onClose: () -> Unit, onDone: (Int) -> Unit) {
    val today = remember { LocalDate.now() }
    val course = store.course
    val byId = remember { CardDeck.all.associateBy { it.id } }
    val queue = remember { mutableStateListOf<String>().apply { addAll(cardRound(course, scope, store.cards, today).map { it.id }) } }
    var i by remember { mutableIntStateOf(0) }
    val turned0 = LocalCardsTurned.current
    var turned by remember { mutableStateOf(turned0) }
    var seen by remember { mutableStateOf(setOf<String>()) }
    if (i >= queue.size) { LaunchedEffect(Unit) { onDone(seen.size) }; return }
    val card = byId.getValue(queue[i])
    val answer: (Boolean) -> Unit = { known ->
        // dated when tapped: a round left open over midnight answers for the new day
        store.cardAnswered(card.id, known, LocalDate.now())
        seen = seen + card.id
        if (!known) queue.add((i + 1 + AgainAfter).coerceAtMost(queue.size), card.id)
        turned = false
        i++
    }
    // a reference to the card's own item opens nothing: on the front it would show the answer (the frame reads this)
    CompositionLocalProvider(LocalReadingSelf provides setOfNotNull(card.target?.id)) {
    StepFrame(
        i + 1, queue.size, onClose, closeLabel = "Zavrieť kartičky", unit = "kartička",
        trailing = { ReportButton { onReport("card:${card.id}") } },
        footer = {
            if (!turned) Cta(if (card.kind == CardKind.Fill) "Odkryť" else "Otočiť", { turned = true })
            else ButtonRow { Second("Neviem", { answer(false) }); Cta("Viem", { answer(true) }) }
        },
    ) {
        key(i) { CardView(card, turned) { turned = true } }
    }
    }
}

/**
 * One card: the question, and once [turned] the answer under it, then the exact statement with its number and the way to
 * the item's page. A tap on the front turns it, like the button. A fill-in card is its statement with blanks, filled in
 * when it turns.
 */
@Composable
fun CardView(card: StudyCard, turned: Boolean, onTurn: () -> Unit) {
    val c = T.c
    val target = card.target
    val still = calm()
    val fill = card.kind == CardKind.Fill && target != null
    // a reference to the card's own item opens nothing new: the statement is on the card
    CompositionLocalProvider(LocalReadingSelf provides setOfNotNull(target?.id)) {
        Column(
            Modifier.fillMaxWidth().card(radius = 24.dp).clip(RoundedCornerShape(24.dp))
                .then(if (turned) Modifier else Modifier.clickable(role = Role.Button, onClickLabel = if (fill) "Odkryť" else "Otočiť", onClick = onTurn))
                .semantics { stateDescription = if (turned) "otočená" else "neotočená" }
                // a fill-in card is a statement: the room of a statement's card, so its formulas fit as they fit there
                .heightIn(min = 160.dp).padding(horizontal = if (fill) 16.dp else 20.dp, vertical = 18.dp),
        ) {
            if (card.kind == CardKind.Whole) { Label("Celé znenie"); Spacer(Modifier.height(6.dp)) }
            if (fill) {
                Label("Doplň")
                Spacer(Modifier.height(6.dp))
                Rich(card.front, style = MaterialTheme.typography.titleMedium, color = c.ink)
                Spacer(Modifier.height(12.dp))
                // the same lines blank or filled in: turning moves no word (data/Cards.kt, fillLines)
                SourceLines(remember(card.id, turned) { fillLines(cardLines(target!!), card.blanks, shown = turned) })
            } else Rich(card.front, style = if (turned) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge, color = if (turned) c.ink2 else c.ink)
            AnimatedVisibility(turned && !fill, enter = if (still) fadeIn(snap()) else fadeIn(Motion.fade()) + expandVertically(Motion.settle(), expandFrom = Alignment.Top)) {
                Column {
                    Spacer(Modifier.height(14.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                    Spacer(Modifier.height(14.dp))
                    if (card.back.isNotBlank()) Rich(card.back, style = MaterialTheme.typography.bodyLarge, color = c.ink)
                    // the whole statement is the answer itself: shown, not folded
                    if (card.kind == CardKind.Whole && target != null) {
                        if (card.back.isNotBlank()) Spacer(Modifier.height(10.dp))
                        SourceLines(cardLines(target))
                    }
                }
            }
        }
        if (turned && target != null) {
            Spacer(Modifier.height(12.dp))
            val label = cardSource(card, target)
            // the exact statement under the short answer, never a tap away (Teo, 28. 11.: "pointa kartičiek je, že sú
            // presné"): the answer is ours, the statement with its number the textbook's; a long one scrolls with the card
            if (card.kind == CardKind.Whole || fill) Label(label, Modifier.padding(start = 4.dp))
            else SourceCard(label, plain = true) { SourceLines(cardLines(target)) }
            CardLink(card, target)
        }
    }
}

/** The exact text of the card's item: a definition's, a theorem's whole wording, a quoted item's lines. */
fun cardLines(t: RefTarget): List<Line> = when (t) {
    is RefTarget.Def -> t.k.czech
    is RefTarget.Thm -> t.t.wording.lines
    is RefTarget.Quote -> t.n.lines
}

/** "Skriptá · Definícia 6.9", "Skriptá · Lema 6.1, bod 3": the item's own number, as its card in a lesson names it. */
fun cardSource(card: StudyCard, t: RefTarget): String {
    val own = when (t) {
        is RefTarget.Def -> definitionLabel(t.k)
        is RefTarget.Thm -> theoremLabel(t.t)
        is RefTarget.Quote -> "${refNoun(t.n.kind).replaceFirstChar { it.uppercase() }} ${t.n.number}"
    }
    val point = Regex(""",\s*bod\s+\d+""").find(card.ref)?.value.orEmpty()
    return "Skriptá · $own$point"
}

/** The item's page (its why and examples, a theorem's proof), over the round, which stays where it was. */
@Composable
private fun CardLink(card: StudyCard, t: RefTarget) {
    val route = card.link ?: return
    val full = LocalFullCard.current ?: return
    var open by remember { mutableStateOf(false) }
    // "Otvoriť vetu": the kind of its own number in the accusative (veta → vetu, lema → lemu)
    val kind = if (t is RefTarget.Def) "definíciu" else theoremLabel((t as RefTarget.Thm).t).substringBefore(' ').lowercase().let { if (it.endsWith("a")) it.dropLast(1) + "u" else it }
    val word = "Otvoriť $kind"
    Quiet(word, { open = true }, color = T.c.lesson.text, icon = Res.drawable.ic_chevron)
    if (open) androidx.compose.ui.window.Dialog({ open = false }, dev.hamper.tabula.compat.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        CompositionLocalProvider(LocalStepMotion provides null, LocalStepNav provides null, LocalStepBarTap provides null, LocalStepPieces provides null, LocalStepReason provides null) {
            AppColumn { full(route) { open = false } }
        }
    }
}
