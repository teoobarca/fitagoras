package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.Answer
import dev.hamper.tabula.data.Exercise
import dev.hamper.tabula.data.Part
import dev.hamper.tabula.la.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Similarity and diagonalisation pinned to the regular exams: the papers' own matrices go through the generators' code
 * and give the papers' answers (worked by hand here: Riemann 26. 1. 2026, Eukleides 14. 1. 2026, Tarski 19. 1. 2026,
 * Frobenius 31. 1. 2024, Boole 17. 1. 2024), and every generated task is recomputed with no code of the generators:
 * eigenvalues and ν_a from det(B − tE) by the definition, ν_g by rank, products by the row-times-column rule, N^k by
 * repeated multiplication.
 */
class Chapter6DiagTest {
    private val R = Field.R
    private fun mat(vararg rows: List<Int>) = Mat(rows.map { r -> r.map { it.q() } })
    private fun fr(vararg rows: List<Pair<Int, Int>>) = Mat(rows.map { r -> r.map { (a, b) -> Frac.of(a.toLong(), b.toLong()) } })
    private fun shift(a: Mat, t: Frac) = Mat(a.rows.mapIndexed { i, r -> r.mapIndexed { j, x -> if (i == j) x - t else x } })
    private fun mul(a: Mat, b: Mat) = Mat(a.rows.map { r -> (0 until b.n).map { j -> r.indices.fold(Frac.ZERO) { acc, k -> acc + r[k] * b[k, j] } } })
    private fun mulV(a: Mat, v: Vec) = a.rows.map { r -> r.indices.fold(Frac.ZERO) { acc, k -> acc + r[k] * v[k] } }
    private fun cols(vs: List<Vec>) = Mat(vs[0].indices.map { i -> vs.map { it[i] } })
    private fun diag(d: List<Frac>) = Mat(d.indices.map { i -> d.indices.map { j -> if (i == j) d[i] else Frac.ZERO } })
    private fun pow(a: Mat, k: Int) = (1 until k).fold(a) { acc, _ -> mul(acc, a) }
    private fun Mat.plus(o: Mat) = Mat(rows.indices.map { i -> rows[i].indices.map { j -> this[i, j] + o[i, j] } })
    private fun Mat.times(k: Frac) = Mat(rows.map { r -> r.map { it * k } })
    private fun Frac.pow(k: Int) = (1..k).fold(Frac.ONE) { acc, _ -> acc * this }

    /** ν_a of every integer eigenvalue: how often t − λ divides det(B − tE), counted by the derivative-free test on many points. */
    private fun nuA(a: Mat): Map<Frac, Int> {
        val n = a.n
        val roots = (-20..20).filter { R.detByDefinition(shift(a, it.q())).isZero }
        fun tries(rest: List<Int>, left: Int): List<Map<Int, Int>> =
            if (rest.isEmpty()) (if (left == 0) listOf(emptyMap()) else emptyList())
            else (1..left - rest.size + 1).flatMap { k -> tries(rest.drop(1), left - k).map { it + (rest[0] to k) } }
        val m = tries(roots, n).first { m -> (40..40 + n).all { t ->
            R.detByDefinition(shift(a, t.q())) == m.entries.fold(if (n % 2 == 0) Frac.ONE else -Frac.ONE) { acc, (l, k) -> acc * (t - l).q().pow(k) }
        } }
        return m.mapKeys { it.key.q() }
    }
    private fun nuG(a: Mat, l: Frac) = a.n - R.rank(shift(a, l).rows)
    private fun diagonalisable(a: Mat) = nuA(a).all { (l, k) -> nuG(a, l) == k }
    /** Every part as the student meets it: each sees the correct answers to the parts before it. */
    private fun parts(ex: Exercise): List<Part> {
        val answers = ArrayList<Any>()
        return ex.parts.map { build ->
            build(answers.toList()).also { p ->
                answers += when (val a = p.answer) {
                    is Answer.Choice -> a.correct
                    is Answer.Numbers -> a.expected
                    is Answer.Vectors -> a.example
                    is Answer.Pick -> (0 until (1 shl a.options.size)).map { m -> a.options.indices.filter { m shr it and 1 == 1 }.toSet() }.first { it.size in a.count && a.ok(it) }
                    else -> error("unexpected answer ${a::class.simpleName}")
                }
            }
        }
    }
    private fun vectors(p: Part) = p.answer as Answer.Vectors

    // ---- the papers' own matrices -------------------------------------------------------------------------------

    private fun caseOf(a: Mat, v: Vztah, given: List<Int>? = null, within: Boolean = false) =
        DiagCase(EigenCase(a, given, within, nuA(a).entries.sortedBy { it.key }.map { it.key to it.value }), v)

    @Test fun riemann_2026_is_diagonalisable_with_the_hand_worked_p() {
        // B has σ = {−2, −1, 1}: (B − E)x = θ gives (3, 1, 0), (B + 2E)x = θ gives (0, 1, 0), (B + E)x = θ gives (1, −1, −2).
        val b = mat(listOf(1, 0, 1), listOf(1, -2, 1), listOf(0, 0, -1))
        val c = caseOf(b, Vztah.PD)
        val ps = parts(k6DiagExercise(c))
        assertEquals(0, (ps[2].answer as Answer.Choice).correct)
        assertEquals(0, (ps[3].answer as Answer.Choice).correct)
        val d = listOf(-2, -1, 1).map { it.q() }
        val p = cols(listOf(listOf(0, 1, 0), listOf(1, -1, -2), listOf(3, 1, 0)).map { v -> v.map { it.q() } })
        assertEquals(mul(b, p), mul(p, diag(d)))
        val cs = vectors(ps[5])
        assertTrue(cs.check(listOf(listOf(0, 1, 0), listOf(1, -1, -2), listOf(3, 1, 0)).map { v -> listOf(v.map { it.q() }) }).ok)
        // the same columns in another order than D: no
        assertFalse(cs.check(listOf(listOf(3, 1, 0), listOf(1, -1, -2), listOf(0, 1, 0)).map { v -> listOf(v.map { it.q() }) }).ok)
        // multiples of the eigenvectors are as good
        assertTrue(cs.check(listOf(listOf(0, -2, 0), listOf(-1, 1, 2), listOf(6, 2, 0)).map { v -> listOf(v.map { it.q() }) }).ok)
    }

    @Test fun eukleides_and_dirichlet_are_not_diagonalisable() {
        // Eukleides 14. 1. 2026: λ = 2 double, B − 2E has rank 2, ν_g = 1. Dirichlet 6. 1. 2025: λ = 2 double, ν_g = 1.
        for ((b, v) in listOf(mat(listOf(2, -3, 0), listOf(0, 3, 0), listOf(4, 1, 2)) to Vztah.DP, mat(listOf(2, 0, -4), listOf(-3, 2, -1), listOf(0, 0, -2)) to Vztah.DQ)) {
            assertEquals(1, nuG(b, 2.q()))
            val ex = k6DiagExercise(caseOf(b, v))
            val ps = parts(ex)
            assertEquals(3, ps.size)
            assertEquals(1, (ps[2].answer as Answer.Choice).correct)
            assertEquals(emptyList<String>(), ex.solution(emptyList()).problems())
        }
    }

    @Test fun bolzano_2025_and_jarnik_2026_are_diagonalisable_in_the_free_relation() {
        val bolzano = mat(listOf(1, -1, -1, 2), listOf(-2, 0, -2, 4), listOf(-1, -1, 1, 2), listOf(-3, -3, -3, 8))
        val jarnik = mat(listOf(1, -2, -4, 6), listOf(-2, 1, -4, 6), listOf(-2, -2, -1, 6), listOf(-2, -2, -4, 9))
        for ((b, c) in listOf(bolzano to caseOf(bolzano, Vztah.VOLNY, listOf(2, 4)), jarnik to caseOf(jarnik, Vztah.VOLNY, listOf(1, 2, 3), true))) {
            assertTrue(diagonalisable(b))
            val ex = k6DiagExercise(c)
            val ps = parts(ex)
            val k = ps.indexOfFirst { (it.answer as? Answer.Choice)?.options?.size == 3 && it.q.contains("diagonalizovateľná") }
            assertEquals(0, (ps[k].answer as Answer.Choice).correct)
            assertEquals(0, (ps[k + 1].answer as Answer.Choice).correct)
            val cs = vectors(ps[k + 3])
            assertTrue(cs.check(cs.example).ok)
            val s = cols(cs.example.map { it[0] })
            assertEquals(mul(b, s), mul(s, diag((ps[k + 2].answer as Answer.Numbers).expected)))
        }
    }

    @Test fun tarski_2026_n_to_the_k_as_worked_by_hand() {
        // N = (3 −1; 4 −2): λ = −1 with (1, 4), λ = 2 with (1, 1); P = (1 1; 4 1), P⁻¹ = (−1/3 1/3; 4/3 −1/3),
        // N^k = (−1)^k X + 2^k Y with X = (−1/3 1/3; −4/3 4/3), Y = (4/3 −1/3; 4/3 −1/3).
        val m = mat(listOf(-2, 0), listOf(2, 1)); val n = mat(listOf(3, -1), listOf(4, -2))
        val c = MocninaCase(Dvojica.ROZNE, m, n, listOf(-1.q() to listOf(1, 4).map { it.q() }, 2.q() to listOf(1, 1).map { it.q() }))
        assertEquals(fr(listOf(-1 to 3, 1 to 3), listOf(-4 to 3, 4 to 3)), c.x)
        assertEquals(fr(listOf(4 to 3, -1 to 3), listOf(4 to 3, -1 to 3)), c.y)
        val ps = parts(k6MocninaExercise(c))
        assertEquals(1, (ps[5].answer as Answer.Choice).correct)       // not similar: spectra differ, det −2 both
        assertEquals(R.detByDefinition(m), R.detByDefinition(n))
        assertEquals(0, (ps[6].answer as Answer.Choice).correct)
        val xy = (ps[7].answer as Answer.Numbers).expected
        for (k in 1..5) assertEquals(pow(n, k), c.x.times((-1).q().pow(k)).plus(c.y.times(2.q().pow(k))))
        assertEquals(c.x.rows.flatten() + c.y.rows.flatten(), xy)
    }

    @Test fun frobenius_2024_m_and_n_are_similar_through_r() {
        val m = mat(listOf(-1, -3), listOf(2, 4)); val n = mat(listOf(1, 3), listOf(0, 2))
        val c = MocninaCase(Dvojica.ROVNAKE, m, n, emptyList())
        val ps = parts(k6MocninaExercise(c))
        assertEquals(0, (ps[5].answer as Answer.Choice).correct)
        val d = (ps[6].answer as Answer.Numbers).expected
        assertEquals(listOf(1.q(), 2.q()), d)
        val pM = cols(vectors(ps[7]).example.map { it[0] }); val pN = cols(vectors(ps[8]).example.map { it[0] })
        assertTrue(vectors(ps[7]).check(vectors(ps[7]).example).ok)
        // R = P_N P_M⁻¹ and M = R⁻¹ N R, checked as R M = N R
        val r = mul(pN, R.inverse(pM)!!)
        assertEquals(mul(r, m), mul(n, r))
        assertEquals(0, (ps[9].answer as Answer.Choice).correct)
    }

    @Test fun boole_2024_a_to_the_k_from_two_eigenpairs() {
        // λ = 2 with (2, 1), λ = −1 with (1, 1): P = (2 1; 1 1), P⁻¹ = (1 −1; −1 2), X = (2 −2; 1 −1), Y = (−1 2; −1 2), A = (5 −6; 3 −4).
        val a = mat(listOf(5, -6), listOf(3, -4))
        val c = MocninaCase(Dvojica.VEKTORY, a, a, listOf(2.q() to listOf(2, 1).map { it.q() }, -1.q() to listOf(1, 1).map { it.q() }))
        assertEquals(mat(listOf(2, -2), listOf(1, -1)), c.x)
        assertEquals(mat(listOf(-1, 2), listOf(-1, 2)), c.y)
        for (k in 1..5) assertEquals(pow(a, k), c.x.times(2.q().pow(k)).plus(c.y.times((-1).q().pow(k))))
    }

    // ---- every generated task --------------------------------------------------------------------------------------

    @Test fun diag_exercises_are_exact_and_draw_every_relation_and_verdict() {
        val seen = HashSet<String>()
        for (seed in 0 until 600) {
            val c = Random(seed).diagCase()
            val ex = k6DiagExercise(c)
            val a = c.e.a
            val msg = "seed $seed: ${ex.prompt}"
            val ps = parts(ex)
            val ok = diagonalisable(a)
            val dec = ps.indexOfFirst { it.q.contains("diagonalizovateľná?") }
            assertEquals(msg, if (ok) 0 else 1, (ps[dec].answer as Answer.Choice).correct)
            assertEquals(msg, if (ok) dec + 4 else dec + 1, ps.size)
            seen += "${c.v} ${if (ok) "áno" else "nie"}"
            assertTrue(msg, ex.prompt.contains(c.v.rel) || c.v == Vztah.VOLNY)
            if (ok) {
                val d = (ps[dec + 2].answer as Answer.Numbers).expected
                assertEquals(msg, nuA(a).entries.sortedBy { it.key }.flatMap { (l, k) -> List(k) { l } }, d)
                val cs = vectors(ps[dec + 3])
                assertTrue(msg, cs.check(cs.example).ok)
                val s = cols(cs.example.map { it[0] })
                assertEquals(msg, mul(a, s), mul(s, diag(d)))
                assertTrue(msg, R.rank(s.rows) == a.n)
                // the student's own order of D: the columns follow it
                val mine = d.reversed()
                val own = ex.parts[dec + 3](List(dec + 2) { 0 } + listOf(mine))
                val ocs = own.answer as Answer.Vectors
                assertTrue(msg, ocs.check(ocs.example).ok)
                assertEquals(msg, mul(a, cols(ocs.example.map { it[0] })), mul(cols(ocs.example.map { it[0] }), diag(mine)))
                // a column of zeros, and two equal columns, are refused
                assertFalse(msg, cs.check(listOf(listOf(List(a.n) { Frac.ZERO })) + cs.example.drop(1)).ok)
                assertFalse(msg, cs.check(listOf(cs.example[0], cs.example[0]) + cs.example.drop(2)).ok)
            }
            assertEquals(msg, emptyList<String>(), ex.solution(emptyList()).problems())
        }
        assertEquals(setOf("PD áno", "PD nie", "DP áno", "DP nie", "DQ áno", "DQ nie", "VOLNY áno"), seen)
    }

    @Test fun pair_exercises_are_the_papers_shape_and_exact() {
        val seen = HashSet<Dvojica>()
        for (seed in 0 until 600) {
            val c = Random(seed).mocninaCase()
            seen += c.v
            val ex = k6MocninaExercise(c)
            val msg = "seed $seed: ${ex.prompt}"
            assertEquals(msg, emptyList<String>(), ex.solution(emptyList()).problems())
            val ps = parts(ex)
            val (l1, l2) = c.pairs.map { it.first }
            val target = if (c.v == Dvojica.ROVNAKE) null else c.n
            if (target != null) {
                for ((l, v) in c.pairs) assertEquals(msg, v.map { it * l }, mulV(target, v))
                assertTrue(msg, l1 != l2 && !l1.isZero && !l2.isZero)
                for (k in 1..4) assertEquals(msg, pow(target, k), c.x.times(l1.pow(k)).plus(c.y.times(l2.pow(k))))
                assertEquals(msg, c.x.rows.flatten() + c.y.rows.flatten(), (ps.last().answer as Answer.Numbers).expected)
            }
            if (c.v == Dvojica.VEKTORY) { assertTrue(msg, c.pairs.all { (_, v) -> v.all { it.isInt && kotlin.math.abs(it.num) <= 2 } }); continue }
            val sm = nuA(c.m); val sn = nuA(c.n)
            assertTrue(msg, sm.size == 2 && sn.size == 2 && (sm.keys + sn.keys).all { it.isInt && kotlin.math.abs(it.num) in 1..3 })
            fun tri(a: Mat) = a[0, 1].isZero != a[1, 0].isZero
            fun general(a: Mat) = a.rows.all { r -> r.all { !it.isZero && it.isInt && kotlin.math.abs(it.num) <= 4 } }
            val similar = sm.keys == sn.keys
            assertEquals(msg, c.v == Dvojica.ROVNAKE, similar)
            assertEquals(msg, if (similar) 0 else 1, (ps[5].answer as Answer.Choice).correct)
            if (c.v == Dvojica.ROZNE) {
                assertTrue(msg, tri(c.m) && general(c.n))
                assertEquals(msg, R.detByDefinition(c.m), R.detByDefinition(c.n))
            } else {
                assertTrue(msg, general(c.m) && tri(c.n))
                val pM = cols(vectors(ps[7]).example.map { it[0] }); val pN = cols(vectors(ps[8]).example.map { it[0] })
                val r = mul(pN, R.inverse(pM)!!)
                assertEquals(msg, mul(r, c.m), mul(c.n, r))
            }
        }
        assertEquals(Dvojica.entries.toSet(), seen)
    }
}
