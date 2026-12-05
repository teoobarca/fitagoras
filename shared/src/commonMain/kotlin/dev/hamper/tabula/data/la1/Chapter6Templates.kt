package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.*
import kotlin.random.Random

/*
 * Exercises of kapitola 6 with new numbers, only in the shapes the regular exams drew (Chapter6Test pins them to the
 * papers): príklad 1 "vlastné čísla a bázy vlastných podpriestorov" of a 2×2 matrix (19. 1. 2026, 31. 1. 2024), a 3×3
 * matrix with a row or column of two zeros (4. 1. 2024 až 26. 1. 2026) or a 3×3 and 4×4 matrix with a given spectrum
 * (15. 1. 2025, 14. 1. 2026); "je daný vektor vlastný?" on a 4×4 matrix (27. 1. 2025, 26. 1. 2026) and "je dané číslo
 * vlastné?" on a 4×4 matrix (26. 1. 2026, 2. 2. 2026). Everything exact over Q: the characteristic polynomial by the
 * definition of the determinant, its roots by division, the eigen-subspaces by GEM. Diagonalisation is not lectured yet.
 */

/* ---- exact eigen maths ------------------------------------------------------------------------------------------ */

/** §p_\mathbf{A}(\lambda)=\det(\mathbf{A}-\lambda\mathbf{E})§ by the definition of the determinant (n ≤ 4: at most 24 summands). */
internal fun charPoly(a: Mat): Poly {
    fun e(i: Int, j: Int) = if (i == j) Poly(listOf(a[i, j], -Frac.ONE)).trim() else Poly.const(a[i, j])
    return permutations(a.n).fold(Poly.of(0)) { acc, p ->
        val term = p.indices.fold(Poly.of(1)) { t, i -> t * e(i, p[i] - 1) }
        if (p.sgn() == 1) acc + term else acc - term
    }
}

/** [p] divided by (λ − [r]); exact when r is a root. */
private fun Poly.divRoot(r: Frac): Poly {
    val d = c.size - 1
    val out = MutableList(d) { Frac.ZERO }
    var carry = Frac.ZERO
    for (k in d downTo 1) { carry = c[k] + carry * r; out[k - 1] = carry }
    return Poly(out).trim()
}

/** The roots of [p] with their multiplicities, ascending, when all of them are integers in −20..20; else null. */
internal fun intRoots(p: Poly): List<Pair<Frac, Int>>? {
    var q = p
    val out = ArrayList<Pair<Frac, Int>>()
    for (r in -20..20) {
        var k = 0
        while (q.degree >= 1 && q.eval(r.q()).isZero) { q = q.divRoot(r.q()); k++ }
        if (k > 0) out += r.q() to k
    }
    return if (q.degree == 0) out else null
}

/** §\mathbf{A}-\lambda\mathbf{E}§. */
internal fun shifted(a: Mat, l: Frac): Mat = Mat(a.rows.mapIndexed { i, r -> r.mapIndexed { j, x -> if (i == j) x - l else x } })

/** §\nu_g(\lambda)=n-h(\mathbf{A}-\lambda\mathbf{E})§ (Frobeniova veta). */
internal fun geomMult(a: Mat, l: Frac): Int = a.n - Field.R.rank(shifted(a, l).rows)

/** A vector times the lcm of its denominators, divided by the gcd of its entries, the first nonzero entry positive. */
private fun integral(v: Vec): Vec {
    fun gcd(x: Long, y: Long): Long = if (y == 0L) kotlin.math.abs(x) else gcd(y, x % y)
    val l = v.fold(1L) { acc, x -> acc / gcd(acc, x.den) * x.den }
    val w = v.map { it * Frac.of(l) }
    val g = w.fold(0L) { acc, x -> gcd(acc, x.num) }.takeIf { it > 0 } ?: 1L
    val s = if ((w.firstOrNull { !it.isZero } ?: Frac.ONE) < Frac.ZERO) -1L else 1L
    return w.map { Frac.of(it.num / g * s) }
}

/** A basis of the eigen-subspace of [l]: the solutions of (A − λE | θ), integral vectors. */
internal fun eigenBasis(a: Mat, l: Frac): List<Vec> = Field.R.kernelBasis(shifted(a, l)).map(::integral)

/** The eigenvalue x belongs to, or null when Ax is no multiple of x (or x = θ). */
internal fun eigenvalueOf(a: Mat, x: Vec): Frac? {
    val k = x.indexOfFirst { !it.isZero }.takeIf { it >= 0 } ?: return null
    val y = Field.R.mulVec(a, x)
    val l = y[k] / x[k]
    return l.takeIf { x.indices.all { y[it] == l * x[it] } }
}

private fun Mat.isTriangular() = (0 until n).all { i -> (0 until i).all { j -> this[i, j].isZero } } || (0 until n).all { i -> (i + 1 until n).all { j -> this[i, j].isZero } }
/** A row or a column whose entries off the diagonal are all zero: the expansion along it splits off a factor. */
internal fun Mat.zeroLine(): Int? = (0 until n).firstOrNull { i -> (0 until n).all { j -> j == i || this[i, j].isZero } || (0 until n).all { j -> j == i || this[j, i].isZero } }
private fun Mat.zeros() = rows.sumOf { r -> r.count { it.isZero } }
private fun Mat.maxAbs() = rows.maxOf { r -> r.maxOf { kotlin.math.abs(it.num) } }
private fun Mat.hasZeroRowOrColumn() = (0 until n).any { i -> (0 until n).all { this[i, it].isZero } || (0 until n).all { this[it, i].isZero } }

private fun intMatOf(rows: List<List<Int>>) = Field.R.mat(rows)
private fun mul(a: List<List<Int>>, b: List<List<Int>>) = a.indices.map { i -> b[0].indices.map { j -> b.indices.sumOf { k -> a[i][k] * b[k][j] } } }
private fun unit(n: Int) = List(n) { i -> List(n) { j -> if (i == j) 1 else 0 } }

/* ---- how it is written ------------------------------------------------------------------------------------------ */

private fun lamFactor(r: Frac) = when { r.isZero -> "\\lambda"; r > Frac.ZERO -> "(\\lambda-${r.tex(true)})"; else -> "(\\lambda+${(-r).tex(true)})" }

/** §-(\lambda-2)(\lambda-3)^{2}§: the leading coefficient (−1)^n times the root factors. */
internal fun factoredTex(roots: List<Pair<Frac, Int>>, n: Int): String =
    (if (n % 2 == 1) "-" else "") + roots.joinToString("") { (r, k) -> lamFactor(r) + (if (k > 1) "^{$k}" else "") }

/** The entries of §\mathbf{A}-\lambda\mathbf{E}§ as written: "2-\lambda", "-\lambda", "-1-\lambda". */
private fun minusLambda(a: Mat): String = "\\begin{vmatrix}" + a.rows.mapIndexed { i, r -> r.mapIndexed { j, x -> if (i != j) x.tex(true) else if (x.isZero) "-\\lambda" else x.tex(true) + "-\\lambda" }.joinToString("&") }.joinToString("\\\\") + "\\end{vmatrix}"

/** §\mathbf{B}-\lambda\mathbf{E}§ for a number, as written by hand: §\mathbf{B}§, §\mathbf{B}-\mathbf{E}§, §\mathbf{B}+3\mathbf{E}§. */
internal fun bMinus(l: Frac): String = when {
    l.isZero -> "\\mathbf{B}"
    l == Frac.ONE -> "\\mathbf{B}-\\mathbf{E}"
    l == -Frac.ONE -> "\\mathbf{B}+\\mathbf{E}"
    l > Frac.ZERO -> "\\mathbf{B}-${l.tex(true)}\\mathbf{E}"
    else -> "\\mathbf{B}+${(-l).tex(true)}\\mathbf{E}"
}

/** The system of the eigen-subspace of [l]: §(\mathbf{B}-2\mathbf{E})\mathbf{x}=\theta§, §\mathbf{B}\mathbf{x}=\theta§ for 0. */
private fun systemTex(l: Frac) = (if (l.isZero) "\\mathbf{B}" else "(${bMinus(l)})") + "\\mathbf{x}=\\theta"

/** [l] times [v] as written by hand: §\mathbf{x}§, §-\mathbf{x}§, §3\mathbf{x}§. */
private fun timesTex(l: Frac, v: String) = when (l) { Frac.ONE -> v; -Frac.ONE -> "-$v"; else -> l.tex(true) + v }

private fun spectrumTex(vals: List<Frac>) = "\\{" + vals.joinToString(",") { it.tex(true) } + "\\}"
private fun spanTex(vs: List<Vec>) = "\\langle " + vs.joinToString(",") { it.tex() } + "\\rangle"

/** §\det§ of a 3×3 or 4×4 matrix along its line with the most zeros, as written on paper, ending in its value. */
internal fun expansionTex(m: Mat): String {
    val n = m.n
    val lines = (0 until n).flatMap { i -> listOf(true to i, false to i) }
    val (byRow, line) = lines.maxByOrNull { (row, i) -> (0 until n).count { j -> (if (row) m[i, j] else m[j, i]).isZero } }!!
    val cells = (0 until n).map { j -> if (byRow) line to j else j to line }.filter { (i, k) -> !m[i, k].isZero }
    val terms = cells.mapIndexed { idx, (i, k) ->
        val c = (if ((i + k) % 2 == 0) Frac.ONE else -Frac.ONE) * m[i, k]
        val head = when { c == Frac.ONE -> if (idx > 0) "+" else ""; c == -Frac.ONE -> "-"; c > Frac.ZERO -> (if (idx > 0) "+" else "") + c.tex(true) + "\\cdot "; else -> c.tex(true) + "\\cdot " }
        head + m.minor(i, k).vtex()
    }
    // A zero line: the expansion has no term, the determinant is 0 at once.
    return m.vtex() + "=" + (if (terms.isEmpty()) "0" else terms.joinToString("") + "=" + Field.R.detByDefinition(m).tex(true))
}

/* ---- the eigen-subspaces: the student's vectors ----------------------------------------------------------------- */

/**
 * The student's eigenvectors of [a], all eigen-subspaces at once: each vector nonzero and an eigenvector, those of one
 * eigenvalue LN, as many as its geometric multiplicity, and every eigenvalue of [spectrum] has its basis. A wrong vector
 * is named with §\mathbf{B}\mathbf{x}§, so the student sees why.
 */
internal fun judgeEigenBases(a: Mat, spectrum: List<Frac>, entries: List<List<Vec>>): VectorsResult {
    val vs = entries.map { it[0] }
    val first = HashMap<Vec, Int>()
    val lams = vs.map { eigenvalueOf(a, it) }
    val each = vs.mapIndexed { i, v ->
        val earlier = first[v]
        if (earlier == null) first[v] = i
        when {
            v.all { it.isZero } -> "Nulový vektor vlastný nie je (Definice 6.3) a do bázy nepatrí."
            earlier != null -> "Rovnaký vektor ako ${earlier + 1}. v zozname. Dva rovnaké vektory sú LZ, bázou byť nemôžu."
            lams[i] == null -> "§\\mathbf{B}${v.tex()}^T=${Field.R.mulVec(a, v).tex()}^T§ nie je násobkom tohto vektora, vlastný vektor to nie je."
            else -> null
        }
    }.toMutableList()
    if (each.any { it != null }) return VectorsResult(false, m("Takto to bázy vlastných podpriestorov nie sú. Pri vektoroch je napísané prečo."), each.map { it?.let(::m) })
    for (l in spectrum) {
        val mine = vs.indices.filter { lams[it] == l }
        val d = geomMult(a, l)
        val lt = l.tex(true)
        if (mine.isEmpty()) return VectorsResult(false, m("Chýba báza vlastného podpriestoru príslušného §\\lambda=$lt§: vyrieš §${systemTex(l)}§."), each.map { it?.let(::m) })
        val group = mine.map { vs[it] }
        if (Field.R.rank(group) < group.size) {
            val dep = Field.R.dependency(group)!!
            return VectorsResult(false, m("Tvoje vlastné vektory k §\\lambda=$lt§ sú LZ (netriviálna kombinácia s koeficientmi §${dep.tex()}§ dá §\\theta§), bázu netvoria."), each.map { it?.let(::m) })
        }
        if (group.size < d) return VectorsResult(false, m("K §\\lambda=$lt§ máš §${group.size}§ LN vektory, ale vlastný podpriestor má dimenziu §${a.n}-h(${bMinus(l)})=$d§. Chýba ešte §${d - group.size}§."), each.map { it?.let(::m) })
    }
    val extra = vs.indices.firstOrNull { lams[it] !in spectrum }
    if (extra != null) return VectorsResult(false, m("Vektor patrí vlastnému číslu §${lams[extra]!!.tex(true)}§, ale to zo zadania nie je."), each.map { it?.let(::m) })
    return VectorsResult(true, m("Správne: pri každom vlastnom čísle LN vektory z vlastného podpriestoru, toľko, aká je jeho dimenzia. Tvoria jeho bázu."), each.map { null })
}

/* ---- 1. vlastné čísla a bázy vlastných podpriestorov (príklad 1 skúšky) ------------------------------------------ */

val VlastnePostup = postup(
    "Charakteristický polynóm" to "§p_\\mathbf{B}(\\lambda)=\\det(\\mathbf{B}-\\lambda\\mathbf{E})§: od diagonály odčítaj §\\lambda§ a rozvíjaj podľa riadku či stĺpca s nulami.",
    "Vlastné čísla" to "Vlastné čísla sú korene §p_\\mathbf{B}§ (Věta 6.9); exponent koreňového činiteľa je algebraická násobnosť.",
    "Vlastné podpriestory" to "Pre každé §\\lambda§ vyrieš §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§; matica musí byť singulárna, inak je vo výpočte chyba.",
    "Násobnosti" to "§\\nu_g(\\lambda)§ je dimenzia vlastného podpriestoru, §n-h(\\mathbf{B}-\\lambda\\mathbf{E})§; platí §1\\leq\\nu_g\\leq\\nu_a§ (Věta 6.11).",
)

val SpektrumPostup = postup(
    "Vlastné čísla zo zadania" to "Číslo §\\lambda§ je vlastné práve vtedy, keď §\\mathbf{B}-\\lambda\\mathbf{E}§ je singulárna: po GEM má hodnosť menšiu ako §n§.",
    "Vlastné podpriestory" to "Pre každé vlastné číslo vyrieš §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§; dimenzia riešení je §\\nu_g(\\lambda)§.",
    "Algebraické násobnosti" to "§\\sum\\nu_a=n§ (Věta 6.22) a §\\nu_g\\leq\\nu_a§ (Věta 6.11): keď §\\sum\\nu_g=n§, je §\\nu_a=\\nu_g§ pri každom vlastnom čísle.",
)

/** What the exercise is: the matrix, the spectrum as given (or null), and the roots of p_B with ν_a. */
internal class EigenCase(val a: Mat, val given: List<Int>?, val within: Boolean, val roots: List<Pair<Frac, Int>>) {
    val spectrum get() = roots.map { it.first }
}

/** 2×2 as 19. 1. 2026 (M, N) and 31. 1. 2024 (M, N): entries up to 4, two integer eigenvalues up to 3, not diagonal. */
internal fun Random.eigenTwo(): EigenCase {
    while (true) {
        val a = intMatOf(List(2) { List(2) { pick(-4, 4) } })
        if (a[0, 1].isZero && a[1, 0].isZero) continue
        val roots = intRoots(charPoly(a)) ?: continue
        if (roots.size != 2 || roots.any { kotlin.math.abs(it.first.num) > 3 }) continue
        return EigenCase(a, null, false, roots)
    }
}

/**
 * 3×3 as 4. 1. 2024 až 26. 1. 2026 (B): entries up to 4, two or three zeros, a row or column with both entries off the
 * diagonal zero, not triangular; integer eigenvalues up to 3, three different or one double with ν_g = 1 (as all six
 * papers with a double one).
 */
internal fun Random.eigenThree(): EigenCase {
    while (true) {
        val rows = List(3) { MutableList(3) { pick(-4, 4) } }
        val i = nextInt(3); val byRow = nextBoolean()
        for (j in 0 until 3) if (j != i) { if (byRow) rows[i][j] = 0 else rows[j][i] = 0 }
        val a = intMatOf(rows)
        if (a.zeros() !in 2..3 || a.isTriangular()) continue
        val roots = intRoots(charPoly(a)) ?: continue
        if (roots.any { kotlin.math.abs(it.first.num) > 3 }) continue
        if (!(roots.size == 3 || roots.size == 2 && roots.all { (l, k) -> k == 1 || geomMult(a, l) == 1 })) continue
        return EigenCase(a, null, false, roots)
    }
}

/**
 * A given spectrum as 15. 1. 2025 (B ∈ C^{4,4} with σ = {2, 4}, H ∈ C^{3,3} with σ = {−2, 2}) and 14. 1. 2026 (σ ⊆
 * {1, 2, 3}): two eigenvalues from −2..4, diagonalisable (ν_g = ν_a), entries up to 9, at most two zeros and no zero
 * line (the characteristic polynomial is what the given spectrum spares). Built as P·D·P⁻¹ with an integer P of det ±1.
 */
internal fun Random.eigenGiven(): EigenCase {
    while (true) {
        val n = if (nextInt(3) == 0) 3 else 4
        val within = n == 4 && nextBoolean()
        val vals = if (within) listOf(1, 2, 3).shuffled(this).take(2) else (-2..4).shuffled(this).take(2)
        val (m1, m2) = if (n == 3) listOf(2 to 1, 1 to 2).random(this) else listOf(3 to 1, 2 to 2, 1 to 3).random(this)
        val d = List(m1) { vals[0] } + List(m2) { vals[1] }
        var p = unit(n); var pi = unit(n)
        repeat(pick(3, 5)) {
            val (i, j) = (0 until n).shuffled(this).take(2)
            val k = listOf(-2, -1, 1, 2).random(this)
            p = mul(unit(n).mapIndexed { r, row -> row.mapIndexed { c, x -> if (r == i && c == j) k else x } }, p)
            pi = mul(pi, unit(n).mapIndexed { r, row -> row.mapIndexed { c, x -> if (r == i && c == j) -k else x } })
        }
        val a = intMatOf(mul(mul(p, List(n) { i -> List(n) { j -> if (i == j) d[i] else 0 } }), pi))
        if (a.maxAbs() > 9 || a.zeros() > 2 || a.zeroLine() != null) continue
        val roots = intRoots(charPoly(a)) ?: continue
        check(roots.map { it.first.num.toInt() to it.second }.toSet() == setOf(vals[0] to m1, vals[1] to m2)) { "P·D·P⁻¹ lost its spectrum" }
        if (roots.any { (l, k) -> geomMult(a, l) != k }) continue
        return EigenCase(a, if (within) listOf(1, 2, 3) else vals.sorted(), within, roots)
    }
}

internal fun Random.eigenCase(): EigenCase = when (nextInt(4)) { 0 -> eigenTwo(); 3 -> eigenGiven(); else -> eigenThree() }

private fun cells(n: Int) = List(n) { "x_{${it + 1}}" }

fun k6VlastneExercise(r: Random): Exercise = k6VlastneExercise(r.eigenCase())

internal fun k6VlastneExercise(e: EigenCase): Exercise {
    val a = e.a; val n = a.n
    val spectrum = e.spectrum
    val bases = spectrum.map { eigenBasis(a, it) }
    val nuA = e.roots.map { it.second }
    val nuG = bases.map { it.size }
    val matTex = "\\mathbf{B}=${a.tex()}\\in\\mathbb{C}^{$n,$n}"
    val basesPart: (List<Any>) -> Part = { _ ->
        Part("Bázy vlastných podpriestorov, všetky vektory spolu (stačia zložky z \$\\mathbb{R}$):", Answer.Vectors(cells(n), null, 1..n, entry = "vektor",
            check = { en -> judgeEigenBases(a, spectrum, en) }, example = bases.flatten().map { listOf(it) }),
            hint = "Pre každé vlastné číslo §\\lambda§ vyrieš §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ a napíš bázu riešení.", aim = if (e.given == null) 2 else 1)
    }
    val nuGPart: (List<Any>) -> Part = { _ ->
        Part("Geometrické násobnosti:", Answer.Numbers(spectrum.map { "\\nu_g(${it.tex(true)})" }, null, nuG.map { it.q() },
            spectrum.indices.joinToString(", ") { "\$\\nu_g(${spectrum[it].tex(true)})=${nuG[it]}$" }, diagnose = diagnosis(Field.R, nuG.map { it.q() }, listOf(
                nuA.map { it.q() } to "To sú algebraické násobnosti. Geometrická je dimenzia vlastného podpriestoru, §n-h(\\mathbf{B}-\\lambda\\mathbf{E})§ (Definice 6.10).",
            )) { "§\\nu_g(\\lambda)§ je počet vektorov bázy vlastného podpriestoru, teda §n-h(\\mathbf{B}-\\lambda\\mathbf{E})§." }),
            hint = "Geometrická násobnosť je dimenzia vlastného podpriestoru (Definice 6.10).", aim = if (e.given == null) 3 else 1)
    }
    if (e.given == null) {
        val p = charPoly(a)
        val coef = (0..n).map { p.c.getOrNull(it) ?: Frac.ZERO }.reversed()
        val eig = e.roots.flatMap { (l, k) -> List(k) { l } }
        val text = "Mějme matici \$$matTex$. Spočítejte vlastní čísla a báze vlastních podprostorů příslušejících vlastním číslům této matice."
        val labels = (n downTo 0).map { k -> when (k) { 0 -> "1"; 1 -> "\\lambda"; else -> "\\lambda^{$k}" } }
        val polyQ = "\$p_\\mathbf{B}(\\lambda)=" + (n downTo 0).joinToString("+") { k -> "\\square" + when (k) { 0 -> ""; 1 -> "\\lambda"; else -> "\\lambda^{$k}" } } + "$"
        val negRoots = eig.map { -it }.sortedBy { it.num.toDouble() / it.den }
        return Exercise(
            "la1-k6-vlastne", "Vlastné čísla a vlastné podpriestory", "Šablóna zo skúšok 4. 1. 2024 až 26. 1. 2026, príklad 1 (vlastné čísla a bázy vlastných podpriestorov), nové čísla",
            text,
            parts = listOf(
                { _ -> Part(polyQ, Answer.Numbers(labels, null, coef, "\$p_\\mathbf{B}(\\lambda)=${p.tex("\\lambda")}=${factoredTex(e.roots, n)}$", diagnose = diagnosis(Field.R, coef, listOf(
                    (if (n % 2 == 1) coef.map { -it } else null) to "To je §\\det(\\lambda\\mathbf{E}-\\mathbf{B})§. Charakteristický polynóm je §\\det(\\mathbf{B}-\\lambda\\mathbf{E})§ a pri §n=3§ má pri §\\lambda^3§ koeficient §-1§ (Tvrzení 6.8).",
                )) { "Od diagonály odčítaj §\\lambda§ a spočítaj determinant; pri §\\lambda^{$n}§ musí vyjsť §(-1)^{$n}§ (Tvrzení 6.8)." }),
                    hint = "§p_\\mathbf{B}(\\lambda)=\\det(\\mathbf{B}-\\lambda\\mathbf{E})§: rozvíjaj podľa riadku či stĺpca s nulami a roznásob.", aim = 0) },
                { _ -> Part("Vlastné čísla od najmenšieho, každé toľkokrát, aká je jeho algebraická násobnosť:", Answer.Numbers(List(n) { "\\lambda_{${it + 1}}" }, null, eig,
                    "\$\\sigma(\\mathbf{B})=${spectrumTex(spectrum)}$, " + e.roots.joinToString(", ") { (l, k) -> "\$\\nu_a(${l.tex(true)})=$k$" },
                    diagnose = { given ->
                        val g = given.sortedBy { it.num.toDouble() / it.den }
                        if (g == eig) "Čísla aj násobnosti sedia, len ich napíš od najmenšieho."
                        else if (g == negRoots && negRoots != eig) "Znamienka sú naopak: koreň činiteľa §(\\lambda+2)§ je §-2§, koreň §(\\lambda-2)§ je §2§."
                        else if (given.toSet() == eig.toSet()) "Čísla sedia, ale nie ich počet: dvojnásobný koreň píš dvakrát, toľkokrát, aká je algebraická násobnosť."
                        else "Vlastné čísla sú korene §p_\\mathbf{B}(\\lambda)=${factoredTex(e.roots, n)}§ (Věta 6.9); dosadením over, že §p_\\mathbf{B}(\\lambda)=0§."
                    },
                    ok = { given -> given.sortedBy { it.num.toDouble() / it.den } == eig }),
                    hint = "Rozlož §p_\\mathbf{B}§ na koreňové činitele; exponent je algebraická násobnosť.", aim = 1) },
                basesPart,
                nuGPart,
            ),
            postup = VlastnePostup,
            solution = { vlastneSolution(e) },
            hint = "Charakteristický polynóm rozvojom, jeho korene, potom pre každé vlastné číslo sústava §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§.",
        )
    }
    val g = e.given
    val givenTex = if (e.within) "\\sigma(\\mathbf{B})\\subseteq${spectrumTex(g.map { it.q() })}" else "\\sigma(\\mathbf{B})=${spectrumTex(g.map { it.q() })}"
    val nuAPart: (List<Any>) -> Part = { _ ->
        Part("Algebraické násobnosti (bez charakteristického polynómu):", Answer.Numbers(spectrum.map { "\\nu_a(${it.tex(true)})" }, null, nuA.map { it.q() },
            spectrum.indices.joinToString(", ") { "\$\\nu_a(${spectrum[it].tex(true)})=${nuA[it]}$" }, diagnose = { _ ->
                "§\\nu_g(\\lambda)\\leq\\nu_a(\\lambda)§ (Věta 6.11) a §\\sum\\nu_a=$n§ (Věta 6.22). Tvoje §\\nu_g§ dajú spolu §${nuG.sum()}=$n§, takže väčšie §\\nu_a§ byť nemôžu."
            }),
            hint = "Sčítaj geometrické násobnosti a porovnaj so súčtom algebraických, ktorý je §n§ (Věta 6.22).", aim = 2)
    }
    if (e.within) {
        val opts = g.map { "\$$it$" }
        val right = g.indices.filter { g[it].q() in spectrum }.toSet()
        val text = "Mějme matici \$$matTex$, o které víme, že \$$givenTex$. Nalezněte báze vlastních podprostorů příslušejících vlastním číslům této matice."
        return Exercise(
            "la1-k6-vlastne", "Vlastné čísla a vlastné podpriestory", "Šablóna zo skúšok 14. 1. 2026 (varianty Jarník a Kurzweil), príklad 1, nové čísla",
            text,
            parts = listOf(
                { _ -> Part("Ktoré z čísel zo zadania sú vlastné čísla matice \$\\mathbf{B}$?", Answer.Pick(opts, 1..g.size, { it == right }) { picked ->
                    val wrongIn = picked - right; val missing = right - picked
                    when {
                        wrongIn.isNotEmpty() -> "Pre §${g[wrongIn.first()]}§ je §${bMinus(g[wrongIn.first()].q())}§ regulárna (hodnosť §$n§), sústava má len riešenie §\\theta§: vlastné číslo to nie je."
                        missing.isNotEmpty() -> "Pre §${g[missing.first()]}§ má §${bMinus(g[missing.first()].q())}§ hodnosť menšiu ako §$n§, takže sústava má nenulové riešenie: je to vlastné číslo."
                        else -> "Správne: singulárna je §\\mathbf{B}-\\lambda\\mathbf{E}§ práve pre §\\lambda\\in${spectrumTex(spectrum)}§."
                    }
                }, hint = "Pre každé číslo zo zadania urči hodnosť §\\mathbf{B}-\\lambda\\mathbf{E}§; vlastné je, keď je menšia ako §$n§.", aim = 0) },
                basesPart,
                nuAPart,
            ),
            postup = SpektrumPostup,
            solution = { spektrumSolution(e) },
            hint = "Pre každé číslo zo zadania GEM na §\\mathbf{B}-\\lambda\\mathbf{E}§: singulárna znamená vlastné číslo a riešenia dajú bázu.",
        )
    }
    val text = "Uvažujme matici \$$matTex$, která má spektrum \$$givenTex$. Nalezněte báze vlastních podprostorů příslušejících vlastním číslům této matice a geometrické násobnosti vlastních čísel. Bez spočítání charakteristického polynomu zdůvodněte, čemu jsou rovny algebraické násobnosti vlastních čísel matice \$\\mathbf{B}$."
    return Exercise(
        "la1-k6-vlastne", "Vlastné čísla a vlastné podpriestory", "Šablóna zo skúšok 15. 1. 2025 (varianty Bolzano a Kurzweil), príklad 1 A a D, nové čísla",
        text,
        parts = listOf(basesPart, nuGPart, nuAPart),
        postup = SpektrumPostup,
        solution = { spektrumSolution(e) },
        hint = "Pre každé vlastné číslo GEM na §\\mathbf{B}-\\lambda\\mathbf{E}§; algebraické násobnosti zo súčtov (Věty 6.11 a 6.22).",
    )
}

/** GEM on B − λE and the basis it gives, one step under [aim]. */
private fun SolutionScope.subspaceStep(aim: Aim, a: Mat, l: Frac) {
    val m = shifted(a, l)
    val e = Field.R.echelon(m)
    val basis = eigenBasis(a, l)
    val lt = l.tex(true)
    val minus = bMinus(l)
    aim("§\\lambda=$lt§: §$minus§ má po GEM hodnosť §${e.rank}§, riešenia §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ majú dimenziu §${a.n - e.rank}§.",
        listOf(Formula(GemWalk.of(e)), Formula("\\text{báza: }" + basis.joinToString(",\\ ") { it.tex() } + ",\\quad " + spanTex(basis))))
}

private fun vlastneSolution(e: EigenCase): Solution {
    val (poly, eig, sub, mult) = VlastnePostup
    val a = e.a; val n = a.n
    val p = charPoly(a)
    return VlastnePostup.solve {
        if (n == 2) poly("Od diagonály odčítam §\\lambda§ a determinant §2\\times 2§ spočítam krížom.", "p_\\mathbf{B}(\\lambda)=" + minusLambda(a) + "=${p.tex("\\lambda")}=${factoredTex(e.roots, n)}")
        else {
            val k = a.zeroLine()!!
            val row = (0 until n).all { j -> j == k || a[k, j].isZero }
            val d = a[k, k]
            val rest = a.minor(k, k)
            val restP = charPoly(rest)
            poly("Od diagonály odčítam §\\lambda§ a rozvíjam podľa ${k + 1}. ${if (row) "riadku" else "stĺpca"}, lebo mimo diagonály má nuly a ostane jediný sčítanec (Věta 5.34).",
                "p_\\mathbf{B}(\\lambda)=" + minusLambda(a) + "=" + (if (d.isZero) "-\\lambda" else "(${d.tex(true)}-\\lambda)") + "\\cdot" + minusLambda(rest),
                "p_\\mathbf{B}(\\lambda)=" + (if (d.isZero) "-\\lambda" else "(${d.tex(true)}-\\lambda)") + "(${restP.tex("\\lambda")})=${factoredTex(e.roots, n)}")
        }
        eig("Vlastné čísla sú korene §p_\\mathbf{B}§, lebo práve pri nich je §\\mathbf{B}-\\lambda\\mathbf{E}§ singulárna (Věta 6.9). Exponenty činiteľov sú algebraické násobnosti.",
            "\\sigma(\\mathbf{B})=${spectrumTex(e.spectrum)},\\quad " + e.roots.joinToString(",\\ ") { (l, k) -> "\\nu_a(${l.tex(true)})=$k" })
        for (l in e.spectrum) subspaceStep(sub, a, l)
        mult("Geometrická násobnosť je dimenzia vlastného podpriestoru, počet vektorov jeho bázy. Sedí to, lebo vždy §1\\leq\\nu_g\\leq\\nu_a§ (Věta 6.11).",
            e.spectrum.joinToString(",\\ ") { l -> "\\nu_g(${l.tex(true)})=${geomMult(a, l)}" })
    }
}

private fun spektrumSolution(e: EigenCase): Solution {
    val (which, sub, alg) = SpektrumPostup
    val a = e.a; val n = a.n
    return SpektrumPostup.solve {
        if (e.within) {
            val not = e.given!!.map { it.q() }.filter { it !in e.spectrum }
            which("Pre každé číslo zo zadania urobím GEM na §\\mathbf{B}-\\lambda\\mathbf{E}§. Vlastné je, keď je matica singulárna, lebo len vtedy má sústava nenulové riešenie (Věta 6.9).",
                not.map { l -> Formula(GemWalk.of(Field.R.echelon(shifted(a, l))), "§h(${bMinus(l)})=$n§: §${l.tex(true)}§ nie je vlastné číslo") })
        } else which("Spektrum je dané, §\\sigma(\\mathbf{B})=${spectrumTex(e.spectrum)}§; pre každé vlastné číslo hľadám vlastný podpriestor.", "\\sigma(\\mathbf{B})=${spectrumTex(e.spectrum)}")
        for (l in e.spectrum) subspaceStep(sub, a, l)
        val nuG = e.spectrum.map { geomMult(a, it) }
        alg("Geometrické násobnosti dajú spolu §${nuG.joinToString("+")}=$n§. Keďže §\\nu_g\\leq\\nu_a§ (Věta 6.11) a §\\sum\\nu_a=$n§ (Věta 6.22), je §\\nu_a=\\nu_g§.",
            e.spectrum.indices.joinToString(",\\ ") { "\\nu_a(${e.spectrum[it].tex(true)})=\\nu_g(${e.spectrum[it].tex(true)})=${nuG[it]}" })
    }
}

/* ---- 2. je daný vektor vlastný? (skúšky 27. 1. 2025, príklad 2 D, a 26. 1. 2026, príklad 4 C) ------------------- */

val VektorPostup = postup(
    "Vynásob" to "Spočítaj §\\mathbf{B}\\mathbf{x}§ a §\\mathbf{B}\\mathbf{y}§: §i§-tá zložka je §i§-tý riadok §\\mathbf{B}§ krát vektor.",
    "Porovnaj s násobkom" to "Vektor je vlastný práve vtedy, keď je nenulový a §\\mathbf{B}\\mathbf{x}=\\lambda\\mathbf{x}§ pre nejaké §\\lambda§ (Definice 6.3).",
    "Záver" to "Pri vlastnom vektore napíš, ktorému vlastnému číslu prislúcha: to §\\lambda§, ktorým sa vektor násobí.",
)

internal class VectorCase(val b: Mat, val x: Vec, val y: Vec, val xIs: Boolean, val lambda: Frac)

/**
 * As 26. 1. 2026 (Riemann, C) and 27. 1. 2025 (Möbius, D): a 4×4 matrix with entries up to 4, four to eight zeros and
 * no zero row or column; two nonzero vectors with entries from −1..2, two or three of them nonzero; exactly one is an
 * eigenvector, of an integer eigenvalue 1 ≤ |λ| ≤ 3. Built with one column chosen so that B v = λ v.
 */
internal fun Random.vectorCase(): VectorCase {
    val digits = listOf(-1, 0, 0, 1, 2)
    while (true) {
        val rows = List(4) { MutableList(4) { if (nextInt(5) < 2) 0 else pick(-4, 4) } }
        val v = List(4) { digits.random(this) }
        if (v.count { it != 0 } !in 2..3) continue
        val js = (0 until 4).filter { kotlin.math.abs(v[it]) == 1 }
        if (js.isEmpty()) continue
        val j = js.random(this)
        val l = listOf(-3, -2, -1, 1, 2, 3).random(this)
        for (i in 0 until 4) rows[i][j] = (l * v[i] - (0 until 4).filter { it != j }.sumOf { rows[i][it] * v[it] }) * v[j]
        val b = intMatOf(rows)
        if (b.maxAbs() > 4 || b.zeros() !in 4..8 || b.hasZeroRowOrColumn()) continue
        val w = List(4) { digits.random(this) }
        if (w.count { it != 0 } !in 2..3) continue
        val vv = v.map { it.q() }; val wv = w.map { it.q() }
        if (eigenvalueOf(b, wv) != null || Field.R.rank(listOf(vv, wv)) < 2) continue
        check(eigenvalueOf(b, vv) == l.q())
        val xIs = nextBoolean()
        return if (xIs) VectorCase(b, vv, wv, true, l.q()) else VectorCase(b, wv, vv, false, l.q())
    }
}

fun k6VektorExercise(r: Random): Exercise {
    val c = r.vectorCase()
    val b = c.b
    val bx = Field.R.mulVec(b, c.x); val by = Field.R.mulVec(b, c.y)
    val bt = Mat(b.rows.indices.map { j -> b.rows.map { it[j] } })
    fun mulPart(name: String, v: Vec, bv: Vec): (List<Any>) -> Part = { _ ->
        Part("\$\\mathbf{B}\\mathbf{$name}=$", Answer.Numbers(List(4) { "(\\mathbf{B}\\mathbf{$name})_{${it + 1}}" }, null, bv, "\$\\mathbf{B}\\mathbf{$name}=${bv.tex()}$",
            diagnose = diagnosis(Field.R, bv, listOf(Field.R.mulVec(bt, v) to "Násobil si stĺpcami: §i§-tá zložka §\\mathbf{B}\\mathbf{$name}§ je §i§-tý riadok §\\mathbf{B}§ krát §\\mathbf{$name}§.")) {
                "§i§-tá zložka je súčet súčinov §i§-tého riadku §\\mathbf{B}§ so zložkami §\\mathbf{$name}=${v.tex()}§."
            }), hint = "Riadok matice krát vektor, zložku po zložke.", aim = 0)
    }
    val opts = listOf("Len \$\\mathbf{x}$", "Len \$\\mathbf{y}$", "Oba", "Žiadny")
    val correct = if (c.xIs) 0 else 1
    val eig = if (c.xIs) "x" else "y"; val non = if (c.xIs) "y" else "x"
    val nonV = if (c.xIs) c.y else c.x; val nonB = if (c.xIs) by else bx
    val text = "Rozhodněte pro vektory \$\\mathbf{x} = ${c.x.tex()}$ a \$\\mathbf{y} = ${c.y.tex()}$, zda jsou vlastními vektory příslušnými nějakým vlastním číslům následující matice \$\\mathbf{B}$. Případně určete, kterému vlastnímu číslu vektor přísluší. \$\\mathbf{B}=${b.tex()}\\in\\mathbb{C}^{4,4}$."
    val lt = c.lambda.tex(true)
    return Exercise(
        "la1-k6-vektor", "Je daný vektor vlastný?", "Šablóna zo skúšok 27. 1. 2025 (príklad 2 D) a 26. 1. 2026 (variant Riemann, príklad 4 C), nové čísla",
        text,
        parts = listOf(
            mulPart("x", c.x, bx),
            mulPart("y", c.y, by),
            { _ -> Part("Ktoré z vektorov sú vlastné vektory matice \$\\mathbf{B}$?", Answer.Choice(opts, correct,
                "\$\\mathbf{B}\\mathbf{$eig}=${timesTex(c.lambda, "\\mathbf{$eig}")}$, ale \$\\mathbf{B}\\mathbf{$non}=${nonB.tex()}$ nie je násobkom \$\\mathbf{$non}$.",
                wrong = mapOf(
                    (1 - correct) to "§\\mathbf{B}\\mathbf{$non}=${nonB.tex()}§ nie je §\\lambda\\cdot${nonV.tex()}§ pre žiadne §\\lambda§, vlastný vektor to nie je.".replace('§', '$'),
                    2 to "§\\mathbf{$non}§ vlastný nie je: §\\mathbf{B}\\mathbf{$non}=${nonB.tex()}§ nie je jeho násobkom.".replace('§', '$'),
                    3 to "§\\mathbf{B}\\mathbf{$eig}=${timesTex(c.lambda, "\\mathbf{$eig}")}§ a §\\mathbf{$eig}\\neq\\theta§, takže §\\mathbf{$eig}§ vlastný je (Definice 6.3).".replace('§', '$'),
                )), hint = "Vlastný je nenulový vektor, ktorý sa násobením maticou len vynásobí číslom.", aim = 1) },
            { _ -> Part("Ktorému vlastnému číslu ten vlastný vektor prislúcha?", Answer.Numbers(listOf("\\lambda"), null, listOf(c.lambda), "\$\\lambda=$lt$",
                diagnose = { "Porovnaj §\\mathbf{B}\\mathbf{$eig}§ s §\\mathbf{$eig}§ v nenulovej zložke: §\\lambda§ je ich podiel a v ostatných nenulových zložkách vyjde rovnaký." }),
                hint = "§\\lambda§ je číslo, ktorým sa vlastný vektor násobením maticou vynásobí.", aim = 2) },
        ),
        postup = VektorPostup,
        solution = {
            val (times, compare, end) = VektorPostup
            VektorPostup.solve {
                times("Vynásobím maticou oba vektory.", "\\mathbf{B}\\mathbf{x}=${bx.tex()},\\quad \\mathbf{B}\\mathbf{y}=${by.tex()}")
                compare("§\\mathbf{B}\\mathbf{$eig}=${timesTex(c.lambda, (if (c.xIs) c.x else c.y).tex())}§, ale §\\mathbf{B}\\mathbf{$non}§ nie je násobkom §\\mathbf{$non}§.",
                    "\\mathbf{B}\\mathbf{$eig}=${timesTex(c.lambda, "\\mathbf{$eig}")},\\quad \\mathbf{B}\\mathbf{$non}\\neq\\lambda\\mathbf{$non}\\ \\text{pre každé }\\lambda")
                end("§\\mathbf{$eig}§ je vlastný vektor príslušný vlastnému číslu §$lt§; §\\mathbf{$non}§ vlastný vektor nie je.", "\\mathbf{$eig}:\\ \\lambda=$lt")
            }
        },
        hint = "Vynásob maticou oba vektory a porovnaj výsledok s násobkom vektora.",
    )
}

/* ---- 3. je dané číslo vlastné? (skúšky 26. 1. 2026, variant Hilbert, a 2. 2. 2026, príklad 4 D) ------------------ */

val CisloPostup = postup(
    "Odčítaj od diagonály" to "Číslo §\\alpha§ je vlastné práve vtedy, keď §\\det(\\mathbf{B}-\\alpha\\mathbf{E})=0§ (Věta 6.9).",
    "Determinant" to "§\\det(\\mathbf{B}-\\alpha\\mathbf{E})§ rozvojom podľa riadku či stĺpca s najviac nulami (Věta 5.34).",
    "Záver" to "Nulový determinant znamená vlastné číslo, nenulový nie.",
)

internal class NumberCase(val b: Mat, val alpha: Frac, val beta: Frac) {
    val da get() = Field.R.detByDefinition(shifted(b, alpha))
    val db get() = Field.R.detByDefinition(shifted(b, beta))
}

/**
 * As 26. 1. 2026 (Hilbert, D: α = 2, β = 3) and 2. 2. 2026 (Bolzano, D: α = −1, β = 0): a 4×4 matrix with entries up to
 * 3, six to eight zeros and no zero row or column; two different integers from −3..3, exactly one an eigenvalue.
 */
internal fun Random.numberCase(): NumberCase {
    while (true) {
        val b = intMatOf(List(4) { List(4) { if (nextBoolean()) 0 else listOf(-3, -2, -1, 1, 2, 3).random(this) } })
        if (b.zeros() !in 6..8 || b.hasZeroRowOrColumn()) continue
        val p = charPoly(b)
        val roots = (-3..3).filter { p.eval(it.q()).isZero }
        if (roots.isEmpty() || roots.size == 7) continue
        val yes = roots.random(this); val no = (-3..3).filter { it !in roots }.random(this)
        return if (nextBoolean()) NumberCase(b, yes.q(), no.q()) else NumberCase(b, no.q(), yes.q())
    }
}

fun k6CisloExercise(r: Random): Exercise {
    val c = r.numberCase()
    val b = c.b
    val at = c.alpha.tex(true); val bt = c.beta.tex(true)
    val text = "Rozhodněte, zda jsou \$\\alpha=$at$ a \$\\beta=$bt$ vlastními čísly matice \$\\mathbf{B}=${b.tex()}\\in\\mathbb{C}^{4,4}$."
    fun detPart(name: String, v: Frac, d: Frac): (List<Any>) -> Part = { _ ->
        val plus = Field.R.detByDefinition(shifted(b, -v))
        Part("\$\\det(\\mathbf{B}-\\$name\\mathbf{E})=$", Answer.Numbers(listOf("\\det(\\mathbf{B}-\\$name\\mathbf{E})"), null, listOf(d), "\$\\det(\\mathbf{B}-\\$name\\mathbf{E})=${d.tex(true)}$",
            diagnose = diagnosis(Field.R, listOf(d), listOf(listOf(plus) to "To je §\\det(\\mathbf{B}+\\$name\\mathbf{E})§: od diagonály treba §\\$name§ odčítať, nie pripočítať.")) {
                "Od každého prvku diagonály odčítaj §\\$name=${v.tex(true)}§ a determinant rozviň podľa riadku či stĺpca s najviac nulami."
            }), hint = "Odčítaj §\\$name§ od diagonály a rozvíjaj podľa riadku či stĺpca s nulami.", aim = 1)
    }
    val opts = listOf("Len \$\\alpha$", "Len \$\\beta$", "Obe", "Ani jedno")
    val alphaIs = c.da.isZero
    val correct = if (alphaIs) 0 else 1
    val yesN = if (alphaIs) "\\alpha" else "\\beta"; val noN = if (alphaIs) "\\beta" else "\\alpha"
    val noD = if (alphaIs) c.db else c.da
    return Exercise(
        "la1-k6-cislo", "Je dané číslo vlastné?", "Šablóna zo skúšok 26. 1. 2026 (variant Hilbert) a 2. 2. 2026 (variant Bolzano), príklad 4 D, nové čísla",
        text,
        parts = listOf(
            detPart("alpha", c.alpha, c.da),
            detPart("beta", c.beta, c.db),
            { _ -> Part("Která z čísel \$\\alpha$, \$\\beta$ jsou vlastní čísla matice \$\\mathbf{B}$?", Answer.Choice(opts, correct,
                "\$\\det(\\mathbf{B}-$yesN\\mathbf{E})=0$, ale \$\\det(\\mathbf{B}-$noN\\mathbf{E})=${noD.tex(true)}\\neq 0$ (Věta 6.9).",
                wrong = mapOf(
                    (1 - correct) to "§\\det(\\mathbf{B}-$noN\\mathbf{E})=${noD.tex(true)}\\neq 0§, takže §$noN§ nie je koreň §p_\\mathbf{B}§ ani vlastné číslo (Věta 6.9).".replace('§', '$'),
                    2 to "§\\det(\\mathbf{B}-$noN\\mathbf{E})\\neq 0§: matica je regulárna a §$noN§ vlastné číslo nie je.".replace('§', '$'),
                    3 to "§\\det(\\mathbf{B}-$yesN\\mathbf{E})=0§, takže §$yesN§ je koreň charakteristického polynómu, teda vlastné číslo (Věta 6.9).".replace('§', '$'),
                )), hint = "Vlastné je to číslo, pri ktorom je §\\det(\\mathbf{B}-\\lambda\\mathbf{E})=0§.", aim = 2) },
        ),
        postup = CisloPostup,
        solution = {
            val (sub, det, end) = CisloPostup
            CisloPostup.solve {
                sub("Číslo je vlastné práve vtedy, keď je koreňom §p_\\mathbf{B}§, teda keď §\\det(\\mathbf{B}-\\lambda\\mathbf{E})=0§ (Věta 6.9).",
                    "${bMinus(c.alpha)}=${shifted(b, c.alpha).tex()},\\quad ${bMinus(c.beta)}=${shifted(b, c.beta).tex()}")
                det("Determinanty rozvíjam podľa riadku či stĺpca s najviac nulami, lebo nulové prvky sčítance nedajú (Věta 5.34).",
                    "\\det(\\mathbf{B}-\\alpha\\mathbf{E})=" + expansionTex(shifted(b, c.alpha)), "\\det(\\mathbf{B}-\\beta\\mathbf{E})=" + expansionTex(shifted(b, c.beta)))
                end("§\\det(\\mathbf{B}-$yesN\\mathbf{E})=0§, preto §$yesN§ je vlastné číslo; §$noN§ nie je.", "$yesN\\in\\sigma(\\mathbf{B}),\\quad $noN\\notin\\sigma(\\mathbf{B})")
            }
        },
        hint = "Pre každé číslo determinant §\\mathbf{B}-\\lambda\\mathbf{E}§: nula znamená vlastné číslo (Věta 6.9).",
    )
}

/* ---- the eigenvalues on a generated exam ------------------------------------------------------------------------ */

/**
 * Príklad 1 of the exams without its diagonalisation (not lectured yet): the eigenvalues and the bases of the
 * eigen-subspaces of a matrix in one of the papers' shapes, with the papers' lines: the characteristic polynomial, its
 * roots with ν_a, the bases; for a given spectrum the eigenvalues among it, the bases and ν_a.
 */
internal fun k6GeneratedProblem(r: Random): PaperProblem {
    val e = r.eigenCase()
    val ex = k6VlastneExercise(e)
    val bases = e.spectrum.joinToString("; ") { l -> "§\\lambda=${l.tex(true)}§: " + eigenBasis(e.a, l).joinToString(", ") { "§${it.tex()}§" } }
    val rubric = if (e.given == null) listOf(
        Rubric("Vlastné čísla s úplným odôvodnením, spravidla ako korene §\\det(\\mathbf{B}-\\lambda\\mathbf{E})§ (rozvoj, Sarrus či krížom)".replace('§', '$'), 4, "la1-k6-vlastne"),
        Rubric("Bázy vlastných podpriestorov z §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ pre každé vlastné číslo".replace('§', '$'), 3, "la1-k6-vlastne"),
    ) else if (e.within) listOf(
        // 14. 1. 2026 asks only the bases (and the diagonalisation, which waits)
        Rubric("Ktoré z čísel zo zadania sú vlastné: hodnosť či determinant §\\mathbf{B}-\\lambda\\mathbf{E}§".replace('§', '$'), 2, "la1-k6-vlastne"),
        Rubric("Bázy vlastných podpriestorov z §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ pre každé vlastné číslo".replace('§', '$'), 5, "la1-k6-vlastne"),
    ) else listOf(
        // 15. 1. 2025 asks the bases with ν_g (A) and ν_a without the characteristic polynomial (D)
        Rubric("Bázy vlastných podpriestorov z §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ pre každé vlastné číslo".replace('§', '$'), 3, "la1-k6-vlastne"),
        Rubric("Geometrické násobnosti: dimenzie vlastných podpriestorov", 2, "la1-k6-vlastne"),
        Rubric("Algebraické násobnosti bez charakteristického polynómu, s odôvodnením (napr. zo súčtu geometrických, Věty 6.11 a 6.22)", 2, "la1-k6-vlastne"),
    )
    val answer = "§\\sigma(\\mathbf{B})=${spectrumTex(e.spectrum)}§, " + e.roots.joinToString(", ") { (l, k) -> "§\\nu_a(${l.tex(true)})=$k§" } + "; bázy: $bases."
    return paperProblem(1, "Vlastné čísla a vlastné podpriestory", 25, listOf(
        PaperPart("", ex.prompt, 7, rubric, ex.solution(emptyList()), answer.replace('§', '$'), estimate = false),
    ))
}

internal val K6Generators: Map<String, (Random) -> Exercise> = mapOf(
    "la1-k6-vlastne" to ::k6VlastneExercise,
    "la1-k6-vektor" to ::k6VektorExercise,
    "la1-k6-cislo" to ::k6CisloExercise,
)

internal val K6Templates = listOf(
    TemplateInfo("la1-k6-vlastne", "Vlastné čísla a vlastné podpriestory", "Charakteristický polynóm, vlastné čísla s násobnosťami a bázy vlastných podpriestorov, matica §2\\times 2§ až §4\\times 4§; skúška"),
    TemplateInfo("la1-k6-vektor", "Je daný vektor vlastný?", "Dva vektory a matica §4\\times 4§: ktorý je vlastný a ku ktorému vlastnému číslu; skúška"),
    TemplateInfo("la1-k6-cislo", "Je dané číslo vlastné?", "Dve čísla a matica §4\\times 4§: §\\det(\\mathbf{B}-\\lambda\\mathbf{E})§ rozvojom; skúška"),
)
