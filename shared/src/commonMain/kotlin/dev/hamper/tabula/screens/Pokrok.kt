package dev.hamper.tabula.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.data.*
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.res.Res
import dev.hamper.tabula.res.ic_check
import dev.hamper.tabula.state.dayOf
import dev.hamper.tabula.ui.*

/*
 * What the student sees of data/Pokrok.kt: a state in its words and colour, his own tick beside it (a box he ticks,
 * never the app's mark), and on a tap what the state stands on: the solutions that count, newest first, and what one more
 * would change (Teo, 3. 12.: tracking he can trust is a short history, not a score).
 */

/** The mark of a state: as the rows of a problem have it. */
internal fun Stav.tone(): Tone = when (this) { Stav.Ide -> Tone.Good; Stav.Ciastocne -> Tone.Partly; Stav.Nejde -> Tone.Weak; Stav.Nic -> Tone.Open }

/** "dnes", "včera", "2. 12.": when a solution was made. */
fun kedy(ms: Long, today: LocalDate = LocalDate.now()): String {
    if (ms <= 0L) return ""
    val d = LocalDate.parse(dayOf(ms))
    return when { d == today -> "dnes"; d == today.minusDays(1) -> "včera"; else -> d.format(DayFmt) }
}

/**
 * The newest solution in a few words, "celý príklad 9 z 10 b, dnes": points are the whole problem's, said so beside the
 * part's own "≈ 3 b".
 */
fun naposledy(p: Pokrok): String? = p.dokazy.firstOrNull()?.let { d -> listOf((if (d.body != null && d.cely) "celý príklad " else "") + d.vysledok(), kedy(d.at)).filter { it.isNotEmpty() }.joinToString(", ") }

/** The state as a row says it: the app's word, then his tick ("Ide ti · odškrtnuté", only "Odškrtnuté"). */
fun stavRiadku(p: Pokrok, pise: Boolean = false, ticked: Boolean = p.vlastne.tick != null): String = when {
    p.stav == Stav.Nic && ticked -> "Odškrtnuté"
    ticked -> p.stav.slovo(pise) + " · odškrtnuté"
    else -> p.stav.slovo(pise)
}

/**
 * The student's own tick: an empty box, or ticked in ink (not the app's green, which says what it measured). 48 dp.
 */
@Composable
fun TickBox(on: Boolean, what: String, onToggle: () -> Unit) {
    val c = T.c
    Box(
        Modifier.size(48.dp).clip(RoundedCornerShape(24.dp)).clickable(role = Role.Checkbox, onClick = onToggle)
            .semantics { contentDescription = "Viem to sám: ${what.replace("$", "").replace("§", "")}"; stateDescription = if (on) "odškrtnuté" else "neodškrtnuté" },
        contentAlignment = Alignment.Center,
    ) {
        val box = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp))
        if (on) Box(box.background(c.ink), contentAlignment = Alignment.Center) { Icon24(Res.drawable.ic_check, tint = c.bg, modifier = Modifier.size(16.dp)) }
        else Box(box.border(1.5.dp, c.ink3, RoundedCornerShape(6.dp)))
    }
}

/**
 * What a state stands on, after a tap on it: the state and what would change it, the solutions that count (newest
 * first, how and with how many points; a correction of his marked as his), his own tick, and the tick itself.
 * [onTick] null: nothing to tick here.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DokazySheet(title: String, p: Pokrok, pise: Boolean, onTick: (() -> Unit)?, onClose: () -> Unit) {
    val c = T.c
    androidx.compose.material3.ModalBottomSheet(onClose, sheetState = androidx.compose.material3.rememberModalBottomSheetState(true), containerColor = c.card, contentColor = c.ink, sheetMaxWidth = AppWidth) {
        DokazyObsah(title, p, pise, onTick, Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding())
    }
}

/** What [DokazySheet] shows. */
@Composable
fun DokazyObsah(title: String, p: Pokrok, pise: Boolean, onTick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val c = T.c
    val ticked = p.vlastne.tick != null
    run {
        Column(modifier) {
            Rich(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = c.ink)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ToneMark(p.stav.tone())
                Spacer(Modifier.width(8.dp))
                Text(p.stav.slovo(pise), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = toneInk(p.stav.tone()))
            }
            Text(coZmeni(p, pise), style = MaterialTheme.typography.bodyMedium, color = c.ink2)
            if (p.dokazy.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Label("Čo sa ráta, najnovšie hore")
                val ukaz = p.dokazy.take(5)
                for ((i, d) in ukaz.withIndex()) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                        Text(kedy(d.at), Modifier.width(64.dp), style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                        Column(Modifier.weight(1f)) {
                            Text(d.vysledok(), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (i == 0) FontWeight.SemiBold else FontWeight.Normal), color = c.ink)
                            Text(listOfNotNull(d.ako(), d.kde).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = c.ink2)
                            if (d.vratene > 0) Text("${d.vratene} b si vrátil ty: zle prečítané", style = MaterialTheme.typography.bodySmall, color = c.ink2)
                        }
                    }
                }
                if (p.dokazy.size > ukaz.size) Text("a ${p.dokazy.size - ukaz.size} starších", style = MaterialTheme.typography.bodySmall, color = c.ink3)
            }
            if (p.vlastne.karticky) {
                Spacer(Modifier.height(8.dp))
                Text("Kartičky: všetky si označil Viem.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
            }
            if (onTick != null) {
                Spacer(Modifier.height(14.dp))
                if (ticked) {
                    Text("Odškrtol si to ${kedy(p.vlastne.tick!!)}. Appka to neponúka a ráta to za 50 až 100 % bodov, kým nič nevyriešiš.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                    Quiet("Zrušiť odškrtnutie", onTick, color = c.lesson.text)
                } else Second("Viem to, odškrtnúť", onTick)
            }
        }
    }
}
