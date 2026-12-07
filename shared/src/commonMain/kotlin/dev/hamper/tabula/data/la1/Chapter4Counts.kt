package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.*
import dev.hamper.tabula.compat.*
import kotlin.random.Random

/*
 * Counting over Z_p in kapitola 4, only in the shapes the regular exams asked (Chapter4CountsTest pins them):
 * how many parametric descriptions a variety has (14. 1. 2026, Jarník and Kurzweil, 3F: a line in Z_3^4 or Z_5^4;
 * 22. 1. 2024, 2C: the solution set of a system in HST over Z_5), how many non-parametric descriptions with the fewest
 * equations (19. 1. 2026, 2D: four points in Z_5^6), how many single equations a plane satisfies (4. 1. 2024, Dirichlet
 * and Abel, 2C: a plane in Z_5^5 or Z_3^5), how many varieties contain three points (14. 1. 2026, Eukleides, 2E: Z_5^4),
 * and for how many right-hand sides a system is solvable (19. 12. 2024, 2E: A in Z_7^{5,6} with h(A) = 4; 2. 2. 2026,
 * 2B: the system of part A, right-hand sides with a zero last component). What counts as different is said in every
 * question as the textbook defines it: a basis is an ordered tuple (Definice 2.44), a parametric description a point of
 * the variety and a basis of its direction space (Poznámka 4.31), a system its matrix (A | b).
 */

/** p^k as a number. */
private fun pk(p: Int, k: Int): Long = pow(p, k)

/** Ordered bases of a k-dimensional space over Z_p: (p^k − 1)(p^k − p)…(p^k − p^{k−1}). */
internal fun orderedBases(p: Int, k: Int): Long = (0 until k).fold(1L) { acc, i -> acc * (pk(p, k) - pk(p, i)) }

/** "(25-1)(25-5)": the factors of [orderedBases] as written. */
private fun basesTex(p: Int, k: Int): String = if (k == 0) "1" else (0 until k).joinToString("") { i -> "(${pk(p, k)}-${pk(p, i)})" }

/** Subspaces of dimension [d] in Z_p^[n] (Gaussian binomial), exact. */
internal fun subspaces(p: Int, n: Int, d: Int): Long = FiniteSpace(p, n).subspaceCount(d).toLong()

private fun Field.Zp.diff(a: Vec, b: Vec): Vec = a.indices.map { sub(a[it], b[it]) }

/** The dimension of the smallest variety through [pts]: the rank of the differences from the first point. */
internal fun Field.Zp.affineDim(pts: List<Vec>): Int = if (pts.size < 2) 0 else rank(pts.drop(1).map { diff(it, pts[0]) })

private fun names(k: Int, v: String) = (1..k).joinToString(",") { "\\mathbf{$v}_{$it}" }
private fun ptNames(k: Int) = listOf("x", "y", "z", "u").take(k)
private fun ptsTex(pts: List<Vec>) = pts.indices.joinToString(",\\ ") { "\\mathbf{${ptNames(pts.size)[it]}}=${pts[it].tex()}" }
private fun fewEquations(k: Int) = when (k) { 1 -> "rovnica"; in 2..4 -> "rovnice"; else -> "rovníc" }

/* ---- what is drawn ---------------------------------------------------------------------------------------------- */

internal enum class PoctyKind { PARAM_LINE, PARAM_SYSTEM, NONPARAM, EQUATIONS, VARIETIES, RHS_ABSTRACT, RHS_SYSTEM }

/**
 * One count: [f] the field, [n] the space Z_p^n, [pts] the given points (empty when a system or an abstract matrix is
 * given), [hst] the system of 22. 1. 2024 or 2. 2. 2026, [m] × [n] and [h] the abstract matrix of 19. 12. 2024.
 */
internal class PoctyCase(val kind: PoctyKind, val f: Field.Zp, val n: Int, val pts: List<Vec> = emptyList(), val hst: Hst? = null, val m: Int = 0, val h: Int = 0) {
    val p get() = f.p
    /** The dimension of the variety the count is about. */
    val k: Int get() = when (kind) {
        PoctyKind.PARAM_SYSTEM -> n - hst!!.s.rankA
        PoctyKind.RHS_ABSTRACT, PoctyKind.RHS_SYSTEM -> 0
        else -> f.affineDim(pts)
    }
}

/** [count] points of Z_p^[n] with entries 0..p−1 whose smallest variety has dimension [dim], the first not θ. */
private fun Random.pointsOfDim(f: Field.Zp, n: Int, count: Int, dim: Int): List<Vec> {
    while (true) {
        val pts = List(count) { f.vec(List(n) { pick(0, f.p - 1) }) }
        if (pts.toSet().size < count || pts.any { it.isZero() }) continue
        if (f.affineDim(pts) != dim) continue
        return pts
    }
}

internal fun Random.poctyCase(kind: PoctyKind = listOf(
    PoctyKind.PARAM_LINE, PoctyKind.PARAM_LINE, PoctyKind.PARAM_SYSTEM, PoctyKind.NONPARAM, PoctyKind.EQUATIONS,
    PoctyKind.EQUATIONS, PoctyKind.VARIETIES, PoctyKind.RHS_ABSTRACT, PoctyKind.RHS_SYSTEM,
).random(this)): PoctyCase = when (kind) {
    // 14. 1. 2026 Jarník (Z_3^4) and Kurzweil (Z_5^4): the line through two points
    PoctyKind.PARAM_LINE -> { val f = Field.Zp(listOf(3, 5).random(this)); PoctyCase(kind, f, 4, pointsOfDim(f, 4, 2, 1)) }
    // 22. 1. 2024: the solution set of a solvable system in HST over Z_5 (there 4 × 7, dimension 3)
    PoctyKind.PARAM_SYSTEM -> { var h: Hst; do { h = hstSystem() } while (h.s.particular == null); PoctyCase(kind, h.f as Field.Zp, h.a.n, hst = h) }
    // 19. 1. 2026: four points of Z_5^6 whose smallest variety has dimension 3
    PoctyKind.NONPARAM -> PoctyCase(kind, Field.Zp(5), 6, pointsOfDim(Field.Zp(5), 6, 4, 3))
    // 4. 1. 2024 Dirichlet (Z_5^5) and Abel (Z_3^5): the plane through three points
    PoctyKind.EQUATIONS -> { val f = Field.Zp(listOf(3, 5).random(this)); PoctyCase(kind, f, 5, pointsOfDim(f, 5, 3, 2)) }
    // 14. 1. 2026 Eukleides: three points of Z_5^4 in a plane
    PoctyKind.VARIETIES -> PoctyCase(kind, Field.Zp(5), 4, pointsOfDim(Field.Zp(5), 4, 3, 2))
    // 19. 12. 2024: A in Z_7^{5,6} with h(A) = 4; the field and sizes of the exam's systems (Z_5, Z_7, at most 5 × 7)
    PoctyKind.RHS_ABSTRACT -> { val m = pick(4, 5); PoctyCase(kind, Field.Zp(listOf(5, 7).random(this)), pick(5, 7), m = m, h = pick(2, m - 1)) }
    // 2. 2. 2026: the system of part A in HST over Z_5, right-hand sides with a zero last component
    PoctyKind.RHS_SYSTEM -> { val h = hstSystem(); PoctyCase(kind, h.f as Field.Zp, h.a.n, hst = h, m = h.a.m, h = h.s.rankA) }
}

/* ---- the answers ------------------------------------------------------------------------------------------------- */

/** Every parametric description a + ⟨u_1, …, u_k⟩ of a k-dimensional variety: a point of it times an ordered basis. */
internal fun parametricCount(p: Int, k: Int): Long = pk(p, k) * orderedBases(p, k)

/** Systems (A | b) with the fewest equations, n − k, whose solutions are a k-dimensional variety of Z_p^n. */
internal fun nonparametricCount(p: Int, n: Int, k: Int): Long = orderedBases(p, n - k)

/** Single equations a·x = c with a ≠ θ that every point of a k-dimensional variety of Z_p^n satisfies. */
internal fun equationCount(p: Int, n: Int, k: Int): Long = pk(p, n - k) - 1

/** Varieties of Z_p^n of dimension [j] that contain a fixed variety of dimension [d]. */
internal fun varietiesOfDim(p: Int, n: Int, d: Int, j: Int): Long = subspaces(p, n - d, j - d)

/** All varieties of Z_p^n containing a fixed variety of dimension [d]. */
internal fun varietiesContaining(p: Int, n: Int, d: Int): Long = (d..n).sumOf { varietiesOfDim(p, n, d, it) }

/** Right-hand sides b of Z_p^m with a zero last component for which the system in HST with matrix [a] is solvable. */
internal fun rhsWithZeroLast(f: Field.Zp, a: Mat): Long {
    // the image of A is the span of its columns (b is a combination of the columns exactly when Ax = b has a solution)
    val cols = (0 until a.n).map { j -> a.rows.map { it[j] } }
    // the image lies in the hyperplane b_m = 0 when every column ends in 0, otherwise it meets it in dimension h(A) − 1
    val h = f.rank(cols)
    val inside = if (cols.all { it[a.m - 1].isZero }) h else h - 1
    return pk(f.p, inside)
}

/* ---- the methods ------------------------------------------------------------------------------------------------ */

val ParamCountPostup = postup(
    "Dimenzia variety" to "Dimenzia je dimenzia zamerania: hodnosť rozdielov bodov, alebo §n-h(\\mathbf{A})§ pri sústave.",
    "Body variety" to "Za posunutie môžeš vziať ktorýkoľvek bod variety (Věta 4.18); varieta dimenzie §k§ má §p^k§ bodov.",
    "Bázy zamerania" to "Báza je usporiadaná: prvý vektor nenulový, každý ďalší mimo obalu predošlých.",
    "Záver" to "Parametrické vyjadrenie je bod a báza zamerania (Poznámka 4.31): počty vynásob.",
)

val NonparamCountPostup = postup(
    "Dimenzia variety" to "Dimenzia je hodnosť rozdielov bodov, rozdiely od jedného bodu.",
    "Najmenej rovníc" to "Pre sústavu s množinou riešení §W§ je §h(\\mathbf{A})=n-\\dim W§ (Věta 4.26), rovníc je teda aspoň §n-k§.",
    "Riadky §\\mathbf{A}§" to "Pri §n-k§ rovniciach sú riadky §\\mathbf{A}§ usporiadaná báza riešení sústavy so smerovými vektormi v riadkoch.",
    "Záver" to "Pravá strana je potom §\\mathbf{b}=\\mathbf{A}\\mathbf{a}§, teda daná: sústav je toľko, koľko usporiadaných báz.",
)

val EquationCountPostup = postup(
    "Dimenzia variety" to "Rovina má dimenziu §2§: smerové vektory sú rozdiely bodov a sú LN.",
    "Ľavé strany" to "Ľavá strana §a_1x_1+\\dots+a_nx_n§ má vo všetkých bodoch rovnakú hodnotu, práve keď §(a_1,\\dots,a_n)§ rieši sústavu so smerovými vektormi v riadkoch.",
    "Pravá strana" to "§c§ je hodnota ľavej strany v jednom bode, ostatné body ju potom spĺňajú tiež.",
    "Záver" to "Rovníc je toľko, koľko nenulových riešení tej homogénnej sústavy.",
)

val VarietiesCountPostup = postup(
    "Najmenšia varieta" to "Body sú v jedinej najmenšej variete; jej dimenzia je hodnosť rozdielov bodov.",
    "Väčšie variety" to "Varieta obsahuje body práve vtedy, keď obsahuje jeden z nich a jej zameranie ich rozdiely. Za posunutie možno vziať ten bod.",
    "Záver" to "Spočítaj zamerania každej dimenzie, ktoré obsahujú zameranie najmenšej variety, a sčítaj.",
)

val RhsCountPostup = postup(
    "Kedy má riešenie" to "§\\mathbf{A}\\mathbf{x}=\\mathbf{b}§ má riešenie práve vtedy, keď je §\\mathbf{b}§ kombináciou stĺpcov §\\mathbf{A}§ (Frobeniova veta).",
    "Dimenzia" to "Obal stĺpcov má dimenziu §h(\\mathbf{A})§, lebo hodnosť sa transponovaním nemení (Věta 3.12).",
    "Záver" to "Podpriestor dimenzie §d§ nad §\\mathbb{Z}_p§ má §p^d§ vektorov.",
)

/* ---- the exercise ----------------------------------------------------------------------------------------------- */

/** A count typed on the keypad; [wrong] the likely mistakes with what each forgot. */
private fun countPart(q: String, label: String, value: Long, shown: String, hint: String, aim: Int, wrong: List<Pair<Long, String>>, fallback: String): (List<Any>) -> Part = { _ ->
    Part(q, Answer.Numbers(listOf(label), null, listOf(Frac.of(value)), shown, diagnose = diagnosis(Field.R, listOf(Frac.of(value)),
        wrong.filter { it.first >= 0 && it.first != value }.distinctBy { it.first }.map { (v, why) -> listOf(Frac.of(v)) to why }) { fallback }), hint = m(hint), aim = aim)
}

private fun dimPart(c: PoctyCase, aim: Int, what: String): (List<Any>) -> Part {
    val k = c.k
    return countPart("Dimenzia $what:", "\\dim W", k.toLong(), "\$\\dim W=$k$",
        "Dimenzia variety je dimenzia jej zamerania. Zameranie generujú rozdiely bodov od jedného z nich; spočítaj ich hodnosť.", aim,
        listOf(c.pts.size.toLong() to "To je počet bodov. Dimenzia je dimenzia zamerania, ktoré generujú rozdiely bodov, a tých je o jeden menej.",
            c.n.toLong() to "§${c.n}§ je dimenzia celého priestoru. Najmenšia varieta cez body je menšia: jej zameranie generujú rozdiely bodov."),
        "Odčítaj prvý bod od ostatných a urči hodnosť rozdielov po GEM; to je dimenzia zamerania.")
}

fun k4PoctyExercise(r: Random): Exercise = k4PoctyExercise(r.poctyCase())

internal fun k4PoctyExercise(c: PoctyCase): Exercise {
    val f = c.f; val p = c.p; val n = c.n
    val sp = "\\mathbb{Z}_{$p}^{$n}"
    return when (c.kind) {
        PoctyKind.PARAM_LINE, PoctyKind.PARAM_SYSTEM -> {
            val k = c.k
            val points = pk(p, k); val bases = orderedBases(p, k); val total = points * bases
            val fact = (1..k).fold(1L) { a, i -> a * i }
            val text = if (c.kind == PoctyKind.PARAM_LINE)
                "Uvažujme varietu v \$$sp$ co nejnižší dimenze obsahující vektory \$${ptsTex(c.pts)}$. Ukažte, kolik existuje různých parametrických vyjádření této variety."
            else {
                val h = c.hst!!
                val aug = Mat(h.a.rows.indices.map { h.a.rows[it] + listOf(h.b[it]) }, n)
                "Mějme soustavu nad tělesem \$\\mathbb{Z}_{$p}$, jejíž rozšířená matice je \$${aug.tex()}$. Kolika různými způsoby lze zapsat množinu řešení této soustavy? Tj., ptáme se, kolik různých parametrických vyjádření množiny řešení existuje."
            }
            val dim = if (c.kind == PoctyKind.PARAM_LINE) dimPart(c, 0, "variety") else countPart("Dimenzia množiny riešení:", "\\dim S", k.toLong(), "\$\\dim S=$n-h(\\mathbf{A})=$k$",
                "Množina riešení má dimenziu §n-h(\\mathbf{A})§ (Frobeniova veta); matica je už v HST, hodnosť je počet nenulových riadkov.", 0,
                listOf(c.hst!!.s.rankA.toLong() to "To je hodnosť §\\mathbf{A}§. Dimenzia množiny riešení je §n-h(\\mathbf{A})§, počet voľných premenných."),
                "Dimenzia je počet voľných premenných: stĺpce vľavo od čiary bez prvého nenulového prvku riadku.")
            Exercise(
                "la1-k4-pocty", "Koľko je parametrických vyjadrení",
                if (c.kind == PoctyKind.PARAM_LINE) "Šablóna zo skúšky 14. 1. 2026 (varianty Jarník a Kurzweil), príklad 3F, bonus 3 b, nové čísla" else "Šablóna zo skúšky 22. 1. 2024 (variant Hilbert), príklad 2C, bonus 4 b, nové čísla",
                text,
                parts = listOf(
                    dim,
                    countPart("Koľko bodov má varieta?", "|W|", points, "\$|W|=${pw(p, k)}=$points$",
                        "Varieta je bod plus zameranie; zameranie dimenzie §$k§ nad §\\mathbb{Z}_{$p}§ má §${pw(p, k)}§ vektorov.", 1,
                        listOf(pk(p, n) to "To sú všetky vektory §$sp§. Varieta je len posunuté zameranie, má ich toľko ako zameranie dimenzie §$k§.",
                            (p.toLong() * k) to "Každý vektor zamerania je kombinácia §k§ vektorov bázy a každý koeficient má §$p§ možností: §${pw(p, k)}§, nie §$p\\cdot $k§."),
                        "Zameranie dimenzie §$k§ nad §\\mathbb{Z}_{$p}§ má §${pw(p, k)}§ vektorov a varieta toľko bodov."),
                    countPart("Koľko usporiadaných báz má zameranie?", "\\#", bases, "\$${basesTex(p, k)}=$bases$",
                        "Prvý vektor bázy je ľubovoľný nenulový, druhý mimo obalu prvého, ďalší mimo obalu predošlých.", 2,
                        listOf((if (fact > 1) bases / fact else -1L) to "To sú bázy bez poradia. Báza je usporiadaný súbor (Definice 2.44), dve poradia tých istých vektorov sú dve bázy.",
                            (pk(p, k) - 1) to "To je len voľba prvého vektora. Každý ďalší musí byť mimo obalu predošlých: §${basesTex(p, k)}§."),
                        "Prvý vektor: §${pw(p, k)}-1§ možností, druhý mimo obalu prvého (§${pw(p, k)}-$p§), atď.; vynásob."),
                    countPart("Koľko je parametrických vyjadrení?", "\\#", total, "\$${pw(p, k)}\\cdot ${basesTex(p, k)}=$total$",
                        "Vyjadrenie §W=\\mathbf{a}+\\langle ${names(k, "u")}\\rangle§ určuje bod §\\mathbf{a}\\in W§ a usporiadaná báza zamerania (Poznámka 4.31).", 3,
                        listOf(bases to "Chýba voľba bodu posunutia. Posunutím môže byť ktorýkoľvek bod variety (Věta 4.18), každý dá iný zápis.",
                            (if (fact > 1) total / fact else -1L) to "Rátal si bázy bez poradia. Báza je usporiadaná, výmena dvoch vektorov dá iné parametrické rovnice.",
                            (points * (pk(p, k) - 1)) to "Rátal si len prvý vektor bázy. Ďalšie musia byť mimo obalu predošlých."),
                        "Vynásob počet bodov variety počtom usporiadaných báz zamerania."),
                ),
                postup = ParamCountPostup,
                solution = { paramCountSolution(c) },
                hint = "Parametrické vyjadrenie je bod variety a usporiadaná báza zamerania: počet bodov krát počet báz.",
            )
        }
        PoctyKind.NONPARAM -> {
            val k = c.k; val e = n - k; val count = nonparametricCount(p, n, k)
            val fact = (1..e).fold(1L) { a, i -> a * i }
            Exercise(
                "la1-k4-pocty", "Koľko je neparametrických vyjadrení", "Šablóna zo skúšky 19. 1. 2026 (variant Tarski), príklad 2D, bonus 6 b, nové čísla",
                "Uvažujme varietu ze \$$sp$ co nejnižší dimenze obsahující vektory \$${ptsTex(c.pts)}$. Kolik různých neparametrických vyjádření (s minimálním možným počtem rovnic) tato varieta má?",
                parts = listOf(
                    dimPart(c, 0, "variety"),
                    countPart("Najmenší počet rovníc:", "\\#", e.toLong(), "\$$n-$k=$e$",
                        "Sústava s množinou riešení §W§ má §h(\\mathbf{A})=n-\\dim W§ (Věta 4.26) a hodnosť nie je väčšia ako počet riadkov.", 1,
                        listOf(k.toLong() to "To je dimenzia variety. Rovníc treba §n-\\dim W§, lebo §h(\\mathbf{A})=n-\\dim W§ (Věta 4.26).", n.toLong() to "Rovníc nemusí byť toľko ako neznámych. Stačí §n-\\dim W§ LN rovníc."),
                        "Najmenej rovníc je §n-\\dim W=$n-$k§."),
                    countPart("Koľko je sústav §(\\mathbf{A}\\mid\\mathbf{b})§ s §$e§ rovnicami s množinou riešení §W§?".replace('§', '$'), "\\#", count, "\$${basesTex(p, e)}=$count$",
                        "Riadky §\\mathbf{A}§ sú usporiadaná báza riešení homogénnej sústavy so smerovými vektormi v riadkoch; tie riešenia majú dimenziu §$e§.", 2,
                        listOf((if (fact > 1) count / fact else -1L) to "To sú sústavy bez poradia rovníc. Sústava je matica §(\\mathbf{A}\\mid\\mathbf{b})§, výmena dvoch riadkov dá inú maticu.",
                            (pk(p, k) * count) to "Pravú stranu nevolíš: z riadkov §\\mathbf{A}§ je §\\mathbf{b}=\\mathbf{A}\\mathbf{a}§ pre bod §\\mathbf{a}§ variety, ten istý pre každý bod.",
                            (pk(p, e) - 1) to "To je počet jednej rovnice. Sústava má §$e§ LN riadkov: každý ďalší mimo obalu predošlých."),
                        "Riadky: usporiadaná báza priestoru dimenzie §$e§, teda §${basesTex(p, e)}§ možností; pravá strana je daná."),
                ),
                postup = NonparamCountPostup,
                solution = { nonparamCountSolution(c) },
                hint = "Najmenej rovníc je §n-\\dim W§; riadky §\\mathbf{A}§ sú potom usporiadaná báza riešení sústavy so smerovými vektormi v riadkoch.",
            )
        }
        PoctyKind.EQUATIONS -> {
            val k = c.k; val count = equationCount(p, n, k)
            val us = c.pts.drop(1).map { f.diff(it, c.pts[0]) }
            val (am, bv) = f.equationsOf(c.pts[0], us)
            val example = listOf(am.rows[0] + bv[0], f.plus(am.rows[0], am.rows[1]) + f.add(bv[0], bv[1])).map { listOf(it) }
            Exercise(
                "la1-k4-pocty", "Koľko rovníc má rovina", "Šablóna zo skúšky 4. 1. 2024 (varianty Dirichlet a Abel), príklad 2C, bonus 5 b, nové čísla",
                "Uvažujme rovinu v \$$sp$, která obsahuje vektory \$${ptsTex(c.pts)}$. Kolik různých neparametrických rovnic této variety existuje? Zdůvodněte svou odpověď. Pokud to lze, napište alespoň dvě další takové rovnice.",
                parts = listOf(
                    countPart("Koľko je rovníc §a_1x_1+\\dots+a_{$n}x_{$n}=c§ s nenulovou ľavou stranou, ktoré spĺňa každý bod roviny? Rovnice, ktoré sa líšia násobkom, počítaj zvlášť.".replace('§', '$'), "\\#", count,
                        "\$${pw(p, n - k)}-1=$count$",
                        "Rovnicu spĺňajú všetky body, keď §(a_1,\\dots,a_{$n})§ rieši homogénnu sústavu so smerovými vektormi v riadkoch; tá má riešenia dimenzie §$n-$k§.", 1,
                        listOf(pk(p, n - k) to "Nulová ľavá strana rovnicou variety nie je: §0=c§ platí buď všade, alebo nikde.",
                            (pk(p, n - k) - 1) / (p - 1) to "To sú rovnice až na násobok. Násobok rovnice nenulovým číslom je iná rovnica s tými istými riešeniami; otázka ich počíta zvlášť.",
                            orderedBases(p, n - k) to "To sú celé sústavy s §${n - k}§ rovnicami. Otázka je na jednu rovnicu."),
                        "Ľavé strany sú nenulové riešenia homogénnej sústavy so smerovými vektormi v riadkoch, a tá má §${pw(p, n - k)}§ riešení."),
                    { _ -> Part("Napíš dve rôzne také rovnice: koeficienty §a_1,\\dots,a_{$n}§ a pravú stranu §c§.".replace('§', '$'),
                        Answer.Vectors((1..n).map { "a_{$it}" } + "c", p, 2..2, entry = "rovnicu", check = { en -> judgeEquations(f, c.pts, en) }, example = example),
                        hint = m("Vezmi riadok sústavy z Postupu 4.30 alebo súčet dvoch jej riadkov; pravá strana je ľavá strana vyčíslená v bode §\\mathbf{x}§."), aim = 2) },
                ),
                postup = EquationCountPostup,
                solution = { equationCountSolution(c) },
                hint = "Ľavé strany sú nenulové riešenia homogénnej sústavy so smerovými vektormi v riadkoch; pravú stranu určí bod roviny.",
            )
        }
        PoctyKind.VARIETIES -> {
            val d = c.k
            val per = (d..n).map { varietiesOfDim(p, n, d, it) }
            val total = per.sum()
            Exercise(
                "la1-k4-pocty", "Koľko variet obsahuje body", "Šablóna zo skúšky 14. 1. 2026 (variant Eukleides), príklad 2E, bonus 5 b, nové čísla",
                "Mějme vektory \$${ptsTex(c.pts)}$ ze \$$sp$. Určete, kolik celkem existuje různých variet, které tyto tři vektory obsahují.",
                parts = listOf(
                    dimPart(c, 0, "najmenšej variety, ktorá ich obsahuje"),
                    countPart("Koľko variet dimenzie §${d + 1}§ ich obsahuje?".replace('§', '$'), "\\#", per[1], "\$${per[1]}$",
                        "Zameranie takej variety obsahuje zameranie §P§ najmenšej variety a o jeden smer viac: §P+\\langle\\mathbf{v}\\rangle§ pre §\\mathbf{v}\\notin P§.", 1,
                        listOf((pk(p, n) - pk(p, d)) to "Rôzne §\\mathbf{v}§ dávajú to isté zameranie: §P+\\langle\\mathbf{v}\\rangle§ má §${pk(p, d + 1) - pk(p, d)}§ vektorov mimo §P§, každý ho generuje s §P§."),
                        "Vektorov mimo §P§ je §${pw(p, n)}-${pw(p, d)}§ a každé zameranie dimenzie §${d + 1}§ nad §P§ ich obsahuje §${pw(p, d + 1)}-${pw(p, d)}§: vydeľ."),
                    countPart("Koľko variet obsahuje všetky tri vektory?", "\\#", total, "\$" + per.joinToString("+") + "=$total$",
                        "Sčítaj variety každej dimenzie od §$d§ po §$n§; najmenšia a celé §$sp§ sú po jednej.", 2,
                        listOf(per[1] to "Chýba najmenšia varieta a celý priestor §$sp§; aj tie tri vektory obsahujú.",
                            (total - 1) to "Celý priestor §$sp§ je tiež varieta (§\\theta+$sp§) a tie vektory obsahuje.",
                            (total - per[0]) to "Najmenšia varieta cez tie body sa počíta tiež."),
                        "Variety obsahujúce body zodpovedajú zameraniam, ktoré obsahujú §P§: po jednej dimenzie §$d§ a §$n§, ostatné spočítaj."),
                ),
                postup = VarietiesCountPostup,
                solution = { varietiesCountSolution(c) },
                hint = "Varieta obsahuje body práve vtedy, keď obsahuje jeden z nich a jej zameranie obsahuje ich rozdiely. Spočítaj zamerania každej dimenzie a sčítaj.",
            )
        }
        PoctyKind.RHS_ABSTRACT -> {
            val count = pk(p, c.h)
            Exercise(
                "la1-k4-pocty", "Pre koľko pravých strán má sústava riešenie", "Šablóna zo skúšky 19. 12. 2024 (variant Riemann), príklad 2E, bonus 4 b, nové čísla",
                "Mějme danou matici \$\\mathbf{A}\\in\\mathbb{Z}_{$p}^{${c.m},$n}$ splňující \$h(\\mathbf{A})=${c.h}$. Pro kolik pravých stran \$\\mathbf{b}$ má rovnice \$\\mathbf{A}\\mathbf{x}=\\mathbf{b}$ řešení? Zdůvodněte svou odpověď.",
                parts = listOf(
                    countPart("Dimenzia podpriestoru tých §\\mathbf{b}§, pre ktoré má sústava riešenie:".replace('§', '$'), "\\dim", c.h.toLong(), "\$h(\\mathbf{A})=${c.h}$",
                        "Riešiteľné pravé strany sú kombinácie stĺpcov §\\mathbf{A}§; obal stĺpcov má dimenziu §h(\\mathbf{A}^T)=h(\\mathbf{A})§ (Věta 3.12).", 1,
                        listOf((n - c.h).toLong() to "To je dimenzia množiny riešení homogénnej sústavy, §n-h(\\mathbf{A})§. Pravé strany žijú v §\\mathbb{Z}_{$p}^{${c.m}}§ a tvoria obal stĺpcov.",
                            c.m.toLong() to "Nie každé §\\mathbf{b}\\in\\mathbb{Z}_{$p}^{${c.m}}§: len kombinácie stĺpcov, a tie tvoria podpriestor dimenzie §h(\\mathbf{A})§."),
                        "Obal stĺpcov §\\mathbf{A}§ má dimenziu hodnosti."),
                    countPart("Pre koľko pravých strán §\\mathbf{b}§ má sústava riešenie?".replace('§', '$'), "\\#", count, "\$${pw(p, c.h)}=$count$",
                        "Podpriestor dimenzie §d§ nad §\\mathbb{Z}_{$p}§ má §$p^d§ vektorov: každý je jediná kombinácia vektorov bázy.", 2,
                        listOf(pk(p, c.m) to "To sú všetky §\\mathbf{b}\\in\\mathbb{Z}_{$p}^{${c.m}}§. Riešenie majú len tie v obale stĺpcov, dimenzie §h(\\mathbf{A})=${c.h}§.",
                            pk(p, n - c.h) to "To je počet riešení homogénnej sústavy. Pýtame sa na pravé strany: obal stĺpcov dimenzie §${c.h}§.",
                            (p.toLong() * c.h) to "Kombinácií §${c.h}§ vektorov bázy je §${pw(p, c.h)}§: každý koeficient má §$p§ možností, nezávisle."),
                        "Obal stĺpcov má dimenziu §${c.h}§, teda §${pw(p, c.h)}§ vektorov."),
                ),
                postup = RhsCountPostup,
                solution = { rhsSolution(c) },
                hint = "Sústava má riešenie práve pre §\\mathbf{b}§ z obalu stĺpcov §\\mathbf{A}§; jeho dimenzia je §h(\\mathbf{A})§.",
            )
        }
        PoctyKind.RHS_SYSTEM -> {
            val h = c.hst!!
            val aug = Mat(h.a.rows.indices.map { h.a.rows[it] + listOf(h.b[it]) }, n)
            val count = rhsWithZeroLast(f, h.a)
            Exercise(
                "la1-k4-pocty", "Pre koľko pravých strán má sústava riešenie", "Šablóna zo skúšky 2. 2. 2026 (variant Bolzano), príklad 2B, bonus 5 b, nové čísla",
                "Mějme soustavu nad \$\\mathbb{Z}_{$p}$, jejíž rozšířená matice je \$${aug.tex()}$. Pro kolik různých pravých stran s nulovou poslední složkou má soustava (se stejnou maticí soustavy) řešení?",
                parts = listOf(
                    countPart("§h(\\mathbf{A})=§".replace('§', '$'), "h(\\mathbf{A})", c.h.toLong(), "\$h(\\mathbf{A})=${c.h}$",
                        "Matica je v HST: hodnosť je počet nenulových riadkov vľavo od čiary.", 1,
                        listOf(c.m.toLong() to "Posledný riadok §\\mathbf{A}§ je nulový, ten sa do hodnosti nepočíta. Pozri sa len vľavo od čiary.",
                            h.s.rankAb.toLong() to "To je hodnosť rozšírenej matice. Pravá strana sa mení, matica sústavy §\\mathbf{A}§ ostáva."),
                        "Počítaj nenulové riadky matice sústavy, vľavo od čiary."),
                    countPart("Pre koľko pravých strán s nulovou poslednou zložkou má sústava riešenie?", "\\#", count, "\$$count$",
                        "Riešiteľné sú práve §\\mathbf{b}§ z obalu stĺpcov §\\mathbf{A}§ (Frobeniova veta); v HST sú to vektory s nulami pod posledným nenulovým riadkom.", 2,
                        listOf(pk(p, c.m) to "To sú všetky pravé strany. Riešiteľné sú len tie z obalu stĺpcov, a navyše s nulovou poslednou zložkou.",
                            pk(p, c.h) to "To sú všetky riešiteľné pravé strany. Podmienka nulovej poslednej zložky ešte niektoré vylúči, ak je posledný riadok §\\mathbf{A}§ nenulový.",
                            pk(p, c.m - 1) to "To sú všetky pravé strany s nulovou poslednou zložkou. Riešiteľné sú len tie, ktoré majú nuly aj v nulových riadkoch §\\mathbf{A}§."),
                        "V HST je §\\mathbf{b}§ v obale stĺpcov, keď má nuly v nulových riadkoch §\\mathbf{A}§. Potom pridaj podmienku na poslednú zložku."),
                ),
                postup = RhsCountPostup,
                solution = { rhsSolution(c) },
                hint = "Riešiteľné sú pravé strany z obalu stĺpcov §\\mathbf{A}§. V HST: ľubovoľné zložky v nenulových riadkoch, nuly v nulových.",
            )
        }
    }
}

/** Two different equations with a nonzero left side that every given point satisfies. */
internal fun judgeEquations(f: Field.Zp, pts: List<Vec>, entries: List<List<Vec>>): VectorsResult {
    val n = pts[0].size
    val seen = HashMap<Vec, Int>()
    val each = entries.mapIndexed { i, e ->
        val v = e[0].map { f.norm(it) }
        val a = v.take(n); val c = v[n]
        val bad = pts.indexOfFirst { pt -> f.norm(a.indices.fold(Frac.ZERO) { acc, j -> acc + a[j] * pt[j] }) != c }
        val earlier = seen[v]
        if (earlier == null) seen[v] = i
        when {
            a.isZero() -> "Ľavá strana je nulová: §0=${c.tex(true)}§ nie je rovnica variety, nič o bodoch nehovorí."
            bad >= 0 -> "Bod §\\mathbf{${ptNames(pts.size)[bad]}}=${pts[bad].tex()}§ túto rovnicu nespĺňa: ľavá strana v ňom nie je §${c.tex(true)}§."
            earlier != null -> "Rovnaká rovnica ako ${earlier + 1}. v zozname. Napíš dve rôzne."
            else -> null
        }
    }
    val ok = each.all { it == null }
    return VectorsResult(ok, m(if (ok) "Správne: obe rovnice spĺňa každý z bodov, a teda celá rovina." else "Takto to nesedí. Pri rovniciach je napísané prečo."), each.map { it?.let(::m) })
}

/* ---- the solutions ---------------------------------------------------------------------------------------------- */

private fun SolutionScope.dimFromPoints(aim: Aim, c: PoctyCase) {
    val f = c.f
    val us = c.pts.drop(1).map { f.diff(it, c.pts[0]) }
    val names = ptNames(c.pts.size)
    aim("Rozdiely od bodu §\\mathbf{x}§ generujú zameranie; po GEM majú hodnosť §${c.k}§, preto má varieta dimenziu §${c.k}§. Počítam modulo §${f.p}§.",
        listOf(Formula(names.drop(1).mapIndexed { i, v -> "\\mathbf{$v}-\\mathbf{x}=${us[i].tex()}" }.joinToString(",\\ ")),
            Formula(GemWalk.of(f.echelon(Mat.rows(us))))))
}

private fun paramCountSolution(c: PoctyCase): Solution {
    val (dim, points, bases, end) = ParamCountPostup
    val p = c.p; val k = c.k; val n = c.n
    return ParamCountPostup.solve {
        if (c.kind == PoctyKind.PARAM_LINE) dimFromPoints(dim, c)
        else dim("Matica je v HST, §h(\\mathbf{A})=h(\\mathbf{A}\\mid\\mathbf{b})=${c.hst!!.s.rankA}§, preto sústava má riešenie a množina riešení má dimenziu §n-h(\\mathbf{A})§ (Frobeniova veta).", "\\dim S=$n-${c.hst.s.rankA}=$k")
        points("Posunutím môže byť ktorýkoľvek bod variety, lebo každý bod je posunutie plus vektor zamerania (Věta 4.18). Bodov je toľko ako vektorov zamerania.", "${pw(p, k)}=${pk(p, k)}")
        bases("Báza je usporiadaný súbor (Definice 2.44). Prvý vektor je ľubovoľný nenulový, každý ďalší mimo obalu predošlých, ktorý má §$p^j§ vektorov.", "${basesTex(p, k)}=${orderedBases(p, k)}")
        end("Rôzne voľby bodu a bázy dajú rôzne rovnice, lebo parametrické vyjadrenie je bod variety a báza zamerania (Poznámka 4.31). Počty vynásobím.",
            "${pk(p, k)}\\cdot ${orderedBases(p, k)}=${parametricCount(p, k)}")
    }
}

private fun nonparamCountSolution(c: PoctyCase): Solution {
    val (dim, fewest, rows, end) = NonparamCountPostup
    val p = c.p; val k = c.k; val n = c.n; val e = n - k
    return NonparamCountPostup.solve {
        dimFromPoints(dim, c)
        fewest("Hodnosť nie je väčšia ako počet riadkov, a preto má sústava s množinou riešení §W§ aspoň §h(\\mathbf{A})=n-\\dim W§ rovníc (Věta 4.26). Najmenej rovníc je §$e§, a vtedy sú riadky LN.", "$n-$k=$e")
        rows("Riadky §\\mathbf{A}§ musia byť riešenia homogénnej sústavy so smerovými vektormi v riadkoch, a tie tvoria podpriestor dimenzie §$n-$k=$e§. Riadky sú teda usporiadaná báza toho podpriestoru (Postup 4.30).", "${basesTex(p, e)}=${orderedBases(p, e)}")
        end("Pravá strana je určená riadkami: §\\mathbf{b}=\\mathbf{A}\\mathbf{x}§ pre bod §\\mathbf{x}§ variety. Sústava je matica §(\\mathbf{A}\\mid\\mathbf{b})§, rôzne riadky sú rôzne sústavy.", "${nonparametricCount(p, n, k)}")
    }
}

private fun equationCountSolution(c: PoctyCase): Solution {
    val (dim, left, right, end) = EquationCountPostup
    val f = c.f; val p = c.p; val k = c.k; val n = c.n
    val us = c.pts.drop(1).map { f.diff(it, c.pts[0]) }
    val (am, bv) = f.equationsOf(c.pts[0], us)
    val xs = (1..n).map { "x_{$it}" }
    val sum = f.plus(am.rows[0], am.rows[1])
    return EquationCountPostup.solve {
        dimFromPoints(dim, c)
        left("Rovnicu spĺňajú všetky body roviny, keď ju spĺňa bod §\\mathbf{x}§ a ľavá strana rieši sústavu so smerovými vektormi v riadkoch. Riešenia tej sústavy majú dimenziu §$n-$k§, lebo jej matica má hodnosť §$k§ (Frobeniova veta).",
            "${pw(p, n - k)}-1=${equationCount(p, n, k)}")
        right("Pravú stranu určí bod §\\mathbf{x}§, lebo ho rovnica musí spĺňať. Také rovnice sú napríklad riadky sústavy roviny a ich súčet, lebo ich spĺňajú všetky body (Postup 4.30).",
            equationTex(am.rows[0], bv[0], xs), equationTex(am.rows[1], bv[1], xs), equationTex(sum, f.add(bv[0], bv[1]), xs))
        end("Každé nenulové riešenie dá jednu rovnicu, aj násobky sú rôzne rovnice. Rovníc je §${pw(p, n - k)}-1§.", "${equationCount(p, n, k)}")
    }
}

private fun varietiesCountSolution(c: PoctyCase): Solution {
    val (least, more, end) = VarietiesCountPostup
    val p = c.p; val d = c.k; val n = c.n
    val per = (d..n).map { varietiesOfDim(p, n, d, it) }
    return VarietiesCountPostup.solve {
        dimFromPoints(least, c)
        more("Varieta §\\mathbf{x}+Q§ obsahuje body práve vtedy, keď §Q§ obsahuje zameranie §P§ najmenšej variety. Posunutím je potom ktorýkoľvek z bodov, lebo každý bod variety je jej posunutím (Věta 4.18). Zameraní dimenzie §${d + 1}§ nad §P§ je toľko, koľko priamok v podiele: vektorov mimo §P§ delené vektormi mimo §P§ v jednom takom zameraní.",
            "\\frac{${pw(p, n)}-${pw(p, d)}}{${pw(p, d + 1)}-${pw(p, d)}}=${per[1]}")
        end("Dimenzie §$d§ a §$n§ dajú po jednej variete (najmenšiu a celé §\\mathbb{Z}_{$p}^{$n}§). Sčítam.", per.joinToString("+") + "=${per.sum()}")
    }
}

private fun rhsSolution(c: PoctyCase): Solution {
    val (when_, dim, end) = RhsCountPostup
    val p = c.p
    return RhsCountPostup.solve {
        when_("Sústava má riešenie práve vtedy, keď §\\mathbf{b}§ leží v obale stĺpcov, lebo §\\mathbf{A}\\mathbf{x}=x_1\\mathbf{a}_1+\\dots+x_n\\mathbf{a}_n§. To je podmienka §h(\\mathbf{A})=h(\\mathbf{A}\\mid\\mathbf{b})§ Frobeniovej vety.")
        if (c.kind == PoctyKind.RHS_ABSTRACT) {
            dim("Obal stĺpcov má dimenziu §h(\\mathbf{A}^T)§ a tá sa rovná §h(\\mathbf{A})§, lebo transponovanie hodnosť nemení (Věta 3.12).", "\\dim=${c.h}")
            end("Podpriestor dimenzie §${c.h}§ nad §\\mathbb{Z}_{$p}§ má §${pw(p, c.h)}§ vektorov, každý je jediná kombinácia vektorov bázy.", "${pw(p, c.h)}=${pk(p, c.h)}")
        } else {
            val h = c.hst!!
            val count = rhsWithZeroLast(c.f, h.a)
            val full = c.h == c.m
            dim("Matica je v HST s §h(\\mathbf{A})=${c.h}§ nenulovými riadkami, takže obal stĺpcov má dimenziu §${c.h}§. Sú to vektory s ľubovoľnými prvými §${c.h}§ zložkami a nulami za nimi, lebo stĺpce s prvými nenulovými prvkami riadkov sú LN.", "\\dim=${c.h}")
            end(if (full) "Prvé §${c.h}§ zložky sú ľubovoľné, posledná musí byť nulová. Ostane §${pw(p, c.m - 1)}§ pravých strán."
                else "Zložky pod posledným nenulovým riadkom sú v obale stĺpcov nulové, teda aj posledná. Ostane §${pw(p, c.h)}§ pravých strán.", "$count")
        }
    }
}

/* ---- dimensions of a variety through three points (11. 1. 2024, Stirling 3 and Heine 3D) ------------------------- */

/**
 * As both papers: three points (a,b,0,0), (0,a,b,0), (0,0,a,b) of R^4 (Stirling: a = 2, b = 1; Heine: a = 1, b = 2), here
 * with a, b ∈ 1..3. Their differences are LN, so the smallest variety through them is a plane and any variety holding
 * them has dimension 2, 3 or 4.
 */
internal class DimenzieCase(val a: Int, val b: Int) {
    val pts: List<Vec> get() = listOf(listOf(a, b, 0, 0), listOf(0, a, b, 0), listOf(0, 0, a, b)).map { r -> r.map { Frac.of(it) } }
    val dirs: List<Vec> get() = pts.drop(1).map { q -> q.indices.map { q[it] - pts[0][it] } }
}

internal fun Random.dimenzieCase(): DimenzieCase = DimenzieCase(pick(1, 3), pick(1, 3))

/** One equation a·x = c with a ≠ θ that all three points satisfy: a hyperplane, a variety of dimension 3, through them. */
internal fun judgeHyperplane(pts: List<Vec>, entries: List<List<Vec>>): VectorsResult {
    val e = entries[0][0]
    val a = e.dropLast(1); val c = e.last()
    val bad = pts.indices.filter { i -> pts[i].indices.fold(Frac.ZERO) { s, k -> s + a[k] * pts[i][k] } != c }
    val ok = a.any { !it.isZero } && bad.isEmpty()
    val head = when {
        a.all { it.isZero } -> "Ľavá strana je nulová: taká rovnica nepopisuje nadrovinu (riešenia sú všetko alebo nič)."
        bad.isNotEmpty() -> "Bod ${bad.joinToString(" a ") { "§${pts[it].tex()}§" }} rovnicu nespĺňa; dosaď všetky tri body."
        else -> "Správne: všetky tri body rovnicu spĺňajú, a nenulová ľavá strana dáva varietu dimenzie §3§ (Věta 4.26)."
    }
    return VectorsResult(ok, m(head), listOf(null))
}

/** Two equations of the least variety through three points: a basis of the solutions of (differences | θ) as left sides. */
internal fun planeExample(pts: List<Vec>, dirs: List<Vec>): List<Vec> =
    Field.R.kernelBasis(Mat(dirs)).map { a -> a + listOf(a.indices.fold(Frac.ZERO) { s, k -> s + a[k] * pts[0][k] }) }

/** Two equations whose solutions are exactly the least variety through [pts]: each holds in all three, left sides LN. */
internal fun judgePlane(pts: List<Vec>, entries: List<List<Vec>>): VectorsResult {
    val rows = entries.map { it[0] }
    val each = rows.map { e -> judgeHyperplane(pts, listOf(listOf(e))) }
    val ln = Field.R.rankOf(Mat(rows.map { it.dropLast(1) })) == 2
    val head = when {
        each.any { !it.ok } -> "Každá rovnica musí mať nenulovú ľavú stranu a platiť vo všetkých troch bodoch; dosaď ich."
        !ln -> "Ľavé strany sú LZ: riešenia sú potom nadrovina dimenzie §3§, nie §2§ (Věta 4.26)."
        else -> "Správne: obe rovnice platia v troch bodoch a ľavé strany sú LN. Preto majú riešenia dimenziu §4-2=2§ a obsahujú body (Věta 4.26)."
    }
    return VectorsResult(each.all { it.ok } && ln, m(head), List(rows.size) { null })
}

val DimenziePostup = postup(
    "Najmenšia varieta" to "Varieta cez body obsahuje bod a rozdiely bodov v zameraní: dimenzia je aspoň hodnosť rozdielov (Věta 4.18).",
    "Možné dimenzie" to "Od tejto dimenzie po §4§: zameranie sa dá doplniť o ďalšie LN vektory.",
    "Príklady" to "Pre každú dimenziu bod a bázu zamerania; nadrovinu stačí zapísať jednou rovnicou.",
)

fun k4DimenzieExercise(r: Random): Exercise = k4DimenzieExercise(r.dimenzieCase())

internal fun k4DimenzieExercise(c: DimenzieCase): Exercise {
    val pts = c.pts; val dirs = c.dirs
    val ptsTex = pts.joinToString(", ") { "\$${it.tex()}$" }
    // a hyperplane through them: a normal of Z(W) = ⟨dirs⟩ with its last coordinate 0 or not, found from the kernel
    val raw = Field.R.kernelBasis(Mat(dirs))[0]
    val den = raw.fold(1L) { l, x -> var a = l; var b = x.den; while (b != 0L) { val t = a % b; a = b; b = t }; l / a * x.den }
    val normal = raw.map { it * Frac.of(den.toInt()) }
    val cc = normal.indices.fold(Frac.ZERO) { s, k -> s + normal[k] * pts[0][k] }
    val extra = (0 until 4).map { i -> List(4) { if (it == i) Frac.ONE else Frac.ZERO } }.first { e -> Field.R.rankOf(Mat(dirs + listOf(e))) == 3 }
    return Exercise(
        "la1-k4-dimenzie", "Dimenzie variety cez tri body", "Šablóna zo skúšky 11. 1. 2024 (varianty Stirling, príklad 3, a Heine, príklad 3D), 4 b, nové čísla",
        "Uvažujme varietu, která obsahuje vektory $ptsTex z \$\\mathbb{R}^4$. Jakou dimenzi tato varieta může mít? Uveďte pro každou možnost příklad takové variety.",
        parts = listOf(
            { _ -> Part("Aké dimenzie môže mať?", Answer.Pick((0..4).map { "\$$it$" }, 1..5, { it == setOf(2, 3, 4) }) { picked ->
                m(when {
                    picked.any { it < 2 } -> "Menej ako §2§ nie: rozdiely §${dirs[0].tex()}§ a §${dirs[1].tex()}§ ležia v zameraní a sú LN (Věta 4.18)."
                    picked != setOf(2, 3, 4) -> "Chýba niektorá z §2,3,4§: najmenšia varieta cez body má dimenziu §2§ a zameranie sa dá doplniť až po §\\mathbb{R}^4§."
                    else -> "Správne: aspoň §2§, lebo dva LN rozdiely ležia v zameraní, a každá dimenzia až po §4§ nastane."
                })
            }, hint = m("Rozdiely bodov ležia v zameraní variety. Koľko z nich je LN?"), aim = 1) },
            { _ -> Part(m("Príklad dimenzie §2§: dve rovnice §a_1x_1+a_2x_2+a_3x_3+a_4x_4=c§ najmenšej variety cez tri body:"), Answer.Vectors(listOf("a_1", "a_2", "a_3", "a_4", "c"), null, 2..2, entry = "rovnicu",
                check = { en -> judgePlane(pts, en) }, example = planeExample(pts, dirs).map { listOf(it) }),
                hint = m("Ľavé strany sú dve LN riešenia sústavy s rozdielmi bodov v riadkoch; §c§ dostaneš dosadením bodu."), aim = 2) },
            { _ -> Part(m("Príklad dimenzie §3§: rovnica §a_1x_1+a_2x_2+a_3x_3+a_4x_4=c§ nadroviny cez tri body:"), Answer.Vectors(listOf("a_1", "a_2", "a_3", "a_4", "c"), null, 1..1, entry = "rovnicu",
                check = { en -> judgeHyperplane(pts, en) }, example = listOf(listOf(normal + cc))),
                hint = m("Hľadaj §(a_1,\\dots,a_4)\\neq\\theta§ so §\\sum_k a_ku_k=0§ pre oba rozdiely bodov §\\mathbf{u}§; §c§ dostaneš dosadením bodu."), aim = 2) },
        ),
        postup = DimenziePostup,
        solution = {
            val (least, which, examples) = DimenziePostup
            DimenziePostup.solve {
                least("Zameranie každej variety cez body obsahuje rozdiely bodov, lebo za posunutie možno vziať ktorýkoľvek bod (Věta 4.18). Rozdiely sú LN, preto je dimenzia aspoň §2§.", "${pts[1].tex()}-${pts[0].tex()}=${dirs[0].tex()},\\quad ${pts[2].tex()}-${pts[0].tex()}=${dirs[1].tex()}")
                which("Možné sú dimenzie §2§, §3§ a §4§, lebo zameranie §\\langle${dirs[0].tex()},${dirs[1].tex()}\\rangle§ sa dá doplniť LN vektormi až po §\\mathbb{R}^4§.", "\\dim W\\in\\{2,3,4\\}")
                examples("Príklady pre každú dimenziu. Rovnice majú za ľavé strany LN riešenia sústavy s rozdielmi v riadkoch, preto dve rovnice dávajú dimenziu §2§ a jedna §3§ (Věta 4.26).",
                    "\\dim 2:\\ ${pts[0].tex()}+\\langle${dirs[0].tex()},${dirs[1].tex()}\\rangle,\\ \\text{rovnice } " + planeExample(pts, dirs).joinToString(",\\ ") { e -> equationTex(e.dropLast(1), e.last(), listOf("x_1", "x_2", "x_3", "x_4")) },
                    "\\dim 3:\\ ${pts[0].tex()}+\\langle${dirs[0].tex()},${dirs[1].tex()},${extra.tex()}\\rangle,\\ \\text{napr. aj } ${equationTex(normal, cc, listOf("x_1", "x_2", "x_3", "x_4"))}",
                    "\\dim 4:\\ \\mathbb{R}^4")
            }
        },
        hint = "Rozdiely bodov ležia v zameraní; dimenzia je aspoň ich hodnosť a najviac §4§.",
    )
}

internal val K4CountGenerators: Map<String, (Random) -> Exercise> = mapOf("la1-k4-pocty" to ::k4PoctyExercise, "la1-k4-dimenzie" to ::k4DimenzieExercise)

internal val K4CountTemplates = listOf(
    TemplateInfo("la1-k4-pocty", "Počty nad §\\mathbb{Z}_p§: vyjadrenia, variety, pravé strany", "Koľko parametrických a neparametrických vyjadrení, rovníc a variet cez body; pre koľko pravých strán má sústava riešenie; skúška, bonus"),
    TemplateInfo("la1-k4-dimenzie", "Dimenzie variety cez tri body", "Aké dimenzie môže mať varieta cez tri body z §\\mathbb{R}^4§, s príkladom pre každú; skúška"),
)
