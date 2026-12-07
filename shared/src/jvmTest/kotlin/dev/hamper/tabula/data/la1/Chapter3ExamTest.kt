package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.la.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * The exam's short matrix questions of Chapter3Exam.kt checked without the app's linear algebra: 2×2 determinants as
 * ad − bc, 3×3 by Sarrus, products by hand, statements by enumerating every pair of matrices over Z_2 and Z_3; and the
 * shapes the generators may draw, bounded by the exams they name (19. 1. 2026 3E, 15. 1. 2025 3D, 14. 1. 2026 3 and 2,
 * 11. 1. 2024 3, 22. 1. 2024 3, 27. 1. 2025 3, 19. 12. 2024 4B, 7. 2. 2024 3B, 4. 1. 2024 3C and 3E).
 */
class Chapter3ExamTest {
    private fun answers(ex: Exercise): List<Answer> {
        val given = ArrayList<Any>()
        return ex.parts.map { b ->
            val a = b(given).answer
            given.add(when (a) { is Answer.Choice -> a.correct; is Answer.Numbers -> a.expected; is Answer.Vectors -> a.example; else -> Unit })
            a
        }
    }

    private fun mod(x: Long, p: Int) = ((x % p) + p) % p
    private fun det2(a: List<List<Long>>) = a[0][0] * a[1][1] - a[0][1] * a[1][0]
    private fun det3(a: List<List<Long>>) =
        a[0][0] * a[1][1] * a[2][2] + a[0][1] * a[1][2] * a[2][0] + a[0][2] * a[1][0] * a[2][1] -
            a[0][2] * a[1][1] * a[2][0] - a[0][0] * a[1][2] * a[2][1] - a[0][1] * a[1][0] * a[2][2]
    private fun mul(a: List<List<Long>>, b: List<List<Long>>) = a.map { r -> b[0].indices.map { j -> r.indices.sumOf { k -> r[k] * b[k][j] } } }
    private fun all2(p: Int) = FiniteSpace(p, 4).all().map { v -> listOf(listOf(v[0].toLong(), v[1].toLong()), listOf(v[2].toLong(), v[3].toLong())) }
    private fun longs(m: Mat) = m.rows.map { r -> r.map { require(it.den == 1L); it.num } }
    private fun vecs(a: List<List<Long>>): List<Vec> = a.map { r -> r.map { Frac.of(it.toInt()) } }

    @Test fun statementsHoldOrFailOnEveryPairOver_Z2_and_Z3() {
        for (p in listOf(2, 3)) {
            val ms = all2(p)
            val reg = { a: List<List<Long>> -> mod(det2(a), p) != 0L }
            val pairs = ms.flatMap { a -> ms.map { b -> a to b } }
            fun prod(a: List<List<Long>>, b: List<List<Long>>) = mul(a, b).map { r -> r.map { mod(it, p) } }
            val s1 = pairs.all { (a, b) -> !reg(prod(a, b)) || (reg(a) && reg(b)) }
            val s2 = pairs.all { (a, b) -> reg(prod(a, b)) || (!reg(a) && !reg(b)) }
            val s3 = pairs.all { (a, b) -> reg(prod(a, b)) || !reg(a) || !reg(b) }
            assertEquals(Tvrdenie.REGULAR_FACTORS.holds, s1)
            assertEquals(Tvrdenie.BOTH_SINGULAR.holds, s2)
            assertEquals(Tvrdenie.ONE_SINGULAR.holds, s3)
        }
    }

    @Test fun statementExerciseAnswersAndCounterexampleJudge() {
        for (t in Tvrdenie.entries) {
            val a = answers(k3TvrdenieExercise(t))
            assertEquals(if (t.holds) 0 else 1, (a[0] as Answer.Choice).correct)
            if (t.holds) assertTrue(a[1] is Answer.Paper)
            else {
                val v = a[1] as Answer.Vectors
                assertTrue(v.check(v.example).ok)
                val e = vecs(listOf(listOf(1, 0), listOf(0, 1)))
                val z = vecs(listOf(listOf(0, 0), listOf(0, 0)))
                val s = vecs(listOf(listOf(1, 1), listOf(1, 1)))
                assertFalse("both regular: the product is regular", v.check(listOf(e, e)).ok)
                assertFalse("both singular: no counterexample", v.check(listOf(z, s)).ok)
                assertTrue(v.check(listOf(s, e)).ok)
            }
        }
    }

    @Test fun everyRegularAndSingularMatrixOf_Z2_22() {
        val ms = all2(2)
        val regular = ms.filter { mod(det2(it), 2) != 0L }
        val singular = ms.filter { mod(det2(it), 2) == 0L }
        assertEquals(6, regular.size); assertEquals(10, singular.size)
        for (reg in listOf(true, false)) {
            val v = answers(k3VlastnostExercise(VlastnostCase(VlastnostKind.LIST, Field.Zp(2), regular = reg)))[0] as Answer.Vectors
            val right = (if (reg) regular else singular).map(::vecs)
            assertEquals(right.toSet(), v.example.toSet())
            assertTrue(v.check(right).ok)
            assertTrue(v.check(right.reversed()).ok)
            assertFalse("one missing", v.check(right.drop(1)).ok)
            assertFalse("one twice", v.check(right + listOf(right[0])).ok)
            assertFalse("a wrong one", v.check(right + listOf((if (reg) singular else regular).map(::vecs)[0])).ok)
        }
    }

    @Test fun exampleMatricesHaveTheirRankAndNoZero() {
        for ((p, rank) in listOf(5 to 1, 0 to 2)) {
            val f = if (p == 0) Field.R else Field.Zp(p)
            val v = answers(k3VlastnostExercise(VlastnostCase(VlastnostKind.EXAMPLE, f, rank)))[0] as Answer.Vectors
            val a = v.example[0].map { r -> r.map { it.num } }
            assertTrue(a.flatten().all { if (p == 0) it != 0L else mod(it, p) != 0L })
            val minors = (0..2).flatMap { i1 -> (i1 + 1..2).flatMap { i2 -> (0..2).flatMap { j1 -> (j1 + 1..2).map { j2 ->
                det2(listOf(listOf(a[i1][j1], a[i1][j2]), listOf(a[i2][j1], a[i2][j2]))) } } } }
            val nz = { x: Long -> if (p == 0) x != 0L else mod(x, p) != 0L }
            // rank 1: every 2×2 minor vanishes; rank 2: the determinant vanishes and some 2×2 minor does not
            if (rank == 1) assertTrue(minors.none(nz)) else { assertFalse(nz(det3(a))); assertTrue(minors.any(nz)) }
            assertTrue(v.check(v.example).ok)
            assertFalse(v.check(listOf(vecs(listOf(listOf(1, 0, 0), listOf(0, 1, 0), listOf(0, 0, 1))))).ok)
            assertFalse("rank 3 (det 4, also mod 5)", v.check(listOf(vecs(listOf(listOf(1, 2, 3), listOf(1, 1, 2), listOf(2, 3, 1))))).ok)
        }
    }

    @Test fun determinantsOfRegularMatricesOf_Z3_22() {
        val dets = all2(3).map { mod(det2(it), 3) }.filter { it != 0L }.toSet()
        assertEquals(setOf(1L, 2L), dets)
        val a = answers(k3VlastnostExercise(VlastnostCase(VlastnostKind.DET_VALUES, Field.Zp(3))))
        val pick = a[0] as Answer.Pick
        assertTrue(pick.ok(dets.map { it.toInt() }.toSet()))
        assertFalse(pick.ok(setOf(0, 1, 2)))
        val v = a[1] as Answer.Vectors
        assertEquals(dets, v.example.map { mod(det2(it.map { r -> r.map { x -> x.num } }), 3) }.toSet())
        assertTrue(v.check(v.example).ok)
        assertFalse(v.check(listOf(v.example[0], v.example[0])).ok)
    }

    @Test fun smallestSingularMatrixAndDiagonalZeros() {
        for (n in 5..7) {
            val a = answers(k3VlastnostExercise(VlastnostCase(VlastnostKind.SINGULAR_RANK, n = n))).map { (it as Answer.Numbers).expected[0] }
            assertEquals(listOf(Frac.of(n + 1), Frac.ZERO), a)
        }
        for (n in 8..10) {
            val e = (answers(k3VlastnostExercise(VlastnostCase(VlastnostKind.DIAG_ZEROS, n = n)))[0] as Answer.Numbers).expected
            // the zero matrix and the identity are both diagonal: their zeros counted
            val zerosOfZero = n * n
            val zerosOfE = (0 until n).sumOf { i -> (0 until n).count { j -> i != j } }
            assertEquals(listOf(Frac.of(zerosOfZero), Frac.of(zerosOfE)), e)
        }
    }

    @Test fun detOfASquareIsAPerfectSquare() {
        for (seed in 0 until 300) {
            val c = Random(seed).vlastnostCase(VlastnostKind.DET_SQUARE).c
            assertTrue((0..c).none { it * it == c })
            val ch = answers(k3VlastnostExercise(VlastnostCase(VlastnostKind.DET_SQUARE, c = c)))[0] as Answer.Choice
            assertEquals("Neexistuje", ch.options[ch.correct])
        }
    }

    @Test fun matrixEquationSolvedByHand() {
        for (seed in 0 until 300) {
            val c = Random(seed).rovnicaCase()
            val a = longs(c.a); val b = longs(c.b); val inv = longs(c.inv); val x = longs(c.x)
            assertTrue(det3(a) == 1L || det3(a) == -1L)
            val e = List(3) { i -> List(3) { j -> if (i == j) 1L else 0L } }
            assertEquals(e, mul(a, inv)); assertEquals(e, mul(inv, a))
            val ax = if (c.left) mul(a, x) else mul(x, a)
            val sum = ax.indices.map { i -> ax[i].indices.map { j -> ax[i][j] + (if (c.plus) 1 else -1) * b[i][j] } }
            assertTrue("AX ± B = Θ", sum.flatten().all { it == 0L })
            val ex = k3RovnicaExercise(c)
            val nums = answers(ex).map { (it as Answer.Numbers).expected }
            assertEquals(inv.flatten().map { Frac.of(it.toInt()) }, nums[0])
            assertEquals(x.flatten().map { Frac.of(it.toInt()) }, nums[1])
        }
    }

    /** Pins: only the exams' shapes. */
    @Test fun drawsOnlyTheExamsShapes() {
        repeat(2000) { seed ->
            val r = Random(seed)
            val v = r.vlastnostCase()
            when (v.kind) {
                VlastnostKind.EXAMPLE -> assertTrue((v.f == Field.Zp(5) && v.rank == 1) || (v.f == Field.R && v.rank == 2)) // 14. 1. 2026, 11. 1. 2024
                VlastnostKind.LIST -> assertEquals(Field.Zp(2), v.f) // 22. 1. 2024, 27. 1. 2025
                VlastnostKind.SINGULAR_RANK -> assertTrue(v.n in 5..7) // 19. 12. 2024: rank 6
                VlastnostKind.DIAG_ZEROS -> assertTrue(v.n in 8..10) // 7. 2. 2024: 10 × 10
                VlastnostKind.DET_VALUES -> assertEquals(Field.Zp(3), v.f) // 4. 1. 2024 3C
                VlastnostKind.DET_SQUARE -> assertTrue(v.c in 2..11) // 4. 1. 2024 3E: 7
            }
            val c = r.rovnicaCase() // 14. 1. 2026: A ∈ R^{3,3} with det ±1, B with entries −1..3, two rows or two columns
            assertEquals(3, c.a.m); assertEquals(3, c.a.n)
            assertTrue(c.a.rows.flatten().all { it.den == 1L && it.num in -2..3 })
            assertTrue(c.b.rows.flatten().all { it.den == 1L && it.num in -1..3 })
            assertEquals(if (c.left) 3 to 2 else 2 to 3, c.b.m to c.b.n)
        }
        val kinds = (0 until 2000).map { Random(it).vlastnostCase().kind }.toSet()
        assertEquals(VlastnostKind.entries.toSet(), kinds)
    }
}
