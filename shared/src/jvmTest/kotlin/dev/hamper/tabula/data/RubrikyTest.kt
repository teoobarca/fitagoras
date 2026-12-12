package dev.hamper.tabula.data

import dev.hamper.tabula.platform.installJvmAssets
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import kotlin.random.Random

/**
 * The rubrics of the whole-solution check (files/rubriky, docs/RUBRIKY.md) stand on their sources and add up: every
 * deduction has a source, a recording is cited with its time and exact words, a paper's words are in the app's copy of
 * that paper, a theorem exists; every problem type of the 2nd DML test has a rubric whose lines add up to its points.
 */
class RubrikyTest {
    companion object { @BeforeClass @JvmStatic fun setup() = installJvmAssets() }

    private fun plain(s: String) = s.replace("§", "").replace("$", "").replace(Regex("\\s+"), " ")

    /** The 2nd DML test's problem types the app generates (its kinds on the page about the test, data/dml/Test2Topics.kt). */
    private val dmlTest2 = listOf(
        "dml-tc-combo", "dml-tc-crt", "dml-tc-tower", "dml-tc-pow", "dml-tc-lkon", "dml-tc-inv-min", "dml-tc-inv", "dml-tc-rea", "dml-tc-ldr",
        "dml-mi-matica", "dml-mi-rek", "dml-mi-postupnost", "dml-mz-injsurj", "dml-mz-rovnost", "dml-mz-velkosti",
    )

    /** Types that are only a question of the exam's rozstřel (ticked in MARAST): which closures are an equivalence or an order. */
    private val dmlQuizOnly = setOf("dml-rel-uzavery")

    /**
     * Types answered by one typed number, as the rozstřel asks its counting questions ("zapište jednoduše číslem"):
     * combinatorics, since 2023/24 asked only there and in the oral part (theory), never written out.
     */
    private val dmlOneNumber = setOf(
        "dml-kom-vyber", "dml-kom-zvierata", "dml-kom-retazce", "dml-kom-poradie", "dml-kom-cifry", "dml-kom-rovnica", "dml-kom-slovo", "dml-kom-doplnok",
    )

    @Test fun everyDeductionStandsOnItsSource() = listOf("dml", "la1").forEach { kurz ->
        val r = Rubriky.kurzu(kurz) ?: return@forEach
        val course = Courses.first { it.id == kurz }
        val words = (course.papers.flatMap { p -> p.problems.map { plain(it.text) } } + plain(course.paperHeader)).joinToString("\n")
        val bad = ArrayList<String>()
        for (s in r.strhy.values) {
            if (s.zdroje.isEmpty()) bad += "${s.id}: no source"
            // a remark (0 b) only where really marked papers show graders leave it be
            if (!s.cela && s.body < 1 && (s.body < 0 || s.zdroje.none { it.opravene != null })) bad += "${s.id}: no points, and no marked paper shows graders take none"
            for (c in s.zdroje) when {
                c.opravene != null -> if (c.zdroj.wiki == null || c.opravene.isBlank()) bad += "${s.id}: what a grader did needs the wiki page of the marked paper"
                c.zdroj.rec != null -> if (c.t == null || !Regex("""\d:\d\d:\d\d""").matches(c.t!!) || c.citat.isNullOrBlank()) bad += "${s.id}: a recording needs its time and the exact words"
                c.veta != null -> if (TheoremById[c.veta!!] == null && ConceptById[c.veta!!] == null) bad += "${s.id}: no theorem or definition ${c.veta}"
                c.citat != null -> if (plain(c.citat!!) !in words) bad += "${s.id}: „${c.citat}“ is in no paper of the course nor its header"
                else -> bad += "${s.id}: a source without words"
            }
        }
        for (t in r.typy.values) for ((co, z) in t.uzna) if (z.isEmpty() || z.any { it.zdroj.rec != null && (it.t == null || it.citat == null) }) bad += "${t.typ}: „$co“ without its source"
        for ((tema, strhy) in r.temy) if (strhy.isEmpty()) bad += "$kurz: topic $tema without deductions"
        assertTrue("$kurz:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun everyTypeOfTheTestHasARubricThatAddsUp() {
        val bad = ArrayList<String>()
        val dml = Rubriky.kurzu("dml")!!
        for (id in dmlTest2) if (dml.typ(id) == null) bad += "$id: no rubric"
        // every DML problem type the app generates is graded by its own rubric, not the general deductions alone; a
        // question of the exam's rozstřel is ticked on a screen, never written out, so it has none and stays typed
        // (screens/CeleRiesenie.kt, celeRiesenieV): only ticked options, never a number or a proof on paper
        for (id in dmlQuizOnly) if ((0 until 20).any { seed -> Generators.getValue(id)(Random(seed)).let { ex -> val ans = ArrayList<Any>()
                ex.parts.any { b -> val a = b(ans).answer; ans.add(if (a is Answer.Choice) a.correct else emptySet<Int>()); a !is Answer.Choice && a !is Answer.Pick } } })
            bad += "$id: not only ticked options, so not a rozstřel question"
        for (id in dmlOneNumber) if ((0 until 20).any { seed -> Generators.getValue(id)(Random(seed)).parts.let { ps -> ps.size != 1 || (ps[0](emptyList()).answer as? Answer.Numbers)?.expected?.size != 1 } })
            bad += "$id: not one typed number, so not a rozstřel question"
        for (id in DmlGenerators.keys - dmlQuizOnly - dmlOneNumber) if (dml.typ(id) == null) bad += "$id: a DML type without its rubric"
        for (id in dmlQuizOnly) if (dml.typ(id) != null) bad += "$id: a rozstřel question with a rubric"
        for (r in listOfNotNull(dml, Rubriky.kurzu("la1"))) for (t in r.typy.values) {
            if (t.typ !in Generators) { bad += "${t.typ}: no such generator"; continue }
            if (t.bodyZ.isEmpty() && !t.odhad) bad += "${t.typ}: points need a paper or the estimate flag"
            val lines = t.riadky?.map { it.body } ?: (0 until 20).firstNotNullOfOrNull { seed ->
                // the type's own scored checklist: its proof on paper
                val ex = Generators[t.typ]!!(Random(seed))
                val ans = ArrayList<Any>()
                ex.parts.firstNotNullOfOrNull { build -> val a = build(ans).answer; when (a) { is Answer.Paper -> a.pts.takeIf { it.isNotEmpty() }; is Answer.Numbers -> { ans.add(a.expected); null }; is Answer.Choice -> { ans.add(a.correct); null }; else -> { ans.add(1); null } } }
            }
            if (lines == null) { bad += "${t.typ}: no scoring lines (none in the rubric, no scored proof on paper)"; continue }
            if (lines.sum() != t.body) bad += "${t.typ}: lines add up to ${lines.sum()}, not ${t.body}"
            if (lines.any { it < 1 }) bad += "${t.typ}: a line worth nothing"
            if (t.riadky != null && t.riadky!!.none { it.vysledok }) bad += "${t.typ}: no line holds the result"
            // words that leave a part out match a part in some variant
            for (w in t.bez) if ((0 until 20).none { seed -> val ex = Generators[t.typ]!!(Random(seed)); val ans = ArrayList<Any>()
                    ex.parts.any { b -> val p = runCatching { b(ans) }.getOrNull() ?: return@any false; ans.add(when (val a = p.answer) { is Answer.Numbers -> a.expected; is Answer.Choice -> a.correct; is Answer.Vectors -> a.example
                        is Answer.Pick -> (0 until (1 shl a.options.size)).map { m -> (0 until a.options.size).filter { m shr it and 1 == 1 }.toSet() }.first { it.size in a.count && a.ok(it) }; else -> 1 }); w in p.q.replace('§', '$') } })
                bad += "${t.typ}: no part asks „$w“"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
