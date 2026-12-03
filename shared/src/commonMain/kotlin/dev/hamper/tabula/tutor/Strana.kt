package dev.hamper.tabula.tutor

/*
 * The page on a photo (3. 12., the first real photo: the page a third of the frame, turned, a keyboard and a mat around
 * it). The reader gets at most about 1 800 px of the longer side of a photo (`detail: high`; a bigger photo costs the
 * same tokens and reads no smaller digit, harness `sonda --rozlisenie`), so a page that fills a third of the frame
 * reaches it at half the resolution it could, and a turned page's lines lie across each other's boxes (a mark there is
 * not trusted). The app cuts the photo to its page, turned straight, before it shrinks it to 2048 px; the cut is what
 * is read and what the student sees with the marks, so a region of the reader needs no mapping. Nothing is cut when
 * the page is not clearly found (a scan, a page filling the frame, a white desk): the whole photo goes as before.
 */

/**
 * A cut of an upright photo: a rectangle with its centre at [cx], [cy] and sides [sirka] × [vyska], all in units of the
 * photo's longer side (so the same on the small copy and on the camera's frame), turned [uhol] degrees clockwise (the
 * page's tilt: the cut turned back by it stands straight).
 */
data class Vyrez(val cx: Double, val cy: Double, val sirka: Double, val vyska: Double, val uhol: Double = 0.0) {
    /**
     * How to draw the cut from a photo of [w]×[h] that must be turned [rot] degrees clockwise to stand upright (a camera
     * frame comes sideways): the size of the picture drawn, at most [maxStrana] on its longer side, and the affine map from
     * the photo's pixels to it.
     */
    fun rez(w: Int, h: Int, rot: Int = 0, maxStrana: Int = 2048): Rez {
        val r = ((rot % 360) + 360) % 360
        val l = maxOf(w, h).toDouble()
        val k = minOf(1.0, maxStrana / (maxOf(sirka, vyska) * l))
        val ow = maxOf(1, kotlin.math.round(sirka * l * k).toInt()); val oh = maxOf(1, kotlin.math.round(vyska * l * k).toInt())
        // the photo to upright (continuous coordinates): 90° (x, y) → (h − y, x), 180° → (w − x, h − y), 270° → (y, w − x)
        val u = when (r) {
            90 -> doubleArrayOf(0.0, -1.0, h.toDouble(), 1.0, 0.0, 0.0)
            180 -> doubleArrayOf(-1.0, 0.0, w.toDouble(), 0.0, -1.0, h.toDouble())
            270 -> doubleArrayOf(0.0, 1.0, 0.0, -1.0, 0.0, w.toDouble())
            else -> doubleArrayOf(1.0, 0.0, 0.0, 0.0, 1.0, 0.0)
        }
        // upright to the cut: around the cut's centre turned back by its tilt, scaled, into the middle of the picture
        val t = uhol * kotlin.math.PI / 180; val cs = kotlin.math.cos(t) * k; val sn = kotlin.math.sin(t) * k
        val ux = cx * l; val uy = cy * l
        val s = doubleArrayOf(cs, sn, -cs * ux - sn * uy + ow / 2.0, -sn, cs, sn * ux - cs * uy + oh / 2.0)
        val m = doubleArrayOf(
            s[0] * u[0] + s[1] * u[3], s[0] * u[1] + s[1] * u[4], s[0] * u[2] + s[1] * u[5] + s[2],
            s[3] * u[0] + s[4] * u[3], s[3] * u[1] + s[4] * u[4], s[3] * u[2] + s[4] * u[5] + s[5],
        )
        return Rez(ow, oh, m)
    }
}

/** A cut to draw: its size in pixels and the map x' = a·x + b·y + c, y' = d·x + e·y + f from the photo's pixels ([m] = a, b, c, d, e, f). */
class Rez(val sirka: Int, val vyska: Int, val m: DoubleArray) {
    fun x(x: Double, y: Double) = m[0] * x + m[1] * y + m[2]
    fun y(x: Double, y: Double) = m[3] * x + m[4] * y + m[5]
}

/** How big a copy of the photo [vyrezStrany] wants: its longer side. */
const val STRANA_NAHLAD = 384

/**
 * Where to cut an upright photo to its page, from a small copy ([argb], [w]×[h], longer side about [STRANA_NAHLAD]);
 * null: keep the whole photo. Paper is grey and bright: an area grows from clearly bright grey pixels into grey pixels
 * whose brightness changes gradually (a shadow across the page), never over a step (the page's edge on a desk). The
 * page is the biggest such area lying wholly inside the frame (a keyboard or another sheet at the frame's edge is cut
 * by it, a page the student aims at is not). When it is a clean four-cornered sheet (it fills the quadrilateral of its
 * corners) turned less than 25°, the cut follows it turned straight; else the cut is the upright box around it and
 * what may be part of it or another page: an area inside the frame at least 0.6 of its size (two sheets), any bright
 * grey area over 1 % of the frame touching it (the page's part across a hard shadow, a sheet under it). A looser cut is
 * safe, a page cut off is not. A margin of 3 % of the page around. Nothing is cut when no area takes 3 % of the frame (no page found) or the cut would
 * keep over 80 % of it (nothing to gain).
 */
fun vyrezStrany(argb: IntArray, w: Int, h: Int): Vyrez? {
    val n = w * h
    if (w < 16 || h < 16 || argb.size < n) return null
    val jas = IntArray(n); val siva = BooleanArray(n)
    val hist = IntArray(256)
    for (i in 0 until n) {
        val c = argb[i]; val r = (c shr 16) and 255; val g = (c shr 8) and 255; val b = c and 255
        val l = (299 * r + 587 * g + 114 * b) / 1000
        jas[i] = l; hist[l]++
        val mx = maxOf(r, g, b); val mn = minOf(r, g, b)
        siva[i] = mx > 0 && (mx - mn) * 100 < 22 * mx
    }
    val t = otsu(hist, n)
    val dno = t * 40 / 100
    val znacka = IntArray(n) { -1 }
    // per area: pixels, its box, and its corners (the pixels farthest along x + y and x − y)
    class Plocha(val a: Int, val x0: Int, val y0: Int, val x1: Int, val y1: Int, val rohy: IntArray)
    val plochy = ArrayList<Plocha>()
    val fronta = IntArray(n)
    // areas seeded by grey pixels brighter than [prah]
    fun rast(prah: Int) { for (s in 0 until n) {
        if (znacka[s] >= 0 || !siva[s] || jas[s] <= prah) continue
        val id = plochy.size
        var hlava = 0; var chvost = 0
        fronta[chvost++] = s; znacka[s] = id
        var a = 0; var x0 = w; var y0 = h; var x1 = 0; var y1 = 0
        var tl = s; var br = s; var tr = s; var bl = s
        while (hlava < chvost) {
            val p = fronta[hlava++]; val x = p % w; val y = p / w
            a++; if (x < x0) x0 = x; if (x > x1) x1 = x; if (y < y0) y0 = y; if (y > y1) y1 = y
            if (x + y < tl % w + tl / w) tl = p; if (x + y > br % w + br / w) br = p
            if (x - y > tr % w - tr / w) tr = p; if (x - y < bl % w - bl / w) bl = p
            val jp = jas[p]
            fun skus(q: Int) { if (znacka[q] < 0 && siva[q] && jas[q] > dno && kotlin.math.abs(jas[q] - jp) <= KROK_JASU) { znacka[q] = id; fronta[chvost++] = q } }
            if (x > 0) skus(p - 1); if (x < w - 1) skus(p + 1); if (y > 0) skus(p - w); if (y < h - 1) skus(p + w)
        }
        plochy += Plocha(a, x0, y0, x1, y1, intArrayOf(tl, tr, br, bl))
    } }
    rast(t)
    val velke = plochy.filter { it.a * 100 >= 3 * n }
    fun vnutri(p: Plocha) = p.x0 > 0 && p.y0 > 0 && p.x1 < w - 1 && p.y1 < h - 1
    val strana = velke.filter(::vnutri).maxByOrNull { it.a } ?: velke.maxByOrNull { it.a } ?: return null
    // a far bigger area at the frame's edge: maybe the page the student filled the frame with, and this a smaller white
    // thing beside it (an envelope, the printed task): unsure
    if (velke.any { !vnutri(it) && it.a > 2 * strana.a }) return null
    // with it: a sheet as big inside the frame, and any paper next to it (a hard shadow splits a page in two)
    val ok0 = OKRAJ * 2 * maxOf(strana.x1 - strana.x0, strana.y1 - strana.y0)
    fun vedla(p: Plocha) = p.a * 100 >= n && p.x0 <= strana.x1 + ok0 && p.x1 >= strana.x0 - ok0 && p.y0 <= strana.y1 + ok0 && p.y1 >= strana.y0 - ok0
    // the page's part in a hard shadow may hold no pixel above the threshold: grey areas seeded lower, flush against the
    // page along one side and no wider than it there (a grey desk around the page is wider)
    val prvych = plochy.size
    rast(t * 60 / 100)
    fun tien(p: Plocha) = p.a * 100 >= n && vedla(p) && (
        (p.x0 >= strana.x0 - ok0 && p.x1 <= strana.x1 + ok0 && (p.y0 >= strana.y1 - ok0 || p.y1 <= strana.y0 + ok0)) ||
        (p.y0 >= strana.y0 - ok0 && p.y1 <= strana.y1 + ok0 && (p.x0 >= strana.x1 - ok0 || p.x1 <= strana.x0 + ok0)))
    val vybrane = plochy.filterIndexed { i, it -> if (i >= prvych) tien(it) else it === strana || (it in velke && vnutri(it) && it.a * 10 >= strana.a * 6) || vedla(it) }
    val l = maxOf(w, h).toDouble()
    val v = (if (vybrane.size == 1 && vnutri(strana)) rovno(strana.rohy, strana.a, w, l, IntArray(n).let { b -> var k = 0; val id = plochy.indexOf(strana)
        for (i in 0 until n) if (znacka[i] == id) b[k++] = i; b.copyOf(k) }) else null) ?: run {
        // the upright box around the chosen areas, with the margin, inside the photo
        val ok = OKRAJ * maxOf(vybrane.maxOf { it.x1 } - vybrane.minOf { it.x0 }, vybrane.maxOf { it.y1 } - vybrane.minOf { it.y0 })
        val x0 = maxOf(0.0, vybrane.minOf { it.x0 } - ok); val y0 = maxOf(0.0, vybrane.minOf { it.y0 } - ok)
        val x1 = minOf(w.toDouble(), vybrane.maxOf { it.x1 } + 1 + ok); val y1 = minOf(h.toDouble(), vybrane.maxOf { it.y1 } + 1 + ok)
        Vyrez((x0 + x1) / 2 / l, (y0 + y1) / 2 / l, (x1 - x0) / l, (y1 - y0) / l)
    }
    return v.takeIf { it.sirka * it.vyska * l * l <= 0.8 * n }
}

/**
 * The cut along a sheet with corners [rohy] (top left, top right, bottom right, bottom left, as pixel indices of a copy
 * [w] wide) of [a] pixels ([pixely]), turned straight; null when the area is no clean quadrilateral (a crumpled sheet,
 * a big thing touching it) or is turned 25° or more. The cut holds every pixel of the area, not only its corners: a
 * corner found wrong (a pen touching the page) only makes the cut a little looser.
 */
private fun rovno(rohy: IntArray, a: Int, w: Int, l: Double, pixely: IntArray): Vyrez? {
    val px = rohy.map { (it % w) + 0.5 }; val py = rohy.map { (it / w) + 0.5 }
    var dvojna = 0.0
    for (i in 0 until 4) { val j = (i + 1) % 4; dvojna += px[i] * py[j] - px[j] * py[i] }
    val stvoruholnik = kotlin.math.abs(dvojna) / 2
    // the area fills its quadrilateral (ink and grid lines are holes in it: a little less than all)
    if (stvoruholnik <= 0 || a < 0.82 * stvoruholnik || a > 1.08 * stvoruholnik) return null
    // the tilt: the mean of the top and bottom edges' directions
    val horna = kotlin.math.atan2(py[1] - py[0], px[1] - px[0]); val dolna = kotlin.math.atan2(py[2] - py[3], px[2] - px[3])
    val uhol = (horna + dolna) / 2
    if (kotlin.math.abs(uhol) >= 25 * kotlin.math.PI / 180) return null
    // every pixel of the area (its four corners: each pixel's) turned straight around the corners' centre: the box around them, with the margin
    val sx = px.average(); val sy = py.average()
    val c = kotlin.math.cos(-uhol); val s = kotlin.math.sin(-uhol)
    var x0 = Double.MAX_VALUE; var x1 = -Double.MAX_VALUE; var y0 = Double.MAX_VALUE; var y1 = -Double.MAX_VALUE
    for (p in pixely) for (dx in 0..1) for (dy in 0..1) {
        val x = (p % w) + dx - sx; val y = (p / w) + dy - sy
        val qx = c * x - s * y; val qy = s * x + c * y
        if (qx < x0) x0 = qx; if (qx > x1) x1 = qx; if (qy < y0) y0 = qy; if (qy > y1) y1 = qy
    }
    val sirka = x1 - x0; val vyska = y1 - y0
    val ok = OKRAJ * maxOf(sirka, vyska)
    // the box's centre back in the photo (the box may sit off the corners' mean)
    val mx = (x1 + x0) / 2; val my = (y1 + y0) / 2
    val cx = sx + kotlin.math.cos(uhol) * mx - kotlin.math.sin(uhol) * my; val cy = sy + kotlin.math.sin(uhol) * mx + kotlin.math.cos(uhol) * my
    return Vyrez(cx / l, cy / l, (sirka + 2 * ok) / l, (vyska + 2 * ok) / l, uhol * 180 / kotlin.math.PI)
}

/** The margin around a cut, of the page's longer side (a corner found a pixel off on the small copy stays in). */
private const val OKRAJ = 0.03

/** The most two neighbouring pixels of one sheet differ in brightness (a soft shadow, a grid line; not the sheet's edge). */
private const val KROK_JASU = 14

/** Otsu's threshold of a brightness histogram: the split that best separates the dark from the bright. */
private fun otsu(hist: IntArray, n: Int): Int {
    var sum = 0.0; for (i in 0 until 256) sum += i.toDouble() * hist[i]
    var sumB = 0.0; var wB = 0; var best = 0.0; var t = 127
    for (i in 0 until 256) {
        wB += hist[i]; if (wB == 0) continue
        val wF = n - wB; if (wF == 0) break
        sumB += i.toDouble() * hist[i]
        val mB = sumB / wB; val mF = (sum - sumB) / wF
        val between = wB.toDouble() * wF * (mB - mF) * (mB - mF)
        if (between > best) { best = between; t = i }
    }
    return t
}

/** [jpg] turned [stupne] degrees clockwise (90, 180, 270), as a JPEG; null when it cannot be decoded. */
expect fun otocJpeg(jpg: ByteArray, stupne: Int): ByteArray?

/**
 * The photos a reading says lie turned (4. 12., the owner's second real paper: a sheet photographed sideways), turned
 * upright so they are read again the right way up and the student sees them so; null when none is turned (or none
 * could be turned). The reader says it of each photo ([Strana.otocenie], degrees clockwise to upright): it read 227
 * upright far photos without calling one turned.
 */
fun narovnaj(p: PrepisCely, fotky: List<ByteArray>, otoc: (ByteArray, Int) -> ByteArray? = ::otocJpeg): List<ByteArray>? {
    val o = otocenia(p, fotky.size)
    if (o.all { it == 0 }) return null
    val out = fotky.mapIndexed { i, f -> if (o[i] == 0) f else otoc(f, o[i]) ?: f }
    return out.takeIf { n -> n.indices.any { n[it] !== fotky[it] } }
}

/** Per photo (from 0): how many degrees clockwise the reader says it must turn to be upright. */
fun otocenia(p: PrepisCely, pocet: Int): List<Int> = List(pocet) { i -> p.strany.firstOrNull { it.strana == i + 1 }?.otocenie?.takeIf { it in setOf(90, 180, 270) } ?: 0 }
