package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.la.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * The eigenvalue questions of Chapter6Facts.kt and the matrix from images of Chapter3Exam.kt checked by hand-written
 * arithmetic (Sarrus, products, Gaussian elimination over fractions written here), the papers' own numbers, and the
 * shapes the generators may draw: only those of the exams they name.
 */
class Chapter6FactsTest {
    private fun answers(ex: Exercise): List<Answer> {
        val given = ArrayList<Any>()
        return ex.parts.map { b ->
            val a = b(given).answer
            given.add(when (a) { is Answer.Choice -> a.correct; is Answer.Numbers -> a.expected; is Answer.Vectors -> a.example; else -> Unit })
            a
        }
    }
    private fun nums(ex: Exercise) = answers(ex).filterIsInstance<Answer.Numbers>().map { it.expected }

    private fun sarrus(m: List<List<Long>>) =
        m[0][0] * m[1][1] * m[2][2] + m[0][1] * m[1][2] * m[2][0] + m[0][2] * m[1][0] * m[2][1] -
            m[0][2] * m[1][1] * m[2][0] - m[0][0] * m[1][2] * m[2][1] - m[0][1] * m[1][0] * m[2][2]

    /** Rank by elimination over fractions, written here. */
    private fun rank(rows: List<List<Frac>>): Int {
        val a = rows.map { it.toMutableList() }.toMutableList(); var r = 0
        for (c in a[0].indices) {
            val p = (r until a.size).firstOrNull { !a[it][c].isZero } ?: continue
            val t = a[r]; a[r] = a[p]; a[p] = t
            for (i in a.indices) if (i != r && !a[i][c].isZero) { val k = a[i][c] / a[r][c]; a[i] = a[i].indices.map { a[i][it] - k * a[r][it] }.toMutableList() }
            r++
        }
        return r
    }

    @Test fun zeroMatrix() {
        for (n in 6..7) {
            val a = answers(k6OtazkyExercise(OtazkaCase(OtazkaKind.NULOVA, n = n)))
            assertEquals(listOf(Frac.ZERO), (a[0] as Answer.Numbers).expected)
            val ch = a[1] as Answer.Choice
            assertTrue(ch.options[ch.correct].contains("nenulové"))
        }
    }

    @Test fun oneEigenvalueJudge() {
        val v = answers(k6OtazkyExercise(OtazkaCase(OtazkaKind.SPEKTRUM, n = 4)))
        assertEquals(listOf(Frac.ONE), (v[0] as Answer.Numbers).expected)
        val w = v[1] as Answer.Vectors
        assertTrue(w.check(w.example).ok)
        fun mat(vararg r: List<Int>) = listOf(r.map { row -> row.map { Frac.of(it) } })
        assertTrue(w.check(mat(listOf(3, 0, 0, 0), listOf(0, 3, 0, 0), listOf(0, 0, 3, 0), listOf(0, 0, 0, 3))).ok)
        assertTrue("nilpotent: spectrum {0}", w.check(mat(listOf(0, 1, 0, 0), listOf(0, 0, 1, 0), listOf(0, 0, 0, 1), listOf(0, 0, 0, 0))).ok)
        assertFalse(w.check(mat(listOf(1, 0, 0, 0), listOf(0, 2, 0, 0), listOf(0, 0, 1, 0), listOf(0, 0, 0, 1))).ok)
        assertFalse("trace 0 but eigenvalues ±1", w.check(mat(listOf(0, 1, 0, 0), listOf(1, 0, 0, 0), listOf(0, 0, 0, 1), listOf(0, 0, 1, 0))).ok)
    }

    @Test fun characteristicPolynomialFacts() {
        // the paper: −λ⁵ + 2λ − 4 → 5 × 5, det A = −4
        val paper = nums(k6OtazkyExercise(OtazkaCase(OtazkaKind.POLYNOM, n = 5, poly = listOf(-4, 2, 0, 0, 0, -1))))
        assertEquals(listOf(listOf(Frac.of(5)), listOf(Frac.of(-4))), paper)
        assertEquals("-\\lambda^5+2\\lambda-4", lambdaPolyTex(listOf(-4, 2, 0, 0, 0, -1)))
    }

    @Test fun pAtOneBySarrus() {
        // the paper 17. 12. 2025: G = (1,0,2; 1,a+2,1; 1,0,0) → p_G(1) = −2 − 2a
        val paper = OtazkaCase(OtazkaKind.HODNOTA, n = 3, g = listOf(listOf(1, 0, 2), listOf(1, 0, 1), listOf(1, 0, 0)), at = 1, shift = 2)
        assertEquals(Frac.of(-2) to Frac.of(-2), paper.pAt1)
        assertEquals("-2(a+1)", sarrusTex(listOf(listOf(0, 0, 2), listOf(1, 0, 1), listOf(1, 0, -1)), 1, 1))
        repeat(300) { seed ->
            val c = Random(seed).otazkaCase(OtazkaKind.HODNOTA)
            fun at1(a: Long) = sarrus(List(3) { i -> List(3) { j -> (if (i == c.at && j == c.at) a + c.shift else c.g[i][j].toLong()) - if (i == j) 1 else 0 } })
            val u = at1(0); val v = at1(1) - u
            assertEquals("linear in a", at1(5), u + 5 * v)
            assertEquals(listOf(Frac.of(u.toInt()), Frac.of(v.toInt())), nums(k6OtazkyExercise(c))[0])
        }
    }

    @Test fun eigenvalueOfAPolynomialInA() {
        // the paper: eigenvalue 3, A² + A → 12; checked on a diagonal matrix with that eigenvalue
        assertEquals(listOf(listOf(Frac.of(12))), nums(k6OtazkyExercise(OtazkaCase(OtazkaKind.POLYNOM_MATICE, n = 4, lambda = 3, b = 1))))
        repeat(200) { seed ->
            val c = Random(seed).otazkaCase(OtazkaKind.POLYNOM_MATICE)
            val d = listOf(c.lambda, 1, 2, 0).map { it.toLong() }
            val qd = d.map { it * it + c.b * it } // A = diag(d): A² + bA = diag(d² + bd), its first eigenvalue
            assertEquals(listOf(listOf(Frac.of(qd[0].toInt()))), nums(k6OtazkyExercise(c)))
        }
    }

    @Test fun mustExistAndRealEigenvalueAnswers() {
        val m = answers(k6OtazkyExercise(OtazkaCase(OtazkaKind.MUSI_EXISTOVAT, b = -1, c = 1)))
        assertEquals(0, (m[0] as Answer.Choice).correct); assertTrue(m[1] is Answer.Paper)
        val r = answers(k6OtazkyExercise(OtazkaCase(OtazkaKind.REALNE, n = 3)))
        assertEquals(0, (r[0] as Answer.Choice).correct); assertEquals(0, (r[1] as Answer.Choice).correct); assertTrue(r[2] is Answer.Paper)
        // a real 3×3 with non-real eigenvalues still has a real one: rotation block ⊕ (5): p = (5 − λ)(λ² + 1)
        val h = Mat(listOf(listOf(0, -1, 0), listOf(1, 0, 0), listOf(0, 0, 5)).map { r0 -> r0.map { Frac.of(it) } })
        assertEquals(Frac.ZERO, charPoly(h).eval(Frac.of(5)))
    }

    @Test fun matrixFromImages() {
        // the paper 2. 2. 2026: A = (2,0,4; 5,−3,7; 1,−1,1), rank 2
        val v = { a: Int, b: Int, c: Int -> listOf(Frac.of(a), Frac.of(b), Frac.of(c)) }
        val paper = ObrazyCase(listOf(v(1, 1, 0), v(-1, 2, 1), v(2, 1, -1)), listOf(2, -2, 0), v(-1, 1, 1))
        assertEquals(listOf(2, 0, 4, 5, -3, 7, 1, -1, 1).map { Frac.of(it) }, paper.a.rows.flatten())
        assertEquals(v(2, -1, -1), paper.y4)
        repeat(300) { seed ->
            val c = Random(seed).obrazyCase()
            val a = c.a.rows.map { r -> r.map { it.num } }
            fun mul(x: List<Frac>) = a.map { r -> r.indices.fold(Frac.ZERO) { s, k -> s + Frac.of(r[k].toInt()) * x[k] } }
            c.xs.forEachIndexed { i, x -> assertEquals(x.map { it * Frac.of(c.lambdas[i]) }, mul(x)) }
            assertEquals(c.y4, mul(c.x4))
            assertTrue(sarrus(List(3) { i -> List(3) { j -> c.xs[j][i].num } }) != 0L)
            assertEquals(rank(c.a.rows), c.rank)
            val ex = k3ObrazyExercise(c)
            val ans = answers(ex)
            assertEquals(c.a.rows.flatten(), (ans[0] as Answer.Numbers).expected)
            assertEquals(0, (ans[1] as Answer.Choice).correct)
            assertEquals(listOf(Frac.of(2)), (ans[2] as Answer.Numbers).expected)
        }
    }

    /** Pins: only the exams' shapes. */
    @Test fun drawsOnlyTheExamsShapes() {
        val kinds = HashSet<OtazkaKind>()
        repeat(2000) { seed ->
            val c = Random(seed).otazkaCase(); kinds += c.kind
            when (c.kind) {
                OtazkaKind.NULOVA -> assertTrue(c.n in 6..7) // 27. 1. 2025: 6, 17. 12. 2025: 7
                OtazkaKind.SPEKTRUM -> assertEquals(4, c.n) // 14. 1. 2026
                OtazkaKind.POLYNOM -> { assertEquals(6, c.poly.size); assertEquals(-1, c.poly[5]); assertTrue(c.poly[0] != 0 && c.poly[1] != 0); assertEquals(listOf(0, 0, 0), c.poly.subList(2, 5)) } // 15. 1. 2025: −λ⁵ + 2λ − 4
                OtazkaKind.HODNOTA -> { assertEquals(3, c.g.size); assertTrue(c.shift in -2..2) } // 17. 12. 2025: 3 × 3, a + 2, p_G(1)
                OtazkaKind.POLYNOM_MATICE -> { assertEquals(4, c.n); assertTrue(c.lambda != 0 && c.b != 0) } // 4. 1. 2024: C^{4,4}, A² + A
                OtazkaKind.MUSI_EXISTOVAT -> assertTrue(c.b != 0 && c.c != 0) // 19. 1. 2026: A² − A + E
                OtazkaKind.REALNE -> assertEquals(3, c.n) // 17. 1. 2024: R^{3,3}
            }
            val o = Random(seed).obrazyCase() // 2. 2. 2026: three vectors with entries −1..2, one image θ, a fourth combination
            assertTrue(o.xs.flatten().all { it.den == 1L && it.num in -1..2 })
            assertEquals(1, o.lambdas.count { it == 0 }); assertEquals(3, o.lambdas.toSet().size)
        }
        assertEquals(OtazkaKind.entries.toSet(), kinds)
    }
}
