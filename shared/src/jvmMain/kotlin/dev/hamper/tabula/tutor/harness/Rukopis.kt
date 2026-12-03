package dev.hamper.tabula.tutor.harness

import dev.hamper.tabula.tutor.GemPrepis
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.geom.AffineTransform
import java.awt.geom.CubicCurve2D
import java.awt.geom.GeneralPath
import java.awt.geom.Point2D
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/*
 * Synthetic "handwriting" for the reading harness (docs/TUTOR.md, "Harness", Č): a GEM chain from the student simulator
 * drawn as a phone photo of paper. Handwriting fonts (OFL) or real people's glyphs (MathWriting symbols, strokes), a
 * pen colour, slant, wobble, uneven size and baseline, crossed-out tries, squared or plain or crumpled paper, a shadow,
 * perspective, a turned photo, blur, noise and JPEG. The truth is exact (we drew it). How far this stands in for real
 * handwriting is a separate question the report answers honestly: fonts repeat their glyphs, real writing does not.
 */

/** Real handwritten glyphs: per symbol, several writers' strokes (MathWriting `symbols`, InkML). */
class Glyfy(val tahy: Map<String, List<List<List<Point2D.Double>>>>) {
    fun ma(sym: String) = tahy[sym]?.isNotEmpty() == true

    companion object {
        /** Reads the InkML files of the MathWriting `symbols` split; null when the folder isn't there. */
        fun nacitaj(dir: File): Glyfy? {
            if (!dir.isDirectory) return null
            val out = HashMap<String, MutableList<List<List<Point2D.Double>>>>()
            val want = setOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "-", "+", "/", "\\sim", "(", ")", "|")
            dir.walkTopDown().filter { it.extension == "inkml" }.forEach { f ->
                val t = f.readText()
                val label = Regex("<annotation type=\"label\">([^<]*)</annotation>").find(t)?.groupValues?.get(1)?.trim() ?: return@forEach
                if (label !in want) return@forEach
                val traces = Regex("<trace[^>]*>([^<]*)</trace>").findAll(t).map { m ->
                    m.groupValues[1].trim().split(',').mapNotNull { p -> p.trim().split(Regex("\\s+")).takeIf { it.size >= 2 }?.let { Point2D.Double(it[0].toDouble(), it[1].toDouble()) } }
                }.filter { it.isNotEmpty() }.toList()
                if (traces.isNotEmpty()) out.getOrPut(label) { ArrayList() } += traces
            }
            return Glyfy(out).takeIf { out.isNotEmpty() }
        }
    }
}

/**
 * One rendered photo: the JPEG, and where each matrix of the chain is on it (0–1 of width and height, as sent); for a
 * page of written lines, where each line is ([riadky]: which lines of the paper, from 0, in the order of [oblasti]).
 */
data class Fotka(val jpeg: ByteArray, val oblasti: List<List<Double>>, val otocenie: Int, val styl: Map<String, String>, val riadky: List<Int> = emptyList(),
    /** The camera's whole frame before the app shrinks it (a page photographed from afar), and where the page's corners are on it (0–1). */
    val surova: BufferedImage? = null, val rohy: List<Point2D.Double> = emptyList(),
    /** The lines' boxes on the page itself (0–1 of the page) and the map of a page point (0–1) onto the frame (0–1): a cut maps the lines, not their frame boxes. */
    val oblastiNaStrane: List<List<Double>> = emptyList(), val naRam: ((Double, Double) -> Point2D.Double)? = null)

/**
 * How a far photo of a page departs from a plain one (4. 12., the owner's second real paper): the sheet lies turned by
 * [otoc] degrees clockwise (written across, or photographed sideways); [ine] lines of another problem stand above a
 * hand-drawn line at the top of the page; [odrez] the frame cuts off one side of the page: 1 its empty part, 2 part of
 * the writing.
 */
data class Zaber(val otoc: Int = 0, val ine: List<String> = emptyList(), val odrez: Int = 0)

class Rukopis(private val fonty: List<File>, private val glyfy: Glyfy?) {

    private class Pero(val farba: Color, val hrubka: Float, val font: Font?, val glyfIdx: Int, val sklon: Double, val velkost: Double)

    fun nakresli(gem: GemPrepis, r: Random, realne: Boolean = false, otocenie: Int = 0): Fotka {
        val styl = LinkedHashMap<String, String>()
        val W = 2000; val H = 1500
        val page = BufferedImage(W, H, BufferedImage.TYPE_INT_RGB)
        val g = page.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        // paper
        val tone = listOf(Color(248, 246, 238), Color(244, 243, 240), Color(250, 249, 244), Color(240, 236, 224)).random(r)
        g.color = tone; g.fillRect(0, 0, W, H)
        val papier = listOf("ciste", "stvorcekovy", "linajkovy").random(r)
        styl["papier"] = papier
        if (papier != "ciste") {
            g.color = if (r.nextBoolean()) Color(150, 175, 210, 110) else Color(140, 140, 140, 90)
            g.stroke = BasicStroke(1.6f)
            val step = r.nextInt(46, 62)
            var y = r.nextInt(step); while (y < H) { g.drawLine(0, y, W, y); y += step }
            if (papier == "stvorcekovy") { var x = r.nextInt(step); while (x < W) { g.drawLine(x, 0, x, H); x += step } }
        }
        // the pen of this sheet: one writer, one pen
        val font = fonty.randomOrNull(r)?.let { runCatching { Font.createFont(Font.TRUETYPE_FONT, it) }.getOrNull() }
        val pero = Pero(
            listOf(Color(28, 52, 160), Color(20, 30, 110), Color(25, 25, 30), Color(70, 70, 75), Color(10, 60, 140)).random(r),
            r.nextDouble(2.2, 4.2).toFloat(), font, r.nextInt(1000), r.nextDouble(-0.28, 0.08), r.nextDouble(52.0, 74.0),
        )
        val pouziGlyfy = realne && glyfy != null
        styl["pismo"] = if (pouziGlyfy) "MathWriting" else font?.fontName ?: "?"
        styl["sklon"] = "%.2f".format(pero.sklon)

        // layout: matrices left to right, wrapping, a "∼" with the note between
        val boxes = ArrayList<List<Double>>()
        var x = r.nextInt(70, 160).toDouble()
        var y = r.nextInt(80, 200).toDouble()
        var lineH = 0.0
        val kept = gem.matice
        for ((mi, m) in kept.withIndex()) {
            val rows = m.riadky.size
            val cols = m.riadky.firstOrNull()?.size ?: 0
            val cw = pero.velkost * r.nextDouble(1.05, 1.5)
            val colW = (0 until cols).map { j -> max(cw, m.riadky.maxOf { it.getOrNull(j)?.v?.length ?: 1 } * pero.velkost * 0.55 + cw * 0.4) }
            val rowH = pero.velkost * r.nextDouble(1.15, 1.45)
            val mw = colW.sum() + pero.velkost * 1.2 + (if (m.ciara != null) pero.velkost * 0.6 else 0.0)
            val mh = rows * rowH + pero.velkost * 0.3
            val noteW = if (mi > 0) max(pero.velkost * 1.6, (gem.operacie.getOrNull(mi - 1)?.length ?: 0) * pero.velkost * 0.24) else 0.0
            if (mi > 0 && x + noteW + mw > W - 60) { x = r.nextInt(60, 140).toDouble(); y += lineH + r.nextDouble(90.0, 160.0); lineH = 0.0 }
            if (y + mh > H - 40) break
            if (mi > 0) {
                // the ∼ and the note above it
                val tx = x + noteW / 2 - pero.velkost * 0.35
                val ty = y + mh / 2
                znak(g, "\\sim", tx, ty + pero.velkost * 0.25, pero, r, pouziGlyfy, scale = 0.9)
                gem.operacie.getOrNull(mi - 1)?.let { note -> text(g, note, x, ty - pero.velkost * r.nextDouble(0.5, 0.9), pero, r, 0.42) }
                x += noteW + pero.velkost * 0.4
            }
            val left = x
            // parentheses
            paren(g, x, y, mh, pero, r, true)
            var cx = x + pero.velkost * 0.6
            for (j in 0 until cols) {
                if (m.ciara == j) {
                    g.color = pero.farba; g.stroke = BasicStroke(pero.hrubka * 0.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                    val bx = cx + r.nextDouble(-3.0, 3.0)
                    g.drawLine(bx.roundToInt(), (y + 6).roundToInt(), (bx + r.nextDouble(-6.0, 6.0)).roundToInt(), (y + mh - 6).roundToInt())
                    cx += pero.velkost * 0.6
                }
                for (i in 0 until rows) {
                    val v = m.riadky[i].getOrNull(j)?.v ?: continue
                    val by = y + (i + 0.82) * rowH + r.nextDouble(-4.0, 4.0)
                    val est = v.length * pero.velkost * 0.5
                    text(g, v, cx + colW[j] - est - pero.velkost * 0.25 + r.nextDouble(-6.0, 6.0), by, pero, r, 1.0, pouziGlyfy)
                }
                cx += colW[j]
            }
            paren(g, cx + pero.velkost * 0.1, y, mh, pero, r, false)
            val right = cx + pero.velkost * 0.6
            if (m.preskrtnuta) {
                g.color = pero.farba; g.stroke = BasicStroke(pero.hrubka * 1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                if (r.nextBoolean()) { g.drawLine(left.toInt(), y.toInt(), right.toInt(), (y + mh).toInt()); g.drawLine(left.toInt(), (y + mh).toInt(), right.toInt(), y.toInt()) }
                else { var yy = y + 10; while (yy < y + mh) { g.drawLine(left.toInt(), (yy + r.nextDouble(-8.0, 8.0)).toInt(), right.toInt(), (yy + r.nextDouble(-8.0, 8.0)).toInt()); yy += 18 } }
                styl["preskrtnute"] = "áno"
            }
            boxes += listOf(left / W, y / H, right / W, (y + mh) / H)
            x = right + pero.velkost * 0.5
            lineH = max(lineH, mh)
        }
        g.dispose()
        // the photo: crumples, shadow, perspective, a little turn, blur, noise
        val photo = fotit(page, r, styl)
        val (img, bx) = otoc(photo.first, photo.second(boxes), otocenie)
        styl["otocenie"] = "$otocenie"
        val q = r.nextDouble(0.62, 0.9).toFloat()
        styl["jpeg"] = "%.2f".format(q)
        return Fotka(jpeg(zmensi(img, 2048), q), bx, otocenie, styl)
    }

    /**
     * A page of written lines (a whole solution) as a phone photo: one writer, one pen; "^" raises the next group
     * (digits, letters or "(…)") as an exponent, "_" lowers it as an index. Lines that do not fit go to the next page.
     * [rozmazat]: a photo nobody can read (out of focus, dark). [zdaleka]: as a student really holds the phone (3. 12.):
     * the page a quarter to two fifths of a 12 MP frame, turned and seen at an angle, on a cluttered desk, light uneven, a
     * small hand; the photo then goes the app's way (longer side 2048, JPEG 85) and keeps the camera's frame in [Fotka.surova].
     */
    fun nakresliText(riadky: List<String>, r: Random, rozmazat: Boolean = false, zdaleka: Boolean = false, zaber: Zaber = Zaber()): List<Fotka> {
        // what a framing adds draws from its own numbers, so a photo without it stays as it was
        val rz = Random(riadky.joinToString("\n").hashCode() * 31 + zaber.hashCode())
        val ine = if (zdaleka) zaber.ine.filter { !it.startsWith("M:") && !it.startsWith("D:") } else emptyList()
        val styl = LinkedHashMap<String, String>()
        val W = 1500; val H = 2000
        val font = fonty.randomOrNull(r)?.let { runCatching { Font.createFont(Font.TRUETYPE_FONT, it) }.getOrNull() }
        val pero = Pero(
            listOf(Color(28, 52, 160), Color(20, 30, 110), Color(25, 25, 30), Color(70, 70, 75), Color(10, 60, 140)).random(r),
            (r.nextDouble(2.0, 3.6) * (if (zdaleka) 0.65 else 1.0)).toFloat(), font, r.nextInt(1000), r.nextDouble(-0.22, 0.06), r.nextDouble(40.0, 50.0) * (if (zdaleka) 0.62 else 1.0),
        )
        styl["pismo"] = font?.fontName ?: "?"
        val papier = listOf("ciste", "stvorcekovy", "linajkovy").random(r)
        styl["papier"] = papier
        val tone = listOf(Color(248, 246, 238), Color(244, 243, 240), Color(250, 249, 244), Color(240, 236, 224)).random(r)
        val krok = pero.velkost * r.nextDouble(1.55, 1.8)
        val naStranu = ((H - 200) / krok).toInt()
        // a line of matrices is as tall as its rows (and wraps once when long): pages hold lines by their height
        fun vaha(l: String) = if (l.startsWith("M:") || l.startsWith("D:")) (l.substringBefore("∼").substringBefore("=").count { it == ';' } + 2) * (1 + l.length / 90) else 1
        val strany = ArrayList<MutableList<String>>()
        var nh = 0
        for (l in riadky) { if (strany.isEmpty() || nh + vaha(l) > naStranu) { val prva = strany.isEmpty(); strany += ArrayList<String>(); nh = if (prva) ine.size + 1 else 0 }; strany.last() += l; nh += vaha(l) }
        var prvy = 0
        return strany.map { strana ->
            val cisla = (prvy until prvy + strana.size).toList(); prvy += strana.size
            val page = BufferedImage(W, H, BufferedImage.TYPE_INT_RGB)
            val g = page.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
            g.color = tone; g.fillRect(0, 0, W, H)
            if (papier != "ciste") {
                g.color = if (r.nextBoolean()) Color(150, 175, 210, 110) else Color(140, 140, 140, 90)
                g.stroke = BasicStroke(1.6f)
                val step = r.nextInt(40, 52)
                var yy = r.nextInt(step); while (yy < H) { g.drawLine(0, yy, W, yy); yy += step }
                if (papier == "stvorcekovy") { var xx = r.nextInt(step); while (xx < W) { g.drawLine(xx, 0, xx, H); xx += step } }
            }
            var y = r.nextDouble(110.0, 160.0)
            // where each line was drawn on the page (its ink, roughly: from above an exponent to below an index)
            val boxy = ArrayList<List<Double>>()
            if (cisla.firstOrNull() == 0 && ine.isNotEmpty()) {
                // another problem's work first, then a line drawn by hand across the page, then this problem
                for (line in ine) { riadokTextu(g, line, rz.nextDouble(70.0, 110.0), y, pero, rz); y += krok * rz.nextDouble(0.95, 1.08) }
                g.color = pero.farba; g.stroke = BasicStroke(pero.hrubka * 1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                val ly = y - pero.velkost * 0.45; val x0 = rz.nextDouble(40.0, 90.0); val x1 = W - rz.nextDouble(60.0, 160.0)
                g.draw(CubicCurve2D.Double(x0, ly, x0 + (x1 - x0) / 3, ly + rz.nextDouble(-8.0, 8.0), x0 + 2 * (x1 - x0) / 3, ly + rz.nextDouble(-8.0, 8.0), x1, ly + rz.nextDouble(-10.0, 10.0)))
                y += krok * 0.7
                styl["ine"] = "${ine.size}"
            }
            for (line in strana) {
                if (line.startsWith("M:") || line.startsWith("D:")) {
                    val x0 = r.nextDouble(70.0, 110.0)
                    val (yk, xk) = maticovyRiadok(g, line.substring(2), x0, y, W, pero, r, determinant = line.startsWith("D:"))
                    boxy += listOf(x0 / W, y / H, xk / W, (yk - pero.velkost * 0.5) / H)
                    y = yk + krok * 0.4; continue
                }
                val x0 = r.nextDouble(70.0, 110.0)
                val xk = riadokTextu(g, line, x0, y, pero, r)
                boxy += listOf(x0 / W, (y - pero.velkost * 0.95) / H, xk / W, (y + pero.velkost * 0.35) / H)
                y += krok * r.nextDouble(0.95, 1.08)
            }
            g.dispose()
            if (zdaleka) {
                // the sheet turned on the desk: the page and its lines' boxes turned with it
                val (strana, boxyNaStrane) = if (zaber.otoc == 0) page to boxy else otocStranu(page, boxy, zaber.otoc)
                if (zaber.otoc != 0) styl["otoc"] = "${zaber.otoc}"
                val (ram, mapa, rohy) = fotitZdaleka(strana, r, styl, zaber.odrez, boxyNaStrane, rz)
                var img = ram
                if (rozmazat) img = rozmaz(img)
                return@map Fotka(jpeg(zmensi(img, 2048), 0.85f), mapa.first(boxyNaStrane), 0, styl.toMap(), cisla, img, rohy, boxyNaStrane, mapa.second)
            }
            val photo = fotit(page, r, styl)
            var img = photo.first
            if (rozmazat) img = rozmaz(img)
            val q = r.nextDouble(0.62, 0.9).toFloat()
            Fotka(jpeg(zmensi(img, 2048), q), photo.second(boxy), 0, styl, cisla)
        }
    }

    /**
     * A line of matrices, as a GEM chain is written: "M: 2 3 | 0 ; 1 1 | 2 ∼{ř2 − ř1} 2 3 | 0 ; 0 −2 | 2". Rows split by ";",
     * cells by spaces, "|" the bar; between matrices "∼" or "=" (as the student wrote it), a note in {…} above it. The
     * matrices sit in tall parentheses side by side and wrap; returns the y under them. [y0] is the top of the first row.
     */
    private fun maticovyRiadok(g: java.awt.Graphics2D, s: String, x0: Double, y0: Double, W: Int, p: Pero, r: Random, determinant: Boolean = false): Pair<Double, Double> {
        // a determinant between two straight bars, a matrix in parentheses
        fun zatvorka(x: Double, y: Double, h: Double, left: Boolean) = if (!determinant) paren(g, x, y, h, p, r, left) else {
            g.color = p.farba; g.stroke = BasicStroke(p.hrubka, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
            val bx = x + (if (left) p.velkost * 0.25 else 0.0)
            g.drawLine(bx.roundToInt(), (y + 4).roundToInt(), (bx + r.nextDouble(-4.0, 4.0)).roundToInt(), (y + h - 4).roundToInt())
        }
        val casti = Regex("(∼|=)").split(s)
        val znaky = Regex("(∼|=)").findAll(s).map { it.value }.toList()
        var x = x0; var y = y0; var lineH = 0.0; var xMax = x0
        for ((k, cast) in casti.withIndex()) {
            var text = cast.trim()
            val note = Regex("^\\{([^}]*)\\}").find(text)?.let { m -> text = text.substring(m.range.last + 1).trim(); m.groupValues[1] }
            val rows = text.split(";").map { row -> row.trim().split(Regex("\\s+")).filter { it.isNotEmpty() } }.filter { it.isNotEmpty() }
            if (rows.isEmpty()) continue
            val bar = rows.first().indexOf("|").takeIf { it >= 0 }
            val cells = rows.map { row -> row.filter { it != "|" } }
            val cols = cells.maxOf { it.size }
            val cw = p.velkost * 1.0
            val colW = (0 until cols).map { j -> max(cw, cells.maxOf { it.getOrNull(j)?.length ?: 1 } * p.velkost * 0.55 + cw * 0.35) }
            val rowH = p.velkost * 1.25
            val mh = cells.size * rowH + p.velkost * 0.3
            val mw = colW.sum() + p.velkost * 1.2 + (if (bar != null) p.velkost * 0.6 else 0.0)
            val sepW = if (k > 0) max(p.velkost * 1.4, (note?.length ?: 0) * p.velkost * 0.26) else 0.0
            if (k > 0 && x + sepW + mw > W - 50) { x = x0 + r.nextDouble(-10.0, 10.0); y += lineH + p.velkost * 0.9; lineH = 0.0 }
            if (k > 0) {
                val tx = x + sepW / 2 - p.velkost * 0.3
                val ty = y + mh / 2
                val sep = znaky.getOrNull(k - 1) ?: "∼"
                if (sep == "=") znak(g, "=", tx, ty + p.velkost * 0.25, p, r, false, 0.9) else znak(g, "\\sim", tx, ty + p.velkost * 0.25, p, r, false, 0.9)
                note?.let { text(g, it, x, ty - p.velkost * 0.6, p, r, 0.42) }
                x += sepW + p.velkost * 0.3
            }
            zatvorka(x, y, mh, true)
            var cx = x + p.velkost * 0.6
            for (j in 0 until cols) {
                if (bar == j) {
                    g.color = p.farba; g.stroke = BasicStroke(p.hrubka * 0.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                    g.drawLine(cx.roundToInt(), (y + 6).roundToInt(), (cx + r.nextDouble(-5.0, 5.0)).roundToInt(), (y + mh - 6).roundToInt())
                    cx += p.velkost * 0.6
                }
                for (i in cells.indices) {
                    val v = cells[i].getOrNull(j) ?: continue
                    val est = v.length * p.velkost * 0.5
                    text(g, v.replace("−", "-"), cx + colW[j] - est - p.velkost * 0.2 + r.nextDouble(-4.0, 4.0), y + (i + 0.82) * rowH + r.nextDouble(-3.0, 3.0), p, r, 1.0)
                }
                cx += colW[j]
            }
            zatvorka(cx + p.velkost * 0.1, y, mh, false)
            x = cx + p.velkost * 1.0
            xMax = max(xMax, cx + p.velkost * 0.6)
            lineH = max(lineH, mh)
        }
        return (y + lineH + p.velkost * 0.5) to xMax
    }

    /** One written line: plain characters, "^…" raised and "_…" lowered, smaller. Returns where its ink ends. */
    private fun riadokTextu(g: java.awt.Graphics2D, s: String, x0: Double, y0: Double, p: Pero, r: Random): Double {
        var x = x0
        var i = 0
        val drift = r.nextDouble(-2.0, 2.0)
        fun skupina(): String {
            if (i < s.length && s[i] == '(') { var d = 0; val st = i; while (i < s.length) { if (s[i] == '(') d++; if (s[i] == ')') { d--; if (d == 0) { i++; break } }; i++ }; return s.substring(st + 1, i - 1) }
            if (i < s.length && s[i] == '{') { val e = s.indexOf('}', i).takeIf { it > 0 } ?: s.length; val v = s.substring(i + 1, e); i = e + 1; return v }
            val st = i; while (i < s.length && (s[i].isLetterOrDigit())) i++; return s.substring(st, i)
        }
        while (i < s.length) {
            val ch = s[i]
            when {
                (ch == '^' || ch == '_') && i + 1 < s.length -> {
                    i++
                    val grp = skupina()
                    val dy = if (ch == '^') -p.velkost * 0.42 else p.velkost * 0.22
                    for (c2 in grp) { if (c2 == ' ') { x += p.velkost * 0.2; continue }; x += znak(g, c2.toString(), x, y0 + dy, p, r, false, 0.62) }
                }
                ch == ' ' -> { x += p.velkost * 0.35; i++ }
                else -> { x += znak(g, ch.toString().replace("−", "-"), x, y0 + drift * (i % 7) * 0.2, p, r, false, 1.0); i++ }
            }
        }
        return x
    }

    private fun text(g: java.awt.Graphics2D, s: String, x0: Double, y0: Double, p: Pero, r: Random, scale: Double, glyfyOk: Boolean = false) {
        var x = x0
        val drift = r.nextDouble(-3.0, 3.0)
        for ((k, ch) in s.withIndex()) {
            val sym = ch.toString().replace("−", "-")
            if (ch == ' ') { x += p.velkost * scale * 0.35; continue }
            x += znak(g, sym, x, y0 + drift * k * 0.3, p, r, glyfyOk && glyfy!!.ma(sym), scale)
        }
    }

    /** One character at (x, baseline y); returns its advance. */
    private fun znak(g: java.awt.Graphics2D, sym: String, x: Double, y: Double, p: Pero, r: Random, glyf: Boolean, scale: Double = 1.0): Double {
        val size = p.velkost * scale * r.nextDouble(0.88, 1.12)
        val rot = r.nextDouble(-0.09, 0.09)
        g.color = p.farba
        if (glyf && glyfy != null && glyfy.ma(sym)) {
            val samples = glyfy.tahy.getValue(sym)
            val strokes = samples[(p.glyfIdx + r.nextInt(2)) % samples.size]
            val all = strokes.flatten()
            val minX = all.minOf { it.x }; val maxX = all.maxOf { it.x }; val minY = all.minOf { it.y }; val maxY = all.maxOf { it.y }
            val h = max(maxY - minY, (maxX - minX) * 0.6).coerceAtLeast(1e-6)
            val targetH = when (sym) { "-" -> size * 0.12; "\\sim" -> size * 0.3; else -> size * 0.72 }
            val k = targetH / h
            val w = (maxX - minX) * k
            val oy = when (sym) { "-" -> y - size * 0.32; "\\sim" -> y - size * 0.35; else -> y - (maxY - minY) * k }
            val at = AffineTransform().apply { translate(x, oy); rotate(rot); shear(p.sklon, 0.0) }
            g.stroke = BasicStroke(p.hrubka, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
            for (s in strokes) {
                val path = GeneralPath()
                s.forEachIndexed { i, pt ->
                    val q = at.transform(Point2D.Double((pt.x - minX) * k, (pt.y - minY) * k), null)
                    if (i == 0) path.moveTo(q.x, q.y) else path.lineTo(q.x, q.y)
                }
                if (s.size == 1) path.lineTo(at.transform(Point2D.Double((s[0].x - minX) * k + 1, (s[0].y - minY) * k), null).x, at.transform(Point2D.Double(0.0, (s[0].y - minY) * k), null).y)
                g.draw(path)
            }
            return max(w, size * 0.3) + size * r.nextDouble(0.08, 0.2)
        }
        val text = if (sym == "\\sim") "~" else sym
        val f = (p.font ?: Font(Font.SERIF, Font.ITALIC, 12)).deriveFont(size.toFloat())
        if (!f.canDisplayUpTo(text).let { it == -1 }) {
            val fb = Font(Font.SANS_SERIF, Font.PLAIN, size.toInt())
            g.font = fb
        } else g.font = f
        val old = g.transform
        g.translate(x, y); g.rotate(rot); g.shear(p.sklon, 0.0)
        // ink: a second pass a hair off, as a ballpoint leaves it
        g.drawString(text, 0f, 0f)
        if (r.nextInt(3) == 0) { g.color = Color(p.farba.red, p.farba.green, p.farba.blue, 90); g.drawString(text, 0.8f, 0.5f) }
        val adv = g.fontMetrics.stringWidth(text).toDouble()
        g.transform = old
        return adv * r.nextDouble(0.95, 1.12)
    }

    private fun paren(g: java.awt.Graphics2D, x: Double, y: Double, h: Double, p: Pero, r: Random, left: Boolean) {
        g.color = p.farba; g.stroke = BasicStroke(p.hrubka * 1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        val bow = p.velkost * r.nextDouble(0.25, 0.45) * (if (left) -1 else 1)
        val x0 = x + (if (left) p.velkost * 0.3 else 0.0)
        g.draw(CubicCurve2D.Double(x0 + r.nextDouble(-3.0, 3.0), y, x0 + bow, y + h * 0.3, x0 + bow, y + h * 0.7, x0 + r.nextDouble(-3.0, 3.0), y + h))
    }

    /** Paper to phone photo; the second value maps page boxes to photo boxes. */
    private fun fotit(page: BufferedImage, r: Random, styl: MutableMap<String, String>): Pair<BufferedImage, (List<List<Double>>) -> List<List<Double>>> {
        val W = page.width; val H = page.height
        // the page lies on a table, seen from a little off: a homography of the four corners
        val table = listOf(Color(120, 90, 60), Color(60, 60, 64), Color(200, 200, 205), Color(150, 120, 90)).random(r)
        val ow = (W * 1.08).toInt(); val oh = (H * 1.1).toInt()
        val persp = r.nextDouble(0.0, 0.07)
        styl["perspektiva"] = "%.2f".format(persp)
        fun jit(a: Double) = a + r.nextDouble(-persp, persp) * W
        val dst = listOf(Point2D.Double(jit(W * 0.04), jit(H * 0.05)), Point2D.Double(jit(W * 1.04), jit(H * 0.04)), Point2D.Double(jit(W * 1.03), jit(H * 1.05)), Point2D.Double(jit(W * 0.05), jit(H * 1.04)))
        val src = listOf(Point2D.Double(0.0, 0.0), Point2D.Double(W.toDouble(), 0.0), Point2D.Double(W.toDouble(), H.toDouble()), Point2D.Double(0.0, H.toDouble()))
        val hInv = homography(dst, src)
        val hFwd = homography(src, dst)
        // crumples: smooth bumps of light and dark; a shadow across one side
        val bumps = List(if (r.nextInt(3) == 0) r.nextInt(6, 14) else r.nextInt(0, 3)) { doubleArrayOf(r.nextDouble(W.toDouble()), r.nextDouble(H.toDouble()), r.nextDouble(80.0, 400.0), r.nextDouble(-0.10, 0.08)) }
        if (bumps.size > 5) styl["pokrcene"] = "áno"
        val shadow = r.nextInt(3) != 0
        val sAng = r.nextDouble(0.0, 2 * PI); val sStr = r.nextDouble(0.15, 0.45); val sPos = r.nextDouble(0.2, 0.8)
        if (shadow) styl["tien"] = "%.2f".format(sStr)
        val out = BufferedImage(ow, oh, BufferedImage.TYPE_INT_RGB)
        val noise = r.nextDouble(3.0, 11.0)
        val light = r.nextDouble(0.82, 1.05)
        val rgbPage = page.getRGB(0, 0, W, H, null, 0, W)
        val tr = table.red; val tg = table.green; val tb = table.blue
        for (py in 0 until oh) for (px in 0 until ow) {
            val s = apply(hInv, px.toDouble(), py.toDouble())
            var rr: Double; var gg: Double; var bb: Double
            if (s.x < 0 || s.y < 0 || s.x >= W - 1 || s.y >= H - 1) { rr = tr.toDouble(); gg = tg.toDouble(); bb = tb.toDouble() }
            else {
                val x0 = s.x.toInt(); val y0 = s.y.toInt(); val fx = s.x - x0; val fy = s.y - y0
                fun c(ix: Int, iy: Int, sh: Int) = ((rgbPage[iy * W + ix] shr sh) and 255).toDouble()
                fun bil(sh: Int) = c(x0, y0, sh) * (1 - fx) * (1 - fy) + c(x0 + 1, y0, sh) * fx * (1 - fy) + c(x0, y0 + 1, sh) * (1 - fx) * fy + c(x0 + 1, y0 + 1, sh) * fx * fy
                rr = bil(16); gg = bil(8); bb = bil(0)
                var k = light
                for (b in bumps) { val dx = s.x - b[0]; val dy = s.y - b[1]; k += b[3] * exp(-(dx * dx + dy * dy) / (2 * b[2] * b[2])) }
                if (shadow) { val t = (cos(sAng) * s.x / W + sin(sAng) * s.y / H) - sPos; if (t > 0) k -= sStr * min(1.0, t * 4) }
                rr *= k; gg *= k; bb *= k * 0.98
            }
            val n = r.nextDouble(-noise, noise)
            out.setRGB(px, py, (cl(rr + n) shl 16) or (cl(gg + n) shl 8) or cl(bb + n))
        }
        val blurred = if (r.nextInt(3) == 0) { styl["rozmazane"] = "áno"; blur(out) } else out
        val map: (List<List<Double>>) -> List<List<Double>> = { bs -> bs.map { b ->
            val pts = listOf(b[0] to b[1], b[2] to b[1], b[2] to b[3], b[0] to b[3]).map { (u, v) -> apply(hFwd, u * W, v * H) }
            listOf(pts.minOf { it.x } / ow, pts.minOf { it.y } / oh, pts.maxOf { it.x } / ow, pts.maxOf { it.y } / oh)
        } }
        return blurred to map
    }

    /** Out of focus and dark: the photo shrunk to a thumbnail and blown up again, then most of the light gone. */
    private fun rozmaz(img: BufferedImage): BufferedImage {
        val maly = zmensi(img, 90)
        val velky = BufferedImage(img.width, img.height, BufferedImage.TYPE_INT_RGB)
        velky.createGraphics().apply { setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); drawImage(maly, 0, 0, img.width, img.height, null); dispose() }
        return java.awt.image.RescaleOp(0.35f, 8f, null).filter(velky, null)
    }

    /**
     * The page as a student photographs it (3. 12., the first real photo): a 3024×4032 frame of which the page takes a
     * quarter to two fifths, turned up to 18° and seen at an angle, on a desk with things on it (a keyboard, a phone,
     * a pen, a mug, a corner of another printed sheet, a coloured mat), lit unevenly with a soft shadow. Returns the
     * frame, the map of page boxes to frame boxes (0–1) and the page's corners on the frame (0–1).
     */
    /** [page] turned [otoc] degrees clockwise, and [boxy] (0–1 of the page) with it. */
    private fun otocStranu(page: BufferedImage, boxy: List<List<Double>>, otoc: Int): Pair<BufferedImage, List<List<Double>>> {
        val W = page.width; val H = page.height
        val (ow, oh) = if (otoc % 180 == 0) W to H else H to W
        val out = BufferedImage(ow, oh, BufferedImage.TYPE_INT_RGB)
        for (y in 0 until H) for (x in 0 until W) {
            val (nx, ny) = when (otoc) { 90 -> (H - 1 - y) to x; 180 -> (W - 1 - x) to (H - 1 - y); else -> y to (W - 1 - x) }
            out.setRGB(nx, ny, page.getRGB(x, y))
        }
        fun bod(x: Double, y: Double) = when (otoc) { 90 -> (1 - y) to x; 180 -> (1 - x) to (1 - y); else -> y to (1 - x) }
        return out to boxy.map { b ->
            val p = listOf(bod(b[0], b[1]), bod(b[2], b[3]))
            listOf(p.minOf { it.first }, p.minOf { it.second }, p.maxOf { it.first }, p.maxOf { it.second })
        }
    }

    /**
     * [odrez]: 1 the frame cuts off a side of the page but none of the writing ([boxy], 0–1 of the page), 2 part of the
     * writing; drawn from [rz].
     */
    private fun fotitZdaleka(page: BufferedImage, r: Random, styl: MutableMap<String, String>, odrez: Int = 0, boxy: List<List<Double>> = emptyList(),
                             rz: Random = Random(0)): Triple<BufferedImage, Pair<(List<List<Double>>) -> List<List<Double>>, (Double, Double) -> Point2D.Double>, List<Point2D.Double>> {
        val W = page.width; val H = page.height
        val FW = 3024; val FH = 4032
        val bg = stol(FW, FH, r, styl)
        val plocha = r.nextDouble(0.25, 0.40)
        val s = sqrt(plocha * FW * FH / (W.toDouble() * H))
        val uhol = r.nextDouble(-18.0, 18.0) * PI / 180
        val persp = r.nextDouble(0.0, 0.10)
        styl["strana_z_ramu"] = "%.2f".format(plocha); styl["uhol"] = "%.0f".format(uhol * 180 / PI); styl["perspektiva"] = "%.2f".format(persp)
        val pw = W * s; val ph = H * s
        val ex = (abs(cos(uhol)) * pw + abs(sin(uhol)) * ph) / 2; val ey = (abs(sin(uhol)) * pw + abs(cos(uhol)) * ph) / 2
        val okraj = 0.03
        fun stred(e: Double, F: Int) = if (F - 2 * e - 2 * okraj * F > 0) r.nextDouble(e + okraj * F, F - e - okraj * F) else F / 2.0
        val cx = stred(ex, FW); val cy = stred(ey, FH)
        var dst = listOf(-pw / 2 to -ph / 2, pw / 2 to -ph / 2, pw / 2 to ph / 2, -pw / 2 to ph / 2).map { (x, y) ->
            Point2D.Double((cx + x * cos(uhol) - y * sin(uhol) + r.nextDouble(-persp, persp) * pw).coerceIn(FW * 0.01, FW * 0.99),
                (cy + x * sin(uhol) + y * cos(uhol) + r.nextDouble(-persp, persp) * pw).coerceIn(FH * 0.01, FH * 0.99))
        }
        val src = listOf(Point2D.Double(0.0, 0.0), Point2D.Double(W.toDouble(), 0.0), Point2D.Double(W.toDouble(), H.toDouble()), Point2D.Double(0.0, H.toDouble()))
        if (odrez > 0 && boxy.isNotEmpty()) {
            // the page pushed over one edge of the frame: by a tenth to a fifth of it past the edge, the writing kept
            // whole (1) or cut by a tenth to a third of its extent (2)
            val h0 = homography(src, dst)
            val pis = boxy.flatMap { b -> listOf(b[0] to b[1], b[2] to b[1], b[2] to b[3], b[0] to b[3]) }.map { (x, y) -> apply(h0, x * W, y * H) }
            val strana = rz.nextInt(4)
            // along the axis the side lies on: the page's and the writing's extent, toward that edge negative
            fun ext(ps: List<Point2D.Double>) = when (strana) { 0 -> ps.minOf { it.x }; 1 -> -ps.maxOf { it.x } + FW; 2 -> ps.minOf { it.y }; else -> -ps.maxOf { it.y } + FH }
            val dStrany = ext(dst); val dPisma = ext(pis)
            val rozmer = if (strana < 2) dst.maxOf { it.x } - dst.minOf { it.x } else dst.maxOf { it.y } - dst.minOf { it.y }
            val rozmerPisma = if (strana < 2) pis.maxOf { it.x } - pis.minOf { it.x } else pis.maxOf { it.y } - pis.minOf { it.y }
            val posun = if (odrez == 2) dPisma + rz.nextDouble(0.10, 0.33) * rozmerPisma
                else minOf(dStrany + rz.nextDouble(0.10, 0.20) * rozmer, dPisma - 0.02 * (if (strana < 2) FW else FH))
            val (dx, dy) = when (strana) { 0 -> -posun to 0.0; 1 -> posun to 0.0; 2 -> 0.0 to -posun; else -> 0.0 to posun }
            dst = dst.map { Point2D.Double(it.x + dx, it.y + dy) }
            val mimo = boxy.count { b -> listOf(b[0] to b[1], b[2] to b[3]).map { (x, y) -> apply(h0, x * W, y * H).let { Point2D.Double(it.x + dx, it.y + dy) } }
                .any { it.x < 0 || it.y < 0 || it.x > FW || it.y > FH } }
            styl["odrez"] = listOf("vľavo", "vpravo", "hore", "dole")[strana] + " %.0f%% strany".format(100 * maxOf(0.0, posun - dStrany) / rozmer) + ", riadkov mimo $mimo"
        }
        val hInv = homography(dst, src); val hFwd = homography(src, dst)
        // light: brighter toward one side, darker in the corners, a soft shadow (the phone, a hand) across part of the frame
        val light = r.nextDouble(0.78, 1.04)
        val gAng = r.nextDouble(0.0, 2 * PI); val gStr = r.nextDouble(0.05, 0.28)
        val vin = r.nextDouble(0.05, 0.25)
        val shadow = r.nextInt(3) != 0
        val sAng = r.nextDouble(0.0, 2 * PI); val sStr = r.nextDouble(0.15, 0.45); val sPos = r.nextDouble(0.25, 0.75)
        // a third of the shadows hard-edged (the phone's own, close above the page); drawn from a number already drawn,
        // so every other photo stays as it was
        val sRamp = if ((sPos * 1e6).toLong() % 3 == 0L) 50.0 else 5.0
        if (shadow) styl["tien"] = "%.2f%s".format(sStr, if (sRamp > 10) " ostrý" else "")
        styl["svetlo"] = "%.2f±%.2f".format(light, gStr)
        val bumps = List(if (r.nextInt(3) == 0) r.nextInt(6, 14) else r.nextInt(0, 3)) { doubleArrayOf(r.nextDouble(W.toDouble()), r.nextDouble(H.toDouble()), r.nextDouble(80.0, 400.0), r.nextDouble(-0.10, 0.08)) }
        val noise = r.nextDouble(2.0, 7.0)
        val rgbPage = page.getRGB(0, 0, W, H, null, 0, W)
        val rgbBg = bg.getRGB(0, 0, FW, FH, null, 0, FW)
        val out = IntArray(FW * FH)
        for (py in 0 until FH) for (px in 0 until FW) {
            val sp = apply(hInv, px.toDouble(), py.toDouble())
            var rr: Double; var gg: Double; var bb: Double
            var k = light
            val u = px.toDouble() / FW; val v = py.toDouble() / FH
            k *= 1 + gStr * ((u - 0.5) * cos(gAng) + (v - 0.5) * sin(gAng)) * 2 - vin * ((u - 0.5) * (u - 0.5) + (v - 0.5) * (v - 0.5)) * 4
            if (shadow) { val t = (cos(sAng) * u + sin(sAng) * v) - sPos; if (t > 0) k -= sStr * min(1.0, t * sRamp) }
            if (sp.x < 0 || sp.y < 0 || sp.x >= W - 1 || sp.y >= H - 1) {
                val c = rgbBg[py * FW + px]; rr = ((c shr 16) and 255).toDouble(); gg = ((c shr 8) and 255).toDouble(); bb = (c and 255).toDouble()
            } else {
                val x0 = sp.x.toInt(); val y0 = sp.y.toInt(); val fx = sp.x - x0; val fy = sp.y - y0
                fun c(ix: Int, iy: Int, sh: Int) = ((rgbPage[iy * W + ix] shr sh) and 255).toDouble()
                fun bil(sh: Int) = c(x0, y0, sh) * (1 - fx) * (1 - fy) + c(x0 + 1, y0, sh) * fx * (1 - fy) + c(x0, y0 + 1, sh) * (1 - fx) * fy + c(x0 + 1, y0 + 1, sh) * fx * fy
                rr = bil(16); gg = bil(8); bb = bil(0)
                for (b in bumps) { val dx = sp.x - b[0]; val dy = sp.y - b[1]; k += b[3] * exp(-(dx * dx + dy * dy) / (2 * b[2] * b[2])) }
            }
            val n = r.nextDouble(-noise, noise)
            out[py * FW + px] = (cl(rr * k + n) shl 16) or (cl(gg * k + n) shl 8) or cl(bb * k * 0.98 + n)
        }
        val img = BufferedImage(FW, FH, BufferedImage.TYPE_INT_RGB).apply { setRGB(0, 0, FW, FH, out, 0, FW) }
        val map: (List<List<Double>>) -> List<List<Double>> = { bs -> bs.map { b ->
            val pts = listOf(b[0] to b[1], b[2] to b[1], b[2] to b[3], b[0] to b[3]).map { (x, y) -> apply(hFwd, x * W, y * H) }
            listOf(pts.minOf { it.x } / FW, pts.minOf { it.y } / FH, pts.maxOf { it.x } / FW, pts.maxOf { it.y } / FH)
        } }
        val bod: (Double, Double) -> Point2D.Double = { x, y -> apply(hFwd, x * W, y * H).let { Point2D.Double(it.x / FW, it.y / FH) } }
        return Triple(img, map to bod, dst.map { Point2D.Double(it.x / FW, it.y / FH) })
    }

    /** A desk seen from above, with what lies on it around the page. */
    private fun stol(FW: Int, FH: Int, r: Random, styl: MutableMap<String, String>): BufferedImage {
        val img = BufferedImage(FW, FH, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        val druh = listOf("drevo", "drevo", "podlozka", "podlozka", "sivy", "svetly").random(r)
        styl["stol"] = druh
        when (druh) {
            "drevo" -> {
                val base = listOf(Color(176, 128, 82), Color(150, 104, 66), Color(196, 160, 118)).random(r)
                g.color = base; g.fillRect(0, 0, FW, FH)
                // grain: long thin streaks a little darker
                repeat(160) {
                    val y = r.nextDouble(FH.toDouble()); val d = r.nextDouble(0.82, 0.97)
                    g.color = Color((base.red * d).toInt(), (base.green * d).toInt(), (base.blue * d).toInt(), 120)
                    g.stroke = BasicStroke(r.nextDouble(3.0, 18.0).toFloat())
                    g.draw(CubicCurve2D.Double(0.0, y, FW / 3.0, y + r.nextDouble(-60.0, 60.0), 2 * FW / 3.0, y + r.nextDouble(-60.0, 60.0), FW.toDouble(), y + r.nextDouble(-40.0, 40.0)))
                }
            }
            "podlozka" -> {
                // a dark mat with a picture: ink splashes, a red sun, pale strokes
                g.color = Color(42, 42, 48); g.fillRect(0, 0, FW, FH)
                repeat(r.nextInt(4, 9)) {
                    g.color = Color(r.nextInt(150, 215), r.nextInt(150, 215), r.nextInt(155, 220), 170)
                    val x = r.nextDouble(FW.toDouble()); val y = r.nextDouble(FH.toDouble())
                    g.fill(java.awt.geom.Ellipse2D.Double(x, y, r.nextDouble(200.0, 900.0), r.nextDouble(120.0, 500.0)))
                }
                repeat(r.nextInt(20, 60)) {
                    g.color = Color(10, 10, 12); val d = r.nextDouble(8.0, 60.0)
                    g.fill(java.awt.geom.Ellipse2D.Double(r.nextDouble(FW.toDouble()), r.nextDouble(FH.toDouble()), d, d))
                }
                if (r.nextBoolean()) { g.color = Color(210, 40, 40); val d = r.nextDouble(300.0, 600.0); g.fill(java.awt.geom.Ellipse2D.Double(r.nextDouble(FW - d), r.nextDouble(FH - d), d, d)) }
            }
            "sivy" -> { g.color = Color(96, 98, 104); g.fillRect(0, 0, FW, FH) }
            else -> { g.color = Color(226, 224, 218); g.fillRect(0, 0, FW, FH) }
        }
        // a keyboard along an edge, partly out of the frame
        if (r.nextInt(10) < 6) {
            styl["klavesnica"] = "áno"
            val kw = FW * r.nextDouble(0.8, 1.2); val kh = kw * 0.33
            val at = AffineTransform().apply { translate(r.nextDouble(-0.2, 0.3) * FW, if (r.nextBoolean()) r.nextDouble(-0.6, -0.1) * kh else FH - r.nextDouble(0.4, 0.9) * kh); rotate(r.nextDouble(-0.25, 0.25)) }
            val old = g.transform; g.transform(at)
            g.color = Color(200, 200, 194); g.fill(java.awt.geom.RoundRectangle2D.Double(0.0, 0.0, kw, kh, 60.0, 60.0))
            val kx = kw / 15.5
            for (row in 0 until 5) for (col in 0 until 15) {
                val x = 0.3 * kx + col * kx + row * kx * 0.25; if (x + kx > kw) continue
                val y = 0.3 * kx + row * kx
                g.color = if (r.nextInt(8) == 0) Color(190, 172, 130) else Color(236, 235, 230)
                g.fill(java.awt.geom.RoundRectangle2D.Double(x, y, kx * 0.88, kx * 0.88, 18.0, 18.0))
                g.color = Color(60, 60, 60); g.font = Font(Font.SANS_SERIF, Font.PLAIN, (kx * 0.25).toInt())
                g.drawString(('A' + r.nextInt(26)).toString(), (x + kx * 0.15).toFloat(), (y + kx * 0.35).toFloat())
            }
            g.transform = old
        }
        // a corner of another, printed sheet
        if (r.nextInt(10) < 3) {
            styl["iny_papier"] = "áno"
            val at = AffineTransform().apply { translate(if (r.nextBoolean()) -FW * 0.25 else FW * 0.8, r.nextDouble(0.0, 0.7) * FH); rotate(r.nextDouble(-0.4, 0.4)) }
            val old = g.transform; g.transform(at)
            g.color = Color(240, 240, 236); g.fillRect(0, 0, (FW * 0.45).toInt(), (FH * 0.3).toInt())
            g.color = Color(70, 70, 70); g.font = Font(Font.SERIF, Font.PLAIN, 34)
            var y = 80; while (y < FH * 0.3 - 40) { g.drawString((1..r.nextInt(30, 60)).map { if (r.nextInt(6) == 0) ' ' else 'a' + r.nextInt(26) }.joinToString(""), 60f, y.toFloat()); y += 52 }
            g.transform = old
        }
        // a phone, a pen, a mug
        if (r.nextInt(10) < 4) {
            val at = AffineTransform().apply { translate(r.nextDouble(FW.toDouble()), r.nextDouble(FH.toDouble())); rotate(r.nextDouble(-PI, PI)) }
            val old = g.transform; g.transform(at)
            g.color = Color(22, 22, 26); g.fill(java.awt.geom.RoundRectangle2D.Double(0.0, 0.0, 420.0, 860.0, 80.0, 80.0)); g.transform = old
        }
        if (r.nextInt(10) < 6) {
            g.color = listOf(Color(30, 60, 170), Color(20, 20, 20), Color(200, 40, 40), Color(240, 240, 240)).random(r)
            g.stroke = BasicStroke(r.nextDouble(22.0, 34.0).toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
            val x = r.nextDouble(FW.toDouble()); val y = r.nextDouble(FH.toDouble()); val a = r.nextDouble(-PI, PI)
            g.draw(java.awt.geom.Line2D.Double(x, y, x + cos(a) * 900, y + sin(a) * 900))
        }
        if (r.nextInt(10) < 3) {
            val d = r.nextDouble(380.0, 520.0); val x = r.nextDouble(FW - d); val y = r.nextDouble(FH - d)
            g.color = listOf(Color(235, 235, 230), Color(160, 40, 40), Color(40, 70, 120)).random(r); g.fill(java.awt.geom.Ellipse2D.Double(x, y, d, d))
            g.color = Color(60, 40, 30); g.fill(java.awt.geom.Ellipse2D.Double(x + d * 0.12, y + d * 0.12, d * 0.76, d * 0.76))
        }
        g.dispose()
        return img
    }

    private fun cl(v: Double) = v.roundToInt().coerceIn(0, 255)

    private fun blur(img: BufferedImage): BufferedImage {
        val k = floatArrayOf(1f, 2f, 1f, 2f, 4f, 2f, 1f, 2f, 1f).map { it / 16f }.toFloatArray()
        return java.awt.image.ConvolveOp(java.awt.image.Kernel(3, 3, k), java.awt.image.ConvolveOp.EDGE_NO_OP, null).filter(img, null)
    }

    private fun otoc(img: BufferedImage, boxes: List<List<Double>>, deg: Int): Pair<BufferedImage, List<List<Double>>> {
        if (deg == 0) return img to boxes
        val w = img.width; val h = img.height
        val out = if (deg == 180) BufferedImage(w, h, img.type) else BufferedImage(h, w, img.type)
        // the photo is turned by -deg: turning it back by +deg (clockwise) makes it upright
        for (y in 0 until h) for (x in 0 until w) {
            val (nx, ny) = when (deg) { 90 -> y to (w - 1 - x); 180 -> (w - 1 - x) to (h - 1 - y); else -> (h - 1 - y) to x }
            out.setRGB(nx, ny, img.getRGB(x, y))
        }
        val bx = boxes.map { b ->
            when (deg) {
                90 -> listOf(b[1], 1 - b[2], b[3], 1 - b[0])
                180 -> listOf(1 - b[2], 1 - b[3], 1 - b[0], 1 - b[1])
                else -> listOf(1 - b[3], b[0], 1 - b[1], b[2])
            }
        }
        return out to bx
    }

    companion object {
        fun zmensi(img: BufferedImage, maxSide: Int): BufferedImage {
            val s = maxSide.toDouble() / max(img.width, img.height)
            if (s >= 1) return img
            val w = (img.width * s).roundToInt(); val h = (img.height * s).roundToInt()
            val out = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
            val g = out.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
            g.drawImage(img, 0, 0, w, h, null); g.dispose()
            return out
        }

        fun jpeg(img: BufferedImage, q: Float): ByteArray {
            val w = ImageIO.getImageWritersByFormatName("jpeg").next()
            val p = w.defaultWriteParam.apply { compressionMode = ImageWriteParam.MODE_EXPLICIT; compressionQuality = q }
            val bos = ByteArrayOutputStream()
            ImageIO.createImageOutputStream(bos).use { out -> w.output = out; w.write(null, IIOImage(img, null, null), p) }
            w.dispose()
            return bos.toByteArray()
        }

        /** A photo from disk as the app sends it: longer side [maxSide], JPEG 85. */
        fun zoSuboru(f: File, maxSide: Int = 2048, otoc: Int = 0): ByteArray {
            var img = ImageIO.read(f)
            if (img.type != BufferedImage.TYPE_INT_RGB) { val c = BufferedImage(img.width, img.height, BufferedImage.TYPE_INT_RGB); c.createGraphics().apply { drawImage(img, 0, 0, null); dispose() }; img = c }
            return jpeg(zmensi(img, maxSide), 0.85f)
        }

        /** The 3×3 homography taking 4 points [a] to [b]. */
        fun homography(a: List<Point2D.Double>, b: List<Point2D.Double>): DoubleArray {
            val m = Array(8) { DoubleArray(9) }
            for (i in 0 until 4) {
                val (x, y) = a[i].x to a[i].y; val (u, v) = b[i].x to b[i].y
                m[2 * i] = doubleArrayOf(x, y, 1.0, 0.0, 0.0, 0.0, -u * x, -u * y, u)
                m[2 * i + 1] = doubleArrayOf(0.0, 0.0, 0.0, x, y, 1.0, -v * x, -v * y, v)
            }
            for (c in 0 until 8) {
                val p = (c until 8).maxBy { abs(m[it][c]) }
                val t = m[c]; m[c] = m[p]; m[p] = t
                for (rr in 0 until 8) if (rr != c) { val f = m[rr][c] / m[c][c]; for (k in c until 9) m[rr][k] -= f * m[c][k] }
            }
            return DoubleArray(9) { if (it == 8) 1.0 else m[it][8] / m[it][it] }
        }

        fun apply(h: DoubleArray, x: Double, y: Double): Point2D.Double {
            val w = h[6] * x + h[7] * y + h[8]
            return Point2D.Double((h[0] * x + h[1] * y + h[2]) / w, (h[3] * x + h[4] * y + h[5]) / w)
        }

        @Suppress("unused") private fun dist(a: Point2D.Double, b: Point2D.Double) = sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y))
    }
}
