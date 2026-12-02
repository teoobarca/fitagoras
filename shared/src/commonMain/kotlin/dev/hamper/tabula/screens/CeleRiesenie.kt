package dev.hamper.tabula.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.data.Exercise
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.res.*
import dev.hamper.tabula.state.LocalStore
import dev.hamper.tabula.tutor.*
import dev.hamper.tabula.ui.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/*
 * The whole solution on paper, photographed once and graded like a marked test (tutor/CeleRiesenie.kt; Teo, 1. 12.:
 * "nechcem, aby to bolo navádzané … tlačidlo, kde odfotím riešenie celého príkladu"). The first way on every problem;
 * typing the parts one by one stays as the second. The verdict reads like a marked paper: the paper first, its lines
 * marked where points went, then the points line by line with each deduction, its place and why it costs points on the
 * test (the lecturer's words a tap away), the right results as the app computed them, one thing to fix first.
 */

/** One whole-solution check: the photos, what it is doing, its verdict or error; kept by the screen that shows it. */
class CeleKontrola {
    var fotky by mutableStateOf<List<ByteArray>>(emptyList())
    var stav by mutableStateOf<String?>(null)
    var hodnotenie by mutableStateOf<HodnotenieCele?>(null)
    var chyba by mutableStateOf<TutorChyba?>(null)
    /** Per deduction of the verdict: how many papers had it, this one included. */
    var opakovane by mutableStateOf<Map<String, Int>>(emptyMap())
    /** The check failed on the sign-in: the next sign-in runs it again with the same photos. */
    var poPrihlaseni = false
    /** A verdict was shown already (with the solution under it): a new photo is a retake, counted as with help. */
    var opakovanie by mutableStateOf(false)
    private var spocitane = false
    private var job: Job? = null
    val bezi: Boolean get() = stav != null

    /** [pisomka]: graded after a timed test is handed in (the strongest setting, [Nastavenie.pisomka]). */
    fun spusti(sluzba: TutorSluzba, scope: CoroutineScope, uloha: () -> UlohaCela, f: List<ByteArray>, store: dev.hamper.tabula.state.Store?, pisomka: Boolean = false, onHotovo: (HodnotenieCele) -> Unit = {}) {
        job?.cancel()
        if (hodnotenie?.necitatelne == false) opakovanie = true
        fotky = f; hodnotenie = null; chyba = null; stav = "Čítam papier"; poPrihlaseni = false
        job = scope.launch {
            try {
                val k = sluzba.klient() ?: throw TutorChyba(TutorChyba.Druh.ODPOJENE, "not_signed_in", "Nie si pripojený k ChatGPT")
                val n = Nastavenie.z(sluzba.modely()) ?: throw TutorChyba(TutorChyba.Druh.NEPODPOROVANE, "no_model", "Účet neponúka žiadny model, ktorý Pytagoras pozná")
                val u = uloha()
                sluzba.drz("Pytagoras hodnotí papier…")
                try {
                    val h = ohodnotCele(k, n, if (pisomka) n.pisomka else n.cele, u, f) { stav = it }
                    // a repeated deduction is named as such: counted once per paper, the result's own kinds not
                    // counted once per problem, from its first graded paper (a retake of the same paper is no habit)
                    if (!h.necitatelne && !spocitane) { spocitane = true; opakovane = store?.zapisStrhy(h.riadky.flatMap { r -> r.strhy.map { it.strh.id } }.filter { it !in Neopakuj }.distinct()).orEmpty() }
                    hodnotenie = h
                    onHotovo(h)
                } finally { sluzba.drz(null) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: TutorChyba) {
                chyba = e
                if (e.druh == TutorChyba.Druh.ODPOJENE || e.druh == TutorChyba.Druh.NEPOVOLENE) poPrihlaseni = true
            } catch (e: Throwable) {
                chyba = TutorChyba(TutorChyba.Druh.INE, "internal", e::class.simpleName ?: "chyba")
            } finally { stav = null }
        }
    }

    companion object {
        /** Not counted as repeated: a wrong result or a slip says nothing about a habit. */
        val Neopakuj = setOf("vysledok", "vypocet", "krok", "chyba")
    }
}

/**
 * The camera behind the sign-in: [content] gets the action that opens it; signed out, the first use signs in on its
 * own screen and the camera opens by itself after. [onFotky] gets the pages.
 */
@Composable
fun OdfotCele(onFotky: (List<ByteArray>) -> Unit, hned: Boolean = false, content: @Composable (otvor: () -> Unit) -> Unit) {
    val sluzba = LocalTutor.current ?: run { content {}; return }
    var fotit by remember { mutableStateOf(hned) }
    content { fotit = true }
    if (fotit) androidx.compose.ui.window.Dialog({ fotit = false }, TutorOkno) {
        val p by sluzba.pripojenie.collectAsState()
        val prihlaseny = (p as? Pripojenie.Pripojeny)?.planPovoleny == true
        dev.hamper.tabula.compat.DialogBars(light = !T.c.dark && !prihlaseny)
        AppColumn {
            if (!prihlaseny) PrvePripojenie(sluzba, p, onZavri = { fotit = false })
            else sluzba.Fotak(maxStran = 6, onHotovo = { f -> fotit = false; if (f.isNotEmpty()) onFotky(f) }, onZavri = { fotit = false })
        }
    }
}

/**
 * The check in a screen: waiting, the verdict, or an error with its way on; a sign-in that ran out comes back to the
 * same photos. [znova] runs the check again with the same photos.
 */
@Composable
fun CeleStav(k: CeleKontrola, znova: () -> Unit) {
    val sluzba = LocalTutor.current
    val c = T.c
    val h = k.hodnotenie
    val e = k.chyba
    var prihlasit by remember { mutableStateOf(false) }
    if (sluzba != null) {
        val p by sluzba.pripojenie.collectAsState()
        val prihlaseny = (p as? Pripojenie.Pripojeny)?.planPovoleny == true
        var bol by remember { mutableStateOf(prihlaseny) }
        LaunchedEffect(prihlaseny) {
            val navrat = prihlaseny && !bol
            bol = prihlaseny
            if (navrat) { prihlasit = false; if (k.poPrihlaseni && k.fotky.isNotEmpty()) znova() }
        }
        if (prihlasit) TutorOknoDialog({ prihlasit = false; if (sluzba.pripojenie.value is Pripojenie.Pripaja) sluzba.zrusPrihlasenie() }) { zavri ->
            dev.hamper.tabula.compat.DialogBars(light = !T.c.dark)
            AppColumn { PrvePripojenie(sluzba, p, zavri) }
        }
    }
    when {
        k.bezi -> Column(Modifier.fillMaxWidth().panel(16.dp).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Cakanie(k.stav ?: "Čítam papier") }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { k.fotky.take(3).forEachIndexed { i, f -> Nahlad(f, i, 40) } }
            }
        }
        e != null && sluzba != null -> ChybaRiadok(e, znova, { suhlas -> k.poPrihlaseni = true; sluzba.pripoj(suhlas); prihlasit = true }, sluzba)
        h != null && h.necitatelne -> Column(Modifier.fillMaxWidth().panel(16.dp).padding(14.dp)) {
            Text(if (h.prepis.ineZadanie) "Na fotke nevidím riešenie tohto príkladu." else "Fotku sa nedá prečítať.", style = MaterialTheme.typography.titleMedium, color = c.ink)
            Spacer(Modifier.height(4.dp))
            Text("Nič sa nezapočítalo. Odfoť celý papier ostro, zhora.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
        }
        h != null -> HodnotenieView(h, k.fotky, k.opakovane)
    }
}

/** "−2 b" */
private fun minus(b: Int) = "−$b"

/**
 * The marked paper: the paper as read with its marked lines, the points, then line by line what was taken and why.
 */
@Composable
fun HodnotenieView(h: HodnotenieCele, fotky: List<ByteArray>, opakovane: Map<String, Int>) {
    val c = T.c
    // paper lines with a deduction, numbered as the deductions say them
    val oznacene = remember(h) { h.riadky.flatMap { r -> r.strhy.flatMap { it.kde } }.toSet() }
    var opytaj by remember { mutableStateOf<StrhNaPapieri?>(null) }
    PapierSOznacenim(h.prepis.riadky, oznacene, fotky)
    Spacer(Modifier.height(18.dp))
    Label("Odhad bodov")
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.semantics(mergeDescendants = true) { heading() }) {
        Text("${h.body}", style = MaterialTheme.typography.displaySmall, color = if (h.plne) c.lesson.text else c.ink)
        Spacer(Modifier.width(8.dp))
        Text("z ${h.max} b", style = MaterialTheme.typography.titleLarge, color = c.ink2, modifier = Modifier.padding(bottom = 6.dp))
    }
    if (h.ciastocne) Text("Časť papiera sa nedala prečítať; hodnotí sa, čo prečítať šlo.", style = MaterialTheme.typography.bodySmall, color = c.ink2)
    Spacer(Modifier.height(10.dp))
    h.riadky.forEachIndexed { i, r ->
        if (i > 0) Box(Modifier.fillMaxWidth().padding(vertical = 10.dp).height(1.dp).background(c.line))
        Row(verticalAlignment = Alignment.Top) {
            Rich(r.riadok.text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = c.ink)
            Spacer(Modifier.width(10.dp))
            Text("${r.ziskane}/${r.riadok.body}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (r.ziskane == r.riadok.body) c.lesson.text else c.badInk, softWrap = false)
        }
        if (r.strhy.isEmpty() && r.dobre.isNotBlank()) { Spacer(Modifier.height(2.dp)); Rich(vysaditelne(r.dobre), style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
        for (s in r.strhy) { Spacer(Modifier.height(8.dp)); StrhRiadok(s, opakovane[s.strh.id] ?: 0) { opytaj = s } }
        if (r.strhy.isNotEmpty() && r.dobre.isNotBlank()) { Spacer(Modifier.height(6.dp)); Rich(vysaditelne(r.dobre), style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
    }
    // what the app checked itself: each value found on the paper against its own, and the arithmetic it recomputed
    val najdene = h.kontrola.hodnoty.filter { it.ok != null }
    if (najdene.isNotEmpty() || h.kontrola.pocty.isNotEmpty() || h.kontrola.gem.isNotEmpty()) {
        Spacer(Modifier.height(18.dp))
        Column(Modifier.fillMaxWidth().panel(16.dp).padding(14.dp)) {
            Label("Overila appka")
            Spacer(Modifier.height(4.dp))
            for (k in najdene) {
                val q = h.uloha.hladane[k.h]
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 3.dp)) {
                    Icon24(if (k.ok == true) Res.drawable.ic_check else Res.drawable.ic_x, tint = if (k.ok == true) c.good else c.badInk, modifier = Modifier.size(20.dp).padding(top = 2.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Rich(q.otazka.removeSuffix(":"), style = MaterialTheme.typography.bodySmall, color = c.ink2)
                        Rich(if (k.ok == true) q.spravne else "${q.spravne}; na papieri „${k.napisane}“", style = MaterialTheme.typography.bodyLarge, color = c.ink)
                    }
                }
            }
            val zle = h.kontrola.zlePocty
            if (h.kontrola.pocty.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(pocet(h.kontrola.pocty.size, "výpočet", "výpočty", "výpočtov") + " z papiera: " + if (zle.isEmpty()) "všetky sedia." else "${zle.size} nesedí.",
                    style = MaterialTheme.typography.bodyMedium, color = if (zle.isEmpty()) c.ink2 else c.badInk)
                for (z in zle) Text("riadok ${z.riadok ?: "?"}: ${z.zapis}", style = MaterialTheme.typography.bodySmall, color = c.badInk)
            }
            // each GEM recomputed step by step: what the engine found, in its own sentence
            for (g in h.kontrola.gem) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon24(if (g.ok) Res.drawable.ic_check else Res.drawable.ic_x, tint = if (g.ok) c.good else c.badInk, modifier = Modifier.size(20.dp).padding(top = 2.dp))
                    Spacer(Modifier.width(8.dp))
                    Rich(vysaditelne(g.veta), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = if (g.ok) c.ink2 else c.badInk)
                }
            }
        }
    }
    if (h.najprv.isNotBlank() && !h.plne) {
        Spacer(Modifier.height(14.dp))
        Label("Čo opraviť ako prvé")
        Spacer(Modifier.height(2.dp))
        Rich(vysaditelne(h.najprv), style = MaterialTheme.typography.bodyLarge, color = c.ink)
    }
    Spacer(Modifier.height(10.dp))
    Text("Body odhadol Pytagoras podľa rubriky cez tvoj ChatGPT a môže sa mýliť. Písomka dáva jedno číslo za celý príklad.",
        style = MaterialTheme.typography.bodySmall, color = c.ink3)
    opytaj?.let { s -> TutorPanelDialog({ miestoStrhu(h, s) }, onZavri = { opytaj = null }) }
}

/** What Pytagoras knows when asked about one deduction: the task, the paper, the whole verdict, this deduction. */
fun miestoStrhu(h: HodnotenieCele, s: StrhNaPapieri): MiestoAppky = MiestoAppky(
    h.uloha.nazov, h.uloha.kurz,
    buildString {
        appendLine("Celé riešenie príkladu na papieri, odfotené a ohodnotené ako na písomke.")
        appendLine("Zadanie: ${h.uloha.zadanie}")
        appendLine("Papier študenta (prepis, riadky od 1):"); h.prepis.riadky.forEachIndexed { i, r -> appendLine("  ${i + 1}: $r") }
        appendLine("Hodnotenie (${h.body} z ${h.max} b):")
        h.riadky.forEach { r -> appendLine("- ${r.riadok.text}: ${r.ziskane}/${r.riadok.body} b" + r.strhy.joinToString("") { x -> "; strhnuté ${x.body} b: ${x.strh.co}" + (if (x.kde.isNotEmpty()) " (riadok ${x.kde.joinToString(", ")})" else "") + ". ${x.preco}" }) }
        appendLine("Prečo sa za to strháva (zdroje): " + s.strh.zdroje.joinToString("; ") { z -> z.kde + (z.citat?.let { " „$it“" } ?: "") })
        appendLine("VZOROVÉ RIEŠENIE (neprezrádzaj ho celé, kým oň študent nepožiada):"); append(h.uloha.vzor)
    },
    odpoved = "Pytagoras strhol ${s.body} b: ${s.strh.co}" + (if (s.kde.isNotEmpty()) " (riadok ${s.kde.joinToString(", ")})" else "") + ". ${s.preco}",
    route = "cele",
)

/** One deduction: its points, what, where, why; a repeated one says so; its source and "Opýtať sa" a tap away. */
@Composable
private fun StrhRiadok(s: StrhNaPapieri, kolkyKrat: Int, onOpytaj: () -> Unit) {
    val c = T.c
    var zdroj by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.Top) {
        Text(minus(s.body), style = MaterialTheme.typography.titleSmall, color = c.badInk, softWrap = false, modifier = Modifier.widthIn(min = 30.dp))
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Rich(s.strh.co + (if (s.kde.isNotEmpty()) " · riadok ${s.kde.joinToString(", ")}" else ""), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = c.ink)
            if (s.preco.isNotBlank()) Rich(vysaditelne(s.preco), style = MaterialTheme.typography.bodyMedium, color = c.ink2)
            if (kolkyKrat >= 2) Text(opakovaneSlovom(kolkyKrat) + " to isté.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
            Row(verticalAlignment = Alignment.CenterVertically) {
                val z = s.strh.zdroje.firstOrNull { it.citat != null && it.zdroj.rec != null } ?: s.strh.zdroje.firstOrNull()
                if (z != null && !s.appka) Text(if (zdroj) "Skryť" else "Odkiaľ je pravidlo", Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { zdroj = !zdroj }.wrapContentHeight(Alignment.CenterVertically).padding(end = 14.dp),
                    style = MaterialTheme.typography.labelMedium, color = c.lesson.text)
                if (LocalTutor.current != null) Text("Spýtať sa Pytagora", Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onOpytaj).wrapContentHeight(Alignment.CenterVertically),
                    style = MaterialTheme.typography.labelMedium, color = c.lesson.text)
            }
            if (zdroj) for (z in s.strh.zdroje.take(2)) {
                Column(Modifier.padding(bottom = 6.dp)) {
                    z.citat?.let { Text("„$it“", style = MaterialTheme.typography.bodySmall, color = c.ink) }
                    Text(z.kde, style = MaterialTheme.typography.labelSmall, color = c.ink2)
                }
            }
        }
    }
}

/** "Druhýkrát", "Tretíkrát", "Už 5-krát" */
private fun opakovaneSlovom(n: Int) = when (n) { 2 -> "Druhýkrát"; 3 -> "Tretíkrát"; 4 -> "Štvrtýkrát"; else -> "Už $n-krát" }

/** The paper as Pytagoras read it, its lines numbered; lines with a deduction marked in the margin. */
@Composable
private fun PapierSOznacenim(riadky: List<String>, oznacene: Set<Int>, fotky: List<ByteArray>) {
    val c = T.c
    Column(Modifier.fillMaxWidth().panel(radius = 16.dp, fill = c.card).padding(horizontal = 12.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label("Tvoj papier", Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { fotky.take(3).forEachIndexed { i, f -> Nahlad(f, i, 40) } }
        }
        Spacer(Modifier.height(6.dp))
        var cele by remember(riadky) { mutableStateOf(riadky.size <= 12) }
        val vidno = if (cele) riadky.indices.toList() else (riadky.indices.take(8) + oznacene.map { it - 1 }.filter { it >= 8 && it in riadky.indices }).distinct().sorted()
        var pred = -1
        for (i in vidno) {
            if (i > pred + 1) Text("…", style = MaterialTheme.typography.bodySmall, color = c.ink3, modifier = Modifier.padding(start = 30.dp))
            pred = i
            val zle = (i + 1) in oznacene
            Row(Modifier.fillMaxWidth().then(if (zle) Modifier.clip(RoundedCornerShape(6.dp)).background(c.badTint) else Modifier).padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                Text("${i + 1}", style = MaterialTheme.typography.labelSmall, color = if (zle) c.badInk else c.ink3, modifier = Modifier.width(26.dp).padding(start = 4.dp, top = 3.dp))
                Rich(vysaditelne(riadky[i]), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.ink)
            }
        }
        if (!cele) Text("Zobraziť celý papier", Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { cele = true }.wrapContentHeight(Alignment.CenterVertically),
            style = MaterialTheme.typography.labelLarge, color = c.lesson.text)
    }
}

/**
 * A generated problem, whole on paper: the task, then "Odfotiť riešenie"; "Zadať výsledky" goes to the parts one by
 * one ([onTyped]). The verdict's points go where the typed answers' did: [onScore] the share, [onDone]/[onNew] right
 * when every point is there, never aided.
 */
@Composable
fun CelyPriklad(
    ex: Exercise, solo: Boolean, frame: Frame, doneLabel: String, onNew: ((ok: Boolean, aided: Boolean) -> Unit)?, heading: String?,
    onScore: (Double?) -> Unit, onTyped: () -> Unit, otvorFotak: Boolean = false, onDone: (ok: Boolean, aided: Boolean) -> Unit,
) {
    val c = T.c
    val sluzba = LocalTutor.current
    val scope = rememberCoroutineScope()
    val k = remember(ex) { CeleKontrola() }
    val kurz = remember(ex) { dev.hamper.tabula.data.courseOfRoute("gen:${ex.template}")?.id ?: if (ex.template.startsWith("dml")) "dml" else "la1" }
    val uloha = remember(ex) { lazy { ulohaCela(ex, kurz) } }
    val miesto: () -> MiestoAppky = { miesto(ex, emptyList(), null, null, kurz) }
    val store = LocalStore.current
    fun spusti(f: List<ByteArray>) { if (sluzba != null) k.spusti(sluzba, scope, { uloha.value }, f, store) { h -> if (!h.necitatelne) onScore(h.body.toDouble() / h.max.coerceAtLeast(1)) } }
    val h = k.hodnotenie
    val hotovo = h != null && !h.necitatelne
    CompositionLocalProvider(LocalHue provides c.gem, LocalTutorMiesto provides miesto) {
        OdfotCele(::spusti, hned = otvorFotak) { otvor ->
            StepFrame(
                frame.step, frame.total, frame.onClose, closeLabel = frame.closeLabel, unit = frame.unit,
                trailing = { ReportButton { frame.onReport(ex.template) } },
                footerTint = if (hotovo) (if (h!!.plne) c.goodTint else c.badTint) else null,
                footer = {
                    when {
                        hotovo -> ButtonRow {
                            Second("Odfotiť znova", otvor, icon = Res.drawable.ic_camera)
                            if (onNew != null) Cta("Ďalší príklad", { onNew(h!!.plne, k.opakovanie) }) else Cta(doneLabel, { onDone(h!!.plne, k.opakovanie) })
                        }
                        k.bezi -> Quiet("Zadať výsledky", onTyped, color = c.ink2)
                        else -> ButtonRow {
                            Second("Zadať výsledky", onTyped)
                            Cta(if (h != null || k.chyba != null) "Odfotiť znova" else "Odfotiť riešenie", otvor, icon = Res.drawable.ic_camera)
                        }
                    }
                },
            ) {
                Spacer(Modifier.height(2.dp))
                heading?.let { Text(it, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.lesson.text) }
                Label(ex.label + (if (solo) " · bez pomoci" else "") + " · ${uloha.value.body} b")
                Spacer(Modifier.height(6.dp))
                SourceCard(ex.src) {
                    KeepWhole { m -> Rich(ex.prompt, m, style = MaterialTheme.typography.bodyLarge, color = c.ink) }
                    // a type that asks some things only in its parts (the sets of an image): they belong to the paper too
                    val otazky = remember(ex) { if (dev.hamper.tabula.data.Rubriky.kurzu(kurz)?.typ(ex.template)?.otazky == true) otazkyCasti(ex, cestaPrikladu(ex)) else emptyList() }
                    for (q in otazky) { Spacer(Modifier.height(6.dp)); Rich("• $q", style = MaterialTheme.typography.bodyLarge, color = c.ink) }
                }
                Spacer(Modifier.height(14.dp))
                if (h == null && !k.bezi && k.chyba == null) {
                    Text("Vyrieš celý príklad na papier ako na písomke, potom ho odfoť.", style = MaterialTheme.typography.titleMedium, color = c.ink)
                    Spacer(Modifier.height(4.dp))
                    Text("Pytagoras odhadne body podľa rubriky a pri každom strhnutí povie prečo. Výsledky prepočíta appka.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                } else CeleStav(k) { spusti(k.fotky) }
                if (hotovo) {
                    Spacer(Modifier.height(18.dp))
                    Text("Riešenie, ako na papier", style = MaterialTheme.typography.titleMedium, color = c.ink)
                    Spacer(Modifier.height(8.dp))
                    remember(ex) { runCatching { ex.solution(cestaPrikladu(ex)) }.getOrNull() }?.let { SolutionView(it) }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

/** The right answers of an exercise part by part (its whole solution is computed from them). */
internal fun cestaPrikladu(ex: Exercise): List<Any> {
    val answers = ArrayList<Any>()
    for (build in ex.parts) {
        val a = runCatching { build(answers).answer }.getOrNull() ?: break
        when (a) {
            is dev.hamper.tabula.data.Answer.Choice -> answers.add(a.correct)
            is dev.hamper.tabula.data.Answer.Numbers -> answers.add(a.expected)
            is dev.hamper.tabula.data.Answer.Pick -> answers.add((0 until (1 shl a.options.size)).map { m -> (0 until a.options.size).filter { m shr it and 1 == 1 }.toSet() }.firstOrNull { it.size in a.count && a.ok(it) } ?: emptySet<Int>())
            is dev.hamper.tabula.data.Answer.Vectors -> answers.add(a.example)
            is dev.hamper.tabula.data.Answer.Paper -> answers.add(1)
        }
    }
    return answers
}

/**
 * The photo of a whole solution is offered for a problem type with its own rubric (data/Rubriky.kt); elsewhere the
 * parts are typed: without one a photo could keep full points with a wrong result the app cannot check.
 */
fun celeRiesenieV(kurz: String, typ: String): Boolean = dev.hamper.tabula.data.Rubriky.kurzu(kurz)?.typ(typ) != null

/**
 * A problem of a paper is graded by its own lines; its photo is offered where the course has rubrics and the problem's
 * type has one, or the problem has no result the app computes (a definition, a proof: the judge weighs them line by line).
 */
fun celeRiesenieV(kurz: String, p: dev.hamper.tabula.data.PaperProblem): Boolean {
    val r = dev.hamper.tabula.data.Rubriky.kurzu(kurz) ?: return false
    if (p.ex != null) return r.typ(p.ex.template) != null
    // without its generator the app checks no value: offered only where the problem has no result to compute (a proof,
    // a definition), never where a wrong result would keep full points
    val drill = p.drill ?: return true
    if (r.typ(drill) == null) return false
    return bezVysledku.getOrPut(drill) {
        val g = dev.hamper.tabula.data.genOf(drill)?.let { dev.hamper.tabula.data.Generators[it] } ?: return@getOrPut false
        runCatching { ulohaCela(g(kotlin.random.Random(0)), kurz).hladane.none { it.konecny } }.getOrDefault(false)
    }
}

private val bezVysledku = HashMap<String, Boolean>()

/**
 * Photos taken during a timed practice test, per paper and problem; graded after it is handed in. They are kept with
 * the run outside the process ([dev.hamper.tabula.state.Odkladisko]: files on Android, IndexedDB on the web), so a test
 * the system killed or a reloaded page comes back with them: "nacvik/<paper>/stav" holds the run's end on the wall
 * clock and whether it was handed in, "nacvik/<paper>/<n>/<i>" the pages of problem number n. One run at a time; it
 * goes when graded, left or started again, and a run [Drz] past its end is dropped at the next start.
 */
object FotkyNacviku {
    val fotky = mutableStateMapOf<String, List<ByteArray>>()
    /** Problems whose photo could not be kept outside memory (the browser's storage full or off): said under the photo. */
    val neulozene = mutableStateMapOf<String, Boolean>()
    /** The gradings after hand-in, outside any screen: back from a "Zopakovať" link they are there, not graded again. */
    internal val kontroly = HashMap<String, CeleKontrola>()
    /** Per paper, once the student went on: the points per checklist line of each problem graded from its photo. */
    val vysledky = mutableStateMapOf<String, Map<Int, List<Int>>>()
    internal val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Main)
    fun kluc(paper: String, k: Int) = "$paper:$k"
    fun pre(paper: String): Map<Int, List<ByteArray>> = fotky.filterKeys { it.startsWith("$paper:") }.mapKeys { it.key.substringAfterLast(':').toInt() }

    /** How long after its end a run that was never finished is still brought back. */
    const val Drz = 12 * 3_600_000L
    private const val Koren = "nacvik/"

    // writes in the order they were asked for (a retake right after a photo, a run left right after), off the screen
    private val zapisy = kotlinx.coroutines.channels.Channel<suspend () -> Unit>(kotlinx.coroutines.channels.Channel.UNLIMITED)
    private val pisar = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
    init { pisar.launch { for (z in zapisy) runCatching { z() } } }
    private fun zapis(z: suspend () -> Unit) { zapisy.trySend(z) }
    private val o get() = dev.hamper.tabula.state.Odkladisko.aktualne

    /** Everything asked so far is written (tests; a write that failed counts as done). */
    suspend fun zapisane() { val d = kotlinx.coroutines.CompletableDeferred<Unit>(); zapis { d.complete(Unit) }; d.await() }

    private suspend fun zmazVsetko(predpona: String) { for (k in o.kluce(predpona)) o.zmaz(k) }
    private suspend fun stav(paper: String, koniec: Long, odovzdany: Boolean) = o.zapis("$Koren$paper/stav", "$koniec ${if (odovzdany) 1 else 0}".encodeToByteArray())

    /** A run starts: [koniec] its end on the wall clock. Whatever an earlier run left goes. */
    fun zacni(paper: String, koniec: Long) {
        zabudni(paper)
        zapis { zmazVsetko(Koren); stav(paper, koniec, false) }
    }

    /** A photo of problem [k] of the running test: kept at once in memory, then outside the process. */
    fun uloz(paper: String, k: Int, f: List<ByteArray>) {
        val kl = kluc(paper, k)
        fotky[kl] = f
        neulozene.remove(kl)
        zapis {
            val ok = runCatching {
                val n = cislo(paper, k)
                zmazVsetko("$Koren$paper/$n/")
                f.forEachIndexed { i, b -> o.zapis("$Koren$paper/$n/$i", b) }
            }.isSuccess
            if (!ok) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { if (fotky[kl] === f) neulozene[kl] = true }
        }
    }

    /** Handed in: the photos wait for their grading (a restart opens it again); without photos nothing is kept. */
    fun odovzdaj(paper: String) {
        if (pre(paper).isEmpty()) { zabudni(paper); return }
        zapis {
            val s = o.citaj("$Koren$paper/stav")?.decodeToString()?.split(' ') ?: return@zapis
            stav(paper, s[0].toLong(), true)
        }
    }

    /** A run saved, left or started again: its photos and gradings go, here and outside the process. */
    fun zabudni(paper: String) {
        fotky.keys.filter { it.startsWith("$paper:") }.forEach { fotky.remove(it) }
        neulozene.keys.filter { it.startsWith("$paper:") }.forEach { neulozene.remove(it) }
        kontroly.keys.filter { it.startsWith("$paper:") }.forEach { kontroly.remove(it) }
        vysledky.remove(paper)
        zapis { zmazVsetko("$Koren$paper/") }
    }

    // on the disk a photo is under its problem's number, not its place: a problem unlocked by a lecture meanwhile moves
    // the others (paperById leaves out what was not lectured yet)
    private fun cislo(paper: String, k: Int) = paperById(paper).problems[k].n
    private fun existuje(paper: String) = dev.hamper.tabula.data.Courses.any { c -> c.papers.any { it.id == paper } || c.generatedById(paper) != null }

    /** The run kept outside the process: its paper, its end on the wall clock, handed in, the photos per problem (by place). */
    class Ulozeny(val paper: String, val koniec: Long, val odovzdany: Boolean, val fotky: Map<Int, List<ByteArray>>)

    /**
     * After a start: the run that was on, with its photos, put back in memory (photos already there stay); a run past
     * [Drz], of a paper the app no longer has, or broken, is dropped. Call on the screen's thread.
     */
    suspend fun obnov(teraz: Long = dev.hamper.tabula.compat.currentTimeMillis()): Ulozeny? {
        val d = kotlinx.coroutines.CompletableDeferred<Ulozeny?>()
        zapis {
            d.complete(runCatching {
                val kluce = o.kluce(Koren)
                val behy = kluce.filter { it.endsWith("/stav") }.mapNotNull { k ->
                    val paper = k.removePrefix(Koren).removeSuffix("/stav")
                    val s = o.citaj(k)?.decodeToString()?.split(' ')
                    val koniec = s?.getOrNull(0)?.toLongOrNull()
                    if (koniec == null || teraz > koniec + Drz || !existuje(paper)) { zmazVsetko("$Koren$paper/"); null }
                    else Triple(paper, koniec, s.getOrNull(1) == "1")
                }
                // pages without a run (a write cut short) go too
                for (k in kluce) if (behy.none { k.startsWith("$Koren${it.first}/") }) o.zmaz(k)
                val (paper, koniec, odovzdany) = behy.maxByOrNull { it.second } ?: return@runCatching null
                val strany = kluce.filter { it.startsWith("$Koren$paper/") && !it.endsWith("/stav") }.mapNotNull { k ->
                    val p = k.removePrefix("$Koren$paper/").split('/')
                    val kk = p.getOrNull(0)?.toIntOrNull(); val i = p.getOrNull(1)?.toIntOrNull()
                    if (kk == null || i == null) null else Triple(kk, i, k)
                }
                val miesto = paperById(paper).problems.withIndex().associate { (k, p) -> p.n to k }
                val f = strany.groupBy { it.first }.mapNotNull { (n, s) -> miesto[n]?.let { k -> k to s.sortedBy { it.second }.mapNotNull { o.citaj(it.third) } } }.toMap().filterValues { it.isNotEmpty() }
                Ulozeny(paper, koniec, odovzdany, f)
            }.getOrNull())
        }
        val u = d.await() ?: return null
        for ((k, f) in u.fotky) if (kluc(u.paper, k) !in fotky) fotky[kluc(u.paper, k)] = f
        return u
    }
}

/**
 * A problem of a paper written against the clock, then photographed (PaperProblemScreen): graded by the paper's own
 * lines; its points go where the self-check's went. [onSelf]: the part-by-part self-check instead.
 */
@Composable
fun NaCasZFotky(paper: dev.hamper.tabula.data.TestPaper, p: dev.hamper.tabula.data.PaperProblem, store: dev.hamper.tabula.state.Store, onReport: (String) -> Unit, onSelf: () -> Unit, onClose: () -> Unit) {
    val c = T.c
    val sluzba = LocalTutor.current
    val scope = rememberCoroutineScope()
    val k = remember(paper.id, p.n) { CeleKontrola() }
    val kurz = paperCourse(paper.id).id
    val nazov = "${paper.name}, príklad ${p.n}"
    val uloha = remember(paper.id, p.n) { lazy { ulohaCela(nazov, p, kurz) } }
    fun spusti(f: List<ByteArray>) { if (sluzba != null) k.spusti(sluzba, scope, { uloha.value }, f, store) }
    val h = k.hodnotenie
    val hotovo = h != null && !h.necitatelne
    fun zapis(h: HodnotenieCele) = store.record("paper:${paper.id}:${p.n}", h.plne, k.opakovanie,
        dev.hamper.tabula.state.Mistake("paper:${paper.id}:${p.n}", nazov, "Na papieri ${h.body} z ${h.max} b", "paper:${paper.id}:${p.n}", dev.hamper.tabula.compat.currentTimeMillis()),
        got = h.body.toDouble() / h.max.coerceAtLeast(1))
    // back keeps a graded paper (as "Hotovo"); before a verdict it goes to the self-check's start, the timer screen
    dev.hamper.tabula.compat.BackHandler { if (hotovo) { zapis(h!!); onClose() } else onSelf() }
    CompositionLocalProvider(LocalTutorMiesto provides { miesto(nazov, p.units.first(), kurz, p.text, p) }) {
        OdfotCele(::spusti, hned = true) { otvor ->
            StepFrame(0, 0, onClose, closeLabel = "Zavrieť príklad", trailing = { ReportButton { onReport("paper:${paper.id}:${p.n}") } },
                footerTint = if (hotovo) (if (h!!.plne) c.goodTint else c.badTint) else null,
                footer = {
                    when {
                        hotovo -> ButtonRow {
                            Second("Odfotiť znova", otvor, icon = Res.drawable.ic_camera)
                            Cta("Hotovo", { zapis(h!!); onClose() })
                        }
                        k.bezi -> Quiet("Skontrolovať sám", onSelf, color = c.ink2)
                        else -> ButtonRow {
                            Second("Skontrolovať sám", onSelf)
                            Cta(if (h != null || k.chyba != null) "Odfotiť znova" else "Odfotiť riešenie", otvor, icon = Res.drawable.ic_camera)
                        }
                    }
                }) {
                Spacer(Modifier.height(2.dp))
                Label("$nazov, ${p.pts} b")
                Spacer(Modifier.height(8.dp))
                SourceCard(null) { Rich(p.text.replace("¦", ""), style = MaterialTheme.typography.bodyLarge, color = c.ink) }
                Spacer(Modifier.height(14.dp))
                if (h == null && !k.bezi && k.chyba == null) Text("Odfoť celý papier s týmto príkladom.", style = MaterialTheme.typography.titleMedium, color = c.ink)
                else CeleStav(k) { spusti(k.fotky) }
                if (hotovo) p.solution?.let { sol ->
                    Spacer(Modifier.height(18.dp))
                    Text("Vzorové riešenie", style = MaterialTheme.typography.titleMedium, color = c.ink)
                    Spacer(Modifier.height(8.dp))
                    SolutionView(sol)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

/** During a timed test: under a problem, its photo for later (the test is not interrupted by grading). */
@Composable
fun FotkaNaCas(paper: String, k: Int) {
    LocalTutor.current ?: return
    if (!celeRiesenieV(paperCourse(paper).id, paperById(paper).problems[k])) return
    val c = T.c
    val kluc = FotkyNacviku.kluc(paper, k)
    val f = FotkyNacviku.fotky[kluc]
    OdfotCele({ FotkyNacviku.uloz(paper, k, it) }) { otvor ->
        if (f == null) Second("Odfotiť riešenie tohto príkladu", otvor, icon = Res.drawable.ic_camera)
        else Column(Modifier.fillMaxWidth().panel(16.dp).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Odfotené. Pytagoras to obodová po odovzdaní.", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.ink)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { f.take(3).forEachIndexed { i, b -> Nahlad(b, i, 40) } }
            }
            if (FotkyNacviku.neulozene[kluc] == true) Text("Fotku sa nepodarilo uložiť: kým test neodovzdáš, nezatváraj appku ani stránku.", style = MaterialTheme.typography.bodySmall, color = c.badInk)
            Quiet("Odfotiť znova", otvor, icon = Res.drawable.ic_camera)
        }
        Spacer(Modifier.height(12.dp))
    }
}

/**
 * After a timed test: every photographed problem graded at once, one under the other as a marked paper; then the
 * ones without a photo (or whose photo could not be graded) go to the usual self-check. [onHotovo] gets, per problem
 * graded from its photo, the points of each line of its checklist.
 */
@Composable
fun NacvikZFotiek(paper: dev.hamper.tabula.data.TestPaper, fotky: Map<Int, List<ByteArray>>, onLeave: () -> Unit, onHotovo: (Map<Int, List<Int>>) -> Unit) {
    val c = T.c
    val sluzba = LocalTutor.current
    val store = LocalStore.current
    val kurz = paperCourse(paper.id).id
    val kontroly = remember(paper.id) { fotky.keys.sorted().associateWith { k -> FotkyNacviku.kontroly.getOrPut(FotkyNacviku.kluc(paper.id, k)) { CeleKontrola() } } }
    val ulohy = remember(paper.id) { kontroly.keys.associateWith { k -> lazy { ulohaCela("${paper.name}, príklad ${paper.problems[k].n}", paper.problems[k], kurz) } } }
    fun spusti(k: Int) { if (sluzba != null) kontroly[k]!!.spusti(sluzba, FotkyNacviku.scope, { ulohy[k]!!.value }, fotky[k]!!, store, pisomka = true) }
    // only what was never graded: a screen shown again finds its verdicts
    LaunchedEffect(paper.id) { kontroly.forEach { (k, kk) -> if (kk.hodnotenie == null && kk.chyba == null && !kk.bezi) spusti(k) } }
    val bezi = kontroly.values.any { it.bezi }
    val ostatne = paper.problems.indices.count { k -> kontroly[k]?.hodnotenie?.necitatelne != false }
    dev.hamper.tabula.compat.BackHandler(onBack = onLeave)
    StepFrame(0, 0, onLeave, closeLabel = "Späť", footer = {
        Cta(if (bezi) "Hodnotí sa…" else if (ostatne > 0) "Ďalej: ostatné skontroluješ sám" else "Pozrieť výsledok", {
            onHotovo(kontroly.filterValues { it.hodnotenie?.necitatelne == false }.mapValues { (_, v) -> v.hodnotenie!!.riadky.map { it.ziskane } })
        }, enabled = !bezi)
    }) {
        Spacer(Modifier.height(2.dp))
        Label("${paper.name}, odfotené príklady")
        for ((k, kk) in kontroly) {
            val p = paper.problems[k]
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Príklad ${p.n}", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = c.ink)
                kk.hodnotenie?.takeIf { !it.necitatelne }?.let { Text("${it.body} z ${it.max} b", style = MaterialTheme.typography.titleMedium, color = c.ink2) }
            }
            Spacer(Modifier.height(8.dp))
            CeleStav(kk) { spusti(k) }
        }
        Spacer(Modifier.height(12.dp))
    }
}
