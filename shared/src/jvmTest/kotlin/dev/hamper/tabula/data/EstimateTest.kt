package dev.hamper.tabula.data

import dev.hamper.tabula.state.Attempt
import dev.hamper.tabula.state.MemoryStateFile
import dev.hamper.tabula.state.Store
import org.junit.Before
import org.junit.Test

/**
 * The estimate on the home (data/Estimate.kt) in the situations a student is really in: nothing done, the warm-up of
 * one problem per test problem, many problems, getting better after mistakes. Over both courses' current tests.
 */
class EstimateTest {
    private fun assertTrue(ok: Boolean, what: String = "") = org.junit.Assert.assertTrue(what, ok)
    private fun <T> assertEquals(want: T, got: T, what: String = "") = org.junit.Assert.assertEquals(what, want, got)
    private fun assertNull(x: Any?, what: String = "") = org.junit.Assert.assertNull(what, x)
    private fun <T : Any> assertNotNull(x: T?): T { org.junit.Assert.assertNotNull(x); return x!! }

    @Before fun assets() = dev.hamper.tabula.platform.installJvmAssets()

    private val day = 86_400_000L
    private val t0 = 1_780_000_000_000L

    private fun fresh() = Store(MemoryStateFile())

    private fun Store.answer(gen: String, ok: Boolean, aided: Boolean = false, at: Long = t0 + attempts.size * 60_000L) {
        attempts += Attempt(typeKey(gen), at, ok, aided)
    }

    private fun estimate(store: Store, course: Course, exam: String) = testEstimate(store, course, exam)!!

    private val tests = listOf(Dml to "dml-pisomka2", La1 to "la1-skuska")

    /** A proof on paper at the end of a problem, scored as a test problem: the tutor's lines count, the student's word as right or wrong. */
    @Test
    fun aProofOnPaperCountsThePointsTheTutorFound() {
        org.junit.Assert.assertEquals(0.7, paperShare(listOf(3, 1, 4, 2), setOf(0, 2), refused = false)!!, 1e-9)
        assertNull(paperShare(listOf(3, 1), setOf(0, 1), refused = true), "a refused paper with every line is not full marks")
        assertNull(paperShare(emptyList(), setOf(0), refused = false), "a proof without points is the student's word")
        val g = warmUp(estimate(fresh(), Dml, "dml-pisomka2")).first().gen
        val found = fresh().also { s -> warmUp(estimate(s, Dml, "dml-pisomka2")).forEach { s.answer(it.gen, ok = true) }; s.attempts += Attempt(typeKey(g), t0 + 1, false, false, got = 0.3) }
        val said = fresh().also { s -> warmUp(estimate(s, Dml, "dml-pisomka2")).forEach { s.answer(it.gen, ok = true) }; s.attempts += Attempt(typeKey(g), t0 + 1, true, false) }
        val p = { s: Store -> estimate(s, Dml, "dml-pisomka2").counted.first { q -> q.kinds.any { it.gen == g } }.mean!! }
        assertTrue(p(found) < p(said), "3 of 10 found on the paper weighs less than \"Mám to\" (${p(found)} < ${p(said)})")
    }

    @Test
    fun definitionCardsAreTheStudentsWordUntilSomethingIsWritten() {
        val s = fresh()
        val card = CardDeck.all.first { (it.kind == CardKind.Whole || it.kind == CardKind.Fill) && it.link?.startsWith("concept:") == true && it.course == "dml" }
        val key = card.link!!
        itemCards(key, offeredCards(Dml)).forEach { s.cards[it.id] = CardState(2, dev.hamper.tabula.compat.time.LocalDate.parse("2026-12-01"), dev.hamper.tabula.compat.time.LocalDate.parse("2026-11-20")) }
        val known = Zaznam.z(s, Dml, "dml-pisomka2").kluc(key)
        assertTrue(known.lenVlastne && known.vlastne.karticky && known.stav == Stav.Nic, "every card marked Viem: his word, not measured")
        repeat(2) { s.attempts += Attempt(key, t0 + it, false, false) }
        s.save()
        val written = Zaznam.z(s, Dml, "dml-pisomka2").kluc(key)
        assertEquals(Stav.Nejde, written.stav, "written wrong twice: measured, the cards stay his word beside it")
        assertTrue(written.vlastne.karticky)
    }

    @Test
    fun aNewStudentGetsNoNumberButAWarmUpOfOneProblemPerTestProblem() {
        for ((course, exam) in tests) {
            val e = estimate(fresh(), course, exam)
            assertTrue(!e.ready, "$exam: no number without any answer")
            val w = warmUp(e)
            assertEquals(e.counted.size, w.size, "$exam: one problem of each counted problem")
            assertEquals(w.map { it.n }.distinct().size, w.size, "$exam: never two of one problem")
            w.forEach { assertTrue(it.gen.removePrefix("gen:") in Generators, "$exam: ${it.gen} opens") }
        }
        assertEquals(3, warmUp(estimate(fresh(), Dml, "dml-pisomka2")).size, "DML: three problems, three in the warm-up")
    }

    @Test
    fun afterTheWarmUpTheNumberIsThereAndHonestlyWide() {
        for ((course, exam) in tests) {
            val s = fresh()
            warmUp(estimate(s, course, exam)).forEach { s.answer(it.gen, ok = true) }
            val e = estimate(s, course, exam)
            assertTrue(e.ready, "$exam: the warm-up is enough for a number")
            assertTrue(e.lo <= e.est && e.est <= e.hi && e.hi <= e.total, "$exam: ${e.lo} ≤ ${e.est} ≤ ${e.hi} ≤ ${e.total}")
            // three right answers do not make a full test: the types never tried keep the range open and the number below the top
            assertTrue(e.est < e.total * 0.85, "$exam: ${e.est} of ${e.total} after one problem each")
            assertTrue(!e.sure, "$exam: after the warm-up it is a range (${e.lo}–${e.hi})")
            assertTrue(e.counted.any { it.untried != null })
            // and not zero either: an untried type counts a quarter (stred 0.25), so the number stays above that floor. Not
            // more: a problem of definitions and proofs written from memory (LA1 príklad 4 since kapitola 6) gets its warm-up
            // on a small computed type, and the rest of it stays untried
            assertTrue(e.est > e.total * 0.25, "$exam: ${e.est} of ${e.total}")
        }
    }

    @Test
    fun manyProblemsAllRightNarrowTheRangeAndRaiseTheNumber() {
        for ((course, exam) in tests) {
            val s = fresh()
            // every kind the app measures: its problem type, or the definition or proof written from memory
            val keys = estimate(s, course, exam).counted.flatMap { p -> p.kinds.flatMap { k -> listOfNotNull(k.gen?.let(::typeKey)) + k.keys.filter { !it.startsWith("gen:") } } }.distinct()
            repeat(2) { keys.forEach { k -> s.attempts += Attempt(k, t0 + s.attempts.size * 60_000L, true, false) } }
            val e = estimate(s, course, exam)
            val warm = fresh().also { w -> warmUp(estimate(w, course, exam)).forEach { w.answer(it.gen, ok = true) } }.let { estimate(it, course, exam) }
            assertTrue(e.est > warm.est, "$exam: ${e.est} after every type twice, ${warm.est} after the warm-up")
            assertTrue(e.hi - e.lo < warm.hi - warm.lo, "$exam: the range narrows (${e.lo}–${e.hi} against ${warm.lo}–${warm.hi})")
            assertTrue(e.counted.all { it.untried == null })
            // LA1's exam: about a third of it has no problem type in the app, and what nothing measured counts as a quarter
            // (at most half: the app claims nothing it has not seen)
            assertTrue(e.est >= e.total * (if (exam == "dml-pisomka2") 0.8 else 0.65), "$exam: ${e.est} of ${e.total}")
            // the right answers keep coming: one number in the end
            repeat(6) { keys.forEach { k -> s.attempts += Attempt(k, t0 + s.attempts.size * 60_000L, true, false) } }
            val many = estimate(s, course, exam)
            // DML: one number in the end; LA1 stays a range, about a third of its exam has no problem type in the app
            if (exam == "dml-pisomka2") assertTrue(many.sure, "$exam: eight clean answers of every type are one number (${many.lo}–${many.hi})")
            else assertTrue(!many.sure && many.lo >= e.lo, "$exam: a range, never lower (${many.lo}–${many.hi})")
        }
    }

    @Test
    fun twentyProblemsWithMistakesLandInTheMiddle() {
        val s = fresh()
        val types = estimate(s, Dml, "dml-pisomka2").counted.flatMap { p -> p.kinds.mapNotNull { it.gen } }.distinctBy(::typeKey)
        // 20 problems: every other one wrong
        (0 until 20).forEach { i -> s.answer(types[i % types.size], ok = i % 2 == 0) }
        val e = estimate(s, Dml, "dml-pisomka2")
        assertTrue(e.ready)
        assertTrue(e.est in (e.total * 0.4).toInt()..(e.total * 0.9).toInt(), "${e.est} of ${e.total}")
    }

    @Test
    fun aMistakeLowersATypeAndTheRightAnswersAfterItBringItBack() {
        val s = fresh()
        val e0 = estimate(s, Dml, "dml-pisomka2")
        warmUp(e0).forEach { s.answer(it.gen, ok = true) }
        val g = warmUp(e0).first().gen
        val before = estimate(s, Dml, "dml-pisomka2").est
        s.answer(g, ok = false, aided = true); s.answer(g, ok = false, aided = true)
        val low = estimate(s, Dml, "dml-pisomka2")
        assertTrue(low.est < before, "two mistakes lower it: ${low.est} < $before")
        assertEquals(typeKey(g), low.problems.first { p -> p.kinds.any { it.gen == g } }.weak?.keys?.first(), "the problem names it as the one that does not go")
        s.answer(g, ok = true)
        val back = estimate(s, Dml, "dml-pisomka2")
        assertTrue(back.est > low.est, "one clean solution after them raises it: ${back.est} > ${low.est}")
        assertNull(back.problems.first { p -> p.kinds.any { it.gen == g } }.weak, "and it no longer does not go")
        // one mistake after a clean solution does not throw a type away
        s.answer(g, ok = false, aided = true)
        val k = estimate(s, Dml, "dml-pisomka2").problems.flatMap { it.kinds }.first { it.gen == g }
        assertEquals(Stav.Ciastocne, k.pokrok.stav, "one slip after a clean one is not \"Nejde ti\"")
    }

    @Test
    fun theNextProblemIsWherePointsAreLostAndNeverTheSameRightOneAgain() {
        val s = fresh()
        warmUp(estimate(s, Dml, "dml-pisomka2")).forEach { s.answer(it.gen, ok = true) }
        val e = estimate(s, Dml, "dml-pisomka2")
        val next = assertNotNull(nextType(e))
        assertTrue(e.counted.flatMap { it.kinds }.first { it.gen == next.gen }.pokrok.stav == Stav.Nic, "after the warm-up the next is a type never tried: ${next.name}")
        val again = assertNotNull(nextType(e, skip = typeKey(next.gen)))
        assertTrue(typeKey(again.gen) != typeKey(next.gen))
        // a type that went wrong costs the most points of its problem
        val w = warmUp(e).firstOrNull() ?: warmUp(estimate(fresh(), Dml, "dml-pisomka2")).first()
        repeat(3) { s.answer(w.gen, ok = false, aided = true) }
        val after = estimate(s, Dml, "dml-pisomka2")
        val p = after.counted.first { it.n == w.n }
        assertEquals(typeKey(w.gen), p.weak?.keys?.first())
    }

    @Test
    fun aWholePaperWrittenCountsAsTheRealThing() {
        val s = fresh()
        warmUp(estimate(s, Dml, "dml-pisomka2")).forEach { s.answer(it.gen, ok = true) }
        val before = estimate(s, Dml, "dml-pisomka2")
        val paper = Dml.papersFor(Dml.exams.first { it.id == "dml-pisomka2" }).first { !it.generated && testShape("dml-pisomka2")!!.first { s -> s.n == 1 }.papers.keys.any { k -> k.startsWith(it.id + ":") } }
        s.attempts += Attempt("paper:${paper.id}:1", t0 + day, false, false, got = 0.2)
        val after = estimate(s, Dml, "dml-pisomka2")
        assertTrue(after.counted.first { it.n == 1 }.mean!! < before.counted.first { it.n == 1 }.mean!!, "2 of 10 on paper pulls problem 1 down")
        // a paper with new numbers counts too, for its problem's type
        val generated = Dml.generatedPaper(3)
        val t = generated.problems.first().ex?.template
        if (t != null) {
            s.attempts += Attempt("paper:${generated.id}:${generated.problems.first().n}", t0 + 2 * day, true, false, got = 1.0)
            assertTrue(Zaznam.z(s, Dml, "dml-pisomka2").kluc(typeKey(t)).dokazy.any { it.kde != null }, "a problem with new numbers counts for $t")
        }
        // a record of 1.6.17 kept no share, its mistake says it: 0 of 10 is 0, not half
        val old = fresh()
        old.attempts += Attempt("paper:${paper.id}:1", t0, false, false)
        old.mistakes += dev.hamper.tabula.state.Mistake("paper:${paper.id}:1", "Príklad 1", "Na papieri 0 z 10 b", "paper:${paper.id}:1", t0)
        val k = estimate(old, Dml, "dml-pisomka2").problems.first { it.n == 1 }.kinds.first { it.pokrok.dokazy.isNotEmpty() }
        org.junit.Assert.assertEquals(0.0, k.pokrok.dokazy.single().podiel, 1e-9)
    }

    @Test
    fun anExistingStudentStartsFromWhatTheAppKnows() {
        // answers from before (lessons' practice steps record the same keys), nothing else
        val s = fresh()
        estimate(s, Dml, "dml-pisomka2").counted.forEach { p -> p.kinds.firstNotNullOfOrNull { it.gen }?.let { s.answer(it, ok = true) } }
        assertTrue(estimate(s, Dml, "dml-pisomka2").ready)
    }
    @Test fun la1_exam_measures_eigenvalues_and_diagonalisation_before_its_lecture() {
        val ks = estimate(fresh(), La1, "la1-skuska").problems.flatMap { it.kinds }
        // the eigenvalue kinds have their generators, and nothing of them waits for a lecture
        for (kind in listOf("eigen", "is-eigenvector", "is-eigenvalue")) assertTrue(ks.filter { it.kind.kind == kind }.all { it.measured == Measured.Type && it.ahead.isEmpty() }, kind)
        // similarity and diagonalisation are offered before their lecture: measured, with the quiet note, never "not lectured"
        for (kind in listOf("diag", "power", "similar-pair")) {
            val k = ks.filter { it.kind.kind == kind }
            assertTrue(k.isNotEmpty() && k.all { it.measured == Measured.Type && it.ahead.isNotEmpty() }, kind)
        }
        assertTrue(ks.none { it.measured == Measured.NotLectured }, "no kind waits for a lecture")
        // a rare bonus the app leaves out says the app does not have it
        assertTrue(ks.filter { it.kind.kind == "partial-diag" }.all { it.measured == Measured.Unmeasured })
    }
}
