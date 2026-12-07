package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.la.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * The counts of Chapter4Counts.kt against brute force over Z_p (every point, tuple, equation, subspace or right-hand side
 * enumerated, nothing taken from the formulas), the papers' own numbers, and the shapes the generator may draw: only
 * those of the regular exams it names.
 */
class Chapter4CountsTest {
    private fun answers(ex: Exercise): List<Answer> {
        val given = ArrayList<Any>()
        return ex.parts.map { b ->
            val a = b(given).answer
            given.add(when (a) { is Answer.Choice -> a.correct; is Answer.Numbers -> a.expected; is Answer.Vectors -> a.example; else -> Unit })
            a
        }
    }
    private fun nums(ex: Exercise) = answers(ex).filterIsInstance<Answer.Numbers>().map { it.expected[0].num }

    private fun all(p: Int, n: Int): List<List<Int>> = FiniteSpace(p, n).all()
    private fun dot(p: Int, a: List<Int>, x: List<Int>) = a.indices.sumOf { a[it] * x[it] } % p
    private fun ints(v: Vec) = v.map { it.num.toInt() }

    /** The points of the smallest variety through [pts], enumerated: the first point plus every combination of the differences. */
    private fun variety(p: Int, pts: List<List<Int>>): Set<List<Int>> {
        val s = FiniteSpace(p, pts[0].size)
        val diffs = pts.drop(1).map { q -> q.indices.map { s.mod(q[it] - pts[0][it]) } }
        return s.elements(s.span(diffs)).map { s.add(pts[0], it) }.toSet()
    }

    /** (a, u_1, …, u_k) with a in W and (u_i) LN spanning Z(W): every parametric description, enumerated. */
    private fun bruteParametric(p: Int, w: Set<List<Int>>, k: Int): Long {
        val s = FiniteSpace(p, w.first().size)
        val dir = w.map { v -> v.indices.map { s.mod(v[it] - w.first()[it]) } }.toSet()
        fun tuples(left: Int, acc: List<List<Int>>): Long = if (left == 0) (if (s.isLN(acc)) 1L else 0L)
            else dir.filter { it != s.zero }.sumOf { tuples(left - 1, acc + listOf(it)) }
        return w.size * tuples(k, emptyList())
    }

    @Test fun parametric_descriptions_against_brute_force() {
        for ((p, pts) in listOf(3 to listOf(listOf(1, 1, 1, 1), listOf(2, 1, 0, 1)), 5 to listOf(listOf(1, 1, 1, 1), listOf(2, 3, 1, 4)),
            3 to listOf(listOf(1, 0, 2), listOf(0, 1, 1), listOf(2, 2, 0)), 3 to listOf(listOf(0, 0, 1, 2), listOf(1, 0, 0, 1), listOf(2, 1, 1, 0)))) {
            val w = variety(p, pts); val k = Field.Zp(p).affineDim(pts.map { v -> v.map { it.q() } })
            assertEquals("$pts over Z_$p", bruteParametric(p, w, k), parametricCount(p, k))
        }
        // 14. 1. 2026: Jarník Z_3^4 and Kurzweil Z_5^4 lines; 22. 1. 2024: dimension 3 over Z_5
        assertEquals(6L, parametricCount(3, 1)); assertEquals(20L, parametricCount(5, 1))
        assertEquals(125L * 124 * 120 * 100, parametricCount(5, 3))
    }

    /** Every system (A | b) with [e] rows whose solution set is exactly [w], enumerated. */
    private fun bruteSystems(p: Int, w: Set<List<Int>>, e: Int): Long {
        val n = w.first().size
        val rows = all(p, n + 1)
        val space = all(p, n)
        fun count(left: Int, acc: List<List<Int>>): Long = if (left == 0) {
            if (space.filter { x -> acc.all { r -> dot(p, r.take(n), x) == r[n] } }.toSet() == w) 1L else 0L
        } else rows.filter { r -> w.all { x -> dot(p, r.take(n), x) == r[n] } }.sumOf { count(left - 1, acc + listOf(it)) }
        return count(e, emptyList())
    }

    @Test fun nonparametric_descriptions_and_single_equations_against_brute_force() {
        for ((p, pts) in listOf(3 to listOf(listOf(1, 0, 2, 1), listOf(0, 1, 1, 2), listOf(2, 2, 0, 0)), 5 to listOf(listOf(1, 2, 3), listOf(0, 1, 4)), 3 to listOf(listOf(1, 1, 0), listOf(0, 2, 1)))) {
            val w = variety(p, pts); val n = pts[0].size; val k = Field.Zp(p).affineDim(pts.map { v -> v.map { it.q() } })
            assertEquals("$pts over Z_$p", bruteSystems(p, w, n - k), nonparametricCount(p, n, k))
            // fewer equations never give the variety
            if (n - k > 1) assertEquals(0L, bruteSystems(p, w, n - k - 1))
        }
        assertEquals(124L * 120 * 100, nonparametricCount(5, 6, 3)) // 19. 1. 2026
        assertEquals(124L, equationCount(5, 5, 2)); assertEquals(26L, equationCount(3, 5, 2)) // 4. 1. 2024 Dirichlet, Abel
    }

    @Test fun every_drawn_count_agrees_with_brute_force() {
        val seen = HashSet<PoctyKind>()
        repeat(400) { seed ->
            val c = Random(seed).poctyCase()
            seen += c.kind
            val ex = k4PoctyExercise(c)
            val got = nums(ex)
            val p = c.p; val n = c.n
            val pts = c.pts.map(::ints)
            when (c.kind) {
                PoctyKind.PARAM_LINE -> {
                    val w = variety(p, pts)
                    assertEquals(listOf(1L, w.size.toLong(), p - 1L, bruteParametric(p, w, 1)), got)
                }
                PoctyKind.PARAM_SYSTEM -> {
                    val h = c.hst!!
                    val sol = all(p, n).filter { x -> h.a.rows.indices.all { i -> dot(p, ints(h.a.rows[i]), x) == h.b[i].num.toInt() } }
                    var k = 0; while (pow(p, k) < sol.size) k++
                    assertEquals(pow(p, k), sol.size.toLong())
                    assertEquals(listOf(k.toLong(), sol.size.toLong(), orderedBases(p, k), sol.size * orderedBases(p, k)), got)
                }
                PoctyKind.NONPARAM -> {
                    val w = variety(p, pts); var k = 0; while (pow(p, k) < w.size) k++
                    assertEquals(listOf(k.toLong(), (n - k).toLong(), nonparametricCount(p, n, k)), got)
                }
                PoctyKind.EQUATIONS -> {
                    val w = variety(p, pts)
                    val brute = all(p, n + 1).count { r -> r.take(n).any { it != 0 } && w.all { x -> dot(p, r.take(n), x) == r[n] } }.toLong()
                    assertEquals(pow(p, 2), w.size.toLong())
                    assertEquals(listOf(brute), got)
                    val ok = answers(ex).filterIsInstance<Answer.Vectors>().single()
                    assertTrue(ok.check(ok.example).ok)
                }
                PoctyKind.VARIETIES -> {
                    val s = FiniteSpace(p, n)
                    val diffs = pts.drop(1).map { q -> q.indices.map { s.mod(q[it] - pts[0][it]) } }
                    val containing = s.allSubspaces().filter { sub -> diffs.all { sub.contains(it) } }
                    val least = containing.minOf { it.dim }
                    assertEquals(listOf(least.toLong(), containing.count { it.dim == least + 1 }.toLong(), containing.size.toLong()), got)
                }
                PoctyKind.RHS_ABSTRACT -> {
                    // a matrix of that rank, its image enumerated
                    val f = Field.Zp(p)
                    val a = Random(seed).matrixOfRank(f, c.m, n, c.h, lo = 0, hi = p - 1)
                    val cols = (0 until n).map { j -> a.rows.map { it[j].num.toInt() } }
                    val image = FiniteSpace(p, c.m).let { s -> s.elements(s.span(cols)).size.toLong() }
                    assertEquals(listOf(c.h.toLong(), image), got)
                }
                PoctyKind.RHS_SYSTEM -> {
                    val a = c.hst!!.a
                    val f = Field.Zp(p)
                    val brute = all(p, a.m).count { b -> b.last() == 0 && f.solveAll(a, b.map { it.q() }).particular != null }.toLong()
                    assertEquals(listOf(f.rankOf(a).toLong(), brute), got)
                }
            }
        }
        assertEquals(PoctyKind.entries.toSet(), seen)
    }

    /** The judge of two equations against the definition, on random pairs and on right ones. */
    @Test fun equations_judge_against_the_definition() {
        repeat(200) { seed ->
            val r = Random(seed)
            val c = r.poctyCase(PoctyKind.EQUATIONS)
            val p = c.p; val n = c.n
            val w = variety(p, c.pts.map(::ints))
            fun valid(e: List<Int>) = e.take(n).any { it != 0 } && w.all { x -> dot(p, e.take(n), x) == e[n] }
            val good = all(p, n + 1).filter(::valid)
            repeat(10) {
                val e1 = if (r.nextBoolean()) good.random(r) else List(n + 1) { r.nextInt(p) }
                val e2 = if (r.nextBoolean()) good.random(r) else List(n + 1) { r.nextInt(p) }
                val got = judgeEquations(Field.Zp(p), c.pts, listOf(e1, e2).map { e -> listOf(e.map { it.q() }) })
                assertEquals("$e1 $e2", valid(e1) && valid(e2) && e1 != e2, got.ok)
            }
        }
    }

    /**
     * The shapes drawn are those of the papers named in the generator, and each paper's own data passes the same filter
     * (14. 1. 2026 Jarník and Kurzweil 3E/F, 19. 1. 2026 Tarski 2, 4. 1. 2024 Dirichlet and Abel 2B, 14. 1. 2026
     * Eukleides 2B, 19. 12. 2024 Riemann 2E).
     */
    @Test fun the_counts_draw_what_the_papers_drew() {
        repeat(2000) { seed ->
            val c = Random(seed).poctyCase()
            val p = c.p
            when (c.kind) {
                PoctyKind.PARAM_LINE -> assertTrue("$seed", c.n == 4 && p in setOf(3, 5) && c.pts.size == 2 && c.k == 1)
                PoctyKind.NONPARAM -> assertTrue("$seed", c.n == 6 && p == 5 && c.pts.size == 4 && c.k == 3)
                PoctyKind.EQUATIONS -> assertTrue("$seed", c.n == 5 && p in setOf(3, 5) && c.pts.size == 3 && c.k == 2)
                PoctyKind.VARIETIES -> assertTrue("$seed", c.n == 4 && p == 5 && c.pts.size == 3 && c.k == 2)
                PoctyKind.RHS_ABSTRACT -> assertTrue("$seed", p in setOf(5, 7) && c.m in 4..5 && c.n in 5..7 && c.h in 2 until c.m)
                PoctyKind.PARAM_SYSTEM, PoctyKind.RHS_SYSTEM -> assertTrue("$seed", c.hst != null)
            }
            assertTrue(c.pts.all { v -> v.all { it.isInt && it.num in 0 until p } })
        }
        fun z(p: Int, vararg v: List<Int>) = v.map { r -> Field.Zp(p).vec(r) }
        val papers = listOf(
            Triple(3, 1, z(3, listOf(1, 1, 1, 1), listOf(2, 1, 0, 1))),
            Triple(5, 1, z(5, listOf(1, 1, 1, 1), listOf(2, 3, 1, 4))),
            Triple(5, 3, z(5, listOf(1, 1, 0, 1, 1, 0), listOf(2, 1, 2, 1, 1, 1), listOf(1, 2, 1, 2, 2, 2), listOf(1, 2, 2, 2, 3, 4))),
            Triple(5, 2, z(5, listOf(1, 1, 0, 0, 1), listOf(2, 1, 1, 0, 1), listOf(1, 0, 0, 2, 1))),
            Triple(3, 2, z(3, listOf(1, 1, 0, 0, 1), listOf(2, 1, 1, 0, 1), listOf(1, 0, 0, 2, 1))),
            Triple(5, 2, z(5, listOf(0, 1, 1, 1), listOf(0, 1, 2, 1), listOf(1, 0, 0, 1))),
        )
        for ((p, k, pts) in papers) {
            assertEquals("$pts", k, Field.Zp(p).affineDim(pts))
            assertTrue(pts.toSet().size == pts.size && pts.none { it.isZero() })
        }
        assertEquals(8L, varietiesContaining(5, 4, 2)) // 14. 1. 2026 Eukleides
    }

    /** 11. 1. 2024 Stirling (a = 2, b = 1) and Heine (a = 1, b = 2): every draw has LN differences, the example hyperplane holds all three points. */
    @Test fun varietyDimensionsThroughThreePoints() {
        for (a in 1..3) for (b in 1..3) {
            val c = DimenzieCase(a, b)
            val d = c.dirs
            // two vectors are LN iff some 2×2 minor is nonzero
            assertTrue((0..3).any { i -> (i + 1..3).any { j -> d[0][i] * d[1][j] != d[0][j] * d[1][i] } })
            val ex = k4DimenzieExercise(c)
            val ans = answers(ex)
            val pick = ans[0] as Answer.Pick
            assertTrue(pick.ok(setOf(2, 3, 4))); assertTrue(!pick.ok(setOf(1, 2, 3, 4))); assertTrue(!pick.ok(setOf(2)))
            // dimension 2: two equations, each through the three points, left sides LN (rank by a 2×2 minor)
            val plane = ans[1] as Answer.Vectors
            val (e1, e2) = plane.example.map { it[0] }
            c.pts.forEach { p -> for (e in listOf(e1, e2)) assertEquals(e.last(), p.indices.fold(Frac.ZERO) { s, k -> s + e[k] * p[k] }) }
            assertTrue((0..3).any { i -> (i + 1..3).any { j -> e1[i] * e2[j] != e1[j] * e2[i] } })
            assertTrue(plane.check(plane.example).ok)
            assertTrue("the same equation twice is a hyperplane", !plane.check(listOf(listOf(e1), listOf(e1.map { it * Frac.of(2) }))).ok)
            val v = ans[2] as Answer.Vectors
            val eq = v.example[0][0]
            assertTrue(eq.dropLast(1).any { !it.isZero } && eq.all { it.den == 1L })
            c.pts.forEach { p -> assertEquals(eq.last(), p.indices.fold(Frac.ZERO) { s, k -> s + eq[k] * p[k] }) }
            assertTrue(v.check(v.example).ok)
            assertTrue(!v.check(listOf(listOf(listOf(Frac.ZERO, Frac.ZERO, Frac.ZERO, Frac.ZERO, Frac.ZERO)))).ok)
            assertTrue(!v.check(listOf(listOf(listOf(Frac.ONE, Frac.ZERO, Frac.ZERO, Frac.ZERO, Frac.ZERO)))).ok)
        }
        repeat(500) { val c = Random(it).dimenzieCase(); assertTrue(c.a in 1..3 && c.b in 1..3) }
    }
}
