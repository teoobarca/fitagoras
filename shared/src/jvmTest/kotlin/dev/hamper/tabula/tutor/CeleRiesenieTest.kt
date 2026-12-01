package dev.hamper.tabula.tutor

import dev.hamper.tabula.data.Courses
import dev.hamper.tabula.data.Generators
import dev.hamper.tabula.la.Frac
import dev.hamper.tabula.platform.installJvmAssets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import kotlin.random.Random

/**
 * The whole-solution check keeps its numbers honest whatever the model says (tutor/CeleRiesenie.kt, vyhodnot): over
 * every DML problem type and paper, a result the app computed differently never keeps full points, a result it
 * confirmed never loses points for being "wrong", and the arithmetic it recomputes is recomputed right.
 */
class CeleRiesenieTest {
    companion object { @BeforeClass @JvmStatic fun setup() = installJvmAssets() }

    private val strana = listOf(Strana(1, Strana.Citatelnost.OK, 0, null))

    /** Every task the student can photograph in DML: each generator over seeds, each paper problem. */
    private fun ulohy(): List<UlohaCela> {
        // every generator of both courses (LA1 has no rubric yet: the app's own check must hold without a catalogue)
        val gens = Generators.keys.flatMap { g -> (0 until 6).mapNotNull { s -> runCatching { ulohaCela(Generators[g]!!(Random(s)), if (g.startsWith("dml")) "dml" else "la1") }.getOrNull() } }
        val course = Courses.first { it.id == "dml" }
        val papers = course.papers.flatMap { p -> p.problems.map { ulohaCela("${p.name}, ${it.n}", it, "dml") } } +
            (0 until 6).flatMap { s -> course.generatedPaper(s).problems.map { ulohaCela("gen $s, ${it.n}", it, "dml") } }
        return gens + papers
    }

    /** A paper with [hodnoty] for what the app looks for, all on line 1. */
    private fun prepis(u: UlohaCela, hodnoty: Map<Int, HodnotaStudenta>) = PrepisCely(strana, listOf("riešenie"), emptyList(), false, hodnoty, emptyList())

    private fun sudca(u: UlohaCela, kod: String? = null) = SudcaCely("ano", u.riadky.indices.associateWith { i -> (if (kod != null && i == 0) listOf(Triple(kod, listOf(1), "")) else emptyList()) to "" }, "")

    /** The app's own right value of a [Hladane], as the student would write it. */
    private fun spravna(u: UlohaCela, i: Int): HodnotaStudenta? = u.hladane[i].vzor.copy(riadok = 1).takeIf { u.hladane[i].over(it) == true }

    @Test fun aWrongResultNeverKeepsFullPoints() {
        var checked = 0
        val bad = ArrayList<String>()
        for (u in ulohy()) {
            if (u.riadky.any { it.body < 1 }) bad += "${u.nazov}: a line worth nothing"
            // a result the task asks for (a step on the way is the judge's to weigh: another right method may skip it)
            for ((i, h) in u.hladane.withIndex()) {
                if (!h.konecny) continue
                // a wrong value: a choice not the right one, or numbers off by one
                val zla = if (h.moznosti != null) (0 until h.moznosti!!.size).map { HodnotaStudenta(emptyList(), it, 1) }.firstOrNull { h.over(it) == false }
                    else HodnotaStudenta(h.popisy.map { "987654" }, null, 1).takeIf { h.over(it) == false }
                zla ?: continue
                val p = prepis(u, mapOf(i to zla))
                val k = over(u, p)
                // the judge gives every line full points
                val v = vyhodnot(u, p, k, sudca(u))
                checked++
                if (v.plne) bad += "${u.nazov}: wrong ${h.otazka} kept ${v.body}/${v.max}"
            }
        }
        assertTrue(bad.take(20).joinToString("\n"), bad.isEmpty())
        assertTrue("too few checks: $checked", checked > 150)
    }

    @Test fun aRightResultIsNotCalledWrong() {
        var checked = 0
        for (u in ulohy()) {
            val hodnoty = u.hladane.indices.associateWith { spravna(u, it) ?: return@associateWith null }.filterValues { it != null }.mapValues { it.value!! }
            if (hodnoty.size != u.hladane.size || u.hladane.none { it.konecny }) continue
            val p = prepis(u, hodnoty)
            val v = vyhodnot(u, p, over(u, p), sudca(u, "vysledok"))
            checked++
            assertEquals("${u.nazov}: a right result lost points", v.max, v.body)
        }
        assertTrue("too few checks: $checked", checked > 20)
    }

    @Test fun aClassIsTheSameClassHoweverItIsWritten() {
        // x ≡ 7 (mod 15) from a generator of linear congruences: 22 and -8 are the same class, 7 (mod 5) is not
        val u = (0 until 40).map { ulohaCela(Generators["dml-tc-lkon"]!!(Random(it)), "dml") }.first { it.hladane.any { h -> h.popisy.size == 2 && "pmod" in h.otazka } }
        val i = u.hladane.indexOfFirst { it.popisy.size == 2 && "pmod" in it.otazka }
        val h = u.hladane[i]
        val (x0, n) = Regex("""(-?\d+)\\pmod\{(\d+)\}""").find(h.spravne.replace(" ", ""))!!.destructured
        assertEquals(true, h.over(HodnotaStudenta(listOf((x0.toLong() + n.toLong()).toString(), n), null, 1)))
        assertEquals(true, h.over(HodnotaStudenta(listOf((x0.toLong() - n.toLong()).toString(), n), null, 1)))
        assertEquals(false, h.over(HodnotaStudenta(listOf((x0.toLong() + 1).toString(), n), null, 1)))
    }

    @Test fun theAppRecomputesArithmetic() {
        val ok = listOf("1001 = 3*247 + 260", "26^488 ≡ 4 (mod 21)", "gcd(18, 60) = 6", "phi(21) = 12", "5*17 ≡ 1 (mod 21)", "lcm(65, 91) = 455",
            "2^10 = 1024", "160 mod 7 = 6", "-2^2 = -4", "(-2)^2 = 4", "-2^2 ≡ 1 (mod 5)", "-559 ≡ 427 (mod 986)", "$26^{488}\\equiv 4\\pmod{21}$".removeSurrounding("$"), "3·5 = 15 = 10 + 5")
        val zle = listOf("1001 = 3*247 + 261", "26^488 ≡ 5 (mod 21)", "gcd(18, 60) = 3", "phi(21) = 20", "5*17 ≡ 2 (mod 21)", "26^488 ≡ 26^5 (mod 21)")
        val nie = listOf("x ≡ 106 (mod 210)", "4/3 ≡ 3 (mod 5)", "a = q*b + r", "3x ≡ 9 (mod 15)", "7 ≡ 2")
        ok.forEach { assertEquals(it, true, Pocty.over(it)) }
        zle.forEach { assertEquals(it, false, Pocty.over(it)) }
        nie.forEach { assertEquals(it, null, Pocty.over(it)) }
    }

    @Test fun anUnreadablePaperGetsNoPoints() {
        val u = ulohaCela(Generators["dml-tc-crt"]!!(Random(1)), "dml")
        val p = PrepisCely(listOf(Strana(1, Strana.Citatelnost.NECITATELNE, 0, "rozmazané")), emptyList(), emptyList(), false, emptyMap(), emptyList())
        val v = vyhodnot(u, p, over(u, p), null)
        assertTrue(v.necitatelne); assertEquals(0, v.body)
        val ine = PrepisCely(strana, listOf("nákupný zoznam"), emptyList(), true, emptyMap(), emptyList())
        assertTrue(vyhodnot(u, ine, over(u, ine), sudca(u)).necitatelne)
    }

    /** A model's text that ran away (1. 12.: a line of thousands of "ot") never reaches the screen; a long one ends on a sentence. */
    @Test fun aRunawayTextIsDropped() {
        assertEquals("", kratko("Správne." + "\not".repeat(3000), 200))
        assertEquals("Prvá veta je tu.", kratko("Prvá veta je tu. " + "slovo ".repeat(100), 120))
        assertEquals("Krátke.", kratko("Krátke.", 200))
    }

    @Test fun cisloReadsWhatStudentsWrite() {
        assertEquals(Frac.of(-4), cislo("−4")); assertEquals(Frac.of(12), cislo(" 12 ")); assertEquals(Frac.of(4, 3), cislo("4/3")); assertEquals(null, cislo("x"))
    }
}
