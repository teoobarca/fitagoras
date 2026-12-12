package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.Answer
import dev.hamper.tabula.data.Exercise
import dev.hamper.tabula.la.Frac
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Kombinatorika: every instance a generator can draw (each task class lists its whole parameter range in `all`, and the
 * generator draws from that list) counted again by brute force, by listing the objects one by one apart from the
 * formulas of Combinatorics.kt; the sources' own instances solved once; every exercise built and its typed answer equal
 * to the count.
 */
class CombinatoricsTest {
    private fun expected(ex: Exercise): Frac = (ex.parts.single()(emptyList()).answer as Answer.Numbers).expected.single()

    /** Every k-subset of n items as a bit mask. */
    private fun subsets(n: Int, k: Int) = (0 until (1 shl n)).filter { Integer.bitCount(it) == k }

    /** Every word of length [len] over 0 until [q]. */
    private fun words(q: Int, len: Int): Sequence<IntArray> = sequence {
        val w = IntArray(len)
        val total = (0 until len).fold(1L) { a, _ -> a * q }
        for (x in 0 until total) { var r = x; for (i in 0 until len) { w[i] = (r % q).toInt(); r /= q }; yield(w) }
    }

    private fun checkAll(tasks: List<Any>, brute: (Any) -> Long, answer: (Any) -> Long, ex: (Any) -> Exercise) {
        assertTrue(tasks.isNotEmpty())
        for (t in tasks) {
            val b = brute(t)
            assertEquals("$t", b, answer(t))
            assertTrue("$t: a count of at most six digits, not zero", b in 1..999_999)
            assertEquals("$t", Frac.of(b), expected(ex(t)))
        }
    }

    @Test fun vyber_brute_force() {
        checkAll(KomPredmety.all, { t -> t as KomPredmety
            // items 0 until a: light, few credits; then b light, many; then c hard, many
            subsets(t.a + t.b + t.c, t.k).count { s ->
                val hard = (t.a + t.b until t.a + t.b + t.c).count { s shr it and 1 == 1 }
                val many = (t.a until t.a + t.b + t.c).count { s shr it and 1 == 1 }
                hard <= t.h && many == t.j
            }.toLong()
        }, { (it as KomPredmety).answer }, { komVyberExercise(it as KomPredmety) })
        checkAll(KomRada.all, { t -> t as KomRada
            subsets(t.p + t.q, t.k).count { s -> val carn = (0 until t.p).count { s shr it and 1 == 1 }; carn <= t.k - carn }.toLong()
        }, { (it as KomRada).answer }, { komVyberExercise(it as KomRada) })
        checkAll(KomDvojica.all, { t -> t as KomDvojica
            val kind = t.counts.flatMapIndexed { i, n -> List(n) { i } }
            subsets(kind.size, 2).count { s -> kind.indices.filter { s shr it and 1 == 1 }.map { kind[it] }.toSet().size == 2 }.toLong()
        }, { (it as KomDvojica).answer }, { komVyberExercise(it as KomDvojica) })
        // the sources: rozstřel 11. 1. 2023 and 29. 1. 2026 (140), quiz Q11 (65), Q8 (26)
        assertEquals(140L, KomPredmety.all.single { it == KomPredmety(5, 4, 4, 4, 3, 1) }.answer)
        assertEquals(65L, KomRada.all.single { it == KomRada(3, 5, 4) }.answer)
        assertEquals(26L, KomDvojica.all.single { it == KomDvojica(listOf(3, 4, 2)) }.answer)
    }

    @Test fun zvierata_brute_force() {
        checkAll(KomZvierata.all, { t -> t as KomZvierata
            words(t.stocks.max() + 1, t.m).count { x -> x.sum() == t.k && x.indices.all { x[it] <= t.stocks[it] } }.toLong()
        }, { (it as KomZvierata).answer }, { komZvierataExercise(it as KomZvierata) })
        checkAll(KomGulicky.all, { t -> t as KomGulicky
            words(t.s + 1, t.c).count { x -> x.sum() == t.k && x.all { it >= 1 } }.toLong()
        }, { (it as KomGulicky).answer }, { komZvierataExercise(it as KomGulicky) })
        // rozstřel 29. 1. 2026 (15), quiz Q9 (31)
        assertEquals(15L, KomZvierata.all.single { it == KomZvierata(listOf(6, 5, 4), 4) }.answer)
        assertEquals(31L, KomGulicky.all.single { it == KomGulicky(4, 4, 8) }.answer)
    }

    @Test fun retazce_brute_force() {
        checkAll(KomAB.all, { t -> t as KomAB
            words(t.a, t.n).count { w -> w.count { it == 0 } == 1 && w.count { it == 1 } == 1 }.toLong()
        }, { (it as KomAB).answer }, { komRetazceExercise(it as KomAB) })
        checkAll(KomDotaznik.all, { t -> t as KomDotaznik
            words(2, t.n).count { w -> w.sum() == t.k }.toLong()
        }, { (it as KomDotaznik).answer }, { komRetazceExercise(it as KomDotaznik) })
        checkAll(KomVyvazene.all, { t -> t as KomVyvazene
            (1..t.nMax).sumOf { len -> words(2, len).count { w -> 2 * w.sum() == len }.toLong() }
        }, { (it as KomVyvazene).answer }, { komRetazceExercise(it as KomVyvazene) })
        checkAll(KomAspon2.all, { t -> t as KomAspon2
            words(2, t.n).count { w -> w.sum() >= 2 }.toLong()
        }, { (it as KomAspon2).answer }, { komRetazceExercise(it as KomAspon2) })
        checkAll(KomNesusedne.all, { t -> t as KomNesusedne
            words(2, t.n).count { w -> w.count { it == 0 } == t.z && (0 until t.n - 1).none { w[it] == 0 && w[it + 1] == 0 } }.toLong()
        }, { (it as KomNesusedne).answer }, { komRetazceExercise(it as KomNesusedne) })
        // rozstřel 11. 1. 2022 (48), quiz Q7 (210), Q12 and 15. 1. 2023 (350)
        assertEquals(48L, KomAB.all.single { it == KomAB(4, 4) }.answer)
        assertEquals(210L, KomDotaznik.all.single { it == KomDotaznik(10, 6) }.answer)
        assertEquals(350L, KomVyvazene.all.single { it == KomVyvazene(10) }.answer)
    }

    @Test fun poradie_brute_force() {
        checkAll(KomSchody.all, { t -> t as KomSchody; words(t.s, t.f).count().toLong() }, { (it as KomSchody).answer }, { komPoradieExercise(it as KomSchody) })
        checkAll(KomMedaily.all, { t -> t as KomMedaily
            words(t.n, 3).count { w -> w.toSet().size == 3 }.toLong()
        }, { (it as KomMedaily).answer }, { komPoradieExercise(it as KomMedaily) })
        checkAll(KomPary.all, { t -> t as KomPary
            // a couple is (man, woman); a choice is a set of p couples, nobody twice
            subsets(t.a * t.b, t.p).count { s ->
                val cs = (0 until t.a * t.b).filter { s shr it and 1 == 1 }.map { it / t.b to it % t.b }
                cs.map { it.first }.toSet().size == t.p && cs.map { it.second }.toSet().size == t.p
            }.toLong()
        }, { (it as KomPary).answer }, { komPoradieExercise(it as KomPary) })
        // rozstřel 4. 1. 2022 (32), quiz Q6 (60)
        assertEquals(32L, KomSchody.all.single { it == KomSchody(5, 2) }.answer)
        assertEquals(60L, KomPary.all.single { it == KomPary(5, 3, 2) }.answer)
    }

    @Test fun cifry_brute_force() {
        for (t in KomCifry.all) {
            var all = 0L; var good = 0L
            for (w in words(t.d, t.len)) { all++; if (w.any { it + 1 == t.g }) good++ }
            assertEquals("$t", Frac.of(good, all), t.answer)
            assertEquals("$t", t.answer, expected(komCifryExercise(t)))
        }
        // quiz Q4: 0,672
        assertEquals(Frac.of(2101, 3125), KomCifry.all.single { it == KomCifry(5, 5, 5) }.answer)
    }

    @Test fun rovnica_brute_force() {
        checkAll(KomRovnica.all, { t -> t as KomRovnica
            // x_1 … x_{m−1} listed, x_m = n − the rest
            words(t.n + 1, t.m - 1).count { x -> val last = t.n - x.sum(); last >= t.low.last() && x.indices.all { x[it] >= t.low[it] } }.toLong()
        }, { (it as KomRovnica).answer }, { komRovnicaExercise(it as KomRovnica) })
        // Příklad 8.5: 4960 without bounds, 2600 with x1 > 0, x2 > 1, x3 > 2
        assertEquals(4960L, KomRovnica(29, listOf(0, 0, 0, 0)).answer)
        assertEquals(2600L, KomRovnica(29, listOf(1, 2, 3, 0)).answer)
    }

    @Test fun slovo_brute_force() {
        /** Every distinct arrangement listed one by one: place a kind with pieces left at each position. */
        fun arrangements(left: IntArray, pos: Int, n: Int): Long = if (pos == n) 1 else left.indices.filter { left[it] > 0 }.sumOf { i -> left[i]--; val r = arrangements(left, pos + 1, n); left[i]++; r }
        checkAll(KomSlovo.all, { t -> t as KomSlovo
            val c = t.word?.let { w -> w.groupingBy { it }.eachCount().values.toIntArray() } ?: t.counts.toIntArray()
            arrangements(c, 0, c.sum())
        }, { (it as KomSlovo).answer }, { komSlovoExercise(it as KomSlovo) })
        // a set of all permutations, for the short ones
        for (t in KomSlovo.all.filter { it.n <= 8 }) {
            val s = t.word ?: t.counts.withIndex().joinToString("") { (i, c) -> "${'a' + i}".repeat(c) }
            fun perms(x: String): Set<String> = if (x.length <= 1) setOf(x) else x.indices.flatMap { i -> perms(x.removeRange(i, i + 1)).map { x[i] + it } }.toSet()
            assertEquals("$t", perms(s).size.toLong(), t.answer)
        }
        assertEquals(60L, KomSlovo.all.single { it.word == "ANANAS" }.answer)
        assertEquals(420L, KomSlovo.all.single { it.word == "BREKEKE" }.answer)
    }

    @Test fun doplnok_brute_force() {
        checkAll(KomMenej.all, { t -> t as KomMenej; words(2, t.n).count { it.sum() < t.k }.toLong() }, { (it as KomMenej).answer }, { komDoplnokExercise(it as KomMenej) })
        checkAll(KomSusedne.all, { t -> t as KomSusedne
            words(2, t.n).count { w -> (0 until t.n - 1).any { w[it] == 1 && w[it + 1] == 1 } }.toLong()
        }, { (it as KomSusedne).answer }, { komDoplnokExercise(it as KomSusedne) })
        checkAll(KomDelitelne.all, { t -> t as KomDelitelne; (1..t.big).count { it % t.a == 0 || it % t.b == 0 }.toLong() }, { (it as KomDelitelne).answer }, { komDoplnokExercise(it as KomDelitelne) })
        // the lecture of 9. 12.: fewer than four 1s in length 8 (93), two adjacent 1s (201)
        assertEquals(93L, KomMenej.all.single { it == KomMenej(8, 4) }.answer)
        assertEquals(201L, KomSusedne.all.single { it == KomSusedne(8) }.answer)
    }

    /** The generators draw only from the lists above, and every solution follows its method. */
    @Test fun generators_draw_from_the_lists() {
        val ids = listOf("dml-kom-vyber", "dml-kom-zvierata", "dml-kom-retazce", "dml-kom-poradie", "dml-kom-cifry", "dml-kom-rovnica", "dml-kom-slovo", "dml-kom-doplnok")
        assertEquals(ids.toSet(), DmlCombinatorics.generators.keys)
        assertEquals(ids, DmlCombinatorics.templates.map { it.gen })
        for (id in ids) for (seed in 0 until 200) {
            val ex = DmlCombinatorics.generators.getValue(id)(Random(seed))
            assertEquals(id, ex.template)
            val sol = ex.solution(listOf(expected(ex)))
            assertTrue("$id $seed: ${sol.problems()}", sol.problems().isEmpty())
            val a = ex.parts.single()(emptyList()).answer as Answer.Numbers
            assertTrue("$id $seed: a wrong answer is explained", a.diagnose!!(listOf(a.expected.single() + Frac.of(1))).isNotBlank())
        }
    }
}
