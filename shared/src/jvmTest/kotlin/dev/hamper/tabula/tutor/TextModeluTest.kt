package dev.hamper.tabula.tutor

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.data.dml.TcTowerTask
import dev.hamper.tabula.data.dml.tcTower
import dev.hamper.tabula.math.unknownCommands
import dev.hamper.tabula.platform.installJvmAssets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/**
 * Every sentence a model writes reaches the screen as maths and words, never as raw or mangled markup
 * (3. 12., the first real paper: "platí 19²⁴equiv1":"pmod52"). The corpus is what the reader and the judge really
 * wrote (resources/tutor/text/modely.jsonl): every answer of the harness's cached runs of 1.–2. 12. whose text lost a
 * backslash on its way through JSON (a control character, JSON punctuation, nothing), the summary of the first real
 * paper, and 400 answers that came through whole. Each goes the way the phone takes it: as the model's JSON, through
 * the same parsing, to the text the screen draws.
 */
class TextModeluTest {
    companion object { @BeforeClass @JvmStatic fun setup() = installJvmAssets() }

    private data class Vzorka(val pole: String, val text: String, val ciste: Boolean)

    private val vzorky: List<Vzorka> by lazy {
        javaClass.getResource("/tutor/text/modely.jsonl")!!.readText().lines().filter { it.isNotBlank() }.map { l ->
            val o = JSONObject(l); Vzorka(o.getString("pole"), o.getString("text"), o.optBoolean("ciste"))
        }
    }

    private val uloha by lazy { ulohaCela(tcTower(TcTowerTask(123, 175, 784, 53)), "dml") }

    /** The judge's answer as the model sends it: [text] in its field (JSON-escaped by the encoder, as the model's would be). */
    private fun odSudcu(pole: String, text: String): String = JSONObject().put("citatelne", "ano")
        .put("riadky", JSONArray().put(JSONObject().put("riadok", 1).put("strhy", JSONArray().apply {
            if (pole == "preco") put(JSONObject().put("kod", "vysledok").put("kde", JSONArray()).put("preco", text))
        })))
        .put("zhrnutie", if (pole == "zhrnutie") text else "").toString()

    private fun odCitaca(text: String): String = """{"strany":[{"strana":1,"citatelnost":"ok","otocenie":0,"problem":null}],"riadky":[""" +
        JSONObject().put("text", text).put("strana", 1).put("oblast", JSONObject.NULL) + """],"nejasne":[],"ine_zadanie":false,"hodnoty":[],"vypocty":[]}"""

    /** What the screen gets from one sample: the judge's sentence as parsed, a reader's line as the screen sets it. */
    private fun naObrazovke(v: Vzorka): String = when (v.pole) {
        "riadok" -> vysaditelne(prepisCelyZJson(odCitaca(v.text), uloha)!!.riadky.single())
        else -> sudcaZJson(odSudcu(v.pole, v.text), uloha)!!.let { s -> if (v.pole == "zhrnutie") s.zhrnutie else s.riadky.values.flatten().single().preco }
    }

    /** Words a formula would print in letters had they lost their backslash. */
    private val slova = Regex("""(?<![\\A-Za-z{])(equiv|pmod|bmod|gcd|varphi|cdot|mathbb|frac|mid|times|sim|Rightarrow|neq|notin)(?![A-Za-z])""")

    /** Why [s] would not draw as maths and words; null when it does. */
    private fun vada(s: String): String? {
        if (s.any { it.code < 0x20 && it != '\n' }) return "a control character"
        val vzorce = Regex("""\$\$(.+?)\$\$|\$([^$]+)\$""", RegexOption.DOT_MATCHES_ALL)
        val proza = vzorce.replace(s, " ")
        if ('$' in proza) return "a formula not closed"
        Regex("""\\[A-Za-z]+""").find(proza)?.let { return "a command outside a formula: ${it.value}" }
        if (Regex("""":|\["|"]""").containsMatchIn(proza)) return "JSON punctuation"
        for (m in vzorce.findAll(s)) {
            val f = m.groupValues[1].ifEmpty { m.groupValues[2] }
            if ('"' in f) return "a quote in a formula"
            unknownCommands(f).takeIf { it.isNotEmpty() }?.let { return "not drawn: $it" }
            // inside \text{…}, \operatorname{…} the words are words
            slova.find(f.replace(Regex("""\\(text|operatorname|mathrm)\{[^}]*\}"""), " "))?.let { return "a command without its backslash: ${it.value}" }
        }
        return null
    }

    @Test fun everyModelSentenceIsDrawnOrLeftOut() {
        val zle = ArrayList<String>(); val ukaz = ArrayList<String>(); var vynechane = 0; var opravene = 0; var poskodene = 0
        for (v in vzorky) {
            val s = naObrazovke(v)
            vada(s)?.let { zle += "${v.pole}: $it in „${s.take(160)}“ (from „${v.text.take(160)}“)" }
            if (!v.ciste) { poskodene++; if (s.isBlank()) { vynechane++; ukaz += v.text.replace(Regex("[\u0000-\u001f]")) { "<" + it.value[0].code + ">" } } else opravene++ }
            // a text that came through whole is shown as it came (a judge's sentence: as long as the screen keeps it)
            if (v.ciste && v.pole != "riadok" && v.text.length < 280 && vada(v.text) == null) assertEquals("changed a whole text", v.text.trim(), s)
            if (v.ciste && v.pole == "riadok" && vada(v.text) == null) assertEquals("changed a whole line", vysaditelne(v.text), s)
        }
        assertTrue(zle.joinToString("\n"), zle.isEmpty())
        // the repair puts the maths back; leaving a sentence out is for what nobody can tell (on this corpus 13 of 126,
        // each with a part no reading recovers: "\tie\ti2", "$<0>$", "\temod{30}")
        assertTrue("left out $vynechane of $poskodene damaged texts:\n" + ukaz.joinToString("\n"), vynechane * 8 <= poskodene)
        println("damaged $poskodene: repaired $opravene, left out $vynechane")
    }

    /**
     * The same answers as the chat or a deduction's explanation would show them (no JSON of ours around them, only the
     * last guard): what still would not draw is left out with its sentence, never shown mangled.
     */
    @Test fun theLastGuardLeavesNothingMangled() {
        val zle = vzorky.mapNotNull { v -> val s = vysaditelne(v.text); vada(s)?.let { "$it in „${s.take(160)}“" } }
        assertTrue(zle.joinToString("\n"), zle.isEmpty())
        // a whole text stays whole
        for (v in vzorky.filter { it.ciste && vada(it.text) == null }) assertEquals(v.text, vysaditelne(v.text))
    }

    /** The summary of the first real paper: the congruences of Euler's and Fermat's theorems, as maths. */
    @Test fun theFirstRealSummaryReadsAsMaths() {
        val v = vzorky.first { it.text.startsWith("Pri skrátení exponentov") }
        val s = naObrazovke(v)
        assertEquals(null, vada(s))
        assertTrue(s, "19^{24}\\equiv 1\\pmod{52}" in s.replace(" \\pmod", "\\pmod") && "42^{52}\\equiv 1\\pmod{53}" in s.replace(" \\pmod", "\\pmod"))
    }

    /** JSON from a model that writes TeX with one backslash: the TeX stays, nothing fails ("\u" of "\underline" is no escape). */
    @Test fun aLoneBackslashIsTex() {
        val j = JSONObject("{\"t\":\"\$\\equiv\\pmod{5}\\underline{x}\$\"}")
        assertEquals("\$\\equiv\\pmod{5}\\underline{x}\$", j.getString("t"))
    }

    /** A repair never changes what the maths says; odd input never fails (review of 3. 12.). */
    @Test fun aRepairKeepsTheMeaning() {
        // a real command of another meaning stays (and is left out where it cannot be drawn), never becomes its neighbour
        for (t in listOf("\\otimes", "\\ltimes", "\\sqsubseteq", "\\lneq", "\\nequiv", "\\bigcirc"))
            assertTrue(t, t in opravTex("${'$'}a$t b${'$'}"))
        assertTrue(opravTex("${'$'}\\nexists x${'$'}"), "\\not\\exists" in opravTex("${'$'}\\nexists x${'$'}"))
        // a matrix written with one backslash at a row's end keeps its rows
        assertEquals(2, Regex("\\\\\\\\").findAll(opravTex("${'$'}\\begin{pmatrix}1&2\\3&4\\-1&0\\end{pmatrix}${'$'}")).count())
        // a set difference is not a lost backslash
        assertTrue("\\backslash" in opravTex("${'$'}V \\backslash U${'$'}"))
        // a quote inside a name stays
        assertTrue("abba" in opravTex("${'$'}\\text{\"abba\"}${'$'}"))
        // a formula of quotes alone
        assertEquals(null, vada(vysaditelne("ako ${'$'}\"${'$'} vyššie")))
        // a reader's line that goes on from the line above is closed at its start
        assertTrue(uzavriVzorec("x_3${'$'}; o riešiteľnosti rozhoduje ${'$'}b${'$'}").startsWith("${'$'}x_3${'$'}"))
        assertTrue(uzavriVzorec("Vektory v poradí ${'$'}x_4,x_1,").endsWith("${'$'}"))
    }
}
