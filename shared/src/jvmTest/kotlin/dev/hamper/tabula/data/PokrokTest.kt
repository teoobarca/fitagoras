package dev.hamper.tabula.data

import dev.hamper.tabula.screens.JednaOdpoved
import dev.hamper.tabula.state.Attempt
import dev.hamper.tabula.state.MemoryStateFile
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.state.Via
import dev.hamper.tabula.tutor.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.roundToInt

/**
 * The progress model (data/Pokrok.kt) in the five situations it was rewritten for (Teo, 3. 12.): his photographed
 * congruence problem with a misreading he corrects; a student who only ticks things off; three clean solutions and one
 * failed, in each order; a new student; a record from 1.6.x with only typed parts. Each over the real DML test.
 */
class PokrokTest {
    @Before fun assets() = dev.hamper.tabula.platform.installJvmAssets()

    private val exam = "dml-pisomka2"
    private val t0 = 1_780_000_000_000L
    private fun fresh() = Store(MemoryStateFile())
    private fun estimate(s: Store) = testEstimate(s, Dml, exam)!!
    private fun clean(at: Long) = Dokaz(at, 1.0, true, Zdroj.Zadane, id = "c$at")
    private fun failed(at: Long) = Dokaz(at, 0.2, false, Zdroj.Zadane, pomoc = true, id = "f$at")

    /** The estimate is the table of data/Pokrok.kt summed by points, nothing else: the student can redo it by hand. */
    private fun assertReconstructible(e: TestEstimate) {
        val byHand = e.counted.sumOf { p -> p.points * p.kinds.sumOf { it.share * it.stred } }
        assertEquals("the number is the kinds' states summed", byHand.roundToInt().coerceIn(0, e.total), e.est)
        assertTrue("${e.lo} ≤ ${e.est} ≤ ${e.hi}", e.lo <= e.est && e.est <= e.hi)
    }

    /** (a) One congruence problem of a real paper, photographed: a point for a justification misread as missing, then corrected. */
    @Test fun hisPhotographedCongruenceCountsAndHisCorrectionIsHis() {
        val shape = testShape(exam)!!.first { it.n == 3 }
        // a real past paper's problem 3 the app has, and the kinds it was
        val (key, kinds) = shape.papers.entries.first { (k, _) -> Dml.papers.any { !it.generated && !it.retake && it.id == k.substringBefore(':') } }
        val paper = Dml.papers.first { it.id == key.substringBefore(':') }
        val problem = paper.problems.first { it.n == key.substringAfter(':').toInt() }
        val u = ulohaCela("${paper.name}, príklad ${problem.n}", problem, "dml")
        // his paper: every result right (as the app reads them), and the judge takes a point for a justification it did not
        // read (on a line without a result: "=" for "≡" costs nothing since the calibration, a confirmed result's line keeps half)
        val hodnoty = u.hladane.indices.mapNotNull { i -> u.hladane[i].vzor.copy(riadok = 1).takeIf { u.hladane[i].over(it) == true }?.let { i to it } }.toMap()
        val p = PrepisCely(listOf(Strana(1, Strana.Citatelnost.OK, 0, null)), listOf("x = 3 (mod 7)"), emptyList(), false, hodnoty, emptyList())
        val i0 = u.riadky.indices.firstOrNull { !u.riadky[it].vysledok } ?: 0
        val judge = SudcaCely("ano", u.riadky.indices.associateWith { i -> if (i == i0) listOf(StrhSudcu("zdovodnenie", listOf(1), "Chýba zdôvodnenie kroku.")) else emptyList() }, "")
        val h = vyhodnot(u, p, over(u, p), judge)
        val misread = h.strhy.single { it.strh.id == "zdovodnenie" }
        assertTrue("a deduction of the reading is his to take back", h.zrusitelny(misread))
        assertTrue(h.body < h.max)

        val s = fresh()
        val answer = JednaOdpoved(s, "paper:${paper.id}:${problem.n}") { null }
        answer.zapis(h, retake = false)
        val kind = { estimate(s).problems.first { it.n == 3 }.kinds.first { it.kind.kind == kinds.first().first } }
        assertTrue("the photographed problem counts for its kind: ${kind().pokrok.stav}", kind().pokrok.stav != Stav.Nic)
        val corrected = h.prepni(misread)
        assertEquals("his correction gives the point back", h.max, corrected.body)
        assertEquals(misread.body, corrected.vratene)
        answer.zapis(corrected, retake = false)
        assertEquals("one problem, one answer", 1, s.attempts.size)
        val after = kind().pokrok
        assertEquals(Stav.Ide, after.stav)
        assertEquals("the evidence says the point was his correction", misread.body, after.dokazy.single().vratene)
        assertEquals(Zdroj.Fotka, after.dokazy.single().zdroj)
        // what the app recomputed as wrong is never his to take back
        val wrong = u.hladane.indices.firstOrNull { u.hladane[it].konecny && u.hladane[it].popisy.isNotEmpty() }
        if (wrong != null) {
            val bad = hodnoty + (wrong to HodnotaStudenta(u.hladane[wrong].popisy.map { "123457" }, null, 1))
            val pb = p.copy(hodnoty = bad)
            val hb = vyhodnot(u, pb, over(u, pb), SudcaCely("ano", u.riadky.indices.associateWith { emptyList() }, ""))
            val appka = hb.strhy.filter { it.appka || !hb.zrusitelny(it) }
            assertTrue("the app names the wrong result itself", appka.isNotEmpty())
            appka.forEach { x -> assertTrue("taking back the app's own finding changes nothing", hb.prepni(x) === hb) }
        }
        assertReconstructible(estimate(s))
    }

    /** A problem with new numbers photographed counts for its type, and so for every kind the type practises. */
    @Test fun aGeneratedProblemCountsForItsKind() {
        val s = fresh()
        val k = estimate(s).problems.first { it.n == 3 }.kinds.first { it.gen != null }
        s.attempts += Attempt(typeKey(k.gen!!), t0, false, false, got = 0.9, via = Via.Photo, max = 10)
        val after = estimate(s).problems.first { it.n == 3 }.kinds.first { it.kind.kind == k.kind.kind }
        assertEquals(Stav.Ide, after.pokrok.stav)
        assertEquals(9 to 10, after.pokrok.dokazy.single().body)
    }

    /** (b) Half the test ticked off, nothing solved: his word shows as his, counts as half at least, is never offered. */
    @Test fun aStudentWhoOnlyTicksIsShownHisWordAndNotPushed() {
        val s = fresh()
        val e0 = estimate(s)
        val all = e0.counted.flatMap { p -> p.kinds.filter { it.gen != null }.map { p to it } }
        val half = all.take(all.size / 2)
        half.forEach { (_, k) -> s.tick(k.ref, true) }
        val e = estimate(s)
        for ((p, k) in half) {
            val now = e.problems.first { it.n == p.n }.kinds.first { it.ref == k.ref }
            assertEquals("ticked is not measured", Stav.Nic, now.pokrok.stav)
            assertTrue(now.pokrok.lenVlastne && now.ticked)
            assertEquals("his word: half at least", 0.5, now.lo, 1e-9)
        }
        val next = nextType(e)
        assertTrue("the app does not offer what he ticked: ${next?.gen}", half.none { (_, k) -> next != null && typeKey(k.gen!!) == typeKey(next.gen) && k.ticked })
        warmUp(e).forEach { w -> assertTrue(half.none { (_, k) -> k.gen == w.gen && e.problems.first { it.n == w.n }.kinds.first { x -> x.gen == w.gen }.ticked }) }
        // a problem with nothing ticked or solved still has nothing to go on: no number yet, said plainly
        if (e.counted.any { p -> p.kinds.none { it.ticked } }) assertTrue("too little to tell", !e.ready)
        // ticked in every problem: a number, wide, its low end is half of what he ticked
        e.counted.forEach { p -> p.kinds.firstOrNull { it.gen != null }?.let { s.tick(it.ref, true) } }
        val e2 = estimate(s)
        assertTrue(e2.ready && !e2.sure)
        assertReconstructible(e2)
        // unticked again: gone
        half.forEach { (_, k) -> s.tick(k.ref, false) }
        assertTrue(half.all { (p, k) -> !estimate(s).problems.first { it.n == p.n }.kinds.first { it.ref == k.ref }.ticked })
    }

    /** (c) Three clean solutions and one failed: the newest decides, one slip after a clean one is "Čiastočne". */
    @Test fun threeCleanAndOneFailedInEachOrder() {
        val orders = mapOf(
            "FCCC" to Stav.Ide, "CFCC" to Stav.Ide, "CCFC" to Stav.Ide, "CCCF" to Stav.Ciastocne,
            "C" to Stav.Ide, "F" to Stav.Nejde, "FF" to Stav.Nejde, "CF" to Stav.Ciastocne, "" to Stav.Nic,
        )
        for ((o, want) in orders) {
            val d = o.mapIndexed { i, ch -> if (ch == 'C') clean(t0 + i) else failed(t0 + i) }
            assertEquals(o, want, pokrok(d).stav)
        }
        // the same through the record and the estimate: a type with three clean and then a failure
        val s = fresh()
        val k = estimate(s).counted.first().kinds.first { it.gen != null }
        repeat(3) { s.attempts += Attempt(typeKey(k.gen!!), t0 + it, true, false, via = Via.Typed) }
        assertEquals(Stav.Ide, estimate(s).counted.first().kinds.first { it.ref == k.ref }.pokrok.stav)
        s.attempts += Attempt(typeKey(k.gen!!), t0 + 10, false, true, via = Via.Typed)
        val after = estimate(s).counted.first().kinds.first { it.ref == k.ref }
        assertEquals(Stav.Ciastocne, after.pokrok.stav)
        assertTrue("the home does not call one slip 'Nejde ti'", estimate(s).counted.first().weak?.ref != k.ref)
        assertReconstructible(estimate(s))
    }

    /** (d) A new student: nothing measured anywhere, no number, a warm-up of one problem per test problem. */
    @Test fun aNewStudentHasNothingAndIsToldSo() {
        val e = estimate(fresh())
        assertTrue(!e.ready)
        e.problems.flatMap { it.kinds }.forEach { assertEquals(Stav.Nic, it.pokrok.stav); assertTrue(!it.nieco) }
        assertEquals(e.counted.size, warmUp(e).size)
    }

    /** (e) A record of 1.6.x: typed parts only, no share, no way: it loads, keeps every answer and its meaning. */
    @Test fun anOldRecordLoadsAndKeepsItsMeaning() {
        val types = estimate(fresh()).counted.map { p -> p.kinds.first { it.gen != null }.gen!! }
        val attempts = dev.hamper.tabula.compat.json.JSONArray()
        // per problem: one clean answer of its main type (1.6.x needed two for "mastered"; one is enough now)
        types.forEachIndexed { i, g -> attempts.put(dev.hamper.tabula.compat.json.JSONObject().put("k", typeKey(g)).put("t", t0 + i).put("ok", true).put("aided", false)) }
        // and a problem of a real paper written before shares were kept: its mistake says 3 of 10
        val paper = testShape(exam)!!.first { it.n == 1 }.papers.keys.first { k -> Dml.papers.any { !it.generated && !it.retake && it.id == k.substringBefore(':') } }
        attempts.put(dev.hamper.tabula.compat.json.JSONObject().put("k", "paper:$paper").put("t", t0 + 100).put("ok", false).put("aided", false))
        val doc = dev.hamper.tabula.compat.json.JSONObject().put("v", 2).put("attempts", attempts)
            .put("mistakes", dev.hamper.tabula.compat.json.JSONArray().put(dev.hamper.tabula.compat.json.JSONObject().put("k", "paper:$paper").put("title", "x").put("detail", "Na papieri 3 z 10 b").put("route", "paper:$paper").put("t", t0 + 100)))
            .put("vouched", dev.hamper.tabula.compat.json.JSONArray()).put("lessonsDone", dev.hamper.tabula.compat.json.JSONArray().put("ln"))
        val file = MemoryStateFile(doc.toString())
        val s = Store(file)
        assertEquals(types.size + 1, s.attempts.size)
        val e = estimate(s)
        assertTrue("the old answers are enough for a number", e.ready)
        types.forEachIndexed { i, g ->
            val k = e.counted[i].kinds.first { it.gen == g }
            assertTrue("one clean typed answer from 1.6.x: ${k.pokrok.stav}", k.pokrok.stav == Stav.Ide || e.counted[i].n == 1)
        }
        val p1 = e.problems.first { it.n == 1 }.kinds.first { k -> k.pokrok.dokazy.any { it.kde != null } }
        assertEquals("1.6.x paper: its points from the mistake", 0.3, p1.pokrok.dokazy.first().podiel, 1e-9)
        assertTrue("a 3 of 10 is not 'Ide ti'", p1.pokrok.stav == Stav.Nejde || p1.pokrok.stav == Stav.Ciastocne)
        assertEquals("its points said as points", 3 to 10, p1.pokrok.dokazy.first().body)
        // written back and read again: nothing lost, nothing changed
        s.save()
        Thread.sleep(300)
        val again = Store(MemoryStateFile(file.read()))
        assertEquals(s.attempts.toList(), again.attempts.toList())
        assertEquals(estimate(s).est, estimate(again).est)
    }

    /** A paper problem photographed before this change (the share kept, not the points nor the way): his 9 of 10 counts as such. */
    @Test fun aPhotographedPaperProblemOfTheLastVersionCounts() {
        val s = fresh()
        val shape = testShape(exam)!!.first { it.n == 3 }
        val (key, kinds) = shape.papers.entries.first { (k, _) -> Dml.papers.any { !it.generated && !it.retake && it.id == k.substringBefore(':') } }
        val pts = Dml.papers.first { it.id == key.substringBefore(':') }.problems.first { it.n == key.substringAfter(':').toInt() }.pts
        s.attempts += Attempt("paper:$key", t0, false, false, got = 0.9)
        val k = estimate(s).problems.first { it.n == 3 }.kinds.first { it.kind.kind == kinds.first().first }
        assertEquals(Stav.Ide, k.pokrok.stav)
        assertEquals(kotlin.math.round(0.9 * pts).toInt() to pts, k.pokrok.dokazy.single().body)
    }

    /**
     * A timed test graded only in part (Sova 2025, problem 3: the definition of linear independence marked, the rest left
     * ungraded): the marked definition counts by its own lines, what was left says nothing.
     */
    @Test fun aTimedTestCountsOnlyWhatWasMarked() {
        val s = fresh()
        val paper = La1.papers.first { it.id == "sova-2025" }
        val p = paper.problems[2]
        val mine = p.checklist.indices.filter { p.checklist[it].fix == "concept:ln" }
        assertTrue(mine.isNotEmpty())
        val got = paper.problems.mapIndexed { k, q -> q.checklist.mapIndexed { i, r -> if (k == 2 && i in mine) r.pts else 0 } }
        val skip = paper.problems.mapIndexed { k, q -> if (k == 2) q.checklist.indices.filter { it !in mine }.toSet() else q.checklist.indices.toSet() }
        s.mocks += dev.hamper.tabula.state.MockResult(paper.id, t0, got, got.flatten().sum(), paper.problems.sumOf { it.pts }, skip)
        val z = Zaznam.z(s, La1, "la1-test2")
        assertEquals("the definition he marked goes", Stav.Ide, z.kluc("concept:ln").stav)
        assertTrue("its points are its own lines', not the whole problem's", !dev.hamper.tabula.screens.naposledy(z.kluc("concept:ln"))!!.startsWith("celý príklad"))
        assertEquals("the definition left ungraded says nothing", Stav.Nic, z.kluc("concept:suradnice").stav)
        assertTrue("nothing of the ungraded problems", z.kluc("proof:p-lzlk").dokazy.isEmpty())
    }

    /** A problem of 1.6.x and a newer answer of it: the newer one's mistake does not lend its points to the old one. */
    @Test fun anOldPaperAnswerKeepsItsOwnPoints() {
        val s = fresh()
        val key = testShape(exam)!!.first { it.n == 1 }.papers.keys.first { k -> Dml.papers.any { !it.generated && !it.retake && it.id == k.substringBefore(':') } }
        s.attempts += Attempt("paper:$key", t0, false, false)
        s.attempts += Attempt("paper:$key", t0 + 1000, false, false, got = 0.9, via = Via.Photo, max = 10)
        s.mistakes += dev.hamper.tabula.state.Mistake("paper:$key", "x", "Na papieri 9 z 10 b", "paper:$key", t0 + 1000)
        val k = estimate(s).problems.first { it.n == 1 }.kinds.first { it.pokrok.dokazy.size == 2 }
        assertEquals(0.9, k.pokrok.dokazy[0].podiel, 1e-9)
        assertEquals("the old one stays unknown: half, no points made up", 0.5, k.pokrok.dokazy[1].podiel, 1e-9)
        assertEquals(null, k.pokrok.dokazy[1].body)
    }

    /** Ticks survive a restart, and an amended answer stays one. */
    @Test fun ticksAndAmendsAreKept() {
        val s = fresh()
        s.tick("concept:dml-mz-injsurj", true)
        val a = s.record("gen:dml-tc-combo", ok = false, aided = false, got = 0.7, via = Via.Photo, max = 10)
        s.amend(a, ok = true, aided = false, got = 1.0, via = Via.Photo, max = 10, fixed = 3)
        assertEquals(1, s.attempts.size)
        Thread.sleep(300)
        val doc = (s.javaClass.getDeclaredMethod("json").apply { isAccessible = true }.invoke(s) as String)
        val again = Store(MemoryStateFile(doc))
        assertTrue("concept:dml-mz-injsurj" in again.ticks)
        assertEquals(3, again.attempts.single().fixed)
        assertEquals(Via.Photo, again.attempts.single().via)
    }
}
