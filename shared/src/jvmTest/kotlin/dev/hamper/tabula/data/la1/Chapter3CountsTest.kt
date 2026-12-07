package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.la.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * The matrix counts of Chapter3Counts.kt against brute force: every matrix of Z_p^{2,2} for p = 5, 7, 11 and of
 * Z_p^{3,3} for p = 3, 5 enumerated, its rank from minors computed here; the papers' own numbers; and the shapes the
 * generator may draw (only the exams it names).
 */
class Chapter3CountsTest {
    private fun mod(x: Long, p: Int) = ((x % p) + p) % p

    /** Rank of a 3×3 over Z_p from its minors. */
    private fun rank3(a: IntArray, p: Int): Int {
        fun e(i: Int, j: Int) = a[3 * i + j].toLong()
        val det = e(0, 0) * (e(1, 1) * e(2, 2) - e(1, 2) * e(2, 1)) - e(0, 1) * (e(1, 0) * e(2, 2) - e(1, 2) * e(2, 0)) + e(0, 2) * (e(1, 0) * e(2, 1) - e(1, 1) * e(2, 0))
        if (mod(det, p) != 0L) return 3
        for (i1 in 0..2) for (i2 in i1 + 1..2) for (j1 in 0..2) for (j2 in j1 + 1..2)
            if (mod(e(i1, j1) * e(i2, j2) - e(i1, j2) * e(i2, j1), p) != 0L) return 2
        return if (a.any { it != 0 }) 1 else 0
    }

    private fun brute2(p: Int, keep: (Int, Int, Int, Int) -> Boolean): Long {
        var n = 0L
        for (a in 0 until p) for (b in 0 until p) for (c in 0 until p) for (d in 0 until p) if (keep(a, b, c, d)) n++
        return n
    }

    private fun brute3(p: Int, keep: (IntArray, Int) -> Boolean): Long {
        val a = IntArray(9); var n = 0L
        fun go(k: Int) { if (k == 9) { if (keep(a, rank3(a, p))) n++; return }; for (x in 0 until p) { a[k] = x; go(k + 1) } }
        go(0)
        return n
    }

    private fun answers(c: CountCase) = k3CountExercise(c).parts.let { ps ->
        val given = ArrayList<Any>()
        ps.map { b -> val a = b(given).answer as Answer.Numbers; given.add(a.expected); a.expected[0].num }
    }

    @Test fun countsAgainstBruteForce() {
        for (p in listOf(5, 7, 11)) {
            assertEquals(brute2(p) { a, b, c, d -> a * b * c * d != 0 && mod(a.toLong() * d - b.toLong() * c, p) != 0L }, answers(CountCase(CountKind.NONZERO_REGULAR, p)).last())
            assertEquals(brute2(p) { a, b, c, d -> a * b * c * d != 0 && mod(a.toLong() * d - b.toLong() * c, p) == 1L }, answers(CountCase(CountKind.NONZERO_DET1, p)).last())
            assertEquals((p - 1).toLong(), answers(CountCase(CountKind.RANK1_1X1, p)).last())
        }
        for (p in listOf(3, 5)) {
            assertEquals(brute3(p) { _, r -> r == 2 }, countAnswers(CountCase(CountKind.RANK2_3X3, p)).last())
            assertEquals(brute3(p) { _, r -> r == 1 }, countAnswers(CountCase(CountKind.RANK2_3X3, p))[2])
            assertEquals(brute3(p) { _, r -> r == 3 }, countAnswers(CountCase(CountKind.RANK2_3X3, p))[1])
            assertEquals(brute3(p) { a, r -> r == 3 && a[0] == 0 }, countAnswers(CountCase(CountKind.CORNER_ZERO, p)).last())
            assertEquals(brute3(p) { a, r -> r == 3 && a[0] != 0 }, countAnswers(CountCase(CountKind.CORNER_NONZERO, p)).last())
        }
    }

    @Test fun papersNumbers() {
        assertEquals(6L, answers(CountCase(CountKind.RANK1_1X1, 7)).last()) // 17. 12. 2025 3A
        assertEquals(461280L, answers(CountCase(CountKind.RANK2_3X3, 5)).last()) // 19. 12. 2024 4E
        assertEquals(1080L, answers(CountCase(CountKind.NONZERO_REGULAR, 7)).last()) // 2. 2. 2026 4E
        assertEquals(180L, answers(CountCase(CountKind.NONZERO_DET1, 7)).last()) // 26. 1. 2026 3E and 3D
        assertEquals(4741632L, answers(CountCase(CountKind.CORNER_ZERO, 7)).last()) // 15. 1. 2025 Bolzano 3E
        assertEquals(29042496L, answers(CountCase(CountKind.CORNER_NONZERO, 7)).last()) // 15. 1. 2025 Kurzweil 3E
    }

    /** Pins: the papers' p (7; 5 for rank 2) and 5 or 11 next to it, nothing else. */
    @Test fun drawsOnlyTheExamsShapes() {
        val seen = HashSet<CountKind>()
        repeat(2000) { seed ->
            val c = Random(seed).countCase(); seen += c.kind
            when (c.kind) {
                CountKind.RANK1_1X1 -> assertTrue(c.p in setOf(5, 7, 11))
                CountKind.RANK2_3X3 -> assertEquals(5, c.p)
                else -> assertTrue(c.p in setOf(5, 7))
            }
        }
        assertEquals(CountKind.entries.toSet(), seen)
    }
}
