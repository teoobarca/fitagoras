package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.Answer
import dev.hamper.tabula.data.Exercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Relácie: every answer of the generators recomputed by brute force over boolean matrices (Warshall's closure, every
 * triple for transitivity), the rozstřel's and the textbook's own instances solved once, and the shapes pinned to the
 * sizes the regular sources draw.
 */
class RelationsTest {
    /** A relation as an n×n boolean matrix, computed apart from Relations.kt. */
    private class M(val n: Int, val m: Array<BooleanArray>) {
        operator fun get(i: Int, j: Int) = m[i][j]
        val re get() = (0 until n).all { m[it][it] }
        val sy get() = (0 until n).all { i -> (0 until n).all { j -> m[i][j] == m[j][i] } }
        val tr get() = (0 until n).all { i -> (0 until n).all { j -> (0 until n).all { k -> !(m[i][j] && m[j][k]) || m[i][k] } } }
        val an get() = (0 until n).all { i -> (0 until n).all { j -> i == j || !(m[i][j] && m[j][i]) } }
        val asy get() = (0 until n).all { i -> (0 until n).all { j -> !(m[i][j] && m[j][i]) } }
        val ir get() = (0 until n).none { m[it][it] }
        fun warshall(): M { val c = Array(n) { m[it].copyOf() }; for (k in 0 until n) for (i in 0 until n) for (j in 0 until n) if (c[i][k] && c[k][j]) c[i][j] = true; return M(n, c) }
        fun pairs(): Set<Pair<Int, Int>> = (0 until n).flatMap { i -> (0 until n).filter { m[i][it] }.map { i to it } }.toSet()
        companion object { fun of(n: Int, r: Set<Pair<Int, Int>>) = M(n, Array(n) { i -> BooleanArray(n) { j -> (i to j) in r } }) }
    }
    private fun plus(n: Int, r: Set<Pair<Int, Int>>) = M.of(n, r).warshall().pairs()
    private fun star(n: Int, r: Set<Pair<Int, Int>>) = plus(n, r) + (0 until n).map { it to it }
    private fun inv(r: Set<Pair<Int, Int>>) = r.map { it.second to it.first }.toSet()

    /** The right answer of every part as the app judges it, the first right set of a Pick. */
    private fun answers(ex: Exercise): List<Any> {
        val out = ArrayList<Any>()
        for (b in ex.parts) when (val a = b(out).answer) {
            is Answer.Choice -> out.add(a.correct)
            is Answer.Numbers -> out.add(a.expected)
            is Answer.Pick -> out.add((0 until (1 shl a.options.size)).map { m -> a.options.indices.filter { m shr it and 1 == 1 }.toSet() }.first { it.size in a.count && a.ok(it) })
            else -> error("unexpected answer")
        }
        return out
    }

    @Test fun closures_rozstrel_instances() {
        // rozstřel 11. 1. 2023 #7: R = {(a,b),(b,c)} on {a,b,c}; (R∪R⁻¹)^* and (R∪R⁻¹)^+ (every element lies on a pair) are equivalences
        val r1 = setOf(0 to 1, 1 to 2)
        val t1 = ClosuresTask(3, r1, false, listOf(7, 5, 6, 1))
        assertEquals(setOf(0, 2), t1.good)
        // rozstřel 29. 1. 2026 #3: R = {(a,b),(b,d),(c,b)} on {a,b,c,d}; of R⁻¹∪Δ, R^+, (R⁻¹)^*, (R∪R⁻¹)^* only (R⁻¹)^* is a partial order
        val r2 = setOf(0 to 1, 1 to 3, 2 to 1)
        val t2 = ClosuresTask(4, r2, true, listOf(8, 0, 9, 7))
        assertEquals(setOf(2), t2.good)
        // rozstřel 4. 1. 2022 #7: R = {(a,b)} on {a,b,c}: none of R^+, R∩R⁻¹, R∪Δ, (R∖R⁻¹)^+ is an equivalence
        assertEquals(emptySet<Int>(), ClosuresTask(3, setOf(0 to 1), false, listOf(0, 3, 2, 4)).good)
    }

    @Test fun closures_brute_force_and_shape() {
        val sizes = HashSet<Pair<Int, Int>>()
        for (seed in 0 until 3000) {
            val t = closuresTask(Random(seed))
            // the rozstřel's sizes: one or two pairs on three elements, two or three on four; no loop, no pair both ways
            assertTrue("$seed", (t.n == 3 && t.r.size in 1..2) || (t.n == 4 && t.r.size in 2..3))
            assertTrue("$seed", t.r.none { it.first == it.second || (it.second to it.first) in t.r })
            sizes += t.n to t.r.size
            val r = t.r; val n = t.n
            val mine = listOf(plus(n, r), star(n, r), r + (0 until n).map { it to it }, r.intersect(inv(r)), plus(n, r - inv(r)),
                r + inv(r) + (0 until n).map { it to it }, plus(n, r + inv(r)), star(n, r + inv(r)), inv(r) + (0 until n).map { it to it }, star(n, inv(r)))
            val rels = t.options.map { mine[it] }
            assertEquals("$seed", rels, t.rels)
            assertEquals("$seed: four different relations", 4, rels.toSet().size)
            val good = rels.indices.filter { val m = M.of(n, rels[it]); if (t.order) m.re && m.an && m.tr else m.re && m.sy && m.tr }.toSet()
            assertEquals("$seed", good, t.good)
            assertTrue("$seed: not all four", good.size < 4)
            assertEquals("$seed", good, answers(closuresExercise(t)).single())
        }
        assertEquals(setOf(3 to 1, 3 to 2, 4 to 2, 4 to 3), sizes)
    }

    @Test fun properties_brute_force_and_shape() {
        val seen = HashSet<Int>()
        for (seed in 0 until 3000) {
            val t = propertiesTask(Random(seed))
            assertTrue("$seed", t.n in 3..4 && t.r.isNotEmpty() && t.r.size <= 8 && t.r.size < t.n * t.n)
            val m = M.of(t.n, t.r)
            val holds = listOf(m.re, m.sy, m.tr, m.an, m.asy, m.ir).withIndex().filter { it.value }.map { it.index }.toSet()
            assertEquals("$seed", holds, t.holds)
            assertEquals("$seed", holds, answers(propertiesExercise(t)).single())
            seen += holds
        }
        assertEquals("every property is sometimes there", (0..5).toSet(), seen)
        // rozstřel 4. 1. 2022 #8: R = {(a,b),(b,c)} ∪ Δ on {a,b,c} is antisymmetric and reflexive, neither symmetric nor transitive
        assertEquals(setOf(0, 3), PropertiesTask(3, setOf(0 to 1, 1 to 2, 0 to 0, 1 to 1, 2 to 2)).holds)
    }

    @Test fun equivalence_brute_force_and_shape() {
        var yes = 0; var no = 0
        for (seed in 0 until 3000) {
            val t = equivalenceTask(Random(seed))
            assertTrue("$seed", t.n in 4..5)
            val m = M.of(t.n, t.r)
            assertEquals("$seed", m.re && m.sy && m.tr, t.equiv)
            val ans = answers(equivalenceExercise(t))
            if (t.equiv) {
                yes++
                // the classes: a partition of X, each the set of what is in relation with its elements
                val cls = (0 until t.n).map { a -> (0 until t.n).filter { m[it, a] }.toSet() }.toSet()
                assertEquals("$seed", (0 until t.n).toSet(), cls.flatten().toSet())
                assertEquals("$seed: disjoint", t.n, cls.sumOf { it.size })
                assertTrue("$seed: two or three classes", cls.size in 2..3)
                assertEquals("$seed", cls.size.toLong(), (ans[1] as List<*>).single().toString().toLong())
                assertEquals("$seed", (0 until t.n).filter { m[it, t.a] }.toSet(), ans[2])
            } else {
                no++
                assertEquals("$seed", listOf(!m.re, !m.sy, !m.tr).withIndex().filter { it.value }.map { it.index }.toSet(), ans[1])
            }
        }
        assertTrue("both answers are drawn often: $yes / $no", yes > 900 && no > 900)
    }

    @Test fun order_brute_force_and_shape() {
        for (seed in 0 until 3000) {
            val t = orderTask(Random(seed))
            assertTrue("$seed", t.n in 5..6)
            val m = M.of(t.n, t.order)
            assertTrue("$seed: a partial order", m.re && m.an && m.tr)
            assertEquals("$seed", star(t.n, t.gen), t.order)
            val lt = { a: Int, b: Int -> a != b && m[a, b] }
            val cover = (0 until t.n).flatMap { a -> (0 until t.n).filter { b -> lt(a, b) && (0 until t.n).none { y -> lt(a, y) && lt(y, b) } }.map { a to it } }.toSet()
            assertEquals("$seed", cover, t.cover)
            val minimal = (0 until t.n).filter { a -> (0 until t.n).none { lt(it, a) } }.toSet()
            val maximal = (0 until t.n).filter { b -> (0 until t.n).none { lt(b, it) } }.toSet()
            val least = (0 until t.n).filter { a -> (0 until t.n).all { m[a, it] } }.singleOrNull()
            val greatest = (0 until t.n).filter { b -> (0 until t.n).all { m[it, b] } }.singleOrNull()
            val ans = answers(orderExercise(t))
            val strict = t.order.filter { it.first != it.second }.sortedWith(compareBy({ it.first }, { it.second }))
            assertEquals("$seed", cover, (ans[0] as Set<*>).map { strict[it as Int] }.toSet())
            assertEquals("$seed", minimal, ans[1]); assertEquals("$seed", maximal, ans[2])
            assertEquals("$seed", least ?: t.n, ans[3]); assertEquals("$seed", greatest ?: t.n, ans[4])
        }
        // Cvičení 7.22 c): R = (Δ ∪ {(a,d),(b,d),(c,d),(d,e)})^+ on {a,…,e}: minimal a, b, c, no least; e greatest and the only maximal
        val c = OrderTask(5, setOf(0 to 3, 1 to 3, 2 to 3, 3 to 4))
        assertEquals(setOf(0, 1, 2), c.minimal); assertEquals(null, c.least)
        assertEquals(setOf(4), c.maximal); assertEquals(4, c.greatest)
        assertEquals(setOf(0 to 3, 1 to 3, 2 to 3, 3 to 4), c.cover)
    }
}
