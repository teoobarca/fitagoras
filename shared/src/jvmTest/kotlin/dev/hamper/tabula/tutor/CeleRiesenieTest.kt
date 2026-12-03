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
 * confirmed never loses points for being "wrong", and the arithmetic it recomputes is recomputed right. LA1 too, and
 * every kind of value the app reads off a paper: numbers, a conclusion, a set, the student's own vectors.
 */
class CeleRiesenieTest {
    companion object { @BeforeClass @JvmStatic fun setup() = installJvmAssets() }

    private val strana = listOf(Strana(1, Strana.Citatelnost.OK, 0, null))

    /** Every task the student can photograph: each generator of both courses over seeds, each paper problem. */
    private fun ulohy(): List<UlohaCela> {
        // every generator of both courses (a type without a rubric too: the app's own check must hold without a catalogue)
        val gens = Generators.keys.flatMap { g -> (0 until 6).mapNotNull { s -> runCatching { ulohaCela(Generators[g]!!(Random(s)), if (g.startsWith("dml")) "dml" else "la1") }.getOrNull() } }
        val papers = Courses.flatMap { course ->
            course.papers.flatMap { p -> p.problems.map { ulohaCela("${p.name}, ${it.n}", it, course.id) } } +
                (0 until 6).flatMap { s -> course.generatedPaper(s).problems.map { ulohaCela("gen $s, ${it.n}", it, course.id) } }
        }
        return gens + papers
    }

    /** A paper with [hodnoty] for what the app looks for, all on line 1. */
    private fun prepis(u: UlohaCela, hodnoty: Map<Int, HodnotaStudenta>) = PrepisCely(strana, listOf("riešenie"), emptyList(), false, hodnoty, emptyList())

    private fun sudca(u: UlohaCela, kod: String? = null) = SudcaCely("ano", u.riadky.indices.associateWith { i -> if (kod != null && i == 0) listOf(StrhSudcu(kod, listOf(1), "")) else emptyList() }, "")

    /** The app's own right value of a [Hladane], as the student would write it. */
    private fun spravna(u: UlohaCela, i: Int): HodnotaStudenta? = u.hladane[i].vzor.copy(riadok = 1).takeIf { u.hladane[i].over(it) == true }

    /**
     * A model that refuses (or is over its limit) never leaves a paper ungraded while another choice answers; a reader
     * further down the order that gives no regions on the photo still gets the whole verdict, only without marks.
     */
    @Test fun aRefusedModelHandsThePaperOn() {
        // the paper as a reader without regions gives it: lines as plain text
        val bezOblasti = """{"strany":[{"strana":1,"citatelnost":"ok","otocenie":0,"problem":null}],"riadky":["Riešenie celého príkladu","výpočet a postup","výsledok je podčiarknutý"],"nejasne":[],"ine_zadanie":false,"hodnoty":[],"vypocty":[]}"""
        val u = ulohaCela(Generators["dml-tc-crt"]!!(Random(1)), "dml")
        val znami = listOf("gpt-6.2-astra", "gpt-6.2-sol", "gpt-6.1-terra", "gpt-6.1-sol")
        var graded = 0
        for (maska in 1 until (1 shl znami.size)) {
            val ucet = znami.filterIndexed { i, _ -> maska shr i and 1 == 1 }
            val n = Nastavenie.z(ucet) ?: continue
            for (c in listOf(n.cele, n.pisomka)) {
                assertTrue("$ucet: only listed models", (c.citanie + c.sudca).all { it.model in ucet })
                for (odmieta in (c.citanie + c.sudca).map { it.model }.distinct().let { m -> (0 until (1 shl m.size)).map { x -> m.filterIndexed { i, _ -> x shr i and 1 == 1 }.toSet() } }) {
                    val k = object : ResponsesKlient {
                        override suspend fun odpoved(telo: dev.hamper.tabula.compat.json.JSONObject, onText: (String) -> Unit): Odpoved {
                            val m = telo.getString("model")
                            if (m in odmieta) throw TutorChyba(TutorChyba.Druh.LIMIT, "usage_limit_reached", "limit")
                            val t = when (telo.optJSONObject("text")?.optJSONObject("format")?.optString("name")) {
                                "prepis_celeho" -> if (m == c.citanie.first().model) UkazkaCele.prepis else bezOblasti
                                "hodnotenie" -> UkazkaCele.hodnotenie
                                else -> "{}"
                            }
                            return Odpoved(t, m, Spotreba(), 1, 1, null)
                        }
                        override suspend fun modely() = ucet
                    }
                    val moze = c.citanie.any { it.model !in odmieta } && c.sudca.any { it.model !in odmieta }
                    val h = runCatching { kotlinx.coroutines.runBlocking { ohodnotCele(k, n, c, u, listOf(ByteArray(0))) } }
                    if (moze) {
                        val v = h.getOrNull()
                        assertTrue("$ucet refusing $odmieta: ${h.exceptionOrNull()}", v?.necitatelne == false && v.riadky.any { it.strhy.isNotEmpty() } && v.body < v.max)
                        if (c.citanie.first().model in odmieta) assertTrue("$ucet refusing $odmieta: regions from a reader that gave none", v!!.prepis.oblasti.isEmpty())
                        graded++
                    } else assertTrue("$ucet refusing $odmieta", h.exceptionOrNull() is TutorChyba)
                }
            }
        }
        assertTrue(graded > 10)
        // signed out is the same for every model: the student is asked to sign in at once, nothing else is tried
        var volania = 0
        val odpojeny = object : ResponsesKlient {
            override suspend fun odpoved(telo: dev.hamper.tabula.compat.json.JSONObject, onText: (String) -> Unit): Odpoved { volania++; throw TutorChyba(TutorChyba.Druh.ODPOJENE, "token_expired", "x") }
            override suspend fun modely() = znami
        }
        val n = Nastavenie.z(znami)!!
        val e = runCatching { kotlinx.coroutines.runBlocking { ohodnotCele(odpojeny, n, n.pisomka, u, listOf(ByteArray(0))) } }.exceptionOrNull()
        assertTrue(e is TutorChyba && e.druh == TutorChyba.Druh.ODPOJENE)
        assertTrue("tried $volania calls", volania <= 2)
    }

    @Test fun aWrongResultNeverKeepsFullPoints() {
        var checked = 0
        val bad = ArrayList<String>()
        for (u in ulohy()) {
            if (u.riadky.any { it.body < 1 }) bad += "${u.nazov}: a line worth nothing"
            // a result the task asks for (a step on the way is the judge's to weigh: another right method may skip it)
            for ((i, h) in u.hladane.withIndex()) {
                if (!h.konecny) continue
                // a wrong value: a choice not the right one, or numbers off by one
                // a wrong value: a choice not the right one, a set without one of its elements or with one more, a vector
                // off by one in a component, or numbers far off
                val zla = when {
                    h.vektory != null -> h.vzor.vektory!!.indices.asSequence().flatMap { i -> h.vzor.vektory!![i].indices.map { j -> i to j } }
                        .map { (i, j) -> HodnotaStudenta(emptyList(), null, 1, vektory = h.vzor.vektory!!.mapIndexed { a, v -> if (a != i) v else v.mapIndexed { b, c -> if (b != j) c else ((cislo(c)!! + dev.hamper.tabula.la.Frac.of(1)).toString()) } }) }
                        .firstOrNull { h.over(it) == false }
                    h.vyber -> h.moznosti!!.indices.asSequence().map { k -> h.vzor.vyber!!.toSet().let { v -> if (k in v) v - k else v + k } }
                        .map { HodnotaStudenta(emptyList(), null, 1, vyber = it.sorted()) }.firstOrNull { h.over(it) == false }
                    h.moznosti != null -> (0 until h.moznosti!!.size).map { HodnotaStudenta(emptyList(), it, 1) }.firstOrNull { h.over(it) == false }
                    else -> HodnotaStudenta(h.popisy.map { "987654" }, null, 1).takeIf { h.over(it) == false }
                }
                zla ?: continue
                val p = prepis(u, mapOf(i to zla))
                val k = over(u, p)
                // the judge gives every line full points
                val v = vyhodnot(u, p, k, sudca(u))
                checked++
                if (v.plne) bad += "${u.nazov}: wrong ${h.otazka} kept ${v.body}/${v.max}"
                // the judge names only a remark (it costs nothing and stands in for no deduction)
                val vz = vyhodnot(u, p, k, sudca(u, "zapis"))
                if (u.strhy.any { it.id == "zapis" } && vz.plne) bad += "${u.nazov}: wrong ${h.otazka} kept ${vz.body}/${vz.max} with a remark"
                // the other results right, and the judge's only deduction a step on the first line, where a confirmed
                // result's floor may take its cost away: the app still names the wrong result
                val ine = u.hladane.indices.filter { it != i }.associateWith { spravna(u, it) }.filterValues { it != null }.mapValues { it.value!! }
                val p2 = prepis(u, ine + (i to zla))
                val v2 = vyhodnot(u, p2, over(u, p2), sudca(u, "krok"))
                if (v2.plne) bad += "${u.nazov}: wrong ${h.otazka} kept ${v2.body}/${v2.max} beside a floored step"
                // nor does taking a deduction back as misread bring it to full points
                for (s in v2.strhy) if (v2.prepni(s).plne) bad += "${u.nazov}: wrong ${h.otazka} at full points after taking back ${s.strh.id}"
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

    /**
     * A result the app confirmed is worth points (Teo, 3. 12.): with every result right, even a judge that calls every
     * line a step that does not follow and missing leaves the paper its floor, half of each line holding a confirmed
     * result (docs/RUBRIKY.md, "Kalibrácia"); a paper whose results the app all confirmed never scores 0.
     */
    @Test fun aConfirmedResultKeepsItsFloor() {
        var checked = 0
        for (u in ulohy()) {
            val hodnoty = u.hladane.indices.associateWith { spravna(u, it) ?: return@associateWith null }.filterValues { it != null }.mapValues { it.value!! }
            if (hodnoty.size != u.hladane.size || u.hladane.none { it.konecny }) continue
            val p = prepis(u, hodnoty)
            val s = SudcaCely("ano", u.riadky.indices.associateWith { listOf(StrhSudcu("krok", listOf(1), ""), StrhSudcu("chyba", emptyList(), ""), StrhSudcu("zdovodnenie", emptyList(), "")) }, "")
            val v = vyhodnot(u, p, over(u, p), s)
            checked++
            assertTrue("${u.nazov}: no floor for its confirmed results", v.dno > 0)
            assertTrue("${u.nazov}: right results scored ${v.body}, below the floor ${v.dno}", v.body >= v.dno)
        }
        assertTrue("too few checks: $checked", checked > 20)
    }

    /**
     * Taking a deduction back prices the line again from the rubric's costs: the deductions still standing take what
     * they cost (down to the floor), and what the take-back shows is the points that really came back.
     */
    @Test fun takingBackRepricesTheLine() {
        var checked = 0
        for (u in ulohy()) {
            val hodnoty = u.hladane.indices.associateWith { spravna(u, it) ?: return@associateWith null }.filterValues { it != null }.mapValues { it.value!! }
            if (hodnoty.size != u.hladane.size || u.hladane.none { it.konecny }) continue
            val p = prepis(u, hodnoty)
            val s = SudcaCely("ano", u.riadky.indices.associateWith { listOf(StrhSudcu("zdovodnenie", listOf(1), "a"), StrhSudcu("krok", listOf(1), "b")) }, "")
            val v = vyhodnot(u, p, over(u, p), s)
            for (x in v.strhy) {
                if (!v.zrusitelny(x)) continue
                val w = v.prepni(x)
                for (r in w.riadky) {
                    val stoja = r.strhy.filter { !it.zrusil }.sumOf { if (it.opakuje) 0 else if (it.strh.cela) r.riadok.body else it.strh.body }
                    assertEquals("${u.nazov}: line after taking back ${x.strh.id}", maxOf(r.dno, r.riadok.body - stoja), r.ziskane)
                }
                assertEquals("${u.nazov}: what the take-back shows", w.body - v.body, w.vratene)
                assertEquals("${u.nazov}: put back", v.body, w.prepni(w.riadky.flatMap { it.strhy }.first { it.zrusil }).body)
                checked++
            }
        }
        assertTrue("too few checks: $checked", checked > 20)
    }

    /** The same flaw of form on several lines costs once (the judge charged "=" for "≡" on two lines, two points). */
    @Test fun aFlawOfFormCostsOnce() {
        val u = ulohy().first { u -> u.riadky.size >= 2 && u.strhy.any { it.druh == "forma" && !it.cela && it.body > 0 } }
        val f = u.strhy.first { it.druh == "forma" && !it.cela && it.body > 0 }
        val p = prepis(u, emptyMap())
        val s = SudcaCely("ano", u.riadky.indices.associateWith { listOf(StrhSudcu(f.id, listOf(1), "x$it")) }, "")
        val v = vyhodnot(u, p, over(u, p), s)
        assertEquals("${u.nazov}: ${f.id} on every line", f.body, v.strhy.filter { it.strh.id == f.id }.sumOf { it.body })
        // taken back where it cost, the next one costs instead: still once
        val prvy = v.strhy.first { it.strh.id == f.id && it.body > 0 }
        val w = v.prepni(prvy)
        if (w !== v) assertEquals(f.body, w.strhy.filter { it.strh.id == f.id }.sumOf { it.body })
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

    /**
     * One slip the student then carries on correctly costs one deduction: the lines that go on from its value are not
     * new slips; a second slip of its own still is (Pocty.postupne, vyhodnot).
     */
    @Test fun aSlipCarriedForwardCostsOnce() {
        // 5^2 ≡ 4 (mod 21), written 3; then 5^4 and 5^8 computed right from the 3
        val jedna = listOf("5^2 ≡ 25 ≡ 3 (mod 21)", "5^4 ≡ 3^2 ≡ 9 (mod 21)", "5^8 ≡ 9^2 ≡ 81 ≡ 18 (mod 21)", "4*16 = 64", "26 ≡ 5 (mod 21)")
        // the same, and an independent slip later (gcd(18, 60) is 6, not 3; 18·7 is 126, not 128)
        val dve = jedna + listOf("gcd(18, 60) = 3", "18*7 = 128")
        // a carried line with a slip of its own in a later step is a new slip too
        val zlomena = listOf("5^2 ≡ 3 (mod 21)", "5^4 ≡ 3^2 ≡ 10 (mod 21)")
        val k1 = Pocty.postupne(jedna.mapIndexed { i, z -> (i + 1) to z })
        assertEquals(listOf(false, true, true), k1.take(3).map { it.ok || it.nasleduje }.let { listOf(k1[0].ok, k1[1].nasleduje, k1[2].nasleduje) })
        assertTrue(k1.drop(3).all { it.ok })
        val k2 = Pocty.postupne(dve.mapIndexed { i, z -> (i + 1) to z })
        assertEquals(listOf(6, 7), k2.filter { !it.ok && !it.nasleduje }.mapNotNull { it.riadok }.filter { it > 1 })
        val k3 = Pocty.postupne(zlomena.mapIndexed { i, z -> (i + 1) to z })
        assertTrue(!k3[1].ok && !k3[1].nasleduje)
        // the wrong value carried into a later step of a chain (16 ≡ 1, written 2; then 4^3 from the 2)
        val vStrede = Pocty.postupne(listOf(1 to "4^2 ≡ 16 ≡ 2 (mod 5)", 2 to "4^3 ≡ 4^2*4 ≡ 2*4 ≡ 8 ≡ 3 (mod 5)"))
        assertTrue(!vStrede[0].ok && !vStrede[0].nasleduje && vStrede[1].nasleduje)
        // a slip of its own that a substitution would happen to explain: the 2 in 3·2 is the base, not the earlier 2
        val nahoda = Pocty.postupne(listOf(1 to "4^2 ≡ 16 ≡ 2 (mod 5)", 2 to "2^3 ≡ 2^2*2 ≡ 3*2 ≡ 1 (mod 5)"))
        assertTrue(!nahoda[1].ok && !nahoda[1].nasleduje)
        // a misread modulus 0 is not arithmetic the app can redo, and does not stop the grading
        assertTrue(Pocty.postupne(listOf(1 to "26 ≡ 4 (mod 0)")).isEmpty())

        // the verdict: the judge names the slip on line 1; carried on, nothing else is taken; a second slip is the app's
        val u = ulohaCela(Generators["dml-tc-pow"]!!(Random(1)), "dml")
        val vypocet = u.strhy.first { it.id == "vypocet" }
        fun body(vypocty: List<String>): Int {
            val p = PrepisCely(strana, vypocty, emptyList(), false, emptyMap(), vypocty.mapIndexed { i, z -> (i + 1) to z })
            return vyhodnot(u, p, over(u, p), sudca(u, "vypocet")).body
        }
        assertEquals(u.body - vypocet.body, body(jedna))
        assertTrue(body(dve) < u.body - vypocet.body)
    }

    @Test fun theAppRecomputesArithmetic() {
        val ok = listOf("1001 = 3*247 + 260", "26^488 ≡ 4 (mod 21)", "gcd(18, 60) = 6", "phi(21) = 12", "5*17 ≡ 1 (mod 21)", "lcm(65, 91) = 455",
            "2^10 = 1024", "160 mod 7 = 6", "-2^2 = -4", "(-2)^2 = 4", "-2^2 ≡ 1 (mod 5)", "-559 ≡ 427 (mod 986)", "$26^{488}\\equiv 4\\pmod{21}$".removeSurrounding("$"), "3·5 = 15 = 10 + 5")
        val zle = listOf("28 ≡ 0 (mod 13)", "12 = 0", "1001 = 3*247 + 261", "26^488 ≡ 5 (mod 21)", "gcd(18, 60) = 3", "phi(21) = 20", "5*17 ≡ 2 (mod 21)", "26^488 ≡ 26^5 (mod 21)")
        val nie = listOf("x ≡ 106 (mod 210)", "4/3 ≡ 3 (mod 5)", "a = q*b + r", "3x ≡ 9 (mod 15)", "7 ≡ 2", "0 = 6", "0 ≡ 3 (mod 5)", "5 ≡ 1 (mod 0)")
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

    /**
     * Part of a paper not read (3. 12.): a deduction at an unread line, or for something missing on a paper partly
     * unread, is said to stand on what was not read, never a mistake; its points stay taken (a paper never gains points by
     * being unread), a wrong result the app found stays the app's red deduction, a paper read whole says nothing of it.
     */
    @Test fun whatWasNotReadIsNotCalledAMistake() {
        val u = ulohaCela(Generators["dml-tc-tower"]!!(Random(1)), "dml")
        val riadky = listOf("a) ${'$'}369^{396}\\bmod 58=7${'$'}", "b) ${'$'}425^{(369^{396})}\\bmod 59=${'$'} [?]")
        val p = PrepisCely(listOf(Strana(1, Strana.Citatelnost.CIASTOCNE, 0, "spodok rozmazaný")), riadky, emptyList(), false, emptyMap(), emptyList())
        val s = SudcaCely("ciastocne", u.riadky.indices.associateWith { i -> when (i) {
            0 -> listOf(StrhSudcu("tc.rovnost", listOf(1), "chýba modul"))
            u.riadky.lastIndex -> listOf(StrhSudcu("vysledok", listOf(2), "výsledok b) sa nedá prečítať"), StrhSudcu("zdovodnenie", emptyList(), "chýba Fermatova veta"))
            else -> emptyList()
        } }, "")
        val v = vyhodnot(u, p, over(u, p), s)
        assertTrue(v.castNeprecitana); assertEquals(setOf(2), v.necitaneRiadky)
        val podla = v.strhy.associateBy { it.strh.id }
        assertTrue("a mistake on a line read is a mistake", !v.neprecitane(podla.getValue("tc.rovnost")))
        assertTrue("at the unread line", v.neprecitane(podla.getValue("vysledok")))
        assertTrue("missing, on a paper partly unread", v.neprecitane(podla.getValue("zdovodnenie")))
        // the points are what the rubric takes, unread or not
        val celyPrecitany = vyhodnot(u, p.copy(strany = strana, riadky = riadky.map { it.replace(" [?]", " 46") }), over(u, p), s.copy(citatelne = "ano"))
        assertEquals(celyPrecitany.body, v.body)
        assertTrue(!celyPrecitany.castNeprecitana && celyPrecitany.strhy.none { celyPrecitany.neprecitane(it) })
        // an unreadable paper is not "partly" anything
        val nic = PrepisCely(listOf(Strana(1, Strana.Citatelnost.NECITATELNE, 0, null)), emptyList(), emptyList(), false, emptyMap(), emptyList())
        assertTrue(!vyhodnot(u, nic, over(u, nic), null).castNeprecitana)
        // the app's own deduction (a wrong result it computed) is never put down to reading
        val zle = PrepisCely(p.strany, riadky, emptyList(), false, mapOf(u.hladane.indices.last { u.hladane[it].konecny } to HodnotaStudenta(listOf("45"), null, 2)), emptyList())
        val vz = vyhodnot(u, zle, over(u, zle), SudcaCely("ciastocne", u.riadky.indices.associateWith { emptyList() }, ""))
        assertTrue(vz.strhy.filter { it.appka }.let { a -> a.isNotEmpty() && a.none { vz.neprecitane(it) } })
    }

    /**
     * A photo the reader calls turned is turned and read again; a turn the wrong way (upside down after it) is turned once
     * more; a reader that keeps calling it turned is read at most three times. The verdict's photos are the ones read.
     */
    @Test fun aTurnedPaperIsReadUpright() {
        val u = ulohaCela(Generators["dml-tc-crt"]!!(Random(1)), "dml")
        val n = Nastavenie.z(listOf("gpt-6.1-terra", "gpt-6.2-sol"))!!
        val img = java.awt.image.BufferedImage(60, 40, java.awt.image.BufferedImage.TYPE_INT_RGB)
        val jpg = java.io.ByteArrayOutputStream().also { javax.imageio.ImageIO.write(img, "jpg", it) }.toByteArray()
        fun beh(otocenia: List<Int>): Triple<Int, List<List<ByteArray>>, HodnotenieCele> {
            var citania = 0
            val k = object : ResponsesKlient {
                override suspend fun odpoved(telo: dev.hamper.tabula.compat.json.JSONObject, onText: (String) -> Unit): Odpoved {
                    val t = when (telo.optJSONObject("text")?.optJSONObject("format")?.optString("name")) {
                        "prepis_celeho" -> UkazkaCele.prepis.replace("\"otocenie\":0", "\"otocenie\":" + otocenia[minOf(citania++, otocenia.lastIndex)])
                        "hodnotenie" -> UkazkaCele.hodnotenie
                        else -> "{}"
                    }
                    return Odpoved(t, telo.getString("model"), Spotreba(), 1, 1, null)
                }
                override suspend fun modely() = listOf("gpt-6.1-terra", "gpt-6.2-sol")
            }
            val fotky = ArrayList<List<ByteArray>>()
            val h = kotlinx.coroutines.runBlocking { ohodnotCele(k, n, n.cele, u, listOf(jpg), onFotky = { fotky += it }) }
            return Triple(citania, fotky, h)
        }
        fun rozmer(b: ByteArray) = javax.imageio.ImageIO.read(java.io.ByteArrayInputStream(b)).let { it.width to it.height }
        assertTrue(UkazkaCele.prepis.contains("\"otocenie\":0"))
        beh(listOf(0)).let { (c, f, _) -> assertEquals(1, c); assertTrue(f.isEmpty()) }
        beh(listOf(90, 0)).let { (c, f, h) -> assertEquals(2, c); assertEquals(40 to 60, rozmer(f.single().single())); assertTrue(!h.necitatelne) }
        // turned the wrong way, then upside down: 90° + 180°, read three times
        beh(listOf(90, 180, 0)).let { (c, f, _) -> assertEquals(3, c); assertEquals(2, f.size); assertEquals(40 to 60, rozmer(f.last().single())) }
        beh(listOf(90)).let { (c, f, _) -> assertEquals(3, c); assertEquals(2, f.size) }
    }

    /** Unread lines next to each other are one place on the photo (one question mark); a line read between them parts them. */
    @Test fun unreadLinesTogetherAreOnePlace() {
        val u = ulohaCela(Generators["dml-tc-tower"]!!(Random(1)), "dml")
        val riadky = listOf("a", "b [?]", "c [?]", "d", "e [?]", "f")
        val oblasti = riadky.indices.associate { i -> i + 1 to Oblast(0, 0.1, 0.1 + 0.05 * i, 0.4 + 0.02 * i, 0.14 + 0.05 * i) }
        val p = PrepisCely(listOf(Strana(1, Strana.Citatelnost.CIASTOCNE, 0, null)), riadky, emptyList(), false, emptyMap(), emptyList(), oblasti)
        val v = vyhodnot(u, p, over(u, p), SudcaCely("ciastocne", u.riadky.indices.associateWith { emptyList() }, ""))
        fun r(o: Oblast) = listOf(o.strana.toDouble(), o.x0, o.y0, o.x1, o.y1).map { Math.round(it * 100) }
        assertEquals(listOf(listOf(0L, 10, 15, 44, 24), r(oblasti.getValue(5))), dev.hamper.tabula.screens.necitaneOblasti(v, 1).map(::r))
    }

    /**
     * The verdict while the judge still writes (the marks come onto the photo as they arrive): every deduction shown
     * from a cut-off answer is in the final verdict, the same, so no mark appears and goes again; over every task, with
     * each of its catalogue's codes named on a line and the app's own checks in force (a right result, a wrong one).
     */
    @Test fun aMarkShownWhileGradingStays() {
        var checked = 0
        for (u in ulohy().filter { it.strhy.isNotEmpty() }.take(400)) {
            val spravne = u.hladane.indices.associateWith { spravna(u, it) }.filterValues { it != null }.mapValues { it.value!! }
            for (hodnoty in listOf(spravne, emptyMap())) {
                val p = PrepisCely(strana, listOf("a", "b", "c"), emptyList(), false, hodnoty, emptyList())
                val k = over(u, p)
                val riadky = u.riadky.indices.joinToString(",") { i ->
                    val kody = u.strhy.filterIndexed { j, _ -> j % u.riadky.size == i }.take(3)
                    "{\"riadok\":${i + 1},\"strhy\":[" + kody.joinToString(",") { "{\"kod\":\"${it.id}\",\"kde\":[${1 + i % 3}],\"preco\":\"Lebo „x“.\"}" } + "]}"
                }
                val zhrnutie = "\"zhrnutie\":\"Oprav $\\\\equiv$ v riadku.\""
                // the schema's order, and the summary first (an answer stored and written again, a model that reorders)
                for (text in listOf("{\"citatelne\":\"ano\",\"riadky\":[$riadky],$zhrnutie}", "{\"citatelne\":\"ano\",$zhrnutie,\"riadky\":[$riadky]}")) {
                    val konecne = vyhodnot(u, p, k, sudcaZJson(text, u)).strhy.toSet()
                    for (n in 1..text.length) {
                        val c = sudcaCiastocny(text.substring(0, n), u) ?: continue
                        val v = vyhodnot(u, p, k, c)
                        for (x in v.strhy) assertTrue("${u.nazov}: ${x.strh.id} shown at $n is not in the verdict", x.copy(body = 0) in konecne.map { it.copy(body = 0) })
                        if (v.faza != Faza.STRHY) assertEquals("${u.nazov}: points shown at $n are not the verdict's", konecne.sumOf { it.body }, v.strhy.sumOf { it.body })
                    }
                }
                checked++
            }
        }
        assertTrue("too few checks: $checked", checked > 100)
    }

    /**
     * Where the screen may mark the paper: a reading without regions (an older model) gives every line and no region; a
     * region outside the photo or against the reading order is never trusted, and a photo whose order is broken as a
     * whole has no trusted region.
     */
    @Test fun onlyPlausibleRegionsAreMarked() {
        val u = ulohaCela(Generators["dml-tc-crt"]!!(Random(1)), "dml")
        val bez = prepisCelyZJson("""{"strany":[],"riadky":["a","b"],"nejasne":[],"ine_zadanie":false,"hodnoty":[],"vypocty":[]}""", u)!!
        assertEquals(listOf("a", "b"), bez.riadky); assertTrue(bez.oblasti.isEmpty())
        fun r(t: String, y: Double, s: Int = 1) = """{"text":"$t","strana":$s,"oblast":[0.1,$y,0.6,${y + 0.03}]}"""
        fun dov(vararg riadky: String) = prepisCelyZJson("""{"strany":[],"riadky":[${riadky.joinToString(",")}],"nejasne":[],"ine_zadanie":false,"hodnoty":[],"vypocty":[]}""", u)!!.let { doveryhodneOblasti(it, 2) }.keys
        val poradie = (0 until 8).map { r("l$it", 0.1 + it * 0.05) }
        assertEquals((1..8).toSet(), dov(*poradie.toTypedArray()))
        // one line out of order (it sits where line 1 is): that line, and the line before it that it crosses
        assertEquals((1..8).toSet() - 6 - 5, dov(*poradie.toMutableList().also { it[5] = r("l5", 0.1) }.toTypedArray()))
        // two neighbours' regions swapped: which is which is unknown, neither is marked
        assertEquals((1..8).toSet() - 3 - 4, dov(*poradie.toMutableList().also { it[2] = r("l2", 0.25); it[3] = r("l3", 0.2) }.toTypedArray()))
        // outside the photo: that line
        assertEquals((1..8).toSet() - 3, dov(*poradie.toMutableList().also { it[2] = r("l2", 1.2) }.toTypedArray()))
        // on a photo that was not sent, or photos counted from 0: the reader's photo numbers are off, nothing is marked
        assertTrue(dov(*poradie.toMutableList().also { it[3] = r("l3", 0.25, s = 3) }.toTypedArray()).isEmpty())
        assertTrue(dov(*poradie.mapIndexed { k, l -> if (k < 4) l.replace("\"strana\":1", "\"strana\":0") else l.replace("\"strana\":1", "\"strana\":2") }.toTypedArray()).isEmpty())
        // regions for a few lines only: nothing to check them against
        assertTrue(dov(*poradie.mapIndexed { k, l -> if (k in 2..3) l else """{"text":"l$k","strana":1,"oblast":null}""" }.toTypedArray()).isEmpty())
        // the order broken as a whole: nothing on that photo
        assertTrue(dov(*poradie.reversed().toTypedArray()).isEmpty())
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
