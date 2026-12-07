package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.la.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Pins for the LA1 types the exam page links: each draws only the shapes the papers it names drew, and each paper's
 * own task lies inside what it draws (the papers are in files/test/la1-skuska.json). Shapes are read here from the
 * matrices and prompts, not from the generators' own variables, and the papers' answers are recomputed by hand.
 */
class La1SweepTest {
    private fun answers(ex: Exercise): List<Answer> {
        val given = ArrayList<Any>()
        return ex.parts.map { b ->
            val a = b(given).answer
            given.add(when (a) { is Answer.Choice -> a.correct; is Answer.Numbers -> a.expected; is Answer.Vectors -> a.example; else -> Unit })
            a
        }
    }

    /** An augmented matrix in HST as the papers drew it: pivots move right, the first in column 1, zero rows (with b = 0) last. */
    private fun hstShape(a: List<List<Int>>, b: List<Int>): Int? {
        var last = -1; var rank = 0
        for ((i, row) in a.withIndex()) {
            val piv = row.indexOfFirst { it != 0 }
            if (piv < 0) { if (b[i] != 0) return null; continue }
            if (piv <= last || rank != i) return null
            last = piv; rank++
        }
        if (a[0][0] == 0 || b.all { it == 0 }) return null
        return rank
    }

    /** 2024 (Boole, Jarník, Stirling, Heine, Hilbert, Frobenius), 17. 12. 2025, 2. 2. 2026: 4 × 7 of rank 4 over Z_5, Z_7 once; Riemann 2D (19. 12. 2024, 26. 1. 2026): 3 × 4 over Z_7. */
    @Test fun systemsInHstHaveThePapersShapes() {
        fun aug(s: String) = s.split("\\\\").map { r -> r.split("&").map { it.trim().toInt() } }
        val papers = listOf(
            5 to "1&0&2&1&1&1&1&2\\\\0&0&2&0&0&0&1&1\\\\0&0&0&0&4&1&1&0\\\\0&0&0&0&0&0&4&2", // 31. 1. 2024 Frobenius
            5 to "1&1&0&0&1&1&0&2\\\\0&2&0&3&0&4&1&1\\\\0&0&0&3&1&1&0&2\\\\0&0&0&0&0&4&0&2", // 22. 1. 2024 Hilbert
            7 to "2&2&0&1&1&0&1&2\\\\0&1&0&2&0&0&1&1\\\\0&0&0&3&1&0&1&2\\\\0&0&0&0&0&0&4&1", // 17. 1. 2024 Boole
            5 to "1&1&0&0&1&1&0&2\\\\0&2&0&3&0&4&1&1\\\\0&0&0&2&1&1&0&2\\\\0&0&0&0&0&3&0&2", // 17. 1. 2024 Jarník
            5 to "2&1&1&0&0&1&1&2\\\\0&3&1&0&0&0&1&1\\\\0&0&0&2&0&1&1&2\\\\0&0&0&0&0&0&1&2", // 11. 1. 2024 Stirling
            5 to "2&1&1&0&1&0&1&2\\\\0&1&2&0&0&0&1&1\\\\0&0&0&3&1&0&1&2\\\\0&0&0&0&0&0&1&1", // 11. 1. 2024 Heine
            7 to "2&0&2&0&6\\\\0&2&5&2&0\\\\0&0&0&0&0", // 19. 12. 2024 Riemann at a = 0
            7 to "5&0&3&0&6\\\\0&3&3&5&1\\\\0&0&1&0&3", // 26. 1. 2026 Riemann at a = 1: (a+1)(a+4) = 10 = 3, 2a+1 = 3, a+4 = 5, 3a+5 = 8 = 1
        )
        val seen = HashSet<Pair<Int, Int>>()
        fun inSupport(p: Int, a: List<List<Int>>, b: List<Int>): Boolean {
            val rank = hstShape(a, b) ?: return false
            val big = a.size == 4 && a[0].size == 7 && rank == 4 && p in setOf(5, 7)
            val small = a.size == 3 && a[0].size == 4 && rank in 2..3 && p == 7
            return (big || small) && (a.flatten() + b).all { it in 0 until p }
        }
        for ((p, s) in papers) { val m = aug(s); assertTrue(s, inSupport(p, m.map { it.dropLast(1) }, m.map { it.last() })) }
        // 17. 12. 2025 Frobenius (the lesson's matrix) and 2. 2. 2026 Bolzano (its left side; the bonus varies the right side)
        assertTrue(inSupport(5, FrobeniusA.rows.map { r -> r.map { it.num.toInt() } }, FrobeniusB.map { it.num.toInt() }))
        assertTrue(inSupport(5, listOf(listOf(2, 0, 2, 1, 1, 0, 1), listOf(0, 0, 3, 1, 0, 1, 1), listOf(0, 0, 0, 0, 2, 4, 1), listOf(0, 0, 0, 0, 0, 0, 2)), listOf(1, 0, 0, 0)))
        repeat(1500) { seed ->
            for (small in listOf(false, true)) {
                val h = Random(seed).hstSystem(small)
                val p = (h.f as Field.Zp).p
                val a = h.a.rows.map { r -> r.map { it.num.toInt() } }; val b = h.b.map { it.num.toInt() }
                assertTrue("$seed ${h.a.tex()}", inSupport(p, a, b))
                assertNotNull("solvable", h.s.particular)
                seen += a.size to p
            }
        }
        assertEquals(setOf(4 to 5, 4 to 7, 3 to 7), seen)
    }

    /**
     * Only regular matrices, as asked: R^{3,3} (14. 1. 2026 Jarník and Kurzweil, 15. 1. 2025 Bolzano at a = −2),
     * Y ∈ Z_7^{2,2} (17. and 22. 1. 2024), a 4×4 over Z_7 with one nonzero entry per row and column (31. 1. 2024
     * Frobenius), 26. 1. 2026 Hilbert at a = 0. Not drawn: 15. 1. 2025 Kurzweil 2C, a real 4×4 (printed for a = −2, where it is
     * singular; corrected to a = −1 by hand). The papers' inverses computed by hand: adjugate over det, and for Y det = 5, 5⁻¹ = 3 in Z_7.
     */
    @Test fun inverseDrawsThePapersMatrices() {
        fun mat(f: Field, vararg r: List<Int>) = f.mat(r.toList())
        val z7 = Field.Zp(7); val R = Field.R
        val papers = listOf(
            Triple(R, mat(R, listOf(2, 1, 1), listOf(2, -1, 0), listOf(-1, 2, 1)), listOf(1, -1, -1, 2, -3, -2, -3, 5, 4).map { it.q() }),
            Triple(R, mat(R, listOf(1, 3, 1), listOf(2, 1, 0), listOf(-2, 2, 1)), listOf(1, -1, -1, -2, 3, 2, 6, -8, -5).map { it.q() }),
            Triple(R, mat(R, listOf(-1, -1, -4), listOf(-2, 1, 1), listOf(1, 0, 2)), listOf(-2, -2, -3, -5, -2, -9, 1, 1, 3).map { it.q() / 3.q() }),
            // 26. 1. 2026 Hilbert at a = 0 (the lesson's matrix): det = 3, inverse = adj / 3
            Triple(R, mat(R, listOf(-1, 1, -2), listOf(1, -2, 1), listOf(0, -1, 2)), listOf(-3, 0, -3, -2, -2, -1, -1, -1, 1).map { it.q() / 3.q() }),
            Triple(z7, mat(z7, listOf(3, 5), listOf(3, 2)), listOf(6, 6, 5, 2).map { it.q() }),
            Triple(z7, mat(z7, listOf(0, 0, 0, 2), listOf(0, 0, 2, 0), listOf(0, 2, 0, 0), listOf(1, 0, 0, 0)), listOf(0, 0, 0, 1, 0, 0, 4, 0, 0, 4, 0, 0, 4, 0, 0, 0).map { it.q() }),
        )
        fun inSupport(f: Field, a: Mat): Boolean {
            val e = a.rows.flatten().map { it.num.toInt() }
            return when {
                f is Field.R -> a.n == 3 && e.all { it in -4..3 } && R.inverse(a)!!.rows.flatten().all { kotlin.math.abs(it.num) <= 9 && it.den <= 4 }
                a.n == 2 -> f == z7 && z7.inverse(a) != null
                else -> f == z7 && a.n == 4 && a.rows.all { r -> r.count { !it.isZero } == 1 } && (0 until 4).all { j -> a.rows.count { !it[j].isZero } == 1 }
            }
        }
        for ((f, a, inv) in papers) {
            assertTrue(a.tex(), inSupport(f, a))
            assertEquals(a.tex(), inv, (answers(k3InverseExercise(f, a)).single() as Answer.Numbers).expected)
        }
        val shapes = HashSet<Int>()
        repeat(600) { seed ->
            val a = Random(seed).inverseMatrix(); shapes += a.n
            val f = if (a.n == 3) R else z7
            assertTrue(a.tex(), inSupport(f, a))
            val inv = (answers(k3InverseExercise(Random(seed))).single() as Answer.Numbers).expected
            assertEquals(a.tex(), identity(a.n), f.times(a, Mat(inv.chunked(a.n))))
        }
        assertEquals(setOf(2, 3, 4), shapes)
    }

    /** The spaces a prompt names: (p or 0 for R, n) of every T^n written as \mathbb{Z}_{p}^{n} or \mathbb{R}^{n}. */
    private fun spaces(prompt: String) = Regex("""\\mathbb\{(Z|R)\}(?:_\{?(\d+)\}?)?\^\{?(\d+)\}?""").findAll(prompt)
        .map { (if (it.groupValues[1] == "R") 0 else it.groupValues[2].toInt()) to it.groupValues[3].toInt() }.toSet()

    /** Vectors written in a prompt's first tuple of tuples, e.g. ((1,2,0,4),(3,3,0,1)). */
    private fun tuples(prompt: String) = Regex("""\(((?:\([^()]*\),?)+)\)""").find(prompt)!!.groupValues[1].split("),").size

    /**
     * The 2nd credit test (files/test/la1-test2.json, tests 2021 to 2025): completing a basis only in Z_5^4 or Z_7^4,
     * another basis of a subspace of a 4-dimensional space, the basis from coordinates in Z_5^2 or Z_7^2, a parameter
     * over Z_5 with three vectors of Z_5^3, combinations of four vectors of rank 3 in Z_p^3, a system in Z_3^{2,4}, the
     * span of two vectors of Z_2^4, counts for subspaces of dimension 2.
     */
    @Test fun secondTestTypesDrawThePapersShapes() {
        val seenComplete = HashSet<Int>()
        repeat(300) { seed ->
            fun g(id: String) = La1Generators.getValue(id)(Random(seed)).prompt
            val c = spaces(g("complete")); seenComplete += c.map { it.first }
            assertTrue("complete $c", c.isNotEmpty() && c.all { it.first in setOf(5, 7) && it.second == 4 })
            assertTrue("baza-ina", spaces(g("baza-ina")).all { it.second == 4 })
            val fc = fromCoordsCase(Random(seed)); assertTrue("baza-zo-suradnic ${fc.p}", fc.p in setOf(5, 7))
            val z = g("param-zp"); assertEquals(z, setOf(5 to 3), spaces(z)); assertEquals(z, 3, tuples(z))
            val l = g("lk-pocet"); assertTrue(l, spaces(l).single().second == 3); assertEquals(l, 4, tuples(l.substringAfter("souboru")))
            assertTrue("soustava-body", spaces(g("soustava-body")).all { it.first == 3 })
            val o = g("obal-vypis"); assertEquals(o, setOf(2 to 4), spaces(o)); assertEquals(o, 2, Regex("""\([01],[01],[01],[01]\)""").findAll(o).count())
            for (id in listOf("count", "count-all")) { val t = g(id); if ("\\dim P" in t) assertTrue(t, "\\dim P=2" in t) }
        }
        assertEquals(setOf(5, 7), seenComplete)
        // the papers' entries of the parameter tasks lie in −3..5 (2023 to 2025; 2022 had ±18 and is not drawn)
        val paramPapers = listOf(listOf(0, 2, 1, 2, 2, -1, 1, 1, -1, 2, 2, 1), listOf(2, 1, -1, 1, 2, 2, 3, 2), listOf(3, -1, 3, 0, 1, 1, 1, 0), listOf(2, 0, -1, 1, 2, 2, 3, 2),
            listOf(1, 3, -1, 1, 2, -1, 2, 2), listOf(0, 1, 5, 1, 2, -1, 0, 2, 2, 1, 1), listOf(2, -1, 3, -1, 2, 3, 2, -1), listOf(1, 2, 2, 1, 2, 3, 2, 1, 2, 2, -2), listOf(2, -2, 1, -1, 2, 3, 2, 1, 1, 3, -2))
        assertTrue(paramPapers.flatten().all { it in -3..5 })
        // Včelka 2023: ((1,3,-1),(1,2,a),(-1,2,2)) generates R^3 except at a = −6/5, which the filter must let through
        val vcelka = listOf(listOf(1, 3, -1), listOf(1, 2, 0), listOf(-1, 2, 2)).map { v -> v.map { Poly.of(it) } }.toMutableList()
        vcelka[1] = listOf(Poly.of(1), Poly.of(2), Poly.lin(0, 1))
        val vc = paramSolve(ParamKind.GENERATES, vcelka)!!.critical
        assertEquals(listOf(Frac.of(-6, 5)), vc); assertTrue(paramCriticalFits(vc.single()))
        repeat(400) { seed ->
            for (kind in ParamKind.entries) {
                val ex = paramExercise(Random(seed), kind)
                val sp = spaces(ex.prompt)
                when (kind) {
                    ParamKind.LN -> { assertTrue(ex.prompt, sp.all { it.first == 0 && it.second in 3..4 }); assertEquals(ex.prompt, 3, tuples(ex.prompt)) }
                    ParamKind.BASIS -> assertEquals(ex.prompt, 3, tuples(ex.prompt))
                    ParamKind.GENERATES -> assertTrue(ex.prompt, tuples(ex.prompt) in 3..4)
                    ParamKind.SPAN -> assertTrue(ex.prompt, ex.prompt.substringAfter("\\langle").substringBefore("\\rangle").count { it == '(' } in 2..3)
                }
            }
        }
    }

    /** 14. 1. 2026 Jarník and 26. 1. 2026 Hilbert, 3D: two equations in Z_3^5 (Jarník's: x+y+u+v = 2, x+z+2u = 1). */
    @Test fun varietyFromEquationsIsTwoEquationsInZ3to5() {
        repeat(400) { seed ->
            val ex = k4ParamExercise(Random(seed))
            assertTrue(ex.prompt, "\\mathbb{Z}_{3}^{5}" in ex.prompt)
            val eqs = Regex("""neparametricky: \$(.*?)\$\.""").find(ex.prompt)!!.groupValues[1].split(",\\quad ")
            assertEquals(ex.prompt, 2, eqs.size)
        }
    }

    /** 27. 1. 2025 Möbius, 1A–B: an integer 4 × 4 over C, entries −4..2; the paper's G has det 6 (expanded by hand below). */
    @Test fun determinantByEliminationIsThePapers4x4() {
        val g = listOf(listOf(1, 1, 0, 2), listOf(-4, 0, 2, 0), listOf(0, -2, 1, -1), listOf(2, 1, -1, 2))
        // along row 2: −(−4)·det(1,0,2; −2,1,−1; 1,−1,2) − 2·det(1,1,2; 0,−2,−1; 2,1,2) = 4·3 − 2·3 = 6
        val w = detDrawn(Field.R.mat(g))
        assertNotNull("the paper's matrix is a fair draw", w)
        assertEquals(6.q(), w!!.det)
        assertEquals(listOf(listOf(6.q())), answers(k5DetExercise(w)).filterIsInstance<Answer.Numbers>().map { it.expected })
        repeat(400) { seed ->
            val ex = k5DetExercise(Random(seed))
            assertTrue(ex.prompt, "\\mathbb{C}^{4,4}" in ex.prompt)
            val body = Regex("""\\begin\{pmatrix\}(.*?)\\end\{pmatrix\}""").find(ex.prompt)!!.groupValues[1]
            val cells = body.split("\\\\").map { r -> r.split("&").map { it.trim().toInt() } }
            assertEquals(4, cells.size); assertTrue(cells.all { it.size == 4 && it.all { x -> x in -4..2 } })
        }
    }

    /** det of a multiple, inverse, transpose or power, recomputed: α^n·d^{-1}, α^n·d², α^n·d, α^n·d³. */
    private fun expected(c: PravidlaCase): Frac {
        val f: Field = c.p?.let { Field.Zp(it) } ?: Field.R
        val an = (1..c.n).fold(Frac.ONE) { s, _ -> s * c.al.q() }
        val d = c.d.q()
        val v = when (c.kind) { 0 -> an / d; 1 -> an * d * d; 2 -> an * d; else -> an * d * d * d }
        return if (c.p == null) v else {
            // in Z_p: v = num/den with den a power of d, inverted by Fermat
            val p = c.p.toLong(); fun pw(x: Long, e: Long): Long = if (e == 0L) 1 else (pw(x, e - 1) * x) % p
            val num = ((v.num % p) + p) % p; val den = ((v.den % p) + p) % p
            f.norm(((num * pw(den, p - 2)) % p).toInt().q())
        }
    }

    /**
     * Problem D and the rule parts: Z_7^{2,2} det(5A^{-1}) (2. 2. 2026), Z_7^{4,4} det(2A^TA) (14. 1. 2026 Jarník),
     * Z_5^{2,2} det(3A^TA) and det(2A^T) (14. 1. 2026 Kurzweil, 6. 1. 2025), Z_7^{2,2} det(Y^3) (17. and 22. 1. 2024),
     * R^{4,4} det(4G^3) with det G = 6 (27. 1. 2025), R^{3,3} det(2A^3) with det A = −3 and R^{4,4} det(3A^{-1}) with
     * det A = −2 (15. 1. 2025).
     */
    @Test fun determinantRulesDrawThePapersCases() {
        val papers = listOf(
            PravidlaCase(7, 2, 3, 5, 0) to 6.q(), PravidlaCase(7, 4, 5, 2, 1) to 1.q(), PravidlaCase(5, 2, 3, 3, 1) to 1.q(),
            PravidlaCase(5, 2, 3, 2, 2) to 2.q(), PravidlaCase(7, 2, 5, 1, 3) to 6.q(), PravidlaCase(null, 4, 6, 4, 3) to 55296.q(),
            PravidlaCase(null, 3, -3, 2, 3) to (-216).q(), PravidlaCase(null, 4, -2, 3, 0) to (-81).q() / 2.q(),
        )
        fun inSupport(c: PravidlaCase) = (c.p to c.n) in setOf(5 to 2, 7 to 2, 7 to 4, null to 3, null to 4) && c.kind in 0..3 &&
            (if (c.p != null) c.d in 1 until c.p && c.al in 1 until c.p else c.d in setOf(-3, -2, -1, 1, 2, 3, 6) && c.al in 1..4) && (c.al > 1 || c.kind == 3)
        for ((c, v) in papers) {
            assertTrue("$c", inSupport(c))
            assertEquals("$c", v, expected(c))
            assertEquals("$c", listOf(v), (answers(k5PravidlaExercise(c))[0] as Answer.Numbers).expected)
        }
        val seen = HashSet<Pair<Int?, Int>>()
        repeat(2000) { seed ->
            val c = Random(seed).pravidlaCase(exam = false); seen += c.p to c.kind
            assertTrue("$c", inSupport(c))
            assertEquals("$c", listOf(expected(c)), (answers(k5PravidlaExercise(c))[0] as Answer.Numbers).expected)
            val e = Random(seed).pravidlaCase(exam = true)
            assertTrue("$e", inSupport(e) && e.p != null && e.kind < 3)
        }
        assertEquals(12, seen.size)
    }

    /**
     * 3 × 3 over R with three entries linear in a (17. 1. 2024 Boole and Jarník, 22. 1. 2024 Hilbert, 15. 1. 2025
     * Bolzano), 4 × 4 with a column of constants holding two zeros (15. 1. 2025 Kurzweil). Their determinants by hand:
     * a²+2a−3, 2(a−2)²(a+2), 16−a², 7a−a², a²+a−2.
     */
    @Test fun determinantWithAParameterDrawsThePapersMatrices() {
        fun l(b: Int, k: Int = 0) = Poly.lin(b, k)
        val papers = listOf(
            DetParamCase(listOf(listOf(l(1, 1), l(-1), l(-2, 1)), listOf(l(-2), l(1), l(1)), listOf(l(-1, -1), l(0), l(2)))) to listOf(-3, 1),
            DetParamCase(listOf(listOf(l(0, 2), l(4), l(4)), listOf(l(2), l(0, 1), l(2)), listOf(l(0), l(0), l(-2, 1)))) to listOf(-2, 2),
            DetParamCase(listOf(listOf(l(0, 1), l(1, 1), l(2)), listOf(l(2), l(1), l(0)), listOf(l(0), l(3), l(-2, 1)))) to listOf(-4, 4),
            DetParamCase(listOf(listOf(l(0, 1), l(-3, 1), l(1)), listOf(l(2), l(1), l(0)), listOf(l(0), l(3), l(-1, 1)))) to listOf(0, 7),
            DetParamCase(listOf(listOf(l(1, 1), l(-1), l(-2, 1), l(1)), listOf(l(-2), l(1), l(1), l(-1)), listOf(l(-1, -1), l(0), l(2), l(1)), listOf(l(1), l(0), l(2), l(1))), col = 1) to listOf(-2, 1),
        )
        val dets = listOf(listOf(-3, 2, 1, 0), listOf(16, -8, -4, 2), listOf(16, 0, -1, 0), listOf(0, 7, -1, 0), listOf(-2, 1, 1, 0))
        fun inSupport(c: DetParamCase): Boolean {
            val n = c.m.size; val lin = c.m.flatten().filter { it.degree == 1 }
            val consts = c.m.flatten().filter { it.degree < 1 }.map { it.constValue.num.toInt() }
            if (lin.size != 3 || lin.any { it.c[1].num.toInt() !in setOf(-1, 1, 2) || it.c[0].num.toInt() !in -3..2 }) return false
            return if (n == 3) c.col == null && consts.all { it in -2..4 }
            else n == 4 && consts.all { it in -2..2 } && c.col != null && c.m.map { it[c.col!!] }.let { col -> col.all { it.degree < 1 } && col.count { it.isZero } == 2 }
        }
        for ((i, pc) in papers.withIndex()) {
            val (c, roots) = pc
            assertTrue("paper $i", inSupport(c))
            val det = detParamValue(c)
            assertNotNull("paper $i is a fair draw", det)
            assertEquals("paper $i", dets[i].map { it.q() }, (0..3).map { det!!.c.getOrNull(it) ?: Frac.ZERO })
            assertEquals(roots.map { it.q() }, integerRoots(det!!))
            assertEquals(dets[i].reversed().map { it.q() }, (answers(k5ParameterExercise(c))[0] as Answer.Numbers).expected)
        }
        val sizes = HashSet<Int>()
        repeat(800) { seed -> val c = Random(seed).detParamCase(); sizes += c.m.size; assertTrue("$seed", inSupport(c)); assertTrue("$seed", polyDet(c.m).degree in 2..3) }
        assertEquals(setOf(3, 4), sizes)
    }
}
