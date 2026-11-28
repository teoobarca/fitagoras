package dev.hamper.tabula.la

import dev.hamper.tabula.data.la1.mat
import dev.hamper.tabula.data.la1.times
import dev.hamper.tabula.data.la1.transpose
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Permutations against the textbook's and the lectures' own numbers, and the determinant by GEM (Postup 5.29) against
 * the definition (Definice 5.12, a brute-force sum over S_n) on many random matrices over R and Z_p.
 */
class DetTest {
    private val R = Field.R

    @Test fun permutations_as_the_textbook_and_lectures_count_them() {
        // Příklad 5.8: four inversions (3,1), (3,2), (5,2), (5,4), sgn = 1
        assertEquals(listOf(3 to 1, 3 to 2, 5 to 2, 5 to 4), listOf(3, 1, 5, 2, 4).inversions())
        assertEquals(1, listOf(3, 1, 5, 2, 4).sgn())
        // the composition of the textbook (subsec. Skládání permutací) and the inverses of the slides
        val pi = listOf(3, 1, 5, 2, 4); val sigma = listOf(1, 5, 4, 3, 2)
        assertEquals(listOf(3, 4, 2, 5, 1), pi after sigma)
        assertEquals(listOf(4, 1, 2, 5, 3), sigma after pi)
        assertEquals(listOf(2, 4, 1, 5, 3), pi.inverse())
        assertEquals(listOf(1, 5, 4, 3, 2), sigma.inverse())
        // Krásenský, 27. 11.: (4,2,1,5,3) has five inversions; Kleprlík, 24. 11.: (2,5,4,3,1) has seven
        assertEquals(5, listOf(4, 2, 1, 5, 3).inversions().size)
        assertEquals(7, listOf(2, 5, 4, 3, 1).inversions().size)
        // τ_13 in S_5 is (3,2,1,4,5) (Definice 5.5), and every transposition has sign -1 (Příklad 5.10)
        assertEquals(listOf(3, 2, 1, 4, 5), transposition(5, 1, 3))
        for (n in 2..6) for (i in 1..n) for (j in 1..n) if (i != j) assertEquals(-1, transposition(n, i, j).sgn())
        assertEquals(720, permutations(6).size)
        assertEquals(permutations(4).size, permutations(4).toSet().size)
    }

    @Test fun sign_is_multiplicative_and_the_inverse_keeps_it() {
        // Věta 5.47 and Důsledek 5.49, over all of S_4 × S_4
        val s4 = permutations(4)
        for (p in s4) {
            assertEquals(p.sgn(), p.inverse().sgn())
            assertEquals((1..4).toList(), p after p.inverse())
            for (q in s4) assertEquals(p.sgn() * q.sgn(), (p after q).sgn())
        }
    }

    @Test fun textbook_and_lecture_determinants() {
        assertEquals(5.q(), R.detByDefinition(R.mat(listOf(listOf(2, 3), listOf(-1, 1)))))                          // Příklad 5.13
        assertEquals(Frac.ZERO, R.detByDefinition(R.mat(listOf(listOf(1, 2, 3), listOf(1, 0, -1), listOf(3, 2, 1))))) // Příklad 5.14
        assertEquals((-1).q(), R.detByDefinition(R.mat(listOf(listOf(0, 1, 0, 0), listOf(1, 0, 0, 0), listOf(0, 0, 1, 0), listOf(0, 0, 0, 1))))) // Varování 5.15
        assertEquals(52.q(), R.detWalk(R.mat(listOf(listOf(2, 7, 1), listOf(1, 2, 3), listOf(3, -2, 5)))).det)         // Příklad 5.31
        // the slides' 4×4 example; Klouda, 25. 11. (1:29–1:32): det = 10
        val slide = R.mat(listOf(listOf(2, 4, 0, 0), listOf(2, 4, 1, 4), listOf(4, 3, 1, 2), listOf(3, 6, 0, 1)))
        assertEquals(10.q(), R.detByDefinition(slide)); assertEquals(10.q(), R.detWalk(slide).det)
        // Klouda's 2×2 (6 + 1 = 7) and his Sarrus example read off the board: -18 + 64 + 35 - 84 - 120 + 4
        assertEquals(7.q(), R.detByDefinition(R.mat(listOf(listOf(3, 1), listOf(-1, 2)))))
        assertEquals((-119).q(), R.detByDefinition(R.mat(listOf(listOf(3, 4, 7), listOf(1, 6, 8), listOf(2, 5, -1)))))
        // Kleprlík, 24. 11.: det((1,2),(3,4)) = 1·4 - 2·3 = -2
        assertEquals((-2).q(), R.detByDefinition(R.mat(listOf(listOf(1, 2), listOf(3, 4)))))
    }

    @Test fun gem_walk_agrees_with_the_definition() {
        val r = Random(5)
        repeat(400) { k ->
            val f: Field = listOf(R, Field.Zp(2), Field.Zp(3), Field.Zp(5), Field.Zp(7))[k % 5]
            val n = 2 + k % 4
            val m = f.mat(List(n) { List(n) { if (r.nextInt(4) == 0) 0 else r.nextInt(-4, 5) } })
            val w = f.detWalk(m)
            assertTrue(w.end.isUpperTriangular())
            assertEquals("$f $m", f.detByDefinition(m), w.det)
            // each step's factor is what the definition says: det(before) = factor · det(after)
            var before = w.start
            for (s in w.steps) {
                assertEquals(f.detByDefinition(before), f.mul(s.factor, f.detByDefinition(s.after)))
                assertTrue(s.ops.all { it.kind == s.ops[0].kind })
                before = s.after
            }
            if (f is Field.R && m.rows.flatten().all { it.isInt }) assertTrue("integers stay integers: ${w.end}", w.steps.all { s -> s.after.rows.flatten().all { it.isInt } })
        }
    }

    @Test fun product_transpose_and_inverse_rules_hold() {
        val r = Random(9)
        repeat(150) { k ->
            val f: Field = listOf(R, Field.Zp(5), Field.Zp(7))[k % 3]
            val n = 2 + k % 3
            val a = f.mat(List(n) { List(n) { r.nextInt(-3, 4) } }); val b = f.mat(List(n) { List(n) { r.nextInt(-3, 4) } })
            assertEquals(f.mul(f.detByDefinition(a), f.detByDefinition(b)), f.detByDefinition(f.times(a, b)))  // Věta 5.25
            assertEquals(f.detByDefinition(a), f.detByDefinition(a.transpose()))                                  // Věta 5.28
        }
    }
}
