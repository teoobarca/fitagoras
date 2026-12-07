package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.Answer
import dev.hamper.tabula.la.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * The numbers the kapitola 5 lessons rest on, recomputed from the definition (a brute-force sum over S_n, independent
 * of GEM), and the judges of the student's own permutations against every permutation of S_4.
 */
class Chapter5ContentTest {
    private val R = Field.R

    @Test fun lesson_examples_by_the_definition() {
        // Klouda's 3×3 read off his six Sarrus products, and the slides' 4×4 he computed by GEM (det = 10)
        assertEquals((-119).q(), R.detByDefinition(KloudaSarrus))
        assertEquals(10.q(), R.detByDefinition(SlideDet))
        assertEquals(10.q(), KloudaWalk.det)
        assertTrue(KloudaWalk.end.isUpperTriangular())
        // skúška 2. 2. 2026, 3D: det(5A⁻¹) = 5²·3⁻¹ in Z_7 = 6, checked on a real matrix with det 3
        val z7 = Field.Zp(7)
        val a = z7.mat(listOf(listOf(1, 0), listOf(0, 3)))
        val inv = z7.inverse(a)!!
        assertEquals(6.q(), z7.detByDefinition(Mat(inv.rows.map { r -> r.map { z7.mul(5.q(), it) } })))
        // the textbook's question after Důsledek 5.27: det A = 2, det B = 5 in Z_7, det(A²B⁻¹) = 5
        val aa = z7.mat(listOf(listOf(2, 0), listOf(0, 1))); val bb = z7.mat(listOf(listOf(5, 0), listOf(0, 1)))
        assertEquals(5.q(), z7.detByDefinition(z7.times(z7.times(aa, aa), z7.inverse(bb)!!)))
    }

    @Test fun nonzero_summands_by_inclusion_exclusion_and_brute_force() {
        // MARAST 13922: two zeros in different rows and columns of a 4×4 matrix leave 14 nonzero summands
        val zeros = setOf(0 to 1, 2 to 3)
        assertEquals(14, permutations(4).count { pi -> pi.indices.none { i -> i to pi[i] - 1 in zeros } })
        // skúška 11. 1. 2024: more than 150 summands means at least 6×6 (5! = 120, 6! = 720)
        assertEquals(6, (1..10).first { factorial(it) > 150 })
    }

    @Test fun sign_judges_match_brute_force() {
        for (seed in 0 until 80) {
            val ex = k5ScitanecExercise(Random(seed))
            val answers = ArrayList<Any>()
            for (build in ex.parts) {
                val part = build(answers)
                val v = part.answer as? Answer.Vectors ?: continue
                // every permutation of S_4 (and a few non-permutations) judged; at least one right, and the example right
                assertTrue(ex.prompt, v.check(v.example).ok)
                val oks = permutations(4).filter { p -> v.check(listOf(listOf(p.map { it.q() }))).ok }
                assertTrue(ex.prompt, oks.isNotEmpty() && oks.size < 24)
                for (p in permutations(4)) {
                    val ok = v.check(listOf(listOf(p.map { it.q() }))).ok
                    // a judge accepts only a summand of the asked sign; the negative-summand task also needs it nonzero
                    if ("záporným" in part.q) assertEquals(p.sgn() == -1 && !nonzeroBlocked(ex.prompt, p), ok)
                    else assertEquals(p.sgn() == -productPerm(ex.prompt).sgn(), ok)
                }
                assertTrue(!v.check(listOf(listOf(listOf(1, 1, 2, 3).map { it.q() }))).ok)
                answers.add(v.example)
            }
        }
    }

    @Test fun parameter_determinant_agrees_with_the_definition() {
        for (seed in 0 until 120) {
            val ex = k5ParameterExercise(Random(seed))
            val body = Regex("""\\begin\{pmatrix\}(.*?)\\end\{pmatrix\}""").find(ex.prompt)!!.groupValues[1]
            val cells = body.split("\\\\").map { r -> r.split("&").map(::linear) }
            val coef = (ex.parts[0](emptyList()).answer as Answer.Numbers).expected
            for (a in -4..4) {
                val m = Mat(cells.map { row -> row.map { (k, b) -> (k * a + b).q() } })
                assertEquals(ex.prompt, R.detByDefinition(m), coef[0] * (a * a * a).q() + coef[1] * (a * a).q() + coef[2] * a.q() + coef[3])
            }
        }
    }

    /** "2a-3", "a+1", "-a", "5", "0" as (k, b) of k·a + b, read from the prompt independently of the generator. */
    private fun linear(t: String): Pair<Int, Int> {
        val s = t.trim()
        if ('a' !in s) return 0 to s.toInt()
        val (ka, rest) = s.split('a', limit = 2)
        val k = when (ka) { "" -> 1; "-" -> -1; else -> ka.toInt() }
        return k to (if (rest.isEmpty()) 0 else rest.toInt())
    }

    /** The permutation of the product of letters in [prompt] ("součinu $d\cdot g\cdot m\cdot j$"), a = a_11 … p = a_44. */
    private fun productPerm(prompt: String): Perm {
        val letters = Regex("""součinu \$([a-p](?:\\cdot [a-p])*)\$""").find(prompt)!!.groupValues[1].split("\\cdot ").map { it.trim()[0] - 'a' }
        val pi = IntArray(4); for (x in letters) pi[x / 4] = x % 4 + 1
        return pi.toList()
    }

    /** Whether π takes a zero of the matrix written in [prompt] (a pmatrix of integers), read independently of the generator. */
    private fun nonzeroBlocked(prompt: String, p: Perm): Boolean {
        val body = Regex("""\\begin\{pmatrix\}(.*?)\\end\{pmatrix\}""").find(prompt)!!.groupValues[1]
        val rows = body.split("\\\\").map { r -> r.split("&").map { it.trim().toInt() } }
        return p.indices.any { i -> rows[i][p[i] - 1] == 0 }
    }
}
