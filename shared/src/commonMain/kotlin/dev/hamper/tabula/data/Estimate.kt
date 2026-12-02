package dev.hamper.tabula.data

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.platform.Assets
import dev.hamper.tabula.state.Attempt
import dev.hamper.tabula.state.Store
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

/*
 * "Keby si ju písal dnes, mal by si asi …" (Teo, 29. 11.: the app is for practising problems, not for learning; the home
 * is the test's points by problem). The estimate is built so that it works from the first problem and never invents a
 * number:
 *
 *  - What a test is: its problems and, inside each, the kinds of task the past papers in today's format had there, each
 *    worth what it was worth on average (a problem's points split evenly over its parts, files/test/<exam>.json).
 *  - What the student can do: per problem type (a generator's template, or a definition or proof written from memory)
 *    the answers so far, the newest weighing most (1, 0.6, 0.36, …), pulled a little towards one half so one answer is
 *    not taken as certainty. A wrong answer lowers a type; the right ones after it bring it back.
 *  - A type never tried counts as half of how the student does on the problem's other types and the test's: never as
 *    0 and never as full points, and it widens the range by a quarter of that each way. The range narrows with every
 *    type tried.
 *  - A definition counts what the student wrote from memory, and before that the cards of it marked "Viem" (0.8, a word
 *    the app did not check) or "Neviem" (0.2).
 *  - A whole past paper or one problem of it written on paper (self-graded or by the tutor) is the real thing: it is
 *    blended into its problem, the newer the more.
 *  - Before every problem has anything to go on there is no number, only a warm-up: one problem of each.
 *  - Kinds the app has no problem type for count as the rest of their problem; a problem that is mostly such kinds
 *    (LA1's eigenvalues before their lecture) is left out of the total and said so.
 */

/**
 * One kind of task of a test problem: [pts] the points it was worth on average per paper, [count] of [of] papers had it;
 * [asked]: each place in the app a part of this kind linked to, and on how many papers. [awaits]: the lecture codes of
 * its parts that link nowhere because their chapter has not been lectured ("lecture": "S6" on a part, LA1's eigenvalues):
 * until a lecture of it is checked ([LecturesCheckedAt]) the kind says so instead of "the app does not have it".
 */
class TaskKind(val kind: String, val label: String, val pts: Double, val count: Int, val of: Int, val routes: List<String>, val asked: Map<String, Int> = emptyMap(), val awaits: Set<String> = emptySet())

/**
 * One problem of a test as the past papers had it: [points] as the exam gives them now, its kinds by points.
 * [asked]: each place in the app its parts link to (a definition, a theorem, a proof, a type) and on how many of the
 * [seen] papers this problem had it; [paperPoints]: what the problem was worth on each paper that printed it.
 */
class ProblemShape(
    val n: Int, val points: Int, val title: String?, val kinds: List<TaskKind>,
    val asked: Map<String, Int> = emptyMap(), val seen: Int = 0, val paperPoints: List<Int> = emptyList(),
)

private fun JSONArray?.objects() = if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }
private fun JSONArray?.strings() = if (this == null) emptyList() else (0 until length()).map { getString(it) }

/** The analysis writes "\\mathbb R^3"; the engine reads "\\mathbb{R}^3". */
private fun texFix(s: String) = s.replace(Regex("""\\mathbb ([A-Z])"""), "\\\\mathbb{$1}")

/** The problems of an exam's page (files/test/<exam>.json) with what each kind of task was worth. */
fun parseTestShape(json: String): List<ProblemShape> {
    val o = JSONObject(json)
    val f = o.getJSONObject("format_now")
    val since = f.getInt("since")
    val names = o.getJSONObject("kinds")
    val tests = o.optJSONArray("tests").objects().filter { it.optString("format").startsWith("$since") }
    return o.getJSONArray("positions").objects().map { pos ->
        val n = pos.getInt("pos")
        val points = pos.getInt("points")
        val at = tests.mapNotNull { t -> t.optJSONArray("problems").objects().firstOrNull { p -> p.optInt("pos", p.optInt("n")) == n } }
        // a paper that put its problems in another order (DML 2023 D: numbers 2nd, sets 3rd) counts by the topic the
        // position mostly has, where the analysis names one
        val topic = at.mapNotNull { it.optString("topic").ifBlank { null } }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
        val seen = if (topic == null) at else tests.mapNotNull { t -> t.optJSONArray("problems").objects().firstOrNull { p -> p.optString("topic") == topic } }
        val pts = LinkedHashMap<String, Double>()
        val count = LinkedHashMap<String, Int>()
        val routes = LinkedHashMap<String, LinkedHashSet<String>>()
        val asked = LinkedHashMap<String, Int>()
        val kindAsked = LinkedHashMap<String, LinkedHashMap<String, Int>>()
        val awaits = LinkedHashMap<String, LinkedHashSet<String>>()
        for (p in seen) {
            val parts = p.optJSONArray("parts").objects()
            fun links(part: JSONObject) = part.optJSONArray("app").strings() + part.optJSONArray("definition").strings()
            parts.flatMap(::links).distinct().forEach { r -> asked[r] = (asked[r] ?: 0) + 1 }
            parts.groupBy { it.optString("kind") }.forEach { (k, ps) -> ps.flatMap(::links).distinct().forEach { r -> kindAsked.getOrPut(k) { LinkedHashMap() }.let { m -> m[r] = (m[r] ?: 0) + 1 } } }
            if (parts.isEmpty()) continue
            val each = (p.optInt("points", 0).takeIf { it > 0 } ?: points).toDouble() / parts.size
            for (part in parts) {
                val k = part.optString("kind")
                pts[k] = (pts[k] ?: 0.0) + each
                routes.getOrPut(k) { LinkedHashSet() } += part.optJSONArray("app").strings() + part.optJSONArray("definition").strings()
                part.optString("lecture").takeIf { it.isNotBlank() }?.let { awaits.getOrPut(k) { LinkedHashSet() } += it }
            }
            parts.map { it.optString("kind") }.distinct().forEach { k -> count[k] = (count[k] ?: 0) + 1 }
        }
        val of = seen.size.coerceAtLeast(1)
        val kinds = pts.keys.map { k ->
            TaskKind(k, texFix(names.optString(k, k)), pts.getValue(k) / of, count[k] ?: 0, seen.size, routes[k].orEmpty().toList(), kindAsked[k].orEmpty(), awaits[k].orEmpty())
        }.sortedByDescending { it.pts }
        ProblemShape(n, points, pos.optString("title").ifBlank { null }?.let(::texFix), kinds, asked, seen.size, seen.mapNotNull { p -> p.optInt("points", 0).takeIf { it > 0 } })
    }
}

private val shapes = HashMap<String, List<ProblemShape>?>()

/** The problems of an exam, or null when the exam has no page. */
fun testShape(examId: String): List<ProblemShape>? =
    if (examId in shapes) shapes[examId] else runCatching { parseTestShape(Assets.read("test/$examId.json")) }.getOrNull().also { shapes[examId] = it }

/* ---- one problem type ---------------------------------------------------------------------------------------------- */

/** The progress key of a generator route: its template ("gen:dml-tc-pow"). */
fun typeKey(route: String): String = "gen:" + route.removePrefix("gen:").let { TemplateOf[it] ?: it }

/**
 * What one answer says about a type, 0 to 1: right without help 1; right with the method, a hint or the solution 0.6; a
 * part wrong and then corrected 0.5 (on paper that part's points are gone, the rest stands); wrong with help (also
 * "Neviem") 0.2. A problem written on paper, also a proof at the end of a problem, counts the share of its points the
 * student gave or the tutor found; a
 * definition or a proof written from memory is right (1) or not (0.2).
 */
fun answerValue(a: Attempt): Double = a.got ?: when {
    a.key.startsWith("concept:") || a.key.startsWith("proof:") -> if (a.ok) 1.0 else 0.2
    a.ok && !a.aided -> 1.0
    a.ok -> 0.6
    !a.aided -> 0.5
    else -> 0.2
}

/**
 * A proof on paper scored like a test problem ([Answer.Paper.pts]): the share of its points on the lines the tutor's
 * sure verdict found; null without points or lines, and for a refused paper with every line found (that would read as
 * full marks for a paper the tutor would not accept).
 */
fun paperShare(pts: List<Int>, found: Set<Int>?, refused: Boolean): Double? {
    val all = pts.sum().takeIf { it > 0 } ?: return null
    found ?: return null
    if (refused && found.size >= pts.size) return null
    return pts.filterIndexed { i, _ -> i in found }.sum().toDouble() / all
}

/** How much newer answers weigh: the newest 1, the one before it 0.6, then 0.36, … */
const val Recency = 0.6

/** How strongly a type is pulled towards one half: as if half an answer of 0.5 were there too. */
private const val Prior = 0.5

/**
 * How a type goes: [mean] the share of its points the student would get now, give or take [half]; [tried] false for a
 * type never answered (then [mean] and [half] are filled in from the others, [typeScore] never does that). [lastOk]
 * whether the newest answer went (worth more than half).
 */
data class TypeScore(val mean: Double, val half: Double, val tried: Boolean, val lastOk: Boolean?, val answers: Int) {
    /** "Nejde ti": under half, or the newest went wrong while the type is not well above half (one slip after many right answers is not it). */
    val weak: Boolean get() = mean < 0.5 || (lastOk == false && mean < 0.6)
}

/** The score of a type from its answers, oldest first; null for none. */
fun typeScore(history: List<Attempt>): TypeScore? {
    if (history.isEmpty()) return null
    var w = 1.0; var sw = 0.0; var sv = 0.0
    for (a in history.asReversed().take(10)) { sv += w * answerValue(a); sw += w; w *= Recency }
    val mean = (sv + Prior * 0.5) / (sw + Prior)
    // narrows with the number of answers (ten at most count): one answer ±21 %, four ±13 %, ten ±9 %
    val half = 0.3 / sqrt(1.0 + minOf(history.size, 10))
    val last = history.last()
    // the newest went: right (with help too), a card marked "Viem", more than half of a paper's points
    return TypeScore(mean, half, true, answerValue(last) > 0.5, history.size)
}

/**
 * What the cards say about a definition, as answers older than any written one: its whole statement or its blanks
 * ("Celé znenie", "Doplň") marked "Viem" 0.8, "Neviem" 0.2; the student's word, never checked, so never full.
 */
fun cardEvidence(store: Store, key: String): List<Attempt> {
    if (!key.startsWith("concept:") || store.cards.isEmpty()) return emptyList()
    return CardDeck.all.filter { (it.kind == CardKind.Whole || it.kind == CardKind.Fill) && it.link == key }.mapNotNull { c ->
        store.cards[c.id]?.let { st -> Attempt(key, 0L, st.step > 0, false, got = if (st.step > 0) 0.8 else 0.2) }
    }
}

/* ---- the estimate ---------------------------------------------------------------------------------------------------- */

/** What a kind of task is measured by in the app. */
enum class Measured { Type, Unmeasured, NotLectured }

/**
 * A kind of task of the problem with what the app knows: [keys] its progress keys (generator templates, definitions,
 * proofs), [gen] the route that opens a problem of it (null for a definition or a proof), [name] what to call it.
 */
class KindEstimate(val kind: TaskKind, val share: Double, val measured: Measured, val keys: List<String>, val gen: String?, val name: String, val score: TypeScore?)

/** A problem of the test as the estimate sees it. [mean] its share of points, [lo]..[hi] in points; null while not counted. */
class ProblemEstimate(
    val shape: ProblemShape, val name: String, val kinds: List<KindEstimate>,
    /** The problem is counted: the app has problem types for most of it. */
    val counted: Boolean,
    /** Not counted because most of it was not lectured yet (else the app has no problem type for it). */
    val notLectured: Boolean = false,
    /** Anything to go on: a type tried, or the problem written on paper. */
    val evidence: Boolean,
    val mean: Double?, val lo: Double?, val hi: Double?,
) {
    val n get() = shape.n
    val points get() = shape.points
    val pointsNow: Int? get() = mean?.let { (it * points).roundToInt() }
    /** The type it goes worst in, by points lost (its newest answer was wrong, or it is under half). */
    val weak: KindEstimate? get() = kinds.filter { it.score?.tried == true && it.gen != null && it.score.weak }.maxByOrNull { it.share * (1 - it.score!!.mean) }
    /** The type with the most points never tried. */
    val untried: KindEstimate? get() = kinds.filter { it.measured == Measured.Type && it.gen != null && it.score?.tried != true }.maxByOrNull { it.share }
}

/** The estimate for a test: [ready] once every counted problem has something to go on, then [est] and [lo]..[hi] of [total]. */
class TestEstimate(val problems: List<ProblemEstimate>, val ready: Boolean, val est: Int, val lo: Int, val hi: Int, val total: Int, val untriedTypes: Int, val average: Double? = null) {
    val counted get() = problems.filter { it.counted }
    val left get() = problems.filter { !it.counted }
    /** Narrow enough to say one number ("asi 15"): the range within 15 % of the points; else the range is the number. */
    val sure get() = hi - lo <= maxOf(2, (total * 0.15).roundToInt())
}

/** Kinds the analysis names "definition" and "proof" are measured by what the student wrote from memory. */
private fun theoryKey(route: String): String? = route.takeIf { it.startsWith("concept:") || it.startsWith("proof:") }

/**
 * Real past papers of [exam] by id, for the problems written on paper: their problem n is the test's problem n. Papers
 * with new numbers are left out: LA1's are assembled by chapter, so their problem 3 is not the exam's problem 3.
 */
private fun paperOfExam(course: Course, examId: String, id: String): TestPaper? =
    course.papers.firstOrNull { it.id == id && !it.generated }?.takeIf { (it.exam ?: course.exams.first { e -> e.prepares }.id) == examId }

/** "Na papieri 3 z 10 b" in a mistake: the share of points of a problem written before 1.7, which kept no share. */
private val PaperGot = Regex("""Na papieri (\d+) z (\d+) b""")

/** What the student wrote on paper for problem [n] of the test: (share of points, when), oldest first. */
fun paperEvidence(store: Store, course: Course, examId: String, n: Int): List<Pair<Double, Long>> {
    val singles = store.attempts.filter { a ->
        a.key.startsWith("paper:") && a.key.split(':').let { s -> s.size == 3 && s[2].toIntOrNull() == n && paperOfExam(course, examId, s[1]) != null }
    }
    // the record keeps one mistake per problem, the newest: its points belong to the newest attempt that lost some
    val newestLost = singles.filter { !it.ok }.groupBy { it.key }.mapValues { (_, xs) -> xs.maxOf { it.at } }
    return (singles.map { a ->
        val old = if (a.got != null || a.ok || newestLost[a.key] != a.at) null
            else store.mistakes.lastOrNull { it.key == a.key }?.let { m -> PaperGot.find(m.detail)?.groupValues?.let { (_, g, of) -> (g.toDouble() / of.toDouble().coerceAtLeast(1.0)).coerceIn(0.0, 1.0) } }
        (a.got ?: if (a.ok) 1.0 else old ?: 0.5) to a.at
    } + mocksOf(store, course, examId, n)).sortedBy { it.second }
}

/** The whole papers written on time for problem [n]: (share of points, when). */
private fun mocksOf(store: Store, course: Course, examId: String, n: Int): List<Pair<Double, Long>> {
    return store.mocks.mapNotNull { m ->
        val paper = paperOfExam(course, examId, m.paper) ?: return@mapNotNull null
        val offered = course.shown().offered(paper) ?: return@mapNotNull null
        val k = offered.problems.indexOfFirst { it.n == n }.takeIf { it >= 0 } ?: return@mapNotNull null
        val got = m.got.getOrNull(k) ?: return@mapNotNull null
        // a problem nothing was said about in that sitting is no evidence
        if (m.nehodnotene.getOrNull(k)?.size == offered.problems[k].checklist.size && got.sum() == 0) return@mapNotNull null
        (got.sum().toDouble() / offered.problems[k].pts.coerceAtLeast(1)).coerceIn(0.0, 1.0) to m.at
    }
}

/** The days over which a paper written weighs half as much. */
private const val PaperHalfLife = 14.0

/**
 * The estimate of [course]'s current test for the student in [store] ([now] in ms, for how old a paper is). [shapes]:
 * the test's problems, by default from its page.
 */
fun testEstimate(store: Store, course: Course = store.course, now: Long = dev.hamper.tabula.compat.currentTimeMillis(), shapes: List<ProblemShape>? = testShape(course.test.id)): TestEstimate? {
    shapes ?: return null
    val shown = course.shown()
    val named = course.templates.associateBy { typeKey(it.gen) }
    // first the kinds of every problem with their own scores
    val raw = shapes.map { s ->
        val sum = s.kinds.sumOf { it.pts }.takeIf { it > 0 } ?: 1.0
        s to s.kinds.map { k ->
            val routes = k.routes.filter { r -> listOf("gen:", "concept:", "proof:", "theorem:").any { r.startsWith(it) } }
            val offered = routes.filter { shown.offersKey(it) }
            val gens = offered.filter { it.startsWith("gen:") && it.removePrefix("gen:") in Generators }
            val keys = (gens.map(::typeKey) + offered.mapNotNull(::theoryKey)).distinct()
            // a chapter no checked lecture has reached yet: nothing of it is in the app, and that is why
            val waits = routes.isEmpty() && k.awaits.any { code -> course.firstLectureEnd(code)?.let { it <= LecturesCheckedAt } != true }
            val measured = when { keys.isNotEmpty() -> Measured.Type; routes.isNotEmpty() && offered.isEmpty() || waits -> Measured.NotLectured; else -> Measured.Unmeasured }
            // the kind's score: its types answered, the one with the most answers leading (a kind several templates practise)
            val scores = keys.mapNotNull { typeScore(cardEvidence(store, it) + store.history(it)) }
            val score = scores.maxByOrNull { it.answers }?.let { best -> if (scores.size == 1) best else best.copy(mean = scores.sumOf { it.mean * it.answers } / scores.sumOf { it.answers }) }
            val gen = gens.firstOrNull()
            KindEstimate(k, k.pts / sum, measured, keys, gen, gen?.let { named[typeKey(it)]?.title } ?: k.label, score)
        }
    }
    // how the student does on what was tried, for what was not: the problem's own types first, else the test's
    val allTried = raw.flatMap { (_, ks) -> ks.filter { it.score != null } }
    val testAvg = allTried.takeIf { it.isNotEmpty() }?.let { t -> t.sumOf { it.share * it.score!!.mean } / t.sumOf { it.share } }
    var untriedTypes = 0
    // the types' own uncertainty, in points: summed (one student's answers err together) and independent; the spread
    // is half of each
    var sumMean = 0.0; var sumLo = 0.0; var sumHi = 0.0; var linear = 0.0; var quad = 0.0; var total = 0
    val problems = raw.map { (s, ks) ->
        val measuredShare = ks.filter { it.measured == Measured.Type }.sumOf { it.share }
        val counted = measuredShare >= 0.5
        val tried = ks.filter { it.score != null }
        val papers = paperEvidence(store, course, course.test.id, s.n)
        val evidence = tried.isNotEmpty() || papers.isNotEmpty()
        val name = s.title ?: ks.firstOrNull()?.name ?: "Príklad ${s.n}"
        val notLectured = ks.filter { it.measured == Measured.NotLectured }.sumOf { it.share } > ks.filter { it.measured == Measured.Unmeasured }.sumOf { it.share }
        if (!counted || testAvg == null && papers.isEmpty()) return@map ProblemEstimate(s, name, ks, counted, notLectured, evidence, null, null, null)
        val base = untriedBase(tried, testAvg) ?: papers.last().first
        // the kinds the app measures, a kind never tried as half of [base], a quarter of it either way
        var mean = 0.0; var lo = 0.0; var hi = 0.0; var q = 0.0; var halves = 0.0
        for (k in ks.filter { it.measured == Measured.Type }) {
            val w = k.share / measuredShare
            val sc = k.score
            // a kind of several definitions or proofs: those never written count as a type never tried
            // (its problem types are one way to the same task, so they count once together)
            val c = if (sc == null) 0.0 else {
                val gens = k.keys.filter { it.startsWith("gen:") }
                val theory = k.keys - gens.toSet()
                val units = (if (gens.isEmpty()) 0 else 1) + theory.size
                val done = (if (gens.any { store.tried(it) }) 1 else 0) + theory.count { key -> store.tried(key) || cardEvidence(store, key).isNotEmpty() }
                done.coerceAtLeast(1).toDouble() / units.coerceAtLeast(1)
            }
            if (sc != null) {
                val m = c * sc.mean + (1 - c) * base / 2
                mean += w * m; lo += w * (m - (1 - c) * base / 4); hi += w * (m + (1 - c) * base / 4); halves += w * c * sc.half; q += (w * c * sc.half) * (w * c * sc.half)
            }
            else { mean += w * base / 2; lo += w * base / 4; hi += w * base * 3 / 4; if (k.gen != null) untriedTypes++ }
        }
        // what the app does not measure counts as the rest of the problem, give or take half of that
        val u = 1 - measuredShare
        if (u > 0) { lo = (1 - u) * lo + u * mean / 2; hi = (1 - u) * hi + u * (mean + (1 - mean) / 2) }
        halves *= 1 - u; q *= (1 - u) * (1 - u)
        // the problem written on paper: blended in, each sitting by how new it is, as strong as all the types together
        if (papers.isNotEmpty()) {
            var pw = 0.0; var pv = 0.0
            for ((v, at) in papers) { val w = kotlin.math.exp(-((now - at).coerceAtLeast(0) / 86_400_000.0) / PaperHalfLife * kotlin.math.ln(2.0)); pw += w; pv += w * v }
            val pm = pv / pw
            val (m0, l0, h0) = Triple(mean, lo, hi)
            mean = (m0 + pw * pm) / (1 + pw); lo = (l0 + pw * pm) / (1 + pw); hi = (h0 + pw * pm) / (1 + pw); halves /= 1 + pw; q /= (1 + pw) * (1 + pw)
        }
        sumMean += mean * s.points; sumLo += lo * s.points; sumHi += hi * s.points; linear += halves * s.points; quad += q * s.points * s.points; total += s.points
        val own = sqrt(0.5 * halves * halves + 0.5 * q)
        ProblemEstimate(s, name, ks, true, false, evidence, mean, (lo - own).coerceAtLeast(0.0) * s.points, (hi + own).coerceAtMost(1.0) * s.points)
    }
    val ready = problems.filter { it.counted }.let { c -> c.isNotEmpty() && c.all { it.evidence } }
    val spread = sqrt(0.5 * linear * linear + 0.5 * quad)
    val est = sumMean.roundToInt().coerceIn(0, total)
    val lo = floor(sumLo - spread).toInt().coerceIn(0, est)
    val hi = ceil(sumHi + spread).toInt().coerceIn(est, total)
    return TestEstimate(problems, ready, est, lo, hi, total, untriedTypes, testAvg)
}

/**
 * What a type never tried is measured against: the problem's tried types and the test's average, each tried type of
 * the problem weighing as much as the whole test (one answer on a sibling says little); null with nothing tried.
 */
private fun untriedBase(tried: List<KindEstimate>, testAvg: Double?): Double? {
    val own = tried.takeIf { it.isNotEmpty() }?.let { t -> t.sumOf { it.share * it.score!!.mean } / t.sumOf { it.share } }
    return when { own == null -> testAvg; testAvg == null -> own; else -> (own * tried.size + testAvg) / (tried.size + 1) }
}

/* ---- what to compute next ----------------------------------------------------------------------------------------- */

/** A problem type to compute: [gen] its generator route, for problem [n] of the test. */
data class NextType(val n: Int, val gen: String, val name: String)

/**
 * Where the most points are lost: over every type of the test's counted problems, the problem's points × the kind's
 * share × what is missing to full points (a type never tried as its half of the problem's other types). [skip]: a type
 * just answered right, so the next one is another. Null when the test has no type to compute.
 */
fun nextType(e: TestEstimate, skip: String? = null): NextType? {
    val loss = LinkedHashMap<String, Pair<Double, NextType>>()
    for (p in e.counted) {
        val base = untriedBase(p.kinds.filter { it.score != null }, e.average) ?: 0.5
        for (k in p.kinds) {
            val g = k.gen ?: continue
            val key = typeKey(g)
            val m = k.score?.mean ?: (base / 2)
            val l = p.points * k.share * (1 - m)
            val prev = loss[key]
            loss[key] = ((prev?.first ?: 0.0) + l) to (prev?.second ?: NextType(p.n, g, k.name))
        }
    }
    val ranked = loss.entries.sortedByDescending { it.value.first }
    return (ranked.firstOrNull { it.key != skip } ?: ranked.firstOrNull())?.value?.second
}

/**
 * The warm-up before the first estimate: one problem of each counted problem that has nothing to go on yet, the kind
 * worth most there.
 */
fun warmUp(e: TestEstimate): List<NextType> =
    e.counted.filter { !it.evidence }.mapNotNull { p -> p.kinds.firstOrNull { it.gen != null }?.let { NextType(p.n, it.gen!!, it.name) } }

/** One sentence each: what the number is made of, shown after a tap on it (never on the home itself). */
fun estimateWhy(e: TestEstimate, word: ExamWord): List<String> = listOfNotNull(
    "Body a váhy typov sú zo starých ${word.genPl}; pri každom type rátam tvoje odpovede, novšie vážia viac.",
    if (e.untriedTypes > 0) "Typ, ktorý si ešte nepočítal, rátam za polovicu toho, ako ti idú ostatné, preto je to zatiaľ rozpätie."
    else if (!e.sure) "Rozpätie ostáva pre časti, ktoré appka zmerať nevie: definície, ktoré si ešte nepísal, a úlohy, ktoré na teste bývajú, no appka ich nemá." else null,
    "Definície rátam z toho, čo si napísal z pamäti, inak z kartičiek označených Viem.",
    "Príklad zo skutočnej starej ${word.gen} napísaný na papier rátam ako skutočný výsledok.",
    e.left.takeIf { it.isNotEmpty() }?.let { l -> if (l.size == 1) "Príklad ${l[0].n} ${if (l[0].notLectured) "ešte nebol na prednáške" else "appka zatiaľ nevie precvičiť"}, preto ho nerátam." else "Príklady ${l.joinToString(", ") { "${it.n}" }} appka zatiaľ nevie precvičiť, preto ich nerátam." },
)
