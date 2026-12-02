package dev.hamper.tabula.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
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
 * item's own page. A card with a value to type offers the keypad first, turning stays one tap; a fill-in card fills its
 * blanks when it turns.
 */

/** Screenshots only: the first card of a round opens turned (app/src/test, LookShots), as LocalUnfoldAll opens folds. */
val LocalCardsTurned = compositionLocalOf { false }

/** Screenshots only: the first card of a round opens with this typed in and checked ("9", "9;-12"). */
val LocalCardsTyped = compositionLocalOf<String?> { null }

/** How far back in the round a card answered "Neviem" comes again: after this many others (or at the end). */
private const val AgainAfter = 3

/** The test is this close (days): the start offers its cards. */
const val CardsTestNear = 7

/**
 * What a round of [dev.hamper.tabula.Nav.Cards] goes through: "dnes" (due and new), "viac" (the next new ones), "test",
 * "priklad:<n>[:<kind>]" the items problem n of the test asks (data/TestItems.kt), "karta:<id>" one card, else a
 * lecture's topic code.
 */
fun cardRound(course: Course, scope: String, states: Map<String, CardState>, today: LocalDate): List<StudyCard> {
    val offered = offeredCards(course)
    return when {
        scope == "dnes" -> cardsToday(offered, states, today).let { it.due + it.fresh }
        scope == "viac" -> moreCards(offered, states)
        scope == "test" -> cardsForTest(course, states, today)
        scope.startsWith("priklad:") -> scope.split(':').let { s ->
            testShape(course.test.id)?.firstOrNull { it.n == s.getOrNull(1)?.toIntOrNull() }?.let { problemCards(it, course, states, today, s.getOrNull(2)) }.orEmpty()
        }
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
        // the test by its problems (Teo, 2. 12.: "tie kartičky viac previazané s písomkou"): the cards of exactly the
        // definitions, theorems and proofs each problem asks, those asked as the papers ask them first; every card of the
        // test's chapters stays a quiet row under them while the test is near
        val byProblem = remember(course.id, v) {
            if (store.testOver(course)) emptyList()
            else testShape(course.test.id).orEmpty().map { p -> p to problemCards(p, course, store.cards, today) }.filter { it.second.isNotEmpty() }
        }
        if (byProblem.isNotEmpty() || forTest.isNotEmpty()) {
            Text("Na ${course.test.acc}", Modifier.padding(horizontal = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = c.ink)
        }
        // the same facts as a topic's row: all, back by today, never seen
        fun fact(cs: List<StudyCard>) = cardsFact(cs.size, cs.count { c0 -> store.cards[c0.id]?.let { it.due <= today } == true }, cs.count { it.id !in store.cards })
        for ((p, cs) in byProblem) CardsRow("${p.n}. príklad: ${p.title ?: ""}".trimEnd(' ', ':'), fact(cs)) { onStart("priklad:${p.n}") }
        if (forTest.isNotEmpty()) Quiet("Všetky kartičky kapitol na ${course.test.acc} · ${forTest.size}", { onStart("test") }, color = c.lesson.text)
        if (byProblem.isNotEmpty() || forTest.isNotEmpty()) Spacer(Modifier.height(14.dp))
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

/**
 * A round of cards of the open course ([scope]: see [cardRound]). [onDone] gets how many cards were turned. A value
 * typed and checked counts at once: right, the back confirms it and "Viem" is the next step; wrong, it is a "Neviem".
 */
@Composable
fun CardsScreen(store: Store, scope: String, onReport: (String) -> Unit, onClose: () -> Unit, onDone: (Int) -> Unit) {
    val today = remember { LocalDate.now() }
    val course = store.course
    val byId = remember { CardDeck.all.associateBy { it.id } }
    val queue = remember { mutableStateListOf<String>().apply { addAll(cardRound(course, scope, store.cards, today).map { it.id }) } }
    var i by remember { mutableIntStateOf(0) }
    val turned0 = LocalCardsTurned.current
    val typed0 = LocalCardsTyped.current
    var turned by remember { mutableStateOf(turned0) }
    var seen by remember { mutableStateOf(setOf<String>()) }
    if (i >= queue.size) { LaunchedEffect(Unit) { onDone(seen.size) }; return }
    val card = byId.getValue(queue[i])
    val ans = card.answer
    // the typed value of this card: one field a value, the field being typed in, and the verdict once checked
    val fields = remember(i) { mutableStateListOf<String>().apply { ans?.values?.forEach { _ -> add("") } } }
    var field by remember(i) { mutableIntStateOf(0) }
    var verdict by remember(i) { mutableStateOf<Boolean?>(null) }
    // "Neviem" so many times in a row before this time: the way to the item's page leads the back
    val explain = remember(i) { (store.cards[card.id]?.miss ?: 0) >= MissesToExplain }
    val next: () -> Unit = { turned = false; i++ }
    val answer: (Boolean) -> Unit = { known ->
        // dated when tapped: a round left open over midnight answers for the new day
        store.cardAnswered(card.id, known, LocalDate.now())
        seen = seen + card.id
        if (!known) queue.add((i + 1 + AgainAfter).coerceAtMost(queue.size), card.id)
        next()
    }
    val check: () -> Unit = check@{
        val a = ans ?: return@check
        val vals = fields.map(::parseFrac)
        if (vals.any { it == null }) return@check
        val ok = vals == a.expected
        verdict = ok
        turned = true
        // a wrong value is a "Neviem" at once: leaving the round now keeps it so
        if (!ok) { store.cardAnswered(card.id, false, LocalDate.now()); seen = seen + card.id; queue.add((i + 1 + AgainAfter).coerceAtMost(queue.size), card.id) }
    }
    if (typed0 != null && i == 0 && ans != null && verdict == null) LaunchedEffect(Unit) {
        typed0.split(';').forEachIndexed { k, s -> if (k < fields.size) fields[k] = s.trim() }
        verdict = fields.map(::parseFrac) == ans.expected
        turned = true
    }
    val key: (String) -> Unit = { k ->
        val a = ans!!
        val s = fields[field]
        fields[field] = when (k) {
            "⌫" -> s.dropLast(1)
            "−" -> if (s.startsWith("−")) s.drop(1) else "−$s"
            "/" -> if ('/' in s || s.isEmpty()) s else "$s/"
            else -> if (a.p != null) k else if (s.length < 6) s + k else s
        }
        if (a.p != null && k != "⌫" && field < fields.size - 1) field++
    }
    val typing = ans != null && !turned && verdict == null
    // the web: space or Enter turns, 1 or ← "Neviem", 2 or → "Viem"; a value is typed on the keys it has
    val focus = remember { FocusRequester() }
    LaunchedEffect(i) { runCatching { focus.requestFocus() } }
    val keys = Modifier.focusRequester(focus).focusable().onPreviewKeyEvent { e ->
        if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
        val digit = when (e.key) { Key.Zero -> "0"; Key.One -> "1"; Key.Two -> "2"; Key.Three -> "3"; Key.Four -> "4"; Key.Five -> "5"; Key.Six -> "6"; Key.Seven -> "7"; Key.Eight -> "8"; Key.Nine -> "9"; else -> null }
        when {
            typing && digit != null -> { if (ans!!.p == null || digit.toInt() < ans.p) key(digit); true }
            typing && e.key == Key.Minus -> { if (ans!!.p == null) key("−"); true }
            typing && e.key == Key.Slash -> { if (ans!!.fractions) key("/"); true }
            typing && e.key == Key.Backspace -> { key("⌫"); true }
            typing && e.key == Key.Enter -> { check(); true }
            !turned && (e.key == Key.Spacebar || e.key == Key.Enter) -> { turned = true; true }
            turned && verdict == false && (e.key == Key.Spacebar || e.key == Key.Enter) -> { next(); true }
            turned && verdict != false && (e.key == Key.One || e.key == Key.DirectionLeft) -> { answer(false); true }
            turned && verdict != false && (e.key == Key.Two || e.key == Key.DirectionRight) -> { answer(true); true }
            else -> false
        }
    }
    // a reference to the card's own item opens nothing: on the front it would show the answer (the frame reads this)
    CompositionLocalProvider(LocalReadingSelf provides setOfNotNull(card.target?.id)) {
    StepFrame(
        i + 1, queue.size, onClose, modifier = keys, closeLabel = "Zavrieť kartičky", unit = "kartička",
        trailing = { ReportButton { onReport("card:${card.id}") } },
        footer = {
            when {
                typing -> {
                    KeyPad(Pad, off = padOff(ans!!.p, ans.fractions), onKey = key)
                    Spacer(Modifier.height(10.dp))
                    ButtonRow { Second("Otočiť", { turned = true }); Cta("Skontrolovať", check, enabled = fields.all { parseFrac(it) != null }) }
                }
                !turned -> Cta(if (card.kind == CardKind.Fill) "Odkryť" else "Otočiť", { turned = true })
                verdict == false -> Cta("Pokračovať", next)
                else -> ButtonRow { Second("Neviem", { answer(false) }); Cta("Viem", { answer(true) }) }
            }
        },
    ) {
        key(i) {
            CardView(card, turned, onTurn = { if (!typing) turned = true }, explain = explain, typed = verdict?.let { ok -> ok to fields.joinToString("; ") }) {
                if (ans != null && verdict == null && !turned) {
                    Spacer(Modifier.height(14.dp))
                    CellRows(ans.values.size, MaterialTheme.typography.titleLarge, 8.dp) { k, m ->
                        val l = ans.labels[k]
                        // a named cell asks "x = ?"; one unnamed value just "?"
                        Choice(if (fields[k].isEmpty()) "$$l$" else fields[k].replace("-", "−"), { field = k }, m.bump(fields[k]), state = if (field == k) Pick.Picked else Pick.Idle, center = true, minHeight = 56.dp, style = MaterialTheme.typography.titleLarge, tag = "card$k=${ans.expected[k]}", hint = fields[k].isEmpty() && l != "?")
                    }
                }
            }
        }
    }
    }
}

/**
 * One card: the question, and once [turned] the answer under it, then the exact statement with its number and the way to
 * the item's page. A tap on the front turns it, like the button. A fill-in card is its statement with blanks, filled in
 * when it turns. [typed]: a value typed and checked (right or not, as typed); [input] the cells to type into, under the
 * front; [explain]: missed many times in a row, the item's page is the back's main action.
 */
@Composable
fun CardView(card: StudyCard, turned: Boolean, onTurn: () -> Unit, explain: Boolean = false, typed: Pair<Boolean, String>? = null, input: @Composable ColumnScope.() -> Unit = {}) {
    val c = T.c
    val target = card.target
    val proven = card.proven
    val lines = remember(card.id) { cardText(card) }
    val still = calm()
    val fill = card.kind == CardKind.Fill && lines != null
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
                SourceLines(remember(card.id, turned) { fillLines(lines!!, card.blanks, shown = turned) })
            } else Rich(card.front, style = if (turned) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge, color = if (turned) c.ink2 else c.ink)
            input()
            AnimatedVisibility(turned && !fill, enter = if (still) fadeIn(snap()) else fadeIn(Motion.fade()) + expandVertically(Motion.settle(), expandFrom = Alignment.Top)) {
                Column {
                    Spacer(Modifier.height(14.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                    Spacer(Modifier.height(14.dp))
                    if (typed != null) {
                        val (ok, as0) = typed
                        Rich(if (ok) "Správne." else "Tvoja odpoveď: ${as0.split(';').joinToString(", ") { "$" + it.trim().replace("−", "-") + "$" }}.", style = MaterialTheme.typography.titleMedium, color = if (ok) c.lesson.text else c.badInk)
                        Spacer(Modifier.height(6.dp))
                    }
                    if (card.back.isNotBlank()) Rich(card.back, style = MaterialTheme.typography.bodyLarge, color = c.ink)
                    // the whole statement is the answer itself: shown, not folded
                    if (card.kind == CardKind.Whole && lines != null) {
                        if (card.back.isNotBlank()) Spacer(Modifier.height(10.dp))
                        SourceLines(lines)
                    }
                }
            }
        }
        if (turned && proven != null) {
            Spacer(Modifier.height(12.dp))
            // a proof's card: what the task asks, word for word, under the answer or the proof filled in
            proven.wording?.let { w -> SourceCard(proofSource(proven), plain = true) { SourceLines(w.lines) } }
            CardLink(card, "Otvoriť dôkaz", explain)
        } else if (turned && target != null) {
            Spacer(Modifier.height(12.dp))
            val label = cardSource(card, target)
            // the exact statement under the short answer, never a tap away (Teo, 28. 11.: "pointa kartičiek je, že sú
            // presné"): the answer is ours, the statement with its number the textbook's; a long one scrolls with the card
            if (card.kind == CardKind.Whole || fill) Label(label, Modifier.padding(start = 4.dp))
            else SourceCard(label, plain = true) { SourceLines(cardLines(target)) }
            // "Otvoriť vetu": the kind of its own number in the accusative (veta → vetu, lema → lemu); a quoted item has no page
            val kind = when (target) {
                is RefTarget.Def -> "definíciu"
                is RefTarget.Thm -> theoremLabel(target.t).substringBefore(' ').lowercase().let { if (it.endsWith("a")) it.dropLast(1) + "u" else it }
                is RefTarget.Quote -> null
            }
            kind?.let { CardLink(card, "Otvoriť $it", explain) }
        }
    }
}

/** What a card shows whole or with blanks: a proof task written out ([proofLines]), else its item's exact text. */
fun cardText(card: StudyCard): List<Line>? = card.proven?.let(::proofLines) ?: card.target?.let(::cardLines)

/** "Úloha · Test 21. 11. 2025 (variant Sova), príklad 3": where a proof task's wording comes from, as its proof names it. */
fun proofSource(p: Proof): String = "Úloha · " + p.src.substringBefore(';').substringBefore(" (zadanie").trim()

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

/**
 * The item's page (its why and examples, a theorem's proof), over the round, which stays where it was. A quiet link;
 * after [MissesToExplain] "Neviem" in a row ([lead]) a button, the back's way out of learning it by heart.
 */
@Composable
private fun CardLink(card: StudyCard, word: String, lead: Boolean) {
    val route = card.link ?: return
    val full = LocalFullCard.current ?: return
    var open by remember { mutableStateOf(false) }
    if (lead) { Spacer(Modifier.height(10.dp)); Second(word, { open = true }, icon = Res.drawable.ic_chevron) }
    else Quiet(word, { open = true }, color = T.c.lesson.text, icon = Res.drawable.ic_chevron)
    if (open) androidx.compose.ui.window.Dialog({ open = false }, dev.hamper.tabula.compat.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        CompositionLocalProvider(LocalStepMotion provides null, LocalStepNav provides null, LocalStepBarTap provides null, LocalStepPieces provides null, LocalStepReason provides null) {
            AppColumn { full(route) { open = false } }
        }
    }
}
