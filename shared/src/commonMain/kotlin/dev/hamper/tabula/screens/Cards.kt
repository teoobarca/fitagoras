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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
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
 * Kartičky (data/Cards.kt): a card, a tap turns it, "Viem" or "Neviem". Nothing else on the screen: no grades, no
 * dialogs, the round can be left at any moment and every answer is already kept. "Neviem" brings the card back a few
 * cards later in the same round. The back says the answer, then the exact statement one tap away ("Celé znenie") with
 * its number, and the item's own page.
 */

/** Screenshots only: the first card of a round opens turned (app/src/test, LookShots), as LocalUnfoldAll opens folds. */
val LocalCardsTurned = compositionLocalOf { false }

/** How far back in the round a card answered "Neviem" comes again: after this many others (or at the end). */
private const val AgainAfter = 3

/**
 * A round of cards of the open course: today's ([test] false: due ones, then new ones; [more]: the next new ones after
 * today's allowance, "Ešte 10"), or every card the test covers ([test] true). [onDone] gets how many cards were turned.
 */
@Composable
fun CardsScreen(store: Store, test: Boolean, more: Boolean, onReport: (String) -> Unit, onClose: () -> Unit, onDone: (Int) -> Unit) {
    val today = remember { LocalDate.now() }
    val course = store.course
    val byId = remember { CardDeck.all.associateBy { it.id } }
    val queue = remember {
        val offered = offeredCards(course)
        val start = when {
            test -> cardsForTest(course, store.cards, today)
            more -> moreCards(offered, store.cards)
            else -> cardsToday(offered, store.cards, today).let { it.due + it.fresh }
        }
        mutableStateListOf<String>().apply { addAll(start.map { it.id }) }
    }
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
            if (!turned) Cta("Otočiť", { turned = true })
            else ButtonRow { Second("Neviem", { answer(false) }); Cta("Viem", { answer(true) }) }
        },
    ) {
        key(i) { CardView(card, turned) { turned = true } }
    }
    }
}

/**
 * One card: the question, and once [turned] the answer under it, then the exact statement folded ("Celé znenie") and
 * the way to the item's page. A tap on the front turns it, like the button.
 */
@Composable
fun CardView(card: StudyCard, turned: Boolean, onTurn: () -> Unit) {
    val c = T.c
    val target = card.target
    val still = calm()
    // a reference to the card's own item opens nothing new: the statement is on the card
    CompositionLocalProvider(LocalReadingSelf provides setOfNotNull(target?.id)) {
        Column(
            Modifier.fillMaxWidth().card(radius = 24.dp).clip(RoundedCornerShape(24.dp))
                .then(if (turned) Modifier else Modifier.clickable(role = Role.Button, onClickLabel = "Otočiť", onClick = onTurn))
                .semantics { stateDescription = if (turned) "otočená" else "neotočená" }
                .heightIn(min = 160.dp).padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            if (card.kind == CardKind.Whole) { Label("Celé znenie"); Spacer(Modifier.height(6.dp)) }
            Rich(card.front, style = if (turned) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge, color = if (turned) c.ink2 else c.ink)
            AnimatedVisibility(turned, enter = if (still) fadeIn(snap()) else fadeIn(Motion.fade()) + expandVertically(Motion.settle(), expandFrom = Alignment.Top)) {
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
            if (card.kind == CardKind.Whole) Label(label, Modifier.padding(start = 4.dp))
            else Unfold("Celé znenie", key = "card:${card.id}") { SourceCard(label, plain = true) { SourceLines(cardLines(target)) } }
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

/* ---- Dnes and the tab Test ---------------------------------------------------------------------------------------- */

/** Today's cards of the open course, for the row on Dnes. */
fun cardsTodayOf(store: Store, course: Course = store.course, today: LocalDate = LocalDate.now()): CardsToday =
    cardsToday(offeredCards(course), store.cards, today)

/**
 * "Kartičky" on Dnes, a row like "Opakovanie na dnes": how many come back and how many are new, about 15 s a card.
 * Null when nothing waits today. It is its own row: the review's dose of five is not touched.
 */
fun cardsRow(t: CardsToday): MoreTask? {
    if (t.size == 0) return null
    val parts = listOfNotNull(
        t.due.size.takeIf { it > 0 }?.let { "$it na zopakovanie" },
        t.fresh.size.takeIf { it > 0 }?.let { "$it ${slovakPlural(it, "nová", "nové", "nových")}" },
    )
    return MoreTask("Kartičky", parts.joinToString(", ").replaceFirstChar { it.uppercase() }, "karticky", Motif.Card, ((t.size + 3) / 4).coerceAtLeast(1))
}
