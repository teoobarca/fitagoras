package dev.hamper.tabula.data

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.screens.realPapers
import dev.hamper.tabula.screens.testProblems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * A retake ("opravná", marked "retake": true in files/test/<exam>.json) is harder and of its own style (Teo, 4. 12.):
 * nothing the app presents as what the regular test looks like may depend on it. Each page is read twice, as it is and
 * with its retakes cut out of the file; every count, average, range and kind must come out the same.
 */
class RetakesTest {
    private val files: List<File> by lazy {
        val dir = listOf(File("src/commonMain/composeResources/files/test"), File("shared/src/commonMain/composeResources/files/test")).first { it.isDirectory }
        dir.listFiles { f -> f.name.endsWith(".json") }!!.sortedBy { it.name }
    }

    private fun JSONArray.objs() = (0 until length()).map { getJSONObject(it) }

    /** The same analysis without its retakes: no such test, no position or definition that saw one. */
    private fun withoutRetakes(json: String): String {
        val o = JSONObject(json)
        val ids = o.getJSONArray("tests").objs().filter { it.optBoolean("retake") }.map { it.getString("id") }.toSet()
        val tests = JSONArray().also { a -> o.getJSONArray("tests").objs().filter { it.getString("id") !in ids }.forEach { a.put(it) } }
        o.put("tests", tests)
        for (pos in o.getJSONArray("positions").objs()) {
            val seen = JSONArray().also { a -> pos.getJSONArray("seen").objs().filter { it.optString("test") !in ids }.forEach { a.put(it) } }
            pos.put("seen", seen)
        }
        for (d in o.getJSONArray("definitions_by_concept_2023_2025").objs()) {
            val ts = d.optJSONArray("tests") ?: continue
            d.put("tests", JSONArray().also { a -> (0 until ts.length()).map { ts.getString(it) }.filter { it !in ids }.forEach { a.put(it) } })
        }
        return o.toString()
    }

    private fun pageView(p: TestPageData): String = buildString {
        appendLine("${p.tests} tests since ${p.since}, ${p.points}")
        for (pos in p.positions) appendLine("${pos.n} ${pos.tests} ${pos.kinds.map { "${it.label}:${it.count}/${it.of}:${it.routes}" }} ${pos.definitions?.let { "${it.count}/${it.of}" }} ${pos.proofs?.let { "${it.count}/${it.of}" }} ${pos.other?.let { "${it.count}/${it.of}" }}")
        appendLine(p.definitions.map { "${it.label}:${it.count}/${it.of}" })
        appendLine(p.proofs.map { "${it.label}:${it.count}/${it.of}:${it.where}" })
    }

    private fun shapeView(ss: List<ProblemShape>): String = ss.joinToString("\n") { s ->
        "${s.n} seen ${s.seen} points ${s.paperPoints} asked ${s.asked} " + s.kinds.joinToString { "${it.kind}:${"%.4f".format(it.pts)}:${it.count}/${it.of}:${it.routes}:${it.asked}" }
    }

    @Test fun regular_views_do_not_depend_on_retakes() {
        for (f in files) {
            val json = f.readText()
            val cut = withoutRetakes(json)
            assertEquals("${f.name}: the test page counts a retake", pageView(parseTestPage(cut)), pageView(parseTestPage(json)))
            assertEquals("${f.name}: a problem's parts, points or items count a retake", shapeView(parseTestShape(cut)), shapeView(parseTestShape(json)))
        }
    }

    @Test fun retakes_are_flagged_on_the_paper_and_kept_out_of_samples_and_defaults() {
        val papers = Courses.flatMap { it.papers }.associateBy { it.id }
        val flagged = HashSet<String>()
        for (f in files) {
            val o = JSONObject(f.readText())
            val retakes = o.getJSONArray("tests").objs().filter { it.optBoolean("retake") }.map { it.getString("id") }.toSet()
            for (t in o.getJSONArray("tests").objs()) {
                val paper = papers[t.optString("app_paper")] ?: continue
                assertEquals("${f.name}: ${paper.id} is a retake in the analysis iff in the app", t.optBoolean("retake"), paper.retake)
                if (paper.retake) flagged += paper.id
            }
            // what one evening says to do is the regular test
            for (s in o.getJSONArray("one_evening").objs()) for (r in s.optJSONArray("app")?.let { a -> (0 until a.length()).map { a.getString(it) } }.orEmpty()) {
                val id = r.substringAfter(':').substringBefore(':')
                assertFalse("${f.name}: one evening's step ${s.getInt("step")} sends to the retake $r", (r.startsWith("paper:") || r.startsWith("mock:")) && id in retakes)
            }
        }
        assertEquals("every retake the app has is marked in its analysis", papers.values.filter { it.retake }.map { it.id }.toSet(), flagged)
        assertTrue("DML's opravná of 5. 1. 2026 is a retake", papers.getValue("dml-2026-r").retake)
        for (c in Courses) {
            assertTrue("${c.id}: a retake as a sample or the timed test's default", realPapers(c).none { it.retake })
            assertTrue("${c.id}: a retake as a problem's sample", testProblems(c).none { it.sample?.first?.retake == true })
            for (seed in 1..20) assertFalse("${c.id}: new numbers from a retake", c.generatedPaper(seed).retake)
        }
    }
}
