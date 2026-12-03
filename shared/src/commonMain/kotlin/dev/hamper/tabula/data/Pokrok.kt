package dev.hamper.tabula.data

import dev.hamper.tabula.state.Attempt
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.state.Via

/*
 * What the student has shown, and how it goes: the one place (Teo, 3. 12.: "to sledovanie je úplne zbytočné … keď appka
 * chce, aby som 100 príkladov vypočítal perfektne, tak to nikdy nevypočítam"). Every screen that says how something goes
 * (the home, a problem of the test, its definitions, the course page's topics, the list of problem types) and the points
 * estimate read it from here.
 *
 * What counts (one solved problem is one piece of evidence, with the points it got):
 *
 *  | solved how                                  | share of points                    | clean (≥ 80 %, no help) |
 *  |---------------------------------------------|------------------------------------|-------------------------|
 *  | typed, every part right without help        | 1                                  | yes                     |
 *  | typed, right after the method or a hint     | 0.6                                | no                      |
 *  | typed, a part wrong, then right             | 0.5                                | no                      |
 *  | typed, "Neviem" or wrong with help          | 0.2                                | no                      |
 *  | whole on paper (photo, self-check, timed)   | its points ÷ max, his corrections  | from 80 %, not a retake |
 *  | definition or proof from memory             | right 1, wrong 0.2                 | if right                |
 *  | his tick ("Viem"), all its cards "Viem"     | his word: shown, never measured    |                         |
 *
 * A problem of a real past paper counts for every kind of task its parts were (files/test/<exam>.json), a problem with
 * new numbers for its problem type; a timed test for each of its problems the same way.
 *
 * How it goes, from the newest piece of evidence (one recent solution is enough; nothing needs a count):
 *
 *  | newest           | the one before | state                         |
 *  |------------------|----------------|-------------------------------|
 *  | –                | –              | Ešte si nepočítal / nepísal   |
 *  | clean            | anything       | Ide ti                        |
 *  | 50 to 80 %, help | anything       | Čiastočne                     |
 *  | under 50 %       | clean          | Čiastočne (one slip)          |
 *  | under 50 %       | not clean      | Nejde ti                      |
 *
 * His tick stands next to the state and never changes it; a later failure shows both and asks nothing. The app does not
 * offer what he ticked.
 *
 * Points (the estimate on the home is only this, summed over the kinds of each problem by their points):
 *
 *  | state            | of the kind's points | counted as |
 *  |------------------|----------------------|------------|
 *  | Ide ti           | 80–100 %             | 90 %       |
 *  | Čiastočne        | 30–70 %              | 50 %       |
 *  | Nejde ti         | 0–30 %               | 15 %       |
 *  | only his tick    | 50–100 %             | 75 %       |
 *  | nothing yet      | 0–50 %               | 25 %       |
 *
 * Nothing yet is at most half: the app claims no more than it has seen (a 0–100 % guess made the estimate of a student
 * who did nothing look like half the points, and rise without any work).
 */

/** Where a piece of evidence comes from, as the student did it. */
enum class Zdroj { Zadane, Fotka, Papier, NaCas, ZPamati, Stare }

/**
 * One solved problem (or a definition written): when, its share of points [podiel], [cisty] a clean solution, [body]
 * points got of the max when it was graded in points, [vratene] points he took back from a misread deduction, [kde] the
 * paper it was on. [id]: the record it comes from, so the same solution never counts twice for one kind.
 */
data class Dokaz(
    val at: Long, val podiel: Double, val cisty: Boolean, val zdroj: Zdroj, val pomoc: Boolean = false,
    val body: Pair<Int, Int>? = null, val vratene: Int = 0, val kde: String? = null, val id: String,
    /** [body] are the whole problem's (false: only some of its lines, a part graded on its own). */
    val cely: Boolean = true,
)

/** How it goes, with what it is worth of a kind's points: [lo]..[hi], counted as [stred]. */
enum class Stav(val lo: Double, val stred: Double, val hi: Double) {
    Ide(0.8, 0.9, 1.0), Ciastocne(0.3, 0.5, 0.7), Nejde(0.0, 0.15, 0.3), Nic(0.0, 0.25, 0.5);
}

/** What only his own word gives: half the points at least, all at most. */
private val VlastnyRozsah = Triple(0.5, 0.75, 1.0)

/** Clean from this share up. */
const val CistyOd = 0.8

/** A failure under this share. */
const val ZlyPod = 0.5

/**
 * His own word on something: [tick] when he ticked it off (null: not ticked), [karticky] its cards all answered "Viem"
 * (a definition, theorem or proof).
 */
data class Vlastne(val tick: Long?, val karticky: Boolean = false) {
    val je get() = tick != null || karticky
}

/** How one thing goes: its state, the evidence newest first, his own word. */
class Pokrok(val stav: Stav, val dokazy: List<Dokaz>, val vlastne: Vlastne) {
    /** Only his own word, nothing measured. */
    val lenVlastne get() = stav == Stav.Nic && vlastne.je
    private val rozsah: Triple<Double, Double, Double> get() = if (lenVlastne) VlastnyRozsah else Triple(stav.lo, stav.stred, stav.hi)
    val lo get() = rozsah.first
    val stred get() = rozsah.second
    val hi get() = rozsah.third
    /** Anything to go on: measured, or his word. */
    val nieco get() = dokazy.isNotEmpty() || vlastne.je
}

/** The state from the evidence, newest first (the table above). */
fun stavZ(dokazy: List<Dokaz>): Stav {
    val d = dokazy.firstOrNull() ?: return Stav.Nic
    return when {
        d.cisty -> Stav.Ide
        d.podiel >= ZlyPod -> Stav.Ciastocne
        dokazy.getOrNull(1)?.cisty == true -> Stav.Ciastocne
        else -> Stav.Nejde
    }
}

fun pokrok(dokazy: List<Dokaz>, vlastne: Vlastne = Vlastne(null)): Pokrok {
    val d = dokazy.distinctBy { it.id }.sortedByDescending { it.at }
    return Pokrok(stavZ(d), d, vlastne)
}

/* ---- evidence from the record ---------------------------------------------------------------------------------------- */

/** The share of one answer (the table above). */
fun podiel(a: Attempt): Double = a.got ?: when {
    a.key.startsWith("concept:") || a.key.startsWith("proof:") -> if (a.ok) 1.0 else 0.2
    a.ok && !a.aided -> 1.0
    a.ok -> 0.6
    !a.aided -> 0.5
    else -> 0.2
}

private fun zdrojOf(a: Attempt): Zdroj = when {
    a.key.startsWith("concept:") || a.key.startsWith("proof:") -> if (a.via == Via.Photo) Zdroj.Fotka else Zdroj.ZPamati
    a.via == Via.Typed -> Zdroj.Zadane
    a.via == Via.Photo -> Zdroj.Fotka
    a.via == Via.Self -> Zdroj.Papier
    a.key.startsWith("paper:") -> Zdroj.Papier
    a.got == null -> Zdroj.Zadane
    else -> Zdroj.Stare
}

/** One answer as evidence; [kde] the paper's name for a problem of a paper. */
fun dokaz(a: Attempt, kde: String? = null): Dokaz {
    val p = podiel(a).coerceIn(0.0, 1.0)
    return Dokaz(
        a.at, p, p >= CistyOd && !a.aided, zdrojOf(a), a.aided,
        a.max?.let { m -> kotlin.math.round(p * m).toInt() to m }, a.fixed, kde, "a:${a.key}:${a.at}",
    )
}

/** A paper by its id, real or with new numbers, as the course offers it now; null for one no course has. */
private fun papier(id: String): TestPaper? {
    for (c in Courses) {
        val full = c.papers.firstOrNull { it.id == id } ?: runCatching { c.generatedById(id) }.getOrNull() ?: continue
        return c.shown().offered(full) ?: full
    }
    return null
}

/** "Na papieri 3 z 10 b" in a mistake: the share of points of a problem written before 1.7, which kept no share. */
private val PaperGot = Regex("""Na papieri (\d+) z (\d+) b""")

/**
 * Everything the record says, by what it is evidence for: a progress key ("gen:<template>", "concept:…", "proof:…") or a
 * kind of task of the current test ([kindRef]). Built once per change of the record ([Store.version]).
 */
class Zaznam private constructor(val store: Store, val course: Course, private val podla: Map<String, List<Dokaz>>) {
    fun dokazy(ciel: String): List<Dokaz> = podla[ciel].orEmpty()

    /** His own word on a key or kind: the tick, and for an item its cards. */
    fun vlastne(ciel: String): Vlastne = Vlastne(store.ticks[ciel], kartickyVie(ciel))

    private fun kartickyVie(route: String): Boolean {
        if (!isTheory(route) || store.cards.isEmpty()) return false
        val cs = itemCards(route, kartyKurzu)
        // the cards that ask the statement as the papers ask it; else any of its cards
        val doslova = cs.filter { it.kind == CardKind.Whole || it.kind == CardKind.Fill }.ifEmpty { cs }
        return doslova.isNotEmpty() && doslova.all { (store.cards[it.id]?.step ?: 0) > 0 }
    }

    private val kartyKurzu by lazy { offeredCards(course) }

    /** How a progress key goes: a problem type (any of its generators), a definition, a proof. */
    fun kluc(key: String): Pokrok = pokrok(dokazy(key), vlastne(key))

    /** A kind of the test's problem: its own evidence (papers) and its keys' (problem types). */
    fun druh(ref: String, keys: List<String>): Pokrok = pokrok(dokazy(ref) + keys.flatMap { dokazy(it) }, vlastne(ref))

    companion object {
        private var posledny: List<Any>? = null
        private var cache: Zaznam? = null

        /** The record of [store] for [course]'s current test, rebuilt when the record changes. */
        fun z(store: Store, course: Course = store.course, examId: String = course.test.id): Zaznam {
            // every change goes through Store.save (version); the sizes catch a record edited without it
            val k = listOf(store.version, store.attempts.size, store.mocks.size, store.ticks.size, store.cards.size, store.mistakes.size, course.id, examId)
            cache?.takeIf { posledny == k && it.store === store }?.let { return it }
            return build(store, course, examId).also { cache = it; posledny = k }
        }

        private fun build(store: Store, course: Course, examId: String): Zaznam {
            val m = HashMap<String, MutableList<Dokaz>>()
            fun add(ciel: String, d: Dokaz) { m.getOrPut(ciel) { ArrayList() } += d }
            val shapes = testShape(examId).orEmpty()
            // a real paper's problem, by "<id>:<n>": the kinds of the test it was, and the items its parts link
            val realne = HashMap<String, MutableList<String>>()
            for (s in shapes) for ((pn, parts) in s.papers) for ((kind, app) in parts) {
                val t = realne.getOrPut(pn) { ArrayList() }
                t += kindRef(examId, s.n, kind)
                t += app.filter(::isTheory)
            }
            val papiere = HashMap<String, TestPaper?>()
            fun papierZ(id: String) = papiere.getOrPut(id) { papier(id) }
            // a problem with new numbers: its problem type, and the items it asks from memory
            val vygenerovane = HashMap<String, List<String>>()
            fun klucePapiera(id: String, n: Int): List<String> {
                realne["$id:$n"]?.let { return it.distinct() }
                return vygenerovane.getOrPut("$id:$n") {
                    val paper = papierZ(id)?.takeIf { it.generated } ?: return@getOrPut emptyList()
                    val p = paper.problems.firstOrNull { it.n == n } ?: return@getOrPut emptyList()
                    (listOfNotNull(p.ex?.template?.let { "gen:$it" }) + p.units.mapNotNull { it.review } + listOfNotNull(p.drill?.let { "gen:$it" }))
                        .mapNotNull { r ->
                            when {
                                r.startsWith("gen:") -> r.removePrefix("gen:").takeIf { it in Generators || it in TemplateOf.values }?.let { typeKey(r) }
                                r.startsWith("concept:") || r.startsWith("proof:") -> r
                                else -> null
                            }
                        }.distinct()
                }
            }
            // the record keeps one mistake per paper problem, the newest: its points belong to the newest attempt that lost some
            // (and only while no newer answer of it replaced that mistake: a later one has its own share)
            val newestLost = store.attempts.filter { it.key.startsWith("paper:") }.groupBy { it.key }
                .mapValues { (_, xs) -> xs.maxBy { it.at }.takeIf { !it.ok && it.got == null }?.at }
            for (a in store.attempts) {
                if (a.key.startsWith("paper:")) {
                    val s = a.key.split(':')
                    val n = s.getOrNull(2)?.toIntOrNull() ?: continue
                    val id = s[1]
                    // a problem of 1.6.x kept no share: its mistake says it, else half (points then unknown)
                    val zChyby = if (a.got != null || a.ok || newestLost[a.key] != a.at) null
                        else store.mistakes.lastOrNull { it.key == a.key }?.let { mm -> PaperGot.find(mm.detail)?.groupValues?.let { (_, g, of) -> (g.toDouble() / of.toDouble().coerceAtLeast(1.0)).coerceIn(0.0, 1.0) } }
                    val stary = if (a.got != null || a.ok || newestLost[a.key] != a.at) null else zChyby ?: 0.5
                    // points out of the problem's own (an older record kept the share only): "9 z 10 b", not "s chybou"
                    val pts = if (a.max == null && (a.got != null || zChyby != null)) papierZ(id)?.problems?.firstOrNull { it.n == n }?.pts else null
                    val d = dokaz(a.copy(got = stary ?: a.got, max = a.max ?: pts), papierZ(id)?.name)
                    for (c in klucePapiera(id, n)) add(c, d)
                } else if (a.key.startsWith("gen:") || a.key.startsWith("concept:") || a.key.startsWith("proof:")) {
                    add(if (a.key.startsWith("gen:")) typeKey(a.key) else a.key, dokaz(a))
                }
            }
            // a whole paper on time: each problem the student said anything about, for what it was
            for (r in store.mocks) {
                val paper = papierZ(r.paper) ?: continue
                for ((k, p) in paper.problems.withIndex()) {
                    val got = r.got.getOrNull(k) ?: continue
                    // only the lines he marked count: a part left ungraded says nothing, neither as zero nor as anything
                    val skip = r.nehodnotene.getOrNull(k).orEmpty()
                    fun cast(lines: Iterable<Int>, id: String): Dokaz? {
                        val l = lines.filter { it !in skip && it in p.checklist.indices }.ifEmpty { return null }
                        val g = l.sumOf { got.getOrNull(it) ?: 0 }; val of = l.sumOf { p.checklist[it].pts }
                        val share = (g.toDouble() / of.coerceAtLeast(1)).coerceIn(0.0, 1.0)
                        return Dokaz(r.at, share, share >= CistyOd, Zdroj.NaCas, body = g to of, kde = paper.name, id = id, cely = l.size == p.checklist.size)
                    }
                    // a definition or a proof a part asks goes by that part's own lines; the problem's kinds by the lines of
                    // its other parts (a definition marked right says nothing of the computing next to it)
                    // (a rubric line says what it checks: its fix, else its part's review)
                    val castOd = p.units.flatMap { u -> u.checklist.map { u.review } }
                    val poCastiach = LinkedHashMap<String, MutableList<Int>>()
                    val ostatne = ArrayList<Int>()
                    for ((i, line) in p.checklist.withIndex()) {
                        val ciel = (line.fix ?: castOd.getOrNull(i))?.takeIf(::isTheory)
                        if (ciel == null) ostatne += i else poCastiach.getOrPut(ciel) { ArrayList() } += i
                    }
                    for ((ciel, lines) in poCastiach) cast(lines, "m:${r.paper}:${r.at}:${p.n}:$ciel")?.let { add(ciel, it) }
                    val d = cast(ostatne.ifEmpty { p.checklist.indices.toList() }, "m:${r.paper}:${r.at}:${p.n}") ?: continue
                    for (c in klucePapiera(r.paper, p.n)) if (c !in poCastiach) add(c, d)
                }
            }
            return Zaznam(store, course, m)
        }
    }
}

/** A kind of task of a test problem, as a key: what the student ticks and what papers count for. */
fun kindRef(examId: String, n: Int, kind: String) = "kind:$examId:$n:$kind"

/* ---- what the student sees --------------------------------------------------------------------------------------------- */

/** The state's words ("Ide ti"); [pise]: something written from memory, not computed. */
fun Stav.slovo(pise: Boolean = false): String = when (this) {
    Stav.Ide -> "Ide ti"
    Stav.Ciastocne -> "Čiastočne"
    Stav.Nejde -> "Nejde ti"
    Stav.Nic -> if (pise) "Ešte si nepísal" else "Ešte si nepočítal"
}

/** What one more solution would do to the state, in a few words. */
fun coZmeni(p: Pokrok, pise: Boolean = false): String {
    val jeden = if (pise) "Jedno správne napísané" else "Jeden príklad celý správne"
    return when (p.stav) {
        Stav.Nic -> if (pise) "Keď to raz napíšeš, appka povie, ako ti to ide." else "Po jednom príklade appka povie, ako ti to ide."
        Stav.Ide -> if (pise) "Ostane tak, kým to raz nenapíšeš zle." else "Ostane tak, kým ďalší príklad nevyjde."
        Stav.Ciastocne -> if (p.dokazy.firstOrNull()?.podiel?.let { it < ZlyPod } == true) "$jeden a bude Ide ti, ďalší neúspech a bude Nejde ti." else "$jeden a bude Ide ti."
        Stav.Nejde -> "$jeden a bude Ide ti."
    }
}

/** How a piece of evidence was made, in a word or two. */
fun Dokaz.ako(): String = when (zdroj) {
    Zdroj.Zadane -> "zadané v appke"
    Zdroj.Fotka -> "fotka riešenia"
    Zdroj.Papier -> "na papieri, kontrola sám"
    Zdroj.NaCas -> "celé zadanie na čas"
    Zdroj.ZPamati -> "z pamäti"
    Zdroj.Stare -> "na papieri"
}

/** What it got: "9 z 10 b", "celé správne", "s pomocou", "Neviem". */
fun Dokaz.vysledok(): String = body?.let { (g, m) -> "$g z $m b" } ?: when {
    zdroj == Zdroj.ZPamati -> if (podiel >= CistyOd) "správne" else "nesprávne"
    podiel >= 1.0 -> "celé správne"
    pomoc && podiel >= ZlyPod -> "s pomocou"
    podiel >= ZlyPod -> "s chybou"
    pomoc -> "nevyšlo, s pomocou"
    else -> "${(podiel * 100).toInt()} %"
}
