package dev.hamper.tabula.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.data.*
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.res.Res
import dev.hamper.tabula.res.ic_write
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.ui.*

/*
 * The definitions (theorems, proofs) one part of a test problem asks, and nothing else (Teo, 2. 12.: "len v rámci
 * množín, nie všetko"): each with how often the papers asked it in this problem, its number in the textbook and how it
 * goes (written from memory, known on the cards). A tap opens the item; the pencil opens it straight on paper for
 * Pytagoras; the button below goes through the cards of exactly these items. The whole library stays where it was.
 */

/** "Definice 5.9", "Věta 3.42": an item's number in the textbook; a proof of a test's task, the theorem it rests on. */
private val TextbookNumber = Regex("""(Definice|Věta|Veta|Důsledek|Pozorování|Poznámka|Postup|Lemma|Cvičení) \d+\.\d+( [a-z]\))?""")

internal fun itemSource(route: String): String? {
    val id = route.substringAfter(':')
    val src = when (route.substringBefore(':')) {
        "concept" -> ConceptById[id]?.src
        "theorem" -> TheoremById[id]?.src
        "proof" -> ProofById[id]?.let { pr -> theoremOf(pr)?.src ?: pr.src }
        else -> null
    } ?: return null
    // else where it comes from, the paper without its details ("Skúška 17. 12. 2025 (variant Frobenius)")
    return TextbookNumber.find(src)?.value ?: src.substringBefore(';').removePrefix("Skriptá, ").substringBefore(", ")
}

/** "na písomkách", "na testoch", "na skúškach": where an item was asked, over the column of counts. */
private fun wordLocPl(w: ExamWord) = when (w) { PisomkaWord -> "písomkách"; SkuskaWord -> "skúškach"; else -> "testoch" }

@Composable
fun TestItemsScreen(store: Store, n: Int, kind: String, onClose: () -> Unit, onRoute: (String) -> Unit) {
    val c = T.c
    @Suppress("UNUSED_VARIABLE") val v = store.version
    val course = store.course
    val shape = testShape(course.test.id)?.firstOrNull { it.n == n }
    val k = shape?.kinds?.firstOrNull { it.kind == kind }
    if (shape == null || k == null) { LaunchedEffect(n, kind) { onClose() }; return }
    val items = remember(course.id, n, kind) { kindItemsByAsked(shape, k, course) }
    val cards = remember(course.id, n, kind) { val offered = offeredCards(course); items.associateWith { itemCards(it, offered) } }
    val all = cards.values.flatten().distinctBy { it.id }
    val pos = testPage(course.test.id)?.positions?.firstOrNull { it.n == n }
    StepFrame(0, 0, onClose, closeLabel = "Späť", footer = if (all.isEmpty()) null else ({
        Cta("Kartičky · ${all.size}", { onRoute("karticky:priklad:$n:$kind") })
    })) {
        Label("Príklad $n · ${shape.title ?: pos?.title ?: ""}".trimEnd(' ', '·'))
        Spacer(Modifier.height(2.dp))
        val title = when (kind) { "definition" -> "Definície"; "proof" -> "Dôkaz"; else -> k.label }
        H1(title)
        // what the papers ask of them, in the page's words ("Dve až štyri definície doslova")
        (when (kind) { "definition" -> pos?.definitions?.row; "proof" -> pos?.proofs?.row; else -> null })?.takeIf { !it.startsWith(title) }?.let { Spacer(Modifier.height(4.dp)); Rich(it, style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
        Spacer(Modifier.height(14.dp))
        // from 150 % the count of each item goes under its name, so the name keeps the width
        val big = LocalDensity.current.fontScale >= 1.5f
        // over the column of counts: the pencil's width left free at the end
        Row(Modifier.fillMaxWidth().padding(start = 2.dp, end = 96.dp), verticalAlignment = Alignment.Bottom) {
            Text(itemsCount(items), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = c.ink2)
            if (!big) Text("na ${wordLocPl(course.test.word)}", style = MaterialTheme.typography.labelMedium, color = c.ink3)
        }
        for (r in items) ItemRow(r, k.asked[r] ?: 0, shape.seen, cards[r].orEmpty(), store, big, onRoute)
        // a part that is also a problem type (LA1's proof that a variety has a system): computed, one tap on
        k.routes.firstOrNull { it.startsWith("gen:") && course.shown().offersKey(it) && it.removePrefix("gen:") in Generators }?.let { g ->
            val name = course.templates.firstOrNull { typeKey(it.gen) == typeKey(g) }?.title
            if (name != null) { Spacer(Modifier.height(6.dp)); Quiet("Počítať: $name", { onRoute("template:" + g.removePrefix("gen:")) }, color = c.lesson.text) }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/**
 * One item: the mark of how it went on paper (the app's), its name, its number and state, how often it was asked; the
 * pencil for paper and the student's own tick ("Viem", data/Pokrok.kt). A tap on the state shows what it stands on.
 */
@Composable
private fun ItemRow(route: String, asked: Int, of: Int, cards: List<StudyCard>, store: Store, big: Boolean, onRoute: (String) -> Unit) {
    val c = T.c
    val p = Zaznam.z(store).kluc(route)
    val known = cardsKnown(cards, store.cards)
    val theorem = route.startsWith("theorem:")
    val ticked = p.vlastne.tick != null
    var why by remember { mutableStateOf(false) }
    // the mark says how it went on paper; a theorem, read and not written, has only its cards and his tick
    val tone = if (theorem) (if (cards.isEmpty() || known == 0) Tone.Open else if (known == cards.size) Tone.Good else Tone.Partly) else p.stav.tone()
    val state = if (theorem) (if (ticked) "Odškrtnuté" else null) else stavRiadku(p, pise = true)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button) { onRoute(route) }.heightIn(min = 56.dp).padding(start = 2.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        val line = with(LocalDensity.current) { MaterialTheme.typography.bodyLarge.lineHeight.toDp() }
        Box(Modifier.height(line).width(22.dp), contentAlignment = Alignment.CenterStart) { ToneMark(tone) }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Top) {
                Rich(itemName(route), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = c.ink)
                if (asked > 0 && !big) { Spacer(Modifier.width(8.dp)); Text("$asked× z $of", style = MaterialTheme.typography.bodyMedium, color = c.ink, softWrap = false) }
            }
            // one line that wraps as words: the state in its colour, the newest writing, then the number and the cards
            val rest = listOfNotNull((if (big && asked > 0) "$asked×\u00A0z\u00A0$of" else null), naposledy(p), itemSource(route), cards.takeIf { it.isNotEmpty() }?.let { "kartičky: viem $known\u00A0z\u00A0${it.size}" })
            val ink = toneInk(tone)
            Text(androidx.compose.ui.text.buildAnnotatedString {
                state?.let { withStyle(androidx.compose.ui.text.SpanStyle(color = ink, fontWeight = FontWeight.SemiBold)) { append(it) } }
                if (rest.isNotEmpty()) append((if (state != null) " · " else "") + rest.joinToString(" · "))
            }, Modifier.clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClickLabel = "Z čoho to je") { why = true }.padding(vertical = 4.dp),
                style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        // straight to paper, for Pytagoras to read the photo (a theorem is read, not written)
        if (!theorem) Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(24.dp)).clickable(role = Role.Button) { onRoute("$route:papier") }.semantics { contentDescription = "Napísať na papier: ${itemName(route).replace("§", "")}" },
            contentAlignment = Alignment.Center,
        ) { Icon24(Res.drawable.ic_write, tint = c.lesson.text, modifier = Modifier.size(22.dp)) }
        else Spacer(Modifier.width(48.dp))
        TickBox(ticked, itemName(route)) { store.tick(route, !ticked) }
    }
    if (why) DokazySheet(itemName(route), p, pise = !theorem, onTick = { store.tick(route, !ticked) }) { why = false }
}
