package dev.hamper.tabula.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.stateDescription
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
 * typing the parts one by one stays as the second. The verdict is the student's own photo, marked (2. 12.: "viac
 * AI-native"; screens/VerdiktNaFotke.kt): the points and Pytagoras's sentence on this paper, the photos with a pin where
 * points went (a tap opens that deduction: why, the rule's source, a question to Pytagoras), the points line by line
 * with a sentence only where points went, what the app recomputed; what Pytagoras read stays folded. While grading,
 * the photo is on screen and the deductions land on it as the grader writes them.
 */

/** One whole-solution check: the photos, what it is doing, its verdict or error; kept by the screen that shows it. */
class CeleKontrola {
    var fotky by mutableStateOf<List<ByteArray>>(emptyList())
    var stav by mutableStateOf<String?>(null)
    var hodnotenie by mutableStateOf<HodnotenieCele?>(null)
    /** The verdict as it is found, while the check runs (the deductions so far, then the points, the summary coming). */
    var priebezne by mutableStateOf<HodnotenieCele?>(null)
    var chyba by mutableStateOf<TutorChyba?>(null)
    /** Per deduction of the verdict: how many papers had it, this one included. */
    var opakovane by mutableStateOf<Map<String, Int>>(emptyMap())
    /** The check failed on the sign-in: the next sign-in runs it again with the same photos. */
    var poPrihlaseni = false
    /** A verdict was shown already (with the solution under it): a new photo is a retake, counted as with help. */
    var opakovanie by mutableStateOf(false)
    private var spocitane = false
    private var job: Job? = null
    /** Who records the verdict: called with it once it is there, and again when the student takes a deduction back. */
    private var poHodnoteni: (HodnotenieCele) -> Unit = {}
    val bezi: Boolean get() = stav != null

    /** "Zle prečítané" on a deduction, or back: the verdict and what it recorded follow at once. */
    fun prepni(s: StrhNaPapieri) {
        val h = hodnotenie?.takeIf { !bezi && !it.necitatelne } ?: return
        val n = h.prepni(s)
        if (n === h) return
        hodnotenie = n
        poHodnoteni(n)
    }

    /** [pisomka]: graded after a timed test is handed in (its own setting, [Nastavenie.pisomka]). */
    fun spusti(sluzba: TutorSluzba, scope: CoroutineScope, uloha: () -> UlohaCela, f: List<ByteArray>, store: dev.hamper.tabula.state.Store?, pisomka: Boolean = false, onHotovo: (HodnotenieCele) -> Unit = {}) {
        job?.cancel()
        if (hodnotenie?.necitatelne == false) opakovanie = true
        poHodnoteni = onHotovo
        fotky = f; hodnotenie = null; priebezne = null; chyba = null; stav = "Čítam papier"; poPrihlaseni = false
        job = scope.launch {
            try {
                val k = sluzba.klient() ?: throw TutorChyba(TutorChyba.Druh.ODPOJENE, "not_signed_in", "Nie si pripojený k ChatGPT")
                val n = Nastavenie.z(sluzba.modely()) ?: throw TutorChyba(TutorChyba.Druh.NEPODPOROVANE, "no_model", "Účet neponúka žiadny model, ktorý Pytagoras pozná")
                val u = uloha()
                sluzba.drz("Pytagoras hodnotí papier…")
                try {
                    val h = ohodnotCele(k, n, if (pisomka) n.pisomka else n.cele, u, f, onStav = { stav = it }, onPriebeh = { priebezne = it }, onFotky = { fotky = it })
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
            } finally { stav = null; priebezne = null }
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
    // the offline stand-in has no camera to show: its page comes at once, without a window (on the web a window would
    // also stop the page's accessibility tree, which the browser check reads)
    if (sluzba is UkazkovyTutor) {
        val scope = rememberCoroutineScope()
        val daj = { scope.launch { onFotky(sluzba.fotkyCele()) }; Unit }
        LaunchedEffect(Unit) { if (hned) daj() }
        content(daj)
        return
    }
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
 * The check in a screen: the photo at once, the verdict on it as it is found, or an error with its way on; a sign-in
 * that ran out comes back to the same photos. [znova] runs the check again with the same photos; [otvorFotak] takes
 * another photo (null where the screen has no camera, the timed test's grading).
 */
@Composable
fun CeleStav(k: CeleKontrola, otvorFotak: (() -> Unit)? = null, znova: () -> Unit) {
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
        e != null && sluzba != null && !k.bezi -> ChybaRiadok(e, znova, { suhlas -> k.poPrihlaseni = true; sluzba.pripoj(suhlas); prihlasit = true }, sluzba)
        h != null && h.necitatelne && !k.bezi -> Column {
            Column(Modifier.fillMaxWidth().panel(16.dp).padding(14.dp)) {
                Text(if (h.prepis.ineZadanie) "Na fotke nevidím riešenie tohto príkladu." else "Fotku sa nedá prečítať.", style = MaterialTheme.typography.titleMedium, color = c.ink)
                Spacer(Modifier.height(4.dp))
                Text("Nič sa nezapočítalo. Odfoť papier zblízka a ostro, nech vyplní celú fotku.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
            }
            for ((i, f) in k.fotky.withIndex()) { Spacer(Modifier.height(10.dp)); FotkaSoZnackami(f, i, k.fotky.size, emptyList(), emptyList()) {} }
        }
        // one place from the first state to the verdict: the photos stay, the marks and the points come onto them
        // no retake while a check runs: it would start a second one over the first
        k.bezi || h != null -> VerdiktNaPapieri(if (k.bezi) k.priebezne else h, k.fotky, k.stav.takeIf { k.bezi }, k.opakovane, otvorFotak.takeIf { !k.bezi }, onPrepni = if (k.bezi) null else k::prepni)
    }
}

/** "−2" */
private fun minus(b: Int) = "−$b"

/** Under a deduction that costs nothing (Strh.poznamka): graders leave it be, the lecturers still ask for the form. */
private const val PoznamkaBezBodov = "Na písomke sa za to body zvyčajne nestrhávajú, ale píš to správne."
/** Under a flaw of form that already cost points on an earlier line (StrhNaPapieri.opakuje). */
private const val UzStrhnute = "Tá istá chyba zápisu už je strhnutá vyššie, druhýkrát body nestojí."

/**
 * The paper marked: the points and Pytagoras's sentence about this paper, the photos with a mark where points went, the
 * points of each scoring line with what was taken (a tap opens it: why, the rule's source, a question to Pytagoras), what
 * the app recomputed, and on demand what Pytagoras read. [h] null or still being found while [stav] says what runs.
 */
@Composable
fun VerdiktNaPapieri(h: HodnotenieCele?, fotky: List<ByteArray>, stav: String?, opakovane: Map<String, Int>, otvorFotak: (() -> Unit)? = null, onPrepni: ((StrhNaPapieri) -> Unit)? = null) {
    val c = T.c
    val still = calm()
    var otvorena by remember { mutableStateOf<StrhNaPapieri?>(null) }
    var opytaj by remember { mutableStateOf<StrhNaPapieri?>(null) }
    val (znacky, fajky) = remember(h, fotky.size) { h?.let { znackyHodnotenia(it, fotky.size) } ?: (emptyList<Znacka>() to emptyList()) }
    val necitane = remember(h, fotky.size) { h?.let { necitaneOblasti(it, fotky.size) }.orEmpty() }
    val cislo: (StrhNaPapieri) -> Int? = { s -> znacky.firstOrNull { it.strh == s }?.cislo }
    val body = h != null && h.faza != Faza.STRHY
    // the summary is written word by word when it streams in now; a verdict opened later is all there
    val zivo = remember { h == null || h.faza != Faza.HOTOVO }
    Column(Modifier.fillMaxWidth().then(if (still) Modifier else Modifier.animateContentSize(androidx.compose.animation.core.tween(220)))) {
        if (!body) Cakanie(stav ?: "Hodnotím ako opravujúci", Modifier.padding(bottom = 10.dp))
        else {
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.semantics(mergeDescendants = true) { heading() }) {
                // points of a paper partly unread are not its result yet: never the green of a full score
                Text("${h!!.body}", style = MaterialTheme.typography.displaySmall, color = if (h.castNeprecitana) c.ink2 else if (h.plne) c.lesson.text else c.ink)
                Spacer(Modifier.width(8.dp))
                Text("z ${h.max} b", style = MaterialTheme.typography.titleLarge, color = c.ink2, modifier = Modifier.padding(bottom = 6.dp))
            }
            // said at the number itself (4. 12., both real papers: "6 z 10" read as the result though part was not read)
            if (h.castNeprecitana) Text("Zatiaľ len z prečítanej časti papiera", style = MaterialTheme.typography.titleSmall, color = c.ink2)
            val zobraz = plynulo(h!!.zhrnutie, zivo, h.faza == Faza.HOTOVO)
            // Pytagoras's summary speaks of what cost the points: once the student took one back it may speak of that
            // one, so it gives way to the line saying so (the deductions that stand are each listed below)
            if (zobraz.isNotBlank() && h.vratene == 0) {
                Spacer(Modifier.height(2.dp))
                CompositionLocalProvider(LocalNabehSlov provides (zivo && !still)) { Rich(vysaditelne(zobraz), style = MaterialTheme.typography.bodyLarge, color = c.ink) }
            }
            if (h.vratene > 0) Text("Z toho ${pocet(h.vratene, "bod", "body", "bodov")} si vrátil: zle prečítané.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
            if (h.castNeprecitana) Neprecitane(h, otvorFotak)
            Spacer(Modifier.height(14.dp))
        }
        for ((i, f) in fotky.withIndex()) {
            if (i > 0) Spacer(Modifier.height(10.dp))
            FotkaSoZnackami(f, i, fotky.size, znacky, fajky, necitane) { otvorena = it.strh }
        }
        // a deduction without a number in the list: said once why it has no place on the photo
        if (body && fotky.isNotEmpty() && h!!.strhy.any { cislo(it) == null }) {
            Spacer(Modifier.height(6.dp))
            Text("Strhnutie bez čísla nie je na fotke: niečo chýba, alebo nie je isté, kde presne je.", style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        if (body) {
            Spacer(Modifier.height(16.dp))
            BodyPoRiadkoch(h!!, cislo, opakovane) { otvorena = it }
            AppkaPrepocitala(h)
            Spacer(Modifier.height(12.dp))
            CoPrecital(h, cislo, otvorFotak)
            Spacer(Modifier.height(10.dp))
            Text("Body odhadol Pytagoras podľa rubriky cez tvoj ChatGPT a môže sa mýliť. Písomka dáva jedno číslo za celý príklad.",
                style = MaterialTheme.typography.bodySmall, color = c.ink3)
        }
    }
    otvorena?.let { s0 ->
        // the deduction as the verdict has it now (taken back or not)
        val s = h?.riadky?.flatMap { it.strhy }?.firstOrNull { it.strh.id == s0.strh.id && it.kde == s0.kde && it.preco == s0.preco } ?: s0
        if (h != null) StrhDetail(h, s, cislo(s), opakovane[s.strh.id] ?: 0, onOpytaj = { otvorena = null; opytaj = s }, onPrepni = onPrepni?.takeIf { !s.strh.poznamka && (s.zrusil || h.zrusitelny(s)) }?.let { f -> { f(s) } }) { otvorena = null }
    }
    opytaj?.let { s -> if (h != null) TutorPanelDialog({ miestoStrhu(h, s) }, onZavri = { opytaj = null }) }
}

/**
 * Part of the paper was not read (3. 12., the first real photo: "Časť papiera sa nedala prečítať" in small print under a
 * score that looked final): said where the student looks next, with the one thing that helps and the retake itself.
 */
@Composable
private fun Neprecitane(h: HodnotenieCele, otvorFotak: (() -> Unit)?) {
    val c = T.c
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().panel(radius = 14.dp, fill = c.card).padding(14.dp)) {
        Text("Časť papiera Pytagoras neprečítal", style = MaterialTheme.typography.titleSmall, color = c.ink)
        Spacer(Modifier.height(2.dp))
        Text((if (h.necitaneRiadky.isNotEmpty()) "Na fotke je označená otáznikom. " else "") + "Odfoť papier bližšie, nech vyplní celú fotku.",
            style = MaterialTheme.typography.bodyMedium, color = c.ink2)
        if (otvorFotak != null) { Spacer(Modifier.height(10.dp)); Second("Odfotiť znova", otvorFotak, icon = Res.drawable.ic_camera) }
    }
}

/** The points of each scoring line in one list; under a line that lost points, each deduction (a tap opens it). */
@Composable
private fun BodyPoRiadkoch(h: HodnotenieCele, cislo: (StrhNaPapieri) -> Int?, opakovane: Map<String, Int>, onStrh: (StrhNaPapieri) -> Unit) {
    val c = T.c
    h.riadky.forEachIndexed { i, r ->
        if (i > 0) Box(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(1.dp).background(c.line))
        Row(verticalAlignment = Alignment.Top) {
            Rich(r.riadok.text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.ink)
            Spacer(Modifier.width(10.dp))
            Text("${r.ziskane}/${r.riadok.body}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (r.ziskane == r.riadok.body) c.lesson.text else if (r.strhy.all { h.neprecitane(it) }) c.ink2 else c.badInk, softWrap = false)
        }
        for (s in r.strhy) {
            val neprecitane = h.neprecitane(s)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button) { onStrh(s) }.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                CisloZnacky(cislo(s), Modifier.padding(top = 1.dp), neprecitane)
                Spacer(Modifier.width(6.dp))
                // taken back by the student: its points shown as his again, the rest of the deduction quiet; a remark or a
                // deduction that cost nothing (the line's floor, a flaw of form already charged) shows 0
                val nula = s.strh.poznamka || s.body == 0
                Text(when { s.zrusil -> "+${s.body}"; nula -> "0"; else -> minus(s.body) }, style = MaterialTheme.typography.titleSmall,
                    color = when { s.zrusil -> c.ink2; nula -> c.ink3; neprecitane -> c.ink2; else -> c.badInk }, softWrap = false, modifier = Modifier.widthIn(min = 24.dp))
                Spacer(Modifier.width(4.dp))
                if (s.zrusil) Column(Modifier.weight(1f)) {
                    Rich(s.strh.co, style = MaterialTheme.typography.bodyMedium.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough), color = c.ink2)
                    Text("Zle prečítané, vrátil si to ty.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                } else Column(Modifier.weight(1f)) {
                    Rich(s.strh.co, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = c.ink)
                    if (neprecitane) Text(if (s.kde.isEmpty()) "Možno je to v časti, ktorú Pytagoras neprečítal." else "Stojí na neprečítanom mieste, nemusí to byť chyba.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = c.ink2)
                    if (s.preco.isNotBlank()) Rich(vysaditelne(s.preco), style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                    if (s.strh.poznamka) Text(PoznamkaBezBodov, style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                    else if (s.opakuje) Text(UzStrhnute, style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                    opravaAppky(h, s)?.let { Rich(it, style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
                    val n = opakovane[s.strh.id] ?: 0
                    if (n >= 2) Text(opakovaneSlovom(n) + " to isté.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                }
                Icon24(Res.drawable.ic_chevron, tint = c.ink3, modifier = Modifier.padding(top = 2.dp).size(18.dp))
            }
        }
    }
}

/** A deduction on a line where the app found a wrong value: the value it computed (unless the deduction says it already). */
private fun opravaAppky(h: HodnotenieCele, s: StrhNaPapieri): String? {
    if (s.appka) return null
    val zle = h.kontrola.hodnoty.filter { it.ok == false && it.riadok != null && it.riadok in s.kde }
    if (zle.isEmpty()) return null
    return "Appka vypočítala " + zle.joinToString(", ") { h.uloha.hladane[it.h].spravne } + "."
}

/** What the app recomputed itself, in a line or two: each result it found (right, or what it should be), the arithmetic, a GEM. */
@Composable
private fun AppkaPrepocitala(h: HodnotenieCele) {
    val c = T.c
    val najdene = h.kontrola.hodnoty.filter { it.ok != null }
    if (najdene.isEmpty() && h.kontrola.pocty.isEmpty() && h.kontrola.gem.isEmpty()) return
    Spacer(Modifier.height(18.dp))
    Label("Appka prepočítala")
    Spacer(Modifier.height(4.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (k in najdene) {
            val q = h.uloha.hladane[k.h]
            // a conclusion ("Áno") says what it answers; a value carries its own name
            val co = if (q.moznosti != null && !q.vyber) "${q.otazka.removeSuffix(":")} ${q.spravne}" else q.spravne
            Row(verticalAlignment = Alignment.Top) {
                Icon24(if (k.ok == true) Res.drawable.ic_check else Res.drawable.ic_x, tint = if (k.ok == true) c.good else c.badInk, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                Spacer(Modifier.width(4.dp))
                Rich(if (k.ok == true) co else "$co, na papieri „${k.napisane}“", style = MaterialTheme.typography.bodyMedium, color = if (k.ok == true) c.ink else c.badInk)
            }
        }
    }
    val zle = h.kontrola.zlePocty
    if (h.kontrola.pocty.isNotEmpty()) {
        Spacer(Modifier.height(4.dp))
        // an error carried on makes the next lines wrong too: the first ones say it, the rest on a tap
        var vsetky by remember { mutableStateOf(false) }
        val ukaz = if (vsetky || zle.size <= 4) zle else zle.take(3)
        Text(pocet(h.kontrola.pocty.size, "výpočet", "výpočty", "výpočtov") + " z papiera: " + if (zle.isEmpty()) "všetky sedia." else "${zle.size} nesedí: " + ukaz.joinToString("; ") { it.zapis } + if (ukaz.size < zle.size) ";" else "",
            style = MaterialTheme.typography.bodyMedium, color = if (zle.isEmpty()) c.ink2 else c.badInk)
        if (ukaz.size < zle.size) Quiet("a ďalšie ${zle.size - ukaz.size}", { vsetky = true })
    }
    for (g in h.kontrola.gem) {
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Top) {
            Icon24(if (g.ok) Res.drawable.ic_check else Res.drawable.ic_x, tint = if (g.ok) c.good else c.badInk, modifier = Modifier.size(18.dp).padding(top = 2.dp))
            Spacer(Modifier.width(4.dp))
            Rich(vysaditelne(g.veta), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = if (g.ok) c.ink2 else c.badInk)
        }
    }
}

/**
 * What Pytagoras read, on demand: where a misreading shows (the app's recomputation stands on it) and where a retake
 * belongs. A line with a mark carries the mark's number.
 */
@Composable
private fun CoPrecital(h: HodnotenieCele, cislo: (StrhNaPapieri) -> Int?, otvorFotak: (() -> Unit)?) {
    val c = T.c
    var otvorene by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button) { otvorene = !otvorene }
        .semantics { stateDescription = if (otvorene) "rozbalené" else "zbalené" }, verticalAlignment = Alignment.CenterVertically) {
        Text("Čo Pytagoras prečítal", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = c.lesson.text)
        Icon24(Res.drawable.ic_chevron, tint = c.lesson.text, modifier = Modifier.size(18.dp).rotate(if (otvorene) -90f else 90f))
    }
    if (!otvorene) return
    val podla = h.strhy.flatMap { s -> s.kde.map { it to s } }.groupBy({ it.first }, { it.second })
    Column(Modifier.fillMaxWidth().panel(radius = 14.dp, fill = c.card).padding(12.dp)) {
        for ((i, r) in h.prepis.riadky.withIndex()) {
            val cisla = podla[i + 1].orEmpty().mapNotNull(cislo).distinct()
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.width(26.dp)) { cisla.firstOrNull()?.let { CisloZnacky(it) } }
                Rich(vysaditelne(r), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = c.ink)
            }
        }
        if (h.prepis.nejasne.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Rich(vysaditelne("Neisté: " + h.prepis.nejasne.joinToString("; ")), style = MaterialTheme.typography.bodySmall, color = c.ink2)
        }
        if (otvorFotak != null) {
            Spacer(Modifier.height(4.dp))
            Quiet("Prečítal niečo zle? Odfotiť znova", otvorFotak, color = c.lesson.text, icon = Res.drawable.ic_camera)
        }
    }
}

/** One deduction, opened from its mark or its line: points, what, why, what was read there, the rule's source, a question. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun StrhDetail(h: HodnotenieCele, s: StrhNaPapieri, cislo: Int?, kolkyKrat: Int, onOpytaj: () -> Unit, onPrepni: (() -> Unit)? = null, onZavri: () -> Unit) {
    val c = T.c
    androidx.compose.material3.ModalBottomSheet(onZavri, sheetState = androidx.compose.material3.rememberModalBottomSheetState(true), containerColor = c.card, contentColor = c.ink, sheetMaxWidth = AppWidth) {
        StrhDetailObsah(h, s, cislo, kolkyKrat, onOpytaj, onPrepni, Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding())
    }
}

/** What [StrhDetail] shows (also for a screenshot, which has no sheet). */
@Composable
fun StrhDetailObsah(h: HodnotenieCele, s: StrhNaPapieri, cislo: Int?, kolkyKrat: Int, onOpytaj: () -> Unit, onPrepni: (() -> Unit)?, modifier: Modifier = Modifier) {
    val c = T.c
    var zdroj by remember { mutableStateOf(false) }
    run {
        Column(modifier) {
            Row(verticalAlignment = Alignment.Top) {
                if (cislo != null) { CisloZnacky(cislo, Modifier.padding(top = 3.dp)); Spacer(Modifier.width(8.dp)) }
                Rich(s.strh.co, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = c.ink)
                Spacer(Modifier.width(10.dp))
                val nula = s.strh.poznamka || s.body == 0
                Text(when { s.zrusil -> "+${s.body} b"; nula -> "0 b"; else -> "${minus(s.body)} b" }, style = MaterialTheme.typography.titleMedium, color = if (s.zrusil || nula) c.ink2 else c.badInk, softWrap = false)
            }
            // a remark costs nothing: nothing to take back
            if (s.strh.poznamka) { Spacer(Modifier.height(4.dp)); Text(PoznamkaBezBodov, style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
            else if (s.opakuje) { Spacer(Modifier.height(4.dp)); Text(UzStrhnute, style = MaterialTheme.typography.bodyMedium, color = c.ink2) }
            // "it is on my paper, it was misread": one tap gives the points back as the student's own correction; what
            // the app recomputed itself is not his to take back (a retake or the typed value is)
            else if (onPrepni != null) {
                Spacer(Modifier.height(8.dp))
                if (s.zrusil) {
                    Text("Vrátil si to: na papieri to máš, Pytagoras zle prečítal.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
                    Quiet("Strhnúť znova", onPrepni, color = c.lesson.text)
                } else Second("Na papieri to mám, zle prečítané", onPrepni)
            } else if (!s.zrusil && !h.zrusitelny(s)) {
                Spacer(Modifier.height(6.dp))
                Text("Toto prepočítala appka. Ak je na papieri iné číslo, odfoť znova.", style = MaterialTheme.typography.bodySmall, color = c.ink2)
            }
            if (s.preco.isNotBlank()) { Spacer(Modifier.height(6.dp)); Rich(vysaditelne(s.preco), style = MaterialTheme.typography.bodyLarge, color = c.ink) }
            opravaAppky(h, s)?.let { Spacer(Modifier.height(4.dp)); Rich(it, style = MaterialTheme.typography.bodyLarge, color = c.ink) }
            if (kolkyKrat >= 2) Text(opakovaneSlovom(kolkyKrat) + " to isté.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
            // what was read at that place: the student sees whether Pytagoras read it right (and where a mark could not be drawn)
            val citane = s.kde.mapNotNull { h.prepis.riadky.getOrNull(it - 1) }
            if (citane.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(c.sand).padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Label(if (cislo == null) "Na papieri, Pytagoras prečítal" else "Pytagoras tam prečítal")
                    for (r in citane) Rich(vysaditelne(r), style = MaterialTheme.typography.bodyMedium, color = c.ink)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val z = s.strh.zdroje.firstOrNull { it.citat != null && it.zdroj.rec != null } ?: s.strh.zdroje.firstOrNull()
                if (z != null && !s.appka) Text(if (zdroj) "Skryť pravidlo" else "Odkiaľ je pravidlo", Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { zdroj = !zdroj }.wrapContentHeight(Alignment.CenterVertically).padding(end = 16.dp),
                    style = MaterialTheme.typography.labelLarge, color = c.lesson.text)
                if (LocalTutor.current != null) Text("Spýtať sa Pytagora", Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onOpytaj).wrapContentHeight(Alignment.CenterVertically),
                    style = MaterialTheme.typography.labelLarge, color = c.lesson.text)
            }
            // a remark shows what a grader really did next to the lecturer's word
            val ukazane = if (s.strh.poznamka) listOfNotNull(s.strh.zdroje.firstOrNull { it.citat != null }, s.strh.zdroje.firstOrNull { it.opravene != null }) else s.strh.zdroje.take(2)
            if (zdroj) for (z in ukazane) {
                Column(Modifier.padding(bottom = 6.dp)) {
                    z.citat?.let { Text("„$it“", style = MaterialTheme.typography.bodyMedium, color = c.ink) }
                    z.opravene?.let { Rich(it, style = MaterialTheme.typography.bodyMedium, color = c.ink) }
                    Text(z.kde, style = MaterialTheme.typography.labelSmall, color = c.ink2)
                }
            }
        }
    }
}

/** What Pytagoras knows when asked about one deduction: the task, the paper, the whole verdict, this deduction. */
fun miestoStrhu(h: HodnotenieCele, s: StrhNaPapieri): MiestoAppky = MiestoAppky(
    h.uloha.nazov, h.uloha.kurz,
    buildString {
        appendLine("Celé riešenie príkladu na papieri, odfotené a ohodnotené ako na písomke. Študent vidí svoju fotku so značkami, nie čísla riadkov: miesto na papieri pomenuj citátom z neho.")
        appendLine("Zadanie: ${h.uloha.zadanie}")
        appendLine("Papier študenta (prepis, riadky od 1):"); h.prepis.riadky.forEachIndexed { i, r -> appendLine("  ${i + 1}: $r") }
        appendLine("Hodnotenie (${h.body} z ${h.max} b):")
        h.riadky.forEach { r -> appendLine("- ${r.riadok.text}: ${r.ziskane}/${r.riadok.body} b" + r.strhy.joinToString("") { x -> (if (x.strh.poznamka) "; poznámka bez bodov: " else "; strhnuté ${x.body} b: ") + x.strh.co + (if (x.kde.isNotEmpty()) " (riadok ${x.kde.joinToString(", ")})" else "") + ". ${x.preco}" }) }
        appendLine("Prečo sa za to strháva (zdroje): " + s.strh.zdroje.joinToString("; ") { z -> z.kde + (z.citat?.let { " „$it“" } ?: "") + (z.opravene?.let { " (opravená písomka: $it)" } ?: "") })
        appendLine("VZOROVÉ RIEŠENIE (neprezrádzaj ho celé, kým oň študent nepožiada):"); append(h.uloha.vzor)
    },
    odpoved = (if (s.strh.poznamka) "Pytagoras pripomína, bez strhnutia bodov: " else "Pytagoras strhol ${s.body} b: ") + s.strh.co + (s.kde.firstOrNull()?.let { h.prepis.riadky.getOrNull(it - 1) }?.let { " (pri „$it“)" } ?: "") + ". ${s.preco}",
    route = "cele",
)

/** "Druhýkrát", "Tretíkrát", "Už 5-krát" */
private fun opakovaneSlovom(n: Int) = when (n) { 2 -> "Druhýkrát"; 3 -> "Tretíkrát"; 4 -> "Štvrtýkrát"; else -> "Už $n-krát" }

/**
 * A generated problem, whole on paper: the task, then "Odfotiť riešenie"; "Zadať výsledky" goes to the parts one by
 * one ([onTyped]). The verdict's points go where the typed answers' did: [onScore] the share, [onDone]/[onNew] right
 * when every point is there, never aided.
 */
@Composable
fun CelyPriklad(
    ex: Exercise, solo: Boolean, frame: Frame, doneLabel: String, onNew: ((ok: Boolean, aided: Boolean) -> Unit)?, heading: String?,
    onScore: (Double?) -> Unit, onTyped: () -> Unit, otvorFotak: Boolean = false, odpoved: JednaOdpoved? = null, onDone: (ok: Boolean, aided: Boolean) -> Unit,
) {
    val c = T.c
    val sluzba = LocalTutor.current
    val scope = rememberCoroutineScope()
    val k = remember(ex) { CeleKontrola() }
    val kurz = remember(ex) { dev.hamper.tabula.data.courseOfRoute("gen:${ex.template}")?.id ?: if (ex.template.startsWith("dml")) "dml" else "la1" }
    val uloha = remember(ex) { lazy { ulohaCela(ex, kurz) } }
    val miesto: () -> MiestoAppky = { miesto(ex, emptyList(), null, null, kurz) }
    val store = LocalStore.current
    // the verdict is the problem's answer at once, and again after a deduction taken back (screens/Steps.kt, JednaOdpoved)
    fun spusti(f: List<ByteArray>) { if (sluzba != null) { val retake = k.hodnotenie?.necitatelne == false || k.opakovanie; k.spusti(sluzba, scope, { uloha.value }, f, store) { h -> if (!h.necitatelne) { onScore(h.body.toDouble() / h.max.coerceAtLeast(1)); odpoved?.zapis(h, retake) } } } }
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
                } else CeleStav(k, otvor) { spusti(k.fotky) }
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
fun NaCasZFotky(paper: dev.hamper.tabula.data.TestPaper, p: dev.hamper.tabula.data.PaperProblem, store: dev.hamper.tabula.state.Store, odpoved: JednaOdpoved, onReport: (String) -> Unit, onSelf: () -> Unit, onClose: () -> Unit) {
    val c = T.c
    val sluzba = LocalTutor.current
    val scope = rememberCoroutineScope()
    val k = remember(paper.id, p.n) { CeleKontrola() }
    val kurz = paperCourse(paper.id).id
    val nazov = "${paper.name}, príklad ${p.n}"
    val uloha = remember(paper.id, p.n) { lazy { ulohaCela(nazov, p, kurz) } }
    // the problem's one answer ([odpoved], shared with its self-check): recorded with its verdict and said again after a
    // deduction taken back
    val chyba = { k.hodnotenie?.let { h -> dev.hamper.tabula.state.Mistake("paper:${paper.id}:${p.n}", nazov, "Na papieri ${h.body} z ${h.max} b", "paper:${paper.id}:${p.n}", dev.hamper.tabula.compat.currentTimeMillis()) } }
    fun spusti(f: List<ByteArray>) { if (sluzba != null) { val retake = k.hodnotenie?.necitatelne == false || k.opakovanie; k.spusti(sluzba, scope, { uloha.value }, f, store) { h -> odpoved.zapis(h, retake, chyba) } } }
    val h = k.hodnotenie
    val hotovo = h != null && !h.necitatelne
    // back keeps a graded paper (as "Hotovo"); before a verdict it goes to the self-check's start, the timer screen
    dev.hamper.tabula.compat.BackHandler { if (hotovo) onClose() else onSelf() }
    CompositionLocalProvider(LocalTutorMiesto provides { miesto(nazov, p.units.first(), kurz, p.text, p) }) {
        OdfotCele(::spusti, hned = true) { otvor ->
            StepFrame(0, 0, onClose, closeLabel = "Zavrieť príklad", trailing = { ReportButton { onReport("paper:${paper.id}:${p.n}") } },
                footerTint = if (hotovo) (if (h!!.plne) c.goodTint else c.badTint) else null,
                footer = {
                    when {
                        hotovo -> ButtonRow {
                            Second("Odfotiť znova", otvor, icon = Res.drawable.ic_camera)
                            Cta("Hotovo", onClose)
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
                else CeleStav(k, otvor) { spusti(k.fotky) }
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
                kk.hodnotenie?.takeIf { !it.necitatelne }?.let { Text("${it.body} z ${it.max} b" + if (it.castNeprecitana) ", časť neprečítaná" else "", style = MaterialTheme.typography.titleMedium, color = c.ink2) }
            }
            Spacer(Modifier.height(8.dp))
            CeleStav(kk) { spusti(k) }
        }
        Spacer(Modifier.height(12.dp))
    }
}
