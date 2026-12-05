package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.Frac
import kotlin.random.Random

/*
 * BI-DML, Relácie (kapitola 7): vlastnosti malej relácie, ktoré uzávery sú ekvivalencia alebo čiastočné usporiadanie,
 * triedy ekvivalencie, Hasseho diagram a význačné prvky čiastočného usporiadania. Only practice: no lessons; the cards
 * (files/cards/dml-7.json) hold the definitions. Owned by one author: everything of this topic lives in this file, every
 * id starts with "dml-rel-". Registered in data/Dml.kt (DmlTopics). Rules: docs/CONTENT.md.
 *
 * Shapes and sizes as the sources draw them (the regular terms; the retakes apart): the rozstřel of the exam asks which
 * of four relations derived from a relation of one to three pairs on three or four elements are an equivalence
 * (4. 1. 2022, 11. 1. 2023) or a partial order (29. 1. 2026), and which properties a relation of a few pairs on
 * {a,b,c} has (4. 1. 2022); the tests of 2021 ask the properties, the classes, and the Hasse diagram and the least,
 * greatest, minimal and maximal elements of a partial order given as (Δ_X ∪ pairs)^+ (3. 12. 2021, 29. 11. 2021), as
 * Cvičení 7.9 and 7.22 do. Everything asked is computed here from the pairs; nothing is typed by hand.
 */
val DmlRelations = Topic(
    id = "dml-rel",
    generators = mapOf(
        "dml-rel-uzavery" to ::closuresExercise,
        "dml-rel-vlastnosti" to ::propertiesExercise,
        "dml-rel-ekvivalencia" to ::equivalenceExercise,
        "dml-rel-usporiadanie" to ::orderExercise,
    ),
    templates = listOf(
        TemplateInfo("dml-rel-uzavery", "Ktoré uzávery sú ekvivalencia či usporiadanie?", "Rozstřel 2022, 2023 a 2026"),
        TemplateInfo("dml-rel-vlastnosti", "Vlastnosti relácie", "(RE) až (IR) malej relácie; rozstřel 4. 1. 2022, Cvičení 7.1"),
        TemplateInfo("dml-rel-ekvivalencia", "Ekvivalencia a jej triedy", "Rozklad \$X/R\$ a trieda prvku; Cvičení 7.9, test 3. 12. 2021"),
        TemplateInfo("dml-rel-usporiadanie", "Hasseho diagram a význačné prvky", "Pokrytie, minimá, maximá, najmenší a najväčší; Cvičení 7.22, test 29. 11. 2021"),
    ),
)

private fun mm(s: String) = m(s)

/* ---- relations on {0, …, n-1}, shown as a, b, c, … ------------------------------------------------------------- */

typealias PairRel = Set<Pair<Int, Int>>

internal val RelNames = listOf("a", "b", "c", "d", "e", "f")

internal fun rInv(r: PairRel): PairRel = r.map { it.second to it.first }.toSet()
internal fun rDiag(n: Int): PairRel = (0 until n).map { it to it }.toSet()
/** r∘s: first s, then r (Definice 7.7). */
internal fun rComp(r: PairRel, s: PairRel): PairRel = s.flatMap { (x, y) -> r.filter { it.first == y }.map { x to it.second } }.toSet()
internal fun rPlus(r: PairRel): PairRel { var c = r; while (true) { val m = c + rComp(r, c); if (m.size == c.size) return c; c = m } }
internal fun rStar(r: PairRel, n: Int): PairRel = rPlus(r) + rDiag(n)

internal fun isRe(r: PairRel, n: Int) = (0 until n).all { (it to it) in r }
internal fun isSy(r: PairRel) = r.all { (x, y) -> (y to x) in r }
internal fun isTr(r: PairRel) = rComp(r, r).all { it in r }
internal fun isAn(r: PairRel) = r.all { (x, y) -> x == y || (y to x) !in r }
internal fun isAs(r: PairRel) = r.none { (x, y) -> (y to x) in r }
internal fun isIr(r: PairRel) = r.none { (x, y) -> x == y }
internal fun isEquivalence(r: PairRel, n: Int) = isRe(r, n) && isSy(r) && isTr(r)
internal fun isOrder(r: PairRel, n: Int) = isRe(r, n) && isAn(r) && isTr(r)

private fun pairTex(p: Pair<Int, Int>, names: List<String>) = "(${names[p.first]},${names[p.second]})"

/** "\{(a,b),(b,c)\}" in the lexicographic order, a break every [per] pairs; ∅ when empty. */
internal fun relTex(r: PairRel, names: List<String> = RelNames, per: Int = 4): String =
    if (r.isEmpty()) "\\emptyset" else "\\{" + r.sortedWith(compareBy({ it.first }, { it.second })).chunked(per).joinToString(",\\softbreak[2]") { ch -> ch.joinToString(",") { pairTex(it, names) } } + "\\}"

private fun elemsTex(xs: Iterable<Int>, names: List<String>) = "\\{" + xs.sorted().joinToString(",") { names[it] } + "\\}"

/** The first reason a relation lacks a property, or null when it has it. */
private fun noRe(r: PairRel, n: Int, names: List<String>) = (0 until n).firstOrNull { (it to it) !in r }?.let { "chýba §(${names[it]},${names[it]})§" }
private fun noSy(r: PairRel, names: List<String>) = r.sortedWith(compareBy({ it.first }, { it.second })).firstOrNull { (x, y) -> (y to x) !in r }?.let { (x, y) -> "§${pairTex(x to y, names)}§ v nej je, ale §${pairTex(y to x, names)}§ nie" }
private fun noTr(r: PairRel, names: List<String>): String? {
    for ((x, y) in r.sortedWith(compareBy({ it.first }, { it.second }))) for ((y2, z) in r.sortedWith(compareBy({ it.first }, { it.second }))) {
        if (y2 == y && (x to z) !in r) return "§${pairTex(x to y, names)}§ a §${pairTex(y to z, names)}§ v nej sú, ale §${pairTex(x to z, names)}§ nie"
    }
    return null
}
private fun noAn(r: PairRel, names: List<String>) = r.sortedWith(compareBy({ it.first }, { it.second })).firstOrNull { (x, y) -> x != y && (y to x) in r }?.let { (x, y) -> "§${pairTex(x to y, names)}§ aj §${pairTex(y to x, names)}§ v nej sú, hoci §${names[x]}\\neq ${names[y]}§" }
private fun noAs(r: PairRel, names: List<String>) = r.sortedWith(compareBy({ it.first }, { it.second })).firstOrNull { (x, y) -> (y to x) in r }?.let { (x, y) -> if (x == y) "§${pairTex(x to x, names)}§ v nej je" else "§${pairTex(x to y, names)}§ aj §${pairTex(y to x, names)}§ v nej sú" }
private fun noIr(r: PairRel, names: List<String>) = r.sortedWith(compareBy({ it.first }, { it.second })).firstOrNull { (x, y) -> x == y }?.let { (x, _) -> "§${pairTex(x to x, names)}§ v nej je" }

/* ---- 1. Which of four relations derived from R are an equivalence (a partial order)? ------------------------------ */

/** A relation derived from R as the rozstřel writes it. */
private class Derived(val tex: String, val of: (PairRel, Int) -> PairRel)

private val DerivedPool = listOf(
    Derived("R^+") { r, _ -> rPlus(r) },
    Derived("R^*") { r, n -> rStar(r, n) },
    Derived("R\\cup\\Delta_X") { r, n -> r + rDiag(n) },
    Derived("R\\cap R^{-1}") { r, _ -> r.intersect(rInv(r)) },
    Derived("(R\\setminus R^{-1})^+") { r, _ -> rPlus(r - rInv(r)) },
    Derived("R\\cup R^{-1}\\cup\\Delta_X") { r, n -> r + rInv(r) + rDiag(n) },
    Derived("(R\\cup R^{-1})^+") { r, _ -> rPlus(r + rInv(r)) },
    Derived("(R\\cup R^{-1})^*") { r, n -> rStar(r + rInv(r), n) },
    Derived("R^{-1}\\cup\\Delta_X") { r, n -> rInv(r) + rDiag(n) },
    Derived("(R^{-1})^*") { r, n -> rStar(rInv(r), n) },
)

val ClosuresPostup = postup(
    "Vypočítaj relácie" to "Pre každú zo štyroch relácií vypíš jej dvojice. V §S^+§ je §(x,y)§, ak v §S§ vedie z §x§ do §y§ cesta dĺžky aspoň 1; §S^*§ má navyše diagonálu.",
    "Over vlastnosti" to "Ekvivalencia: (RE), (SY), (TR). Čiastočné usporiadanie: (RE), (AN), (TR). Ak jedna z nich neplatí, odpoveď je nie.",
)

/** The rozstřel's question: [order] false asks for equivalences, true for partial orders. */
class ClosuresTask(val n: Int, val r: PairRel, val order: Boolean, val options: List<Int>) {
    val rels: List<PairRel> = options.map { DerivedPool[it].of(r, n) }
    val good: Set<Int> = rels.indices.filter { if (order) isOrder(rels[it], n) else isEquivalence(rels[it], n) }.toSet()
    /** Why relation [k] is or is not what is asked. */
    fun reason(k: Int): String {
        val s = rels[k]; val names = RelNames
        val what = if (order) "čiastočné usporiadanie" else "ekvivalencia"
        val miss = noRe(s, n, names)?.let { "nie je reflexívna, $it" }
            ?: (if (order) noAn(s, names)?.let { "nie je antisymetrická, $it" } else noSy(s, names)?.let { "nie je symetrická, $it" })
            ?: noTr(s, names)?.let { "nie je tranzitívna, $it" }
        val name = "§${DerivedPool[options[k]].tex}§"
        return if (miss == null) "$name je $what: je reflexívna, ${if (order) "antisymetrická" else "symetrická"} aj tranzitívna."
        else "$name nie je $what: $miss."
    }
}

fun closuresTask(rnd: Random): ClosuresTask {
    while (true) {
        val n = rnd.pick(3, 4)
        val k = if (n == 3) rnd.pick(1, 2) else rnd.pick(2, 3)
        val all = (0 until n).flatMap { x -> (0 until n).filter { it != x }.map { x to it } }.shuffled(rnd)
        val r = LinkedHashSet<Pair<Int, Int>>()
        for (p in all) if (r.size < k && (p.second to p.first) !in r) r += p
        val order = rnd.nextBoolean()
        val options = DerivedPool.indices.shuffled(rnd).take(4)
        val t = ClosuresTask(n, r, order, options)
        // four different relations, not all of them what is asked (in the rozstřel of 4. 1. 2022 none was)
        if (t.rels.toSet().size == 4 && t.good.size < 4) return t
    }
}

fun closuresExercise(rnd: Random): Exercise = closuresExercise(closuresTask(rnd))

fun closuresExercise(t: ClosuresTask): Exercise {
    val x = elemsTex(0 until t.n, RelNames)
    val what = if (t.order) "čiastočné usporiadania" else "ekvivalencie"
    val opts = t.options.map { mm("§${DerivedPool[it].tex}§") }
    return Exercise(
        "dml-rel-uzavery", "Uzávery relácie", "Definice 7.9, 7.11 a 7.16",
        mm("Relácia §R=${relTex(t.r)}§ je na množine §X=$x§."),
        parts = listOf { _ ->
            Part(mm("Ktoré z týchto relácií sú $what na §X§?"), Answer.Pick(opts, 0..4, { it == t.good }, { s ->
                val wrong = opts.indices.firstOrNull { (it in s) != (it in t.good) }
                if (wrong == null) mm("Správne. " + t.reason(t.good.firstOrNull() ?: 0)) else mm(t.reason(wrong))
            }))
        },
        postup = ClosuresPostup,
        solution = {
            val (compute, check) = ClosuresPostup
            ClosuresPostup.solve {
                compute(mm("Dvojice každej relácie; pri uzávere najprv relácia, na ktorú sa vzťahuje, potom cesty v nej."),
                    t.options.indices.map { Formula("${DerivedPool[t.options[it]].tex}=${relTex(t.rels[it])}") })
                for (k in t.options.indices) check(mm(t.reason(k)))
            }
        },
        hint = mm(if (t.order) "Čiastočné usporiadanie je reflexívne, antisymetrické a tranzitívne. Hľadaj pri každej relácii chýbajúcu slučku, dvojice §(x,y),(y,x)§ s §x\\neq y§ alebo dvojice §(x,y),(y,z)§ bez §(x,z)§." else "Ekvivalencia je reflexívna, symetrická a tranzitívna. Hľadaj pri každej relácii chýbajúcu slučku, dvojicu bez opačnej alebo dvojice §(x,y),(y,z)§ bez §(x,z)§."),
    )
}

/* ---- 2. Which of (RE) to (IR) does a small relation have? ---------------------------------------------------------- */

private val PropNames = listOf("(RE) reflexívna", "(SY) symetrická", "(TR) tranzitívna", "(AN) antisymetrická", "(AS) asymetrická", "(IR) ireflexívna")

val PropertiesPostup = postup(
    "Slučky" to "(RE): slučka pri každom prvku. (IR): žiadna slučka.",
    "Opačné dvojice" to "(SY): ku každej dvojici aj opačná. (AN): oboma smermi len slučky. (AS): žiadna dvojica oboma smermi, ani slučka.",
    "Cesty dĺžky 2" to "(TR): z §xRy§ a §yRz§ musí byť §xRz§; prejdi všetky nadväzujúce dvojice.",
)

class PropertiesTask(val n: Int, val r: PairRel) {
    val holds: Set<Int> = listOf(isRe(r, n), isSy(r), isTr(r), isAn(r), isAs(r), isIr(r)).withIndex().filter { it.value }.map { it.index }.toSet()
    fun reason(k: Int): String {
        val names = RelNames
        val why = when (k) { 0 -> noRe(r, n, names); 1 -> noSy(r, names); 2 -> noTr(r, names); 3 -> noAn(r, names); 4 -> noAs(r, names); else -> noIr(r, names) }
        val adj = PropNames[k].substringAfter(' ')
        val tag = PropNames[k].substringBefore(' ')
        return if (why == null) "§R§ je $adj $tag: " + when (k) {
            0 -> "slučku má každý prvok §X§."
            1 -> "ku každej dvojici je v §R§ aj opačná."
            2 -> "ku každým dvom nadväzujúcim dvojiciam §(x,y),(y,z)§ je v §R§ aj §(x,z)§."
            3 -> "žiadne dva rôzne prvky nie sú v relácii oboma smermi."
            4 -> "žiadna dvojica v nej nie je oboma smermi, ani slučka."
            else -> "nemá žiadnu slučku."
        } else "§R§ nie je $adj $tag: $why."
    }
}

fun propertiesTask(rnd: Random): PropertiesTask {
    val n = rnd.pick(3, 4)
    val pairs = (0 until n).flatMap { x -> (0 until n).map { x to it } }
    fun dag(): PairRel { val p = (0 until n).shuffled(rnd); return (0 until n).flatMap { i -> (i + 1 until n).map { p[i] to p[it] } }.filter { rnd.nextInt(3) == 0 }.toSet() }
    while (true) {
        val r: PairRel = when (rnd.nextInt(6)) {
            0 -> pairs.filter { rnd.nextInt(3) == 0 }.toSet()
            1 -> rDiag(n) + pairs.filter { rnd.nextInt(4) == 0 }
            2 -> pairs.filter { it.first != it.second && rnd.nextInt(4) == 0 }.let { it.toSet() + rInv(it.toSet()) }
            3 -> rStar(dag(), n)
            4 -> rPlus(dag())
            else -> { val c = IntArray(n) { rnd.nextInt(2) }; pairs.filter { c[it.first] == c[it.second] }.toSet() - (if (rnd.nextBoolean()) setOf(pairs.filter { it.first != it.second }.random(rnd)) else emptySet()) }
        }
        // a relation of a few pairs, as in the rozstřel: not empty, not all of X×X, at most eight pairs to read
        if (r.isNotEmpty() && r.size < n * n && r.size <= 8) return PropertiesTask(n, r)
    }
}

fun propertiesExercise(rnd: Random): Exercise = propertiesExercise(propertiesTask(rnd))

fun propertiesExercise(t: PropertiesTask): Exercise {
    val x = elemsTex(0 until t.n, RelNames)
    val opts = PropNames.map { mm(it) }
    return Exercise(
        "dml-rel-vlastnosti", "Vlastnosti relácie", "Definice 7.10",
        mm("Relácia §R=${relTex(t.r)}§ je na množine §X=$x§."),
        parts = listOf { _ ->
            Part(mm("Ktoré z vlastností (RE) až (IR) má §R§?"), Answer.Pick(opts, 0..6, { it == t.holds }, { s ->
                val wrong = opts.indices.firstOrNull { (it in s) != (it in t.holds) }
                mm(if (wrong == null) "Správne, presne tieto." else t.reason(wrong))
            }))
        },
        postup = PropertiesPostup,
        solution = {
            val (loops, back, paths) = PropertiesPostup
            PropertiesPostup.solve {
                loops(mm(t.reason(0) + " " + t.reason(5)))
                back(mm(t.reason(1) + " " + t.reason(3) + " " + t.reason(4)))
                paths(mm(t.reason(2)), Formula("R^2=${relTex(rComp(t.r, t.r))}"))
            }
        },
        hint = mm("Pri každej vlastnosti hľadaj jednu dvojicu, ktorá ju porušuje. Keď ju nenájdeš, vlastnosť platí."),
    )
}

/* ---- 3. Is R an equivalence? Its classes ----------------------------------------------------------------------------- */

// one postup for both branches: a second one for "not an equivalence" would tell the answer before the first part
val EquivalencePostup = postup(
    "Ekvivalencia?" to "Over (RE), (SY) a (TR); ak jedna z nich neplatí, §R§ nie je ekvivalencia.",
    "Triedy alebo chýbajúce vlastnosti" to "Ekvivalencia: triedu §[a]_R§ tvoria všetky prvky v relácii s §a§; pokračuj prvkom mimo nájdených tried. Inak vymenuj, ktoré z (RE), (SY), (TR) chýbajú.",
)

class EquivalenceTask(val n: Int, val r: PairRel, val a: Int) {
    val names = (1..n).map { "$it" }
    val equiv = isEquivalence(r, n)
    val classes: List<Set<Int>> = (0 until n).map { y -> r.filter { it.second == y }.map { it.first }.toSet() }.distinct()
    val classOfA: Set<Int> = r.filter { it.second == a }.map { it.first }.toSet()
    val fails: Set<Int> = listOf(!isRe(r, n), !isSy(r), !isTr(r)).withIndex().filter { it.value }.map { it.index }.toSet()
    fun failReason(k: Int) = when (k) { 0 -> noRe(r, n, names); 1 -> noSy(r, names); else -> noTr(r, names) }
}

fun equivalenceTask(rnd: Random): EquivalenceTask {
    while (true) {
        val n = rnd.pick(4, 5)
        val blocks = rnd.pick(2, 3)
        val c = IntArray(n) { it % blocks }.also { arr -> arr.shuffle(rnd) }
        val e: PairRel = (0 until n).flatMap { x -> (0 until n).filter { c[it] == c[x] }.map { x to it } }.toSet()
        val off = (0 until n).flatMap { x -> (0 until n).filter { it != x }.map { x to it } }
        val r: PairRel = when (rnd.nextInt(5)) {
            0, 1 -> e
            2 -> e - (0 until n).random(rnd).let { it to it }
            3 -> e.filter { it.first != it.second }.takeIf { it.isNotEmpty() }?.let { e - it.random(rnd) } ?: continue
            else -> e + off.filter { it !in e }.random(rnd)
        }
        val a = (0 until n).random(rnd)
        return EquivalenceTask(n, r, a)
    }
}

fun equivalenceExercise(rnd: Random): Exercise = equivalenceExercise(equivalenceTask(rnd))

fun equivalenceExercise(t: EquivalenceTask): Exercise {
    val names = t.names
    val x = elemsTex(0 until t.n, names)
    val verdict = if (t.equiv) "§R§ je ekvivalencia: je reflexívna, symetrická aj tranzitívna."
        else "§R§ nie je ekvivalencia. " + t.fails.joinToString("; ") { k -> listOf("nie je reflexívna", "nie je symetrická", "nie je tranzitívna")[k].let { w -> if (k == t.fails.first()) w.replaceFirstChar { it.uppercase() } else w } + ", " + t.failReason(k) } + "."
    val parts = ArrayList<(List<Any>) -> Part>()
    parts += { _ -> Part(mm("Je §R§ ekvivalencia na §X§?"), Answer.Choice(listOf("Áno", "Nie"), if (t.equiv) 0 else 1, mm(verdict),
        mapOf((if (t.equiv) 1 else 0) to mm(if (t.equiv) "Skús nájsť chýbajúcu slučku, dvojicu bez opačnej alebo dvojice §(x,y),(y,z)§ bez §(x,z)§: nič také nie je. $verdict" else verdict))),
        hint = mm("Ekvivalencia je reflexívna, symetrická a tranzitívna. Hľadaj chýbajúcu slučku, dvojicu bez opačnej a dvojice §(x,y),(y,z)§ bez §(x,z)§."), aim = 0) }
    // the classes are only drawn for an equivalence: without a loop a "class" may be empty
    val classesTex = if (t.equiv) "X/R=\\{" + t.classes.sortedBy { it.min() }.joinToString(",") { elemsTex(it, names) } + "\\}" else ""
    if (t.equiv) {
        parts += { _ -> Part(mm("Koľko tried má faktorová množina §X/R§?"), Answer.Numbers(listOf("|X/R|"), null, listOf(Frac.of(t.classes.size.toLong())), mm("§$classesTex§"),
            diagnose = { g -> mm("Triedy sú §" + t.classes.sortedBy { it.min() }.joinToString(",\\ ") { elemsTex(it, names) } + "§: prvky v relácii navzájom tvoria jednu triedu.") }),
            hint = mm("Triedu prvku tvoria všetky prvky v relácii s ním. Začni od §1§, potom pokračuj prvkom, ktorý ešte nie je v žiadnej triede."), aim = 1) }
        val aTex = names[t.a]
        parts += { _ -> Part(mm("Ktoré prvky tvoria triedu §[$aTex]_R§?"), Answer.Pick(names.map { mm("§$it§") }, 1..t.n, { it == t.classOfA }, { s ->
            val miss = t.classOfA.firstOrNull { it !in s }; val extra = s.firstOrNull { it !in t.classOfA }
            mm(when {
                miss != null -> "§${names[miss]}§ do §[$aTex]_R§ patrí, lebo §(${names[miss]},$aTex)\\in R§."
                extra != null -> "§${names[extra]}§ do §[$aTex]_R§ nepatrí, lebo §(${names[extra]},$aTex)\\notin R§."
                else -> "Správne, §[$aTex]_R=${elemsTex(t.classOfA, names)}§."
            })
        }), hint = mm("§[$aTex]_R=\\{x\\in X\\mid xR$aTex\\}§: hľadaj dvojice §(x,$aTex)§ v §R§."), aim = 1) }
    } else {
        val opts = listOf("(RE) reflexívna", "(SY) symetrická", "(TR) tranzitívna").map(::mm)
        parts += { _ -> Part(mm("Ktoré z vlastností (RE), (SY), (TR) relácii §R§ chýbajú?"), Answer.Pick(opts, 1..3, { it == t.fails }, { s ->
            val wrong = (0..2).firstOrNull { (it in s) != (it in t.fails) }
            mm(when {
                wrong == null -> "Správne. $verdict"
                wrong in t.fails -> "Chýba ${listOf("(RE)", "(SY)", "(TR)")[wrong]}: ${t.failReason(wrong)}."
                else -> "§R§ má vlastnosť ${listOf("(RE)", "(SY)", "(TR)")[wrong]}, tá nechýba."
            })
        }), hint = mm("Pri každej z troch vlastností hľadaj jednu dvojicu, ktorá ju porušuje."), aim = 1) }
    }
    return Exercise(
        "dml-rel-ekvivalencia", "Ekvivalencia a triedy", "Definice 7.11, 7.12 a 7.14",
        mm("Relácia na množine §X=$x§ je §§R=${relTex(t.r, names)}.§§"),
        parts = parts,
        postup = EquivalencePostup,
        solution = {
            val (check, classes) = EquivalencePostup
            val tags = listOf("(RE)", "(SY)", "(TR)")
            EquivalencePostup.solve {
                check(mm(verdict))
                if (t.equiv) classes(mm("Triedu prvku tvoria všetky prvky v relácii s ním; triedy sú disjunktné a §X/R§ je rozklad §X§."),
                    Formula(classesTex), Formula("[${names[t.a]}]_R=${elemsTex(t.classOfA, names)}"))
                else classes(mm(if (t.fails.size == 1) "Chýba len ${tags[t.fails.single()]}." else "Chýbajú " + t.fails.sorted().map { tags[it] }.let { l -> l.dropLast(1).joinToString(", ") + " a " + l.last() } + "."))
            }
        },
        hint = mm("Ekvivalencia je reflexívna, symetrická a tranzitívna; jej triedy tvoria rozklad §X§."),
    )
}

/* ---- 4. A partial order (Δ_X ∪ G)^+: the covering relation, minimal, maximal, least, greatest ------------------- */

val OrderPostup = postup(
    "Relácia pokrytia" to "Z ostrého usporiadania §\\prec§ odober dvojice §(x,z)§, pre ktoré existuje §y§ s §x\\prec y\\prec z§: §\\prec_r=\\prec\\setminus\\prec^2§. To sú hrany Hasseho diagramu.",
    "Minimálne a maximálne" to "Minimálny §a§: neexistuje §x§ s §x\\prec a§. Maximálny §b§: neexistuje §x§ s §b\\prec x§.",
    "Najmenší a najväčší" to "Najmenší §a§: §a\\preceq x§ pre každé §x\\in X§; najväčší §b§: §x\\preceq b§ pre každé §x\\in X§. Nemusia existovať.",
)

class OrderTask(val n: Int, val gen: PairRel) {
    val order: PairRel = rStar(gen, n)
    val strict: PairRel = order.filter { it.first != it.second }.toSet()
    val cover: PairRel = strict - rComp(strict, strict)
    val minimal: Set<Int> = (0 until n).filter { y -> strict.none { it.second == y } }.toSet()
    val maximal: Set<Int> = (0 until n).filter { y -> strict.none { it.first == y } }.toSet()
    val least: Int? = (0 until n).firstOrNull { a -> (0 until n).all { (a to it) in order } }
    val greatest: Int? = (0 until n).firstOrNull { b -> (0 until n).all { (it to b) in order } }
}

fun orderTask(rnd: Random): OrderTask {
    while (true) {
        val n = rnd.pick(5, 6)
        val p = (0 until n).shuffled(rnd)
        val forward = (0 until n).flatMap { i -> (i + 1 until n).map { p[i] to p[it] } }.shuffled(rnd)
        val gen = forward.take(rnd.pick(n - 1, n + 1)).toSet()
        val t = OrderTask(n, gen)
        // something to take away for the covering relation, at most ten pairs to pick from
        if (t.cover.size < t.strict.size && t.strict.size <= 10) return t
    }
}

fun orderExercise(rnd: Random): Exercise = orderExercise(orderTask(rnd))

fun orderExercise(t: OrderTask): Exercise {
    val names = RelNames
    val x = elemsTex(0 until t.n, names)
    val strictList = t.strict.sortedWith(compareBy({ it.first }, { it.second }))
    val pairOpts = strictList.map { mm("§${pairTex(it, names)}§") }
    val goodCover = strictList.indices.filter { strictList[it] in t.cover }.toSet()
    fun between(p: Pair<Int, Int>) = (0 until t.n).firstOrNull { y -> (p.first to y) in t.strict && (y to p.second) in t.strict }
    val elems = names.take(t.n).map { mm("§$it§") }
    fun elemWhy(want: Set<Int>, what: String, reason: (Int) -> String): (Set<Int>) -> String = { s ->
        val miss = want.firstOrNull { it !in s }; val extra = s.firstOrNull { it !in want }
        mm(when { miss != null -> "§${names[miss]}§ je $what: ${reason(miss)}"; extra != null -> "§${names[extra]}§ nie je $what: ${reason(extra)}"; else -> "Správne, presne tieto." })
    }
    fun below(y: Int) = t.strict.filter { it.second == y }.map { it.first }.sorted()
    fun above(y: Int) = t.strict.filter { it.first == y }.map { it.second }.sorted()
    val minWhy: (Int) -> String = { y -> below(y).firstOrNull()?.let { "§${names[it]}\\prec ${names[y]}§." } ?: "žiadny prvok nie je pod ním." }
    val maxWhy: (Int) -> String = { y -> above(y).firstOrNull()?.let { "§${names[y]}\\prec ${names[it]}§." } ?: "žiadny prvok nie je nad ním." }
    val none = "neexistuje"
    val leastIdx = t.least ?: t.n
    val greatestIdx = t.greatest ?: t.n
    // "§a§, §b§ a §c§"
    fun list(xs: Set<Int>) = xs.sorted().map { "§${names[it]}§" }.let { l -> if (l.size == 1) l[0] else l.dropLast(1).joinToString(", ") + " a " + l.last() }
    val leastWhy = t.least?.let { "§${names[it]}§ je najmenší: §${names[it]}\\preceq x§ pre každé §x\\in X§." }
        ?: "Najmenší prvok neexistuje: minimálne sú ${list(t.minimal)} a dva rôzne minimálne prvky nie sú porovnateľné."
    val greatestWhy = t.greatest?.let { "§${names[it]}§ je najväčší: §x\\preceq ${names[it]}§ pre každé §x\\in X§." }
        ?: "Najväčší prvok neexistuje: maximálne sú ${list(t.maximal)} a dva rôzne maximálne prvky nie sú porovnateľné."
    val coverTex = relTex(t.cover)
    return Exercise(
        "dml-rel-usporiadanie", "Hasseho diagram a význačné prvky", "Definice 7.18, 7.19 a 7.20",
        mm("Na množine §X=$x§ je čiastočné usporiadanie §R=(\\Delta_X\\cup G)^+§, kde §§G=${relTex(t.gen)}.§§"),
        parts = listOf(
            { _ -> Part(mm("Ktoré dvojice ostrého usporiadania §\\prec\\,=R\\setminus\\Delta_X§ tvoria reláciu pokrytia, teda hrany Hasseho diagramu?"),
                Answer.Pick(pairOpts, 1..pairOpts.size, { it == goodCover }, { s ->
                    val wrong = strictList.indices.firstOrNull { (it in s) != (it in goodCover) }
                    mm(when {
                        wrong == null -> "Správne, §\\prec_r=$coverTex§."
                        wrong in goodCover -> "§${pairTex(strictList[wrong], names)}§ do pokrytia patrí: medzi §${names[strictList[wrong].first]}§ a §${names[strictList[wrong].second]}§ nie je žiadny ďalší prvok."
                        else -> between(strictList[wrong])!!.let { y -> "§${pairTex(strictList[wrong], names)}§ do pokrytia nepatrí: §${names[strictList[wrong].first]}\\prec ${names[y]}\\prec ${names[strictList[wrong].second]}§, teda je v §\\prec^2§." }
                    })
                }), hint = mm("Dvojica §(x,z)§ do pokrytia nepatrí, ak existuje §y§ s §x\\prec y\\prec z§."), aim = 0) },
            { _ -> Part(mm("Ktoré prvky sú minimálne?"), Answer.Pick(elems, 1..t.n, { it == t.minimal }, elemWhy(t.minimal, "minimálny", minWhy)),
                hint = mm("Prvok §a§ je minimálny, ak neexistuje §x\\in X§ s §x\\prec a§. V Hasseho diagrame z neho nevedie žiadna hrana nadol."), aim = 1) },
            { _ -> Part(mm("Ktoré prvky sú maximálne?"), Answer.Pick(elems, 1..t.n, { it == t.maximal }, elemWhy(t.maximal, "maximálny", maxWhy)),
                hint = mm("Prvok §b§ je maximálny, ak neexistuje §x\\in X§ s §b\\prec x§. V Hasseho diagrame z neho nevedie žiadna hrana nahor."), aim = 1) },
            { _ -> Part(mm("Ktorý prvok je najmenší?"), Answer.Choice(elems + none, leastIdx, mm(leastWhy),
                (0..t.n).filter { it != leastIdx }.associateWith { k -> mm(if (k == t.n) leastWhy else "§${names[k]}§ nie je pod všetkými prvkami. $leastWhy") }),
                hint = mm("Prvok §a§ je najmenší, ak §a\\preceq x§ pre každé §x\\in X§. Ak je minimálnych prvkov viac, najmenší neexistuje."), aim = 2) },
            { _ -> Part(mm("Ktorý prvok je najväčší?"), Answer.Choice(elems + none, greatestIdx, mm(greatestWhy),
                (0..t.n).filter { it != greatestIdx }.associateWith { k -> mm(if (k == t.n) greatestWhy else "§${names[k]}§ nie je nad všetkými prvkami. $greatestWhy") }),
                hint = mm("Prvok §b§ je najväčší, ak §x\\preceq b§ pre každé §x\\in X§. Ak je maximálnych prvkov viac, najväčší neexistuje."), aim = 2) },
        ),
        postup = OrderPostup,
        solution = {
            val (cover, minmax, extremes) = OrderPostup
            OrderPostup.solve {
                cover(mm("Ostré usporiadanie §\\prec§ dostanem z §R§ odobratím diagonály §\\Delta_X§ (Definícia 7.17). Z neho odoberiem §\\prec^2§ (Definícia 7.18)."),
                    Formula("\\prec\\,=${relTex(t.strict)}"), Formula("\\prec_r\\,=$coverTex"))
                minmax(mm("Minimálny prvok nemá pod sebou žiadny prvok, maximálny nad sebou žiadny (Definícia 7.20)."),
                    Formula("\\min(X)=${elemsTex(t.minimal, names)}"), Formula("\\max(X)=${elemsTex(t.maximal, names)}"))
                extremes(mm("$leastWhy $greatestWhy"))
            }
        },
        hint = mm("Hasseho diagram kreslí reláciu pokrytia: pre §x\\prec_r z§ spája hrana §x§ dole so §z§ hore."),
    )
}
