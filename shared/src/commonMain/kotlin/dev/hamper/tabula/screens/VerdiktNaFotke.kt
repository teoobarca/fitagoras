package dev.hamper.tabula.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hamper.tabula.res.*
import dev.hamper.tabula.tutor.*
import dev.hamper.tabula.ui.*
import org.jetbrains.compose.resources.decodeToImageBitmap

/*
 * The verdict on the student's own photo (Teo, 2. 12.: not "the lines loaded in line by line by the LLM"): his paper,
 * marked where points were lost the way a grader marks a test, a tap on a mark opens that deduction. A mark is drawn only
 * where the reader's region for the line is trustworthy (tutor/CeleRiesenie.kt, doveryhodneOblasti): a red mark in the
 * wrong place is worse than none, a deduction without a place is still in the list under the paper.
 */

/** The red of a grader's pen: the photo is paper in both themes, so the marks keep one colour. */
internal val PeroOpravujuceho = Color(0xFFC8371B)
private val FajkaFarba = Color(0xFF2B6656)
/** Pencil grey: what was not read, and a deduction that may stand on it (not a grader's red: it may be no mistake). */
internal val Neprecitane = Color(0xFF5B6270)

/**
 * A deduction drawn on the paper: its number (null while the grading still runs), its lines' regions on the photos;
 * [neprecitana]: it may stand on what was not read (drawn in grey, HodnotenieCele.neprecitane).
 */
internal class Znacka(val cislo: Int?, val strh: StrhNaPapieri, val oblasti: List<Oblast>, val neprecitana: Boolean = false)

/**
 * The trusted regions of the lines where something was not read: the screen shows them on the photo, to retake.
 * Lines next to each other on one photo are one region (a blurred bottom of the page is one place, one question mark).
 */
internal fun necitaneOblasti(h: HodnotenieCele, pocetFotiek: Int): List<Oblast> {
    if (h.necitaneRiadky.isEmpty()) return emptyList()
    val dov = doveryhodneOblasti(h.prepis, pocetFotiek)
    val out = ArrayList<Oblast>(); var posledny = -1
    for (r in h.necitaneRiadky.sorted()) {
        val o = dov[r] ?: continue
        val p = out.lastOrNull()
        out += if (p != null && posledny == r - 1 && p.strana == o.strana)
            Oblast(o.strana, minOf(p.x0, o.x0), minOf(p.y0, o.y0), maxOf(p.x1, o.x1), maxOf(p.y1, o.y1)).also { out.removeAt(out.lastIndex) }
        else o
        posledny = r
    }
    return out
}

/** A result the app recomputed and confirmed, at its line: a quiet tick. */
internal class Fajka(val oblast: Oblast, val popis: String)

/**
 * The marks of a verdict: deductions with a trusted place, numbered in the order of the list (once every deduction is
 * there), and the ticks of confirmed results on lines without a mark.
 */
internal fun znackyHodnotenia(h: HodnotenieCele, pocetFotiek: Int): Pair<List<Znacka>, List<Fajka>> {
    val dov = doveryhodneOblasti(h.prepis, pocetFotiek)
    var n = 0
    val cisluj = h.faza != Faza.STRHY
    val znacky = h.strhy.mapNotNull { s ->
        val o = s.kde.mapNotNull { dov[it] }
        if (o.isEmpty()) null else Znacka(if (cisluj) ++n else null, s, o, h.neprecitane(s))
    }
    // no tick on a line with a deduction, or with a value or computation the app found wrong (it may have no deduction
    // of its own: the judge's covers it elsewhere)
    val oznacene = h.strhy.flatMap { it.kde }.toSet() + h.kontrola.zleHodnoty.mapNotNull { it.riadok } + h.kontrola.zlePocty.mapNotNull { it.riadok }
    // a tick says "this result is right": only a value the app computed, not a chosen answer or form ("Áno", "Ako
    // zapíšeš množinu riešení?"), which would tick a line whose numbers may be wrong
    val fajky = h.kontrola.hodnoty.filter { it.ok == true && it.riadok != null && it.riadok !in oznacene }
        .filter { h.uloha.hladane[it.h].let { q -> q.moznosti == null || q.vyber } }.mapNotNull { k ->
        dov[k.riadok!!]?.let { Fajka(it, "Appka overila: " + h.uloha.hladane[k.h].spravne.replace("$", "")) }
    }.distinctBy { it.oblast }
    return znacky to fajky
}

/**
 * Where a pin sits on a photo of [w] × [h]: after the end of its first line, in the free paper a grader writes the
 * points in (left of the line when the line runs to the edge), moved aside when another pin is there; never on ink.
 */
private fun polohyPinov(znacky: List<Znacka>, strana: Int, w: Float, h: Float, pin: Float, okraj: Float): List<Pair<Znacka, Offset>> {
    val out = ArrayList<Pair<Znacka, Offset>>()
    if (w < pin + 8f || h < pin + 8f) return out // not measured yet
    for (z in znacky.mapNotNull { z -> z.oblasti.filter { it.strana == strana }.minByOrNull { it.y0 }?.let { z to it } }.sortedBy { it.second.stred }) {
        val (zn, o) = z
        val vpravo = o.x1.toFloat() * w + pin / 2 + okraj
        var x = if (vpravo <= w - pin / 2 - 2f) vpravo else (o.x0.toFloat() * w - pin / 2 - okraj).coerceIn(pin / 2 + 2f, w - pin / 2 - 2f)
        val y = (o.stred.toFloat() * h).coerceIn(pin / 2 + 2f, h - pin / 2 - 2f)
        while (out.any { (_, p) -> kotlin.math.abs(p.y - y) < pin + 2f && kotlin.math.abs(p.x - x) < pin + 2f }) x += pin + 4f
        out += zn to Offset(x.coerceAtMost(w - pin / 2 - 2f), y)
    }
    return out
}

/**
 * The marks over one photo shown [w] × [h]: each line of a deduction lightly tinted and underlined in red, a numbered
 * pin left of it, a quiet tick by a confirmed result. [mierka]: the photo is zoomed this much (the pins keep their size).
 */
@Composable
private fun ZnackyNaFotke(strana: Int, w: Dp, h: Dp, znacky: List<Znacka>, fajky: List<Fajka>, mierka: Float, necitane: List<Oblast>, onZnacka: (Znacka) -> Unit) {
    val still = calm()
    Canvas(Modifier.size(w, h)) {
        val hr = 2.dp.toPx() / mierka
        val pad = 3.dp.toPx() / mierka
        // what was not read: a dashed pencil frame around the line, as a grader circles what they cannot make out
        for (o in necitane) if (o.strana == strana) {
            val l = (o.x0 * size.width).toFloat(); val t = (o.y0 * size.height).toFloat()
            val r = (o.x1 * size.width).toFloat(); val b = (o.y1 * size.height).toFloat()
            drawRoundRect(Neprecitane.copy(alpha = .10f), Offset(l - pad, t - pad), Size(r - l + 2 * pad, b - t + 2 * pad), CornerRadius(4.dp.toPx() / mierka))
            drawRoundRect(Neprecitane.copy(alpha = .9f), Offset(l - pad, t - pad), Size(r - l + 2 * pad, b - t + 2 * pad), CornerRadius(4.dp.toPx() / mierka),
                style = androidx.compose.ui.graphics.drawscope.Stroke(hr * .8f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx() / mierka, 4.dp.toPx() / mierka))))
        }
        for (z in znacky) for (o in z.oblasti) if (o.strana == strana) {
            val l = (o.x0 * size.width).toFloat(); val t = (o.y0 * size.height).toFloat()
            val r = (o.x1 * size.width).toFloat(); val b = (o.y1 * size.height).toFloat()
            val farba = if (z.neprecitana) Neprecitane else PeroOpravujuceho
            drawRoundRect(farba.copy(alpha = .10f), Offset(l - pad, t - pad), Size(r - l + 2 * pad, b - t + 2 * pad), CornerRadius(4.dp.toPx() / mierka))
            drawLine(farba.copy(alpha = .9f), Offset(l, b + pad), Offset(r, b + pad), strokeWidth = hr)
        }
    }
    // a "?" at the start of each unread line (left of it when there is room), described for reading
    for (o in necitane) if (o.strana == strana) {
        val s = 18.dp
        val x = (w * o.x0.toFloat() - s - 4.dp).coerceAtLeast(2.dp)
        Box(Modifier.offset(x, h * o.stred.toFloat() - s / 2).size(s).graphicsLayer { scaleX = 1 / mierka; scaleY = 1 / mierka }
            .background(Color.White.copy(alpha = .9f), CircleShape).border(1.5.dp, Neprecitane, CircleShape).semantics { contentDescription = "Tento riadok Pytagoras neprečítal" },
            contentAlignment = Alignment.Center) {
            Text("?", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = pevne(12f), lineHeight = pevne(12f)), color = Neprecitane)
        }
    }
    // the tinted line is a mark too: a tap on it opens its deduction
    for (z in znacky) for (o in z.oblasti) if (o.strana == strana) {
        Box(Modifier.offset(w * o.x0.toFloat(), h * o.y0.toFloat()).size(w * (o.x1 - o.x0).toFloat(), h * o.vyska.toFloat())
            .clickable(remember { MutableInteractionSource() }, null) { onZnacka(z) })
    }
    for (f in fajky) if (f.oblast.strana == strana) {
        val s = 18.dp
        Box(Modifier.offset(w * f.oblast.x1.toFloat() + 12.dp, h * f.oblast.stred.toFloat() - s / 2).size(s).graphicsLayer { scaleX = 1 / mierka; scaleY = 1 / mierka }
            .background(Color.White.copy(alpha = .85f), CircleShape).semantics { contentDescription = f.popis }, contentAlignment = Alignment.Center) {
            Icon24(Res.drawable.ic_check, tint = FajkaFarba, modifier = Modifier.size(14.dp))
        }
    }
    val wPx = with(androidx.compose.ui.platform.LocalDensity.current) { w.toPx() }
    val hPx = with(androidx.compose.ui.platform.LocalDensity.current) { h.toPx() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val velky = znacky.any { it.cislo != null }
    val pin = if (velky) 24.dp else 12.dp
    val pinPx = with(density) { pin.toPx() / mierka }
    for ((z, p) in polohyPinov(znacky, strana, wPx, hPx, pinPx, with(density) { 6.dp.toPx() / mierka })) key(z.strh.strh.id, z.strh.kde) {
        val a = remember { androidx.compose.animation.core.Animatable(if (still) 1f else 0f) }
        LaunchedEffect(Unit) { a.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = .55f, stiffness = 500f)) }
        val dotyk = 40.dp
        Box(Modifier.offset(with(density) { (p.x).toDp() } - dotyk / 2, with(density) { (p.y).toDp() } - dotyk / 2).size(dotyk)
            .graphicsLayer { scaleX = a.value / mierka; scaleY = a.value / mierka; alpha = a.value.coerceIn(0f, 1f) }
            .clickable(remember { MutableInteractionSource() }, null, role = Role.Button) { onZnacka(z) }
            .semantics { contentDescription = (if (z.strh.strh.poznamka) "Poznámka" else "Strhnutie") + (z.cislo?.let { " $it: " } ?: ": ") + z.strh.strh.co.replace("$", "") +
                (if (z.strh.strh.poznamka || z.strh.body == 0) ", bez strhnutia bodov" else ", −${z.strh.body} b") + if (z.neprecitana) ", možno len neprečítané" else "" },
            contentAlignment = Alignment.Center) {
            Box(Modifier.size(pin).background(Color.White, CircleShape).padding(1.5.dp).background(if (z.neprecitana) Neprecitane else PeroOpravujuceho, CircleShape), contentAlignment = Alignment.Center) {
                z.cislo?.let { Text("$it", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = pevne(13f), lineHeight = pevne(13f)), color = Color.White, textAlign = TextAlign.Center) }
            }
        }
    }
}

/** A photo of the paper, as wide as the column, with its marks; a tap elsewhere on it opens it whole, to zoom. */
@Composable
internal fun FotkaSoZnackami(jpg: ByteArray, strana: Int, pocet: Int, znacky: List<Znacka>, fajky: List<Fajka>, necitane: List<Oblast> = emptyList(), onZnacka: (Znacka) -> Unit) {
    val c = T.c
    // a copy for the column (a phone's 2048 px page would hold ~16 MB per photo; a timed test shows every problem's
    // photos at once), decoded off the main thread; the whole page only while zoomed
    // keyed by the photo: a retake never shows the previous paper while the new one decodes
    var nacitana by remember(jpg) { mutableStateOf(false) }
    var nahlad by remember(jpg) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(jpg) {
        nahlad = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching { zmensi(jpg.decodeToImageBitmap(), 1100) }.getOrNull() }
        nacitana = true
    }
    var zvacsena by remember { mutableStateOf(false) }
    val popis = if (pocet > 1) "Tvoj papier, strana ${strana + 1} z $pocet" else "Tvoj papier"
    val img = nahlad
    if (img == null) {
        if (!nacitana) { Box(Modifier.fillMaxWidth().aspectRatio(3f / 4).clip(RoundedCornerShape(14.dp)).background(c.sand)); return }
        Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(14.dp)).background(c.sand), contentAlignment = Alignment.Center) {
            Text("Fotku sa nedá zobraziť.", style = MaterialTheme.typography.bodyMedium, color = c.ink2)
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).border(1.dp, c.line, RoundedCornerShape(14.dp))) {
        val w = maxWidth
        val h = w * (img.height.toFloat() / img.width)
        Box(Modifier.size(w, h)) {
            Image(img, "$popis, ťukni a zväčší sa", Modifier.matchParentSize().clickable(role = Role.Button) { zvacsena = true }, contentScale = ContentScale.FillBounds)
            ZnackyNaFotke(strana, w, h, znacky, fajky, 1f, necitane, onZnacka)
        }
    }
    if (zvacsena) Zvacsena(jpg, img, strana, popis, znacky, fajky, necitane, onZnacka) { zvacsena = false }
}

/** The photo over the whole window on black, to zoom (two fingers, or a double tap) and pan; the marks keep their size. */
@Composable
private fun Zvacsena(jpg: ByteArray, nahlad: ImageBitmap, strana: Int, popis: String, znacky: List<Znacka>, fajky: List<Fajka>, necitane: List<Oblast>, onZnacka: (Znacka) -> Unit, onZavri: () -> Unit) {
    androidx.compose.ui.window.Dialog(onZavri, TutorOkno) {
        dev.hamper.tabula.compat.DialogBars(light = false)
        val cela = remember(jpg) { runCatching { jpg.decodeToImageBitmap() }.getOrNull() } ?: nahlad
        var mierka by remember { mutableStateOf(1f) }
        var posun by remember { mutableStateOf(Offset.Zero) }
        BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
            val pomer = cela.width.toFloat() / cela.height
            val (fw, fh) = if (maxWidth / maxHeight > pomer) (maxHeight * pomer) to maxHeight else maxWidth to (maxWidth / pomer)
            val density = androidx.compose.ui.platform.LocalDensity.current
            fun obmedz(p: Offset, m: Float): Offset {
                val mx = with(density) { (fw.toPx() * m - fw.toPx()) / 2 }.coerceAtLeast(0f)
                val my = with(density) { (fh.toPx() * m - fh.toPx()) / 2 }.coerceAtLeast(0f)
                return Offset(p.x.coerceIn(-mx, mx), p.y.coerceIn(-my, my))
            }
            Box(Modifier.fillMaxSize()
                .pointerInput(Unit) { detectTransformGestures { _, pan, zoom, _ -> mierka = (mierka * zoom).coerceIn(1f, 5f); posun = obmedz(posun + pan, mierka) } }
                .pointerInput(Unit) { detectTapGestures(onDoubleTap = { t ->
                    if (mierka > 1.1f) { mierka = 1f; posun = Offset.Zero }
                    else { mierka = 2.5f; posun = obmedz((Offset(size.width / 2f, size.height / 2f) - t) * 1.5f, 2.5f) }
                }) },
                contentAlignment = Alignment.Center) {
                Box(Modifier.size(fw, fh).graphicsLayer { scaleX = mierka; scaleY = mierka; translationX = posun.x; translationY = posun.y }) {
                    Image(cela, popis, Modifier.matchParentSize(), contentScale = ContentScale.FillBounds)
                    ZnackyNaFotke(strana, fw, fh, znacky, fajky, mierka, necitane, onZnacka)
                }
            }
            Box(Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(8.dp).size(48.dp).clip(CircleShape)
                .background(Color.Black.copy(alpha = .5f)).clickable(role = Role.Button, onClick = onZavri).semantics { contentDescription = "Zavrieť fotku" },
                contentAlignment = Alignment.Center) { Icon24(Res.drawable.ic_close, tint = Color.White) }
        }
    }
}

/** A size in sp that ignores the font scale: a number inside a pin of fixed size (the pin's description carries it for reading). */
@Composable
private fun pevne(sp: Float) = (sp / androidx.compose.ui.platform.LocalDensity.current.fontScale).sp

/** The number of a mark in the list under the paper: the same red pin as on the photo; none for a deduction without a place. */
@Composable
internal fun CisloZnacky(n: Int?, modifier: Modifier = Modifier, neprecitana: Boolean = false) {
    Box(modifier.size(22.dp), contentAlignment = Alignment.Center) {
        if (n != null) Box(Modifier.size(20.dp).background(if (neprecitana) Neprecitane else PeroOpravujuceho, CircleShape), contentAlignment = Alignment.Center) {
            Text("$n", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = pevne(11f), lineHeight = pevne(11f)), color = Color.White)
        }
    }
}
