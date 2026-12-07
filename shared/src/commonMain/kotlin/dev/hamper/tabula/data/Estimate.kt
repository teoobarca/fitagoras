package dev.hamper.tabula.data

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.platform.Assets
import dev.hamper.tabula.state.Store
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/*
 * "Keby si ju písal dnes, mal by si asi …" (Teo, 29. 11.: the app is for practising problems, not for learning; the home
 * is the test's points by problem). What a test is: its problems and, inside each, the kinds of task the past papers in
 * today's format had there, each worth what it was worth on average (a problem's points split evenly over its parts,
 * files/test/<exam>.json). How each kind goes and what that is worth in points is data/Pokrok.kt, nothing else: the
 * estimate is those ranges summed by points. Before every problem has anything to go on there is no number, only a
 * warm-up: one problem of each. Kinds the app has no problem type for count like a kind not done yet; a problem that is
 * mostly such kinds (LA1's eigenvalues before their lecture) is left out of the total and said so.
 */

/**
 * One kind of task of a test problem: [pts] the points it was worth on average per paper, [count] of [of] papers had it;
 * [asked]: each place in the app a part of this kind linked to, and on how many papers. [awaits]: the lecture codes of
 * its parts that link nowhere because their chapter or part of it has not been lectured ("lecture": "S6:diagonalizacia" on a
 * part, LA1's similarity, [PendingParts]): until a lecture of it is checked ([Course.lectured]) the kind says so instead of
 * "the app does not have it". A part the app offers before its lecture ([OfferedBeforeLecture]) waits for nothing.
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
    /**
     * The papers' problems this problem is made of, by "<paper id>:<problem n>": each part's kind and the places in the
     * app it links to. A problem of a real past paper written in the app counts for exactly these kinds (data/Pokrok.kt).
     */
    val papers: Map<String, List<Pair<String, List<String>>>> = emptyMap(),
)

private fun JSONArray?.objects() = if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }
private fun JSONArray?.strings() = if (this == null) emptyList() else (0 until length()).map { getString(it) }

/** The analysis writes "\\mathbb R^3"; the engine reads "\\mathbb{R}^3". */
private fun texFix(s: String) = s.replace(Regex("""\\mathbb ([A-Z])"""), "\\\\mathbb{$1}")

/** The problems of an exam's page (files/test/<exam>.json) with what each kind of task was worth. */
fun parseTestShape(json: String): List<ProblemShape> {
    val o = JSONObject(json)
    val names = o.getJSONObject("kinds")
    // what the problem is made of and worth: regular terms only (a retake is harder, its own style); a retake's problems
    // still say which kinds they are, so writing one in the app counts as before
    val tests = regularTests(o)
    val all = formatTests(o)
    return o.getJSONArray("positions").objects().map { pos ->
        val n = pos.getInt("pos")
        val points = pos.getInt("points")
        val atT = tests.mapNotNull { t -> t.optJSONArray("problems").objects().firstOrNull { p -> p.optInt("pos", p.optInt("n")) == n }?.let { t to it } }
        val at = atT.map { it.second }
        // a paper that put its problems in another order (DML 2023 D: numbers 2nd, sets 3rd) counts by the topic the
        // position mostly has, where the analysis names one
        val topic = at.mapNotNull { it.optString("topic").ifBlank { null } }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
        fun seenIn(ts: List<JSONObject>) = if (topic == null) ts.mapNotNull { t -> t.optJSONArray("problems").objects().firstOrNull { p -> p.optInt("pos", p.optInt("n")) == n }?.let { t to it } }
            else ts.mapNotNull { t -> t.optJSONArray("problems").objects().firstOrNull { p -> p.optString("topic") == topic }?.let { t to it } }
        val seenT = seenIn(tests)
        val seen = seenT.map { it.second }
        val papers = seenIn(all).associate { (t, p) -> "${t.getString("id")}:${p.optInt("n", p.optInt("pos"))}" to p.optJSONArray("parts").objects().map { it.optString("kind") to it.optJSONArray("app").strings() } }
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
        ProblemShape(n, points, pos.optString("title").ifBlank { null }?.let(::texFix), kinds, asked, seen.size, seen.mapNotNull { p -> p.optInt("points", 0).takeIf { it > 0 } }, papers)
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

/* ---- the estimate ---------------------------------------------------------------------------------------------------- */

/** What a kind of task is measured by in the app. */
enum class Measured { Type, Unmeasured, NotLectured }

/**
 * A kind of task of the problem with what the app knows: [keys] its progress keys (generator templates, definitions,
 * proofs), [gen] the route that opens a problem of it (null for a definition or a proof), [name] what to call it, [ref]
 * the kind as a key (what the student ticks, data/Pokrok.kt). [pokrok]: how it goes; for a kind written from memory with
 * items ([items], each with how often the papers asked it) it is each item's own, and the kind is their sum by [asked].
 */
class KindEstimate(
    val kind: TaskKind, val share: Double, val measured: Measured, val keys: List<String>, val gen: String?, val name: String,
    val ref: String, val pokrok: Pokrok, val items: List<Pair<String, Pokrok>> = emptyList(),
    /** The notes on its parts the app offers before their lecture ([OfferedBeforeLecture]). */
    val ahead: List<String> = emptyList(),
) {
    private fun w(r: String) = (kind.asked[r] ?: 0).coerceAtLeast(1).toDouble()
    private fun avg(f: (Pokrok) -> Double): Double = if (items.isEmpty()) f(pokrok) else items.sumOf { (r, p) -> w(r) * f(p) } / items.sumOf { (r, _) -> w(r) }
    val lo get() = avg { it.lo }
    val stred get() = avg { it.stred }
    val hi get() = avg { it.hi }
    /** Anything to go on: measured or his word, on the kind or one of its items. */
    val nieco get() = if (items.isEmpty()) pokrok.nieco else items.any { it.second.nieco }
    /** The student ticked the kind off himself. */
    val ticked get() = pokrok.vlastne.tick != null
}

/** A problem of the test as the estimate sees it. [mean] its share of points, [lo]..[hi] in points; null while not counted. */
class ProblemEstimate(
    val shape: ProblemShape, val name: String, val kinds: List<KindEstimate>,
    /** The problem is counted: the app has problem types for most of it. */
    val counted: Boolean,
    /** Not counted because most of it was not lectured yet (else the app has no problem type for it). */
    val notLectured: Boolean = false,
    /** Anything to go on: a kind solved, written or ticked off. */
    val evidence: Boolean,
    val mean: Double?, val lo: Double?, val hi: Double?,
) {
    val n get() = shape.n
    val points get() = shape.points
    val pointsNow: Int? get() = mean?.let { (it * points).roundToInt() }
    /** The type it goes worst in, by points lost. */
    val weak: KindEstimate? get() = kinds.filter { it.gen != null && it.pokrok.stav == Stav.Nejde }.maxByOrNull { it.share * (1 - it.stred) }
    /** The type with the most points never solved and not ticked off. */
    val untried: KindEstimate? get() = kinds.filter { it.measured == Measured.Type && it.gen != null && it.pokrok.stav == Stav.Nic && !it.pokrok.vlastne.je }.maxByOrNull { it.share }
}

/** The estimate for a test: [ready] once every counted problem has something to go on, then [est] and [lo]..[hi] of [total]. */
class TestEstimate(val problems: List<ProblemEstimate>, val ready: Boolean, val est: Int, val lo: Int, val hi: Int, val total: Int) {
    val counted get() = problems.filter { it.counted }
    val left get() = problems.filter { !it.counted }
    /** Narrow enough to say one number ("asi 15"): the range within a fifth of the points; else the range is the number. */
    val sure get() = hi - lo <= maxOf(2, (total * 0.2).roundToInt())
}

/** Kinds the analysis names "definition" and "proof" are measured by what the student wrote from memory. */
private fun theoryKey(route: String): String? = route.takeIf { it.startsWith("concept:") || it.startsWith("proof:") }

/**
 * The estimate of [course]'s current test for the student in [store]. [shapes]: the test's problems, by default from its
 * page. Every number in it is the table of data/Pokrok.kt summed by points.
 */
fun testEstimate(store: Store, course: Course = store.course, examId: String = course.test.id, shapes: List<ProblemShape>? = testShape(examId)): TestEstimate? {
    shapes ?: return null
    val shown = course.shown()
    val named = course.templates.associateBy { typeKey(it.gen) }
    val z = Zaznam.z(store, course, examId)
    var sumMean = 0.0; var sumLo = 0.0; var sumHi = 0.0; var total = 0
    val problems = shapes.map { s ->
        val sum = s.kinds.sumOf { it.pts }.takeIf { it > 0 } ?: 1.0
        val ks = s.kinds.map { k ->
            val routes = k.routes.filter { r -> listOf("gen:", "concept:", "proof:", "theorem:").any { r.startsWith(it) } }
            val offered = routes.filter { shown.offersKey(it) }
            val gens = offered.filter { it.startsWith("gen:") && it.removePrefix("gen:") in Generators }
            val keys = (gens.map(::typeKey) + offered.mapNotNull(::theoryKey)).distinct()
            // a chapter no checked lecture has reached yet: nothing of it is in the app, and that is why
            val waits = routes.isEmpty() && k.awaits.any { code -> !course.offersPart(code) }
            val measured = when { keys.isNotEmpty() -> Measured.Type; routes.isNotEmpty() && offered.isEmpty() || waits -> Measured.NotLectured; else -> Measured.Unmeasured }
            val gen = gens.firstOrNull()
            val ref = kindRef(examId, s.n, k.kind)
            // written from memory item by item (the papers' definitions, a proof): each item goes on its own
            val items = if (k.writes(course)) kindItems(k, course).map { r -> r to z.kluc(r) } else emptyList()
            KindEstimate(k, k.pts / sum, measured, keys, gen, gen?.let { named[typeKey(it)]?.title } ?: k.label, ref, z.druh(ref, keys), items, course.aheadOfLecture(k.awaits))
        }
        val counted = ks.filter { it.measured == Measured.Type }.sumOf { it.share } >= 0.5
        val evidence = ks.any { it.nieco }
        val name = s.title ?: ks.firstOrNull()?.name ?: "Príklad ${s.n}"
        val notLectured = ks.filter { it.measured == Measured.NotLectured }.sumOf { it.share } > ks.filter { it.measured == Measured.Unmeasured }.sumOf { it.share }
        if (!counted) return@map ProblemEstimate(s, name, ks, false, notLectured, evidence, null, null, null)
        val mean = ks.sumOf { it.share * it.stred }; val lo = ks.sumOf { it.share * it.lo }; val hi = ks.sumOf { it.share * it.hi }
        sumMean += mean * s.points; sumLo += lo * s.points; sumHi += hi * s.points; total += s.points
        ProblemEstimate(s, name, ks, true, false, evidence, mean, lo * s.points, hi * s.points)
    }
    val ready = problems.filter { it.counted }.let { c -> c.isNotEmpty() && c.all { it.evidence } }
    val est = sumMean.roundToInt().coerceIn(0, total)
    val lo = floor(sumLo + 1e-9).toInt().coerceIn(0, est)
    val hi = ceil(sumHi - 1e-9).toInt().coerceIn(est, total)
    return TestEstimate(problems, ready, est, lo, hi, total)
}

/* ---- what to compute next ----------------------------------------------------------------------------------------- */

/** A problem type to compute: [gen] its generator route, for problem [n] of the test. */
data class NextType(val n: Int, val gen: String, val name: String)

/**
 * Where the most points are lost: over every type of the test's counted problems, the problem's points × the kind's
 * share × what its state leaves out (data/Pokrok.kt). What the student ticked off himself is never offered. [skip]: a
 * type just answered right, so the next one is another. Null when the test has no type to compute.
 */
fun nextType(e: TestEstimate, skip: String? = null): NextType? {
    val loss = LinkedHashMap<String, Pair<Double, NextType>>()
    for (p in e.counted) for (k in p.kinds) {
        val g = k.gen ?: continue
        if (k.ticked) continue
        val key = typeKey(g)
        val l = p.points * k.share * (1 - k.stred)
        val prev = loss[key]
        loss[key] = ((prev?.first ?: 0.0) + l) to (prev?.second ?: NextType(p.n, g, k.name))
    }
    val ranked = loss.entries.sortedByDescending { it.value.first }
    return (ranked.firstOrNull { it.key != skip } ?: ranked.firstOrNull())?.value?.second
}

/**
 * The warm-up before the first estimate: one problem of each counted problem that has nothing to go on yet, the kind
 * worth most there.
 */
fun warmUp(e: TestEstimate): List<NextType> =
    e.counted.filter { !it.evidence }.mapNotNull { p -> p.kinds.firstOrNull { it.gen != null && !it.ticked }?.let { NextType(p.n, it.gen!!, it.name) } }

/** A share as a percentage, "80". */
private fun pct(x: Double) = "${(x * 100).roundToInt()}"

/** What the number is made of, shown after a tap on it (never on the home itself): the table of data/Pokrok.kt in words. */
fun estimateWhy(e: TestEstimate, word: ExamWord): List<String> = listOfNotNull(
    "Každú časť príkladu rátam podľa toho, ako ti ide: Ide ti ${pct(Stav.Ide.lo)} až ${pct(Stav.Ide.hi)} % jej bodov, Čiastočne ${pct(Stav.Ciastocne.lo)} až ${pct(Stav.Ciastocne.hi)} %, Nejde ti 0 až ${pct(Stav.Nejde.hi)} %.",
    "Čo si len odškrtol, 50 až 100 %; čo si ešte nerobil, 0 až ${pct(Stav.Nic.hi)} %.",
    "Ako ti ide, určuje posledný vyriešený príklad. Pri časti príkladu ťukni na stav a uvidíš, z čoho je.",
    "Body častí sú priemer zo starých ${word.genPl}.",
    e.left.takeIf { it.isNotEmpty() }?.let { l -> if (l.size == 1) "Príklad ${l[0].n} ${if (l[0].notLectured) "ešte nebol na prednáške" else "appka zatiaľ nevie precvičiť"}, preto ho nerátam." else "Príklady ${l.joinToString(", ") { "${it.n}" }} appka zatiaľ nevie precvičiť, preto ich nerátam." },
)
