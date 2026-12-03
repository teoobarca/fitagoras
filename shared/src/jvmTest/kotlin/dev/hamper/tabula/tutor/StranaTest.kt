package dev.hamper.tabula.tutor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The page found on a photo (tutor/Strana.kt): cut where the page is, never into it, nothing cut when unsure. */
class StranaTest {
    private val stol = 0xFF3A3A40.toInt(); private val papier = 0xFFF0EEE6.toInt(); private val atrament = 0xFF1C34A0.toInt()

    /** A [w]×[h] frame of desk with a page at [x0]..[x1], [y0]..[y1] (pixels), written on, its lower part in shadow. */
    private fun fotka(w: Int, h: Int, x0: Int, y0: Int, x1: Int, y1: Int, tien: Boolean = false, pozadie: Int = stol) = IntArray(w * h) { i ->
        val x = i % w; val y = i / w
        if (x in x0 until x1 && y in y0 until y1) {
            if ((y - y0) % 12 == 6 && (x - x0) % 9 < 6) atrament
            else if (tien) {
                // a soft shadow growing down the page to 45 % less light
                val k = 1.0 - 0.45 * ((y - y0).toDouble() / (y1 - y0)).coerceIn(0.0, 1.0)
                val c = (0xF0 * k).toInt(); (0xFF shl 24) or (c shl 16) or ((0xEE * k).toInt() shl 8) or (0xE6 * k).toInt()
            } else papier
        } else pozadie
    }

    /** Every corner of the page [x0]..[x1], [y0]..[y1] lands inside the cut drawn from the [w]×[h] photo. */
    private fun obsahuje(v: Vyrez, w: Int, h: Int, x0: Int, y0: Int, x1: Int, y1: Int): Boolean {
        val r = v.rez(w, h, 0, Int.MAX_VALUE)
        return listOf(x0 to y0, x1 to y0, x1 to y1, x0 to y1).all { (x, y) ->
            r.x(x.toDouble(), y.toDouble()) in -0.5..r.sirka + 0.5 && r.y(x.toDouble(), y.toDouble()) in -0.5..r.vyska + 0.5 }
    }

    /** How much of the photo the cut keeps. */
    private fun plocha(v: Vyrez, w: Int, h: Int) = v.sirka * v.vyska * maxOf(w, h) * maxOf(w, h) / (w.toDouble() * h)

    @Test fun aPageOnADeskIsCutWithAMargin() {
        val v = vyrezStrany(fotka(288, 384, 90, 150, 230, 340), 288, 384)
        assertNotNull(v); v!!
        assertTrue("$v", obsahuje(v, 288, 384, 90, 150, 230, 340))
        assertTrue("$v", plocha(v, 288, 384) < 0.35)
        assertEquals(0.0, v.uhol, 1.0)
    }

    @Test fun aShadowAcrossThePageIsStillThePage() {
        val v = vyrezStrany(fotka(288, 384, 60, 40, 240, 360, tien = true), 288, 384)!!
        assertTrue("$v", obsahuje(v, 288, 384, 60, 40, 240, 360))
    }

    @Test fun aKeyboardAtTheEdgeIsNotThePage() {
        // a bright keyboard cut by the frame's top edge, bigger than the page lying wholly in the frame
        val px = fotka(288, 384, 70, 170, 220, 370)
        for (y in 0 until 120) for (x in 0 until 288) px[y * 288 + x] = if (x % 20 < 17 && y % 20 < 17) 0xFFECEBE6.toInt() else 0xFFC8C8C2.toInt()
        val v = vyrezStrany(px, 288, 384)!!
        assertTrue("$v", obsahuje(v, 288, 384, 70, 170, 220, 370))
        assertTrue("$v", (v.cy - v.vyska / 2) * 384 > 115)
    }

    /** A hard shadow over the page's lower third (a window frame in sun) on a grey desk: the shadowed part stays in the cut. */
    @Test fun aHardShadowDoesNotCutThePage() {
        val sivy = 0xFF787878.toInt(); val tienPapiera = 0xFF969690.toInt()
        val px = fotka(288, 384, 60, 40, 240, 360, pozadie = sivy)
        for (y in 250 until 360) for (x in 60 until 240) if (px[y * 288 + x] != atrament) px[y * 288 + x] = tienPapiera
        val v = vyrezStrany(px, 288, 384)
        if (v != null) assertTrue("$v", obsahuje(v, 288, 384, 60, 40, 240, 360))
    }

    /** A page filling most of the frame from its edge and a small white envelope inside: never the envelope alone. */
    @Test fun anEnvelopeIsNotThePage() {
        val px = fotka(288, 384, 0, 0, 200, 384)
        for (y in 150 until 250) for (x in 220 until 270) px[y * 288 + x] = papier
        val v = vyrezStrany(px, 288, 384)
        if (v != null) assertTrue("$v", obsahuje(v, 288, 384, 1, 1, 199, 383))
    }

    @Test fun nothingIsCutWhenUnsure() {
        // the page fills the frame, a page on a white desk, no page at all
        assertNull(vyrezStrany(fotka(288, 384, 10, 10, 280, 376), 288, 384))
        assertNull(vyrezStrany(fotka(288, 384, 90, 150, 230, 340, pozadie = 0xFFE8E6E0.toInt()), 288, 384))
        assertNull(vyrezStrany(IntArray(288 * 384) { stol }, 288, 384))
    }

    /** A page turned 15° is cut along it: straight, the whole page in, little desk. */
    @Test fun aTurnedPageIsCutStraight() {
        val w = 288; val h = 384; val t = 15 * Math.PI / 180
        val cx = 140.0; val cy = 200.0; val pw = 150.0; val ph = 200.0
        fun naStrane(x: Int, y: Int): Boolean { val dx = x + 0.5 - cx; val dy = y + 0.5 - cy
            val u = Math.cos(t) * dx + Math.sin(t) * dy; val v = -Math.sin(t) * dx + Math.cos(t) * dy; return Math.abs(u) <= pw / 2 && Math.abs(v) <= ph / 2 }
        val px = IntArray(w * h) { i -> if (naStrane(i % w, i / w)) (if ((i / w) % 11 == 5 && (i % w) % 7 < 4) atrament else papier) else stol }
        val v = vyrezStrany(px, w, h)!!
        assertEquals(15.0, v.uhol, 2.0)
        val r = v.rez(w, h, 0, Int.MAX_VALUE)
        // the page's corners inside the cut, the cut barely bigger than the page
        for ((sx, sy) in listOf(-1 to -1, 1 to -1, 1 to 1, -1 to 1)) {
            val x = cx + Math.cos(t) * sx * pw / 2 - Math.sin(t) * sy * ph / 2; val y = cy + Math.sin(t) * sx * pw / 2 + Math.cos(t) * sy * ph / 2
            assertTrue("$v corner $sx,$sy", r.x(x, y) in -1.0..r.sirka + 1.0 && r.y(x, y) in -1.0..r.vyska + 1.0)
        }
        assertTrue("$v", r.sirka * r.vyska < pw * ph * 1.25)
    }

    /** A photo the reader calls turned is turned upright (a red corner top left ends top right after 90°); upright ones stay as they are. */
    @Test fun aTurnedPhotoIsTurnedUpright() {
        val img = java.awt.image.BufferedImage(60, 40, java.awt.image.BufferedImage.TYPE_INT_RGB)
        for (y in 0 until 40) for (x in 0 until 60) img.setRGB(x, y, if (x < 12 && y < 12) 0xFF0000 else 0xF0F0F0)
        val jpg = java.io.ByteArrayOutputStream().also { javax.imageio.ImageIO.write(img, "jpg", it) }.toByteArray()
        fun strany(vararg o: Int) = PrepisCely(o.mapIndexed { i, d -> Strana(i + 1, Strana.Citatelnost.OK, d, null) }, emptyList(), emptyList(), false, emptyMap(), emptyList())
        assertNull(narovnaj(strany(0), listOf(jpg)))
        val rovne = narovnaj(strany(0, 90), listOf(jpg, jpg))!!
        assertTrue(rovne[0] === jpg)
        val o = javax.imageio.ImageIO.read(java.io.ByteArrayInputStream(rovne[1]))
        assertEquals(40, o.width); assertEquals(60, o.height)
        fun cervena(x: Int, y: Int) = o.getRGB(x, y).let { (it shr 16 and 255) > 180 && (it shr 8 and 255) < 90 }
        assertTrue(cervena(o.width - 4, 4)); assertTrue(!cervena(3, 3))
        // a page number the reader made up is no photo of the paper
        assertNull(narovnaj(strany(0, 0, 270), listOf(jpg)))
    }

    /** The same cut drawn from the camera's sideways frame lands every pixel where the upright photo's would. */
    @Test fun aCutMapsBackOntoTheSidewaysFrame() {
        val w = 40; val h = 30 // the camera's frame
        val v = Vyrez(0.4, 0.3, 0.3, 0.5, 12.0)
        for (rot in listOf(0, 90, 180, 270)) {
            // where camera point (x, y) is once turned rot degrees clockwise
            fun upright(x: Double, y: Double): Pair<Double, Double> = when (rot) { 90 -> (h - y) to x; 180 -> (w - x) to (h - y); 270 -> y to (w - x); else -> x to y }
            val (uw, uh) = if (rot % 180 == 0) w to h else h to w
            val zKamery = v.rez(w, h, rot); val zUpright = v.rez(uw, uh, 0)
            assertEquals(zUpright.sirka, zKamery.sirka); assertEquals(zUpright.vyska, zKamery.vyska)
            for ((x, y) in listOf(0.0 to 0.0, 13.5 to 7.25, 40.0 to 30.0, 2.0 to 29.0)) {
                val (ux, uy) = upright(x, y)
                assertEquals("rot $rot x", zUpright.x(ux, uy), zKamery.x(x, y), 1e-9)
                assertEquals("rot $rot y", zUpright.y(ux, uy), zKamery.y(x, y), 1e-9)
            }
        }
    }
}
