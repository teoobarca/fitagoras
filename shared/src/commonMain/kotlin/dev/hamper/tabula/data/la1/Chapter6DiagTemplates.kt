package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.*
import kotlin.random.Random

/*
 * Similarity and diagonalisation (kapitola 6 from Definice 6.25), only in the shapes the regular exams drew
 * (Chapter6DiagTest pins them to the papers):
 *  - la1-k6-diag, príklad 1 "rozhodněte, zda je matice diagonalizovatelná; pokud ano, nalezněte D a P": the 3×3 matrix
 *    with a line of zeros of 4. 1. 2024 až 26. 1. 2026 in the paper's relation (PD = BP Riemann 2026, DP = PB Eukleides
 *    2026, DQ = QB Dirichlet 2025 and 2024, Abel 2024), and the given spectrum of 14. 1. 2026 and 15. 1. 2025 ("jaký
 *    vztah podobnosti platí");
 *  - la1-k6-mocnina, two 2×2 matrices of 19. 1. 2026 (Tarski: spectra differ, det equal, N^k) and 31. 1. 2024
 *    (Frobenius: the same spectrum, the relation between them), and A^k from two eigenpairs (17. 1. 2024, Boole E).
 * Everything exact over Q with the eigen maths of Chapter6Templates.kt. The student's own D and P are judged by their
 * property (BP = PD column by column, P regular), never against one sample.
 */

/* ---- exact maths and how it is written -------------------------------------------------------------------------- */

private fun diagMat(d: List<Frac>) = Mat(d.indices.map { i -> d.indices.map { j -> if (i == j) d[i] else Frac.ZERO } })
internal fun diagTex(d: List<Frac>): String = diagMat(d).tex()

/** The eigenvalues, each as often as its ν_a, ascending. */
internal fun EigenCase.eigenvalues(): List<Frac> = roots.flatMap { (l, k) -> List(k) { l } }

/** Columns for the diagonal [d]: the i-th an eigenvector of d_i, the bases of the eigen-subspaces used in order. */
internal fun columnsFor(a: Mat, d: List<Frac>): List<Vec> {
    val left = d.distinct().associateWith { eigenBasis(a, it).toMutableList() }
    return d.map { left.getValue(it).removeAt(0) }
}

/** §2^k§, §(-1)^k§; null for 1 (its power is 1). */
private fun powTex(l: Frac): String? = when { l == Frac.ONE -> null; l < Frac.ZERO -> "(${l.tex(true)})^k"; else -> "${l.tex(true)}^k" }

/** c·λ1^k + d·λ2^k as written by hand. */
private fun sumTex(terms: List<Pair<Frac, Frac>>): String {
    val parts = terms.filter { !it.first.isZero }.map { (c, l) ->
        val pw = powTex(l)
        when { pw == null -> c.tex(true); c == Frac.ONE -> pw; c == -Frac.ONE -> "-$pw"; else -> c.tex(true) + "\\cdot " + pw }
    }
    return if (parts.isEmpty()) "0" else parts.joinToString("+").replace("+-", "-")
}

/**
 * The student's columns of a matrix S with §\mathbf{B}\mathbf{S}=\mathbf{S}\mathbf{D}§ for their own diagonal [d]: each
 * column nonzero and an eigenvector of the number at its place on the diagonal, all of them LN (S regular). [x] names
 * the matrix, [s] the one whose columns these are (§\mathbf{P}§, §\mathbf{P}^{-1}§, §\mathbf{Q}^{-1}§).
 */
internal fun judgeColumns(a: Mat, d: List<Frac>, entries: List<List<Vec>>, x: String = "B", s: String = "\\mathbf{P}"): VectorsResult {
    val vs = entries.map { it[0] }
    val each = vs.mapIndexed { i, v ->
        val di = d.getOrNull(i)
        val av = Field.R.mulVec(a, v)
        when {
            v.all { it.isZero } -> "Nulový stĺpec: vlastný vektor nulový nie je a regulárna matica nulový stĺpec nemá."
            di == null -> null
            av != v.map { it * di } -> "§\\mathbf{$x}${v.tex()}^T=${av.tex()}^T§, nie §${timesTex(di, v.tex() + "^T")}§: ${i + 1}. stĺpec musí byť vlastný vektor k §${di.tex(true)}§, ${i + 1}. číslu na diagonále §\\mathbf{D}§."
            else -> null
        }
    }
    if (each.any { it != null }) return VectorsResult(false, m("Takto §\\mathbf{$x}$s=$s\\mathbf{D}§ neplatí. Pri stĺpcoch je napísané prečo."), each.map { it?.let(::m) })
    if (Field.R.rank(vs) < vs.size) {
        val dep = Field.R.dependency(vs)!!
        return VectorsResult(false, m("Stĺpce sú LZ (kombinácia s koeficientmi §${dep.tex()}§ dá §\\theta§), takže §$s§ nie je regulárna. K viacnásobnému vlastnému číslu patria LN vektory z bázy jeho vlastného podpriestoru."), each.map { null })
    }
    return VectorsResult(true, m("Správne: §\\mathbf{$x}$s=$s\\mathbf{D}§ po stĺpcoch a stĺpce sú LN, takže §$s§ je regulárna."), each.map { null })
}

/* ---- 1. diagonalizovateľnosť (príklad 1 skúšky) ------------------------------------------------------------------ */

/**
 * The relation the paper asks for: [rel] as printed, [letter] its matrix, [cols] the matrix whose columns are the
 * eigenvectors (Poznámka 6.41: §\mathbf{BS}=\mathbf{SD}§ for S with them), [ask] the paper's question.
 */
internal enum class Vztah(val letter: String, val rel: String, val cols: String, val ask: String, val src: String) {
    PD("P", "\\mathbf{PD} = \\mathbf{BP}", "\\mathbf{P}", "Dále rozhodněte, zda je tato matice diagonalizovatelná.", "26. 1. 2026 (variant Riemann)"),
    DP("P", "\\mathbf{DP} = \\mathbf{PB}", "\\mathbf{P}^{-1}", "Dále rozhodněte, jestli je zadaná matice diagonalizovatelná.", "14. 1. 2026 (variant Eukleides)"),
    DQ("Q", "\\mathbf{DQ} = \\mathbf{QB}", "\\mathbf{Q}^{-1}", "Dále rozhodněte, jestli je tato matice diagonalizovatelná.", "6. 1. 2025 a 4. 1. 2024 (varianty Dirichlet a Abel)"),
    /** "Napište, jaký vztah podobnosti platí": the student picks it, §\mathbf{B}=\mathbf{PDP}^{-1}§. */
    VOLNY("P", "\\mathbf{B} = \\mathbf{PDP}^{-1}", "\\mathbf{P}", "", "14. 1. 2026 (varianty Jarník a Kurzweil) a 15. 1. 2025 (varianty Bolzano a Kurzweil)"),
}

internal class DiagCase(val e: EigenCase, val v: Vztah) {
    val diagonalisable get() = e.roots.all { (l, k) -> geomMult(e.a, l) == k }
}

/** 3×3 with a line of zeros in one of the papers' relations (6 of 10), or a given spectrum (4 of 10). */
internal fun Random.diagCase(): DiagCase =
    if (nextInt(5) < 3) DiagCase(eigenThree(), listOf(Vztah.PD, Vztah.DP, Vztah.DQ).random(this)) else DiagCase(eigenGiven(), Vztah.VOLNY)

/** The task as the paper words it, in slices: the eigen part, then the diagonalisation (a generated paper grades them apart). */
internal fun diagSlices(c: DiagCase): List<String> {
    val e = c.e
    val n = e.a.n
    val matTex = matTexOf(e.a)
    return when {
        e.given == null -> listOf(
            "Mějme matici §$matTex§. Spočítejte vlastní čísla a báze vlastních podprostorů příslušejících vlastním číslům této matice.",
            "${c.v.ask} Pokud ano, nalezněte §\\mathbf{D}, \\mathbf{${c.v.letter}} \\in \\mathbb{C}^{$n,$n}§, §\\mathbf{D}§ diagonální a §\\mathbf{${c.v.letter}}§ regulární, takové, že §${c.v.rel}§." +
                (if (c.v == Vztah.PD) " Pozor na pořadí." else "") + " Případné inverzní matice nemusíte dopočítávat.",
        )
        e.within -> listOf(
            "Mějme matici §$matTex§, o které víme, že §${givenTexOf(e)}§. Nalezněte báze vlastních podprostorů příslušejících vlastním číslům této matice.",
            "Pokud je tato matice diagonalizovatelná, napište, jaké diagonální matici je podobná a jaký „vztah podobnosti“ pro tuto matici platí. Dále určete další matice v tomto vztahu. Případné inverze nemusíte dopočítávat.",
        )
        else -> listOf(
            "Uvažujme matici §$matTex§, která má spektrum §${givenTexOf(e)}§. A) Nalezněte báze vlastních podprostorů příslušejících vlastním číslům této matice a geometrické násobnosti vlastních čísel.",
            "B) Dále rozhodněte, jestli je daná matice diagonalizovatelná.",
            "C) Pokud ano, nalezněte diagonální matici, které je §\\mathbf{B}§ podobná, a napište vztah podobnosti a identifikujte matice v tomto vztahu. Případné inverzní matice nemusíte dopočítávat.",
            "D) Bez spočítání charakteristického polynomu zdůvodněte, čemu jsou rovny algebraické násobnosti vlastních čísel matice §\\mathbf{B}§.",
        )
    }.map(::m)
}

val DiagPostup = postup(
    "Vlastné čísla" to "Korene §p_\\mathbf{B}(\\lambda)=\\det(\\mathbf{B}-\\lambda\\mathbf{E})§ s algebraickými násobnosťami; pri danom spektre stačí zistiť, pri ktorých číslach je §\\mathbf{B}-\\lambda\\mathbf{E}§ singulárna.",
    "Vlastné podpriestory" to "Pre každé §\\lambda§ vyrieš §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§; počet vektorov bázy je §\\nu_g(\\lambda)§.",
    "Diagonalizovateľnosť" to "Diagonalizovateľná je práve vtedy, keď pri každom vlastnom čísle §\\nu_g(\\lambda)=\\nu_a(\\lambda)§ (Věta 6.38).",
    "Vzťah podobnosti" to "Na diagonálu §\\mathbf{D}§ vlastné čísla, do stĺpcov matice ich vlastné vektory v tom istom poradí: §\\mathbf{BP}=\\mathbf{PD}§ (Poznámka 6.41). Z toho vzťah zo zadania.",
)

/** Only the diagonalisation, for a generated paper's part whose eigen part is graded apart. */
private val DiagOnlyPostup = Postup(listOf(DiagPostup[2], DiagPostup[3]))

/** Is B diagonalisable, with the reason: ν_g = ν_a at every eigenvalue (Věta 6.38). */
internal fun decisionPart(c: DiagCase, aim: Int): Part {
    val e = c.e; val a = e.a; val n = a.n
    val opts = listOf("Áno, pri každom vlastnom čísle je §\\nu_g=\\nu_a§", "Nie, pri niektorom vlastnom čísle je §\\nu_g<\\nu_a§", "Nie, lebo má viacnásobné vlastné číslo").map(::m)
    val hint = "Pri každom vlastnom čísle porovnaj §\\nu_g§, dimenziu vlastného podpriestoru, s §\\nu_a§ (Věta 6.38)."
    val q = m("Je matica §\\mathbf{B}§ diagonalizovateľná?")
    val bad = e.roots.firstOrNull { (l, k) -> geomMult(a, l) < k }
    if (bad == null) {
        val distinct = e.roots.size == n
        val sums = e.spectrum.joinToString("+") { geomMult(a, it).toString() }
        val multiple = if (distinct) null else e.roots.first { it.second > 1 }
        val why = if (distinct) "Má §$n§ rôzne vlastné čísla, každé s §\\nu_a=\\nu_g=1§, preto je diagonalizovateľná (Důsledek 6.36)."
        else "Geometrické násobnosti dajú spolu §$sums=$n§. Keďže §\\nu_g\\leq\\nu_a§ a §\\sum\\nu_a=$n§, je §\\nu_g=\\nu_a§ pri každom vlastnom čísle a matica je diagonalizovateľná (Věty 6.37 a 6.38)."
        val wrong = mapOf(
            1 to if (distinct) "Pri jednoduchom vlastnom čísle je vždy §\\nu_g=\\nu_a=1§ (Věta 6.11) a tu sú všetky jednoduché." else "§\\sum\\nu_g=$sums=$n=\\sum\\nu_a§ a §\\nu_g\\leq\\nu_a§ pri každom, takže nikde nemôže byť §\\nu_g<\\nu_a§.",
            2 to if (distinct) "Viacnásobné vlastné číslo tu nie je: všetky §$n§ sú jednoduché." else "Viacnásobné vlastné číslo diagonalizovateľnosti nebráni, rozhoduje §\\nu_g=\\nu_a§ (Věta 6.38). Tu §\\nu_g(${multiple!!.first.tex(true)})=\\nu_a(${multiple.first.tex(true)})=${multiple.second}§.",
        )
        return Part(q, Answer.Choice(opts, 0, m(why), wrong.mapValues { m(it.value) }), hint = m(hint), aim = aim)
    }
    val (l, k) = bad
    val g = geomMult(a, l); val lt = l.tex(true)
    val why = "Pri §\\lambda=$lt§ je §\\nu_a=$k§, ale vlastný podpriestor má dimenziu §\\nu_g=$g§. Bázu §\\mathbb{C}^{$n}§ z vlastných vektorov nezostavíš, matica nie je diagonalizovateľná (Věta 6.38)."
    val wrong = mapOf(
        0 to "Pri §\\lambda=$lt§ je §\\nu_g=$g<$k=\\nu_a§: vlastných vektorov je málo na bázu §\\mathbb{C}^{$n}§ (Věta 6.37).",
        2 to "Záver sedí, dôvod nie: viacnásobné vlastné číslo diagonalizovateľnosti nebráni (napríklad §\\mathbf{E}§ má jediné vlastné číslo §1§). Rozhoduje §\\nu_g($lt)=$g<$k=\\nu_a($lt)§ (Věta 6.38).",
    )
    return Part(q, Answer.Choice(opts, 1, m(why), wrong.mapValues { m(it.value) }), hint = m(hint), aim = aim)
}

/** Which matrix of the paper's relation holds the eigenvectors in its columns; for "jaký vztah platí" which relation holds. */
internal fun relationPart(v: Vztah, aim: Int): Part {
    val hint = m("§\\mathbf{BS}=\\mathbf{SD}§ platí práve vtedy, keď §i§-tý stĺpec regulárnej §\\mathbf{S}§ je vlastný vektor §\\mathbf{B}§ k číslu §d_{ii}§ (Poznámka 6.41). Vzťah zo zadania na tento tvar uprav.")
    if (v == Vztah.VOLNY) {
        val opts = listOf("§\\mathbf{B}=\\mathbf{PDP}^{-1}§", "§\\mathbf{B}=\\mathbf{P}^{-1}\\mathbf{DP}§", "§\\mathbf{D}=\\mathbf{PBP}^{-1}§").map(::m)
        return Part(m("§\\mathbf{D}§ má na diagonále vlastné čísla a §\\mathbf{P}§ v stĺpcoch príslušné vlastné vektory v tom istom poradí. Ktorý vzťah podobnosti platí vždy?"), Answer.Choice(opts, 0,
            m("§\\mathbf{BP}=\\mathbf{PD}§ (Poznámka 6.41) a po vynásobení sprava §\\mathbf{P}^{-1}§ je §\\mathbf{B}=\\mathbf{PDP}^{-1}§; v tvare Definice 6.25 §\\mathbf{D}=\\mathbf{P}^{-1}\\mathbf{BP}§."),
            mapOf(
                1 to "§\\mathbf{B}=\\mathbf{P}^{-1}\\mathbf{DP}§ by platilo, keby vlastné vektory boli v stĺpcoch §\\mathbf{P}^{-1}§. So stĺpcami §\\mathbf{P}§ je §\\mathbf{BP}=\\mathbf{PD}§, teda §\\mathbf{B}=\\mathbf{PDP}^{-1}§.",
                2 to "§\\mathbf{D}=\\mathbf{PBP}^{-1}§ je to isté ako §\\mathbf{B}=\\mathbf{P}^{-1}\\mathbf{DP}§, teda vlastné vektory v stĺpcoch §\\mathbf{P}^{-1}§. So stĺpcami §\\mathbf{P}§ platí §\\mathbf{D}=\\mathbf{P}^{-1}\\mathbf{BP}§.",
            ).mapValues { m(it.value) }), hint = hint, aim = aim)
    }
    val x = v.letter
    val opts = listOf("§\\mathbf{$x}§", "§\\mathbf{$x}^{-1}§").map(::m)
    val q = m("V zadaní je §${v.rel}§. Ktorá matica má zaručene v stĺpcoch vlastné vektory matice §\\mathbf{B}§?")
    return if (v == Vztah.PD) Part(q, Answer.Choice(opts, 0,
        m("§\\mathbf{BP}=\\mathbf{PD}§ po stĺpcoch: §\\mathbf{B}\\mathbf{P}_{:i}=d_{ii}\\mathbf{P}_{:i}§, takže stĺpce §\\mathbf{P}§ sú vlastné vektory (Poznámka 6.41)."),
        mapOf(1 to m("S vlastnými vektormi v stĺpcoch §\\mathbf{P}§ platí §\\mathbf{BP}=\\mathbf{PD}§, presne vzťah zo zadania. §\\mathbf{P}^{-1}§ by ich mala pri §\\mathbf{DP}=\\mathbf{PB}§."))), hint = hint, aim = aim)
    else Part(q, Answer.Choice(opts, 1,
        m("Vynásob §${v.rel}§ zľava aj sprava §\\mathbf{$x}^{-1}§: §\\mathbf{$x}^{-1}\\mathbf{D}=\\mathbf{B}\\mathbf{$x}^{-1}§. Vlastné vektory sú teda stĺpce §\\mathbf{$x}^{-1}§ a §\\mathbf{$x}§ je jej inverzia, ktorú zadanie dopočítať nežiada."),
        mapOf(0 to m("S vlastnými vektormi v stĺpcoch §\\mathbf{$x}§ platí §\\mathbf{B$x}=\\mathbf{${x}D}§, nie §${v.rel}§. Pozor na poradie: zo zadania §\\mathbf{B}\\mathbf{$x}^{-1}=\\mathbf{$x}^{-1}\\mathbf{D}§."))), hint = hint, aim = aim)
}

/** The diagonal of D in the student's order: the eigenvalues, each ν_a times. */
internal fun diagonalPart(eig: List<Frac>, x: String, aim: Int): Part {
    val n = eig.size
    return Part(m("Čísla na diagonále §\\mathbf{D}§ v poradí, v akom potom napíšeš stĺpce:"), Answer.Numbers(List(n) { "d_{${it + 1}${it + 1}}" }, null, eig,
        m("§\\mathbf{D}=${diagTex(eig)}§ (alebo v inom poradí)"), diagnose = { given ->
            if (given.toSet() == eig.toSet()) m("Každé vlastné číslo je na diagonále toľkokrát, aká je jeho algebraická násobnosť (Poznámka 6.41).")
            else m("Na diagonále §\\mathbf{D}§ sú vlastné čísla §\\mathbf{$x}§, lebo podobné matice majú rovnaké spektrum (Věta 6.29). Spektrum diagonálnej matice tvoria čísla na jej diagonále.")
        }, ok = { it.sorted() == eig }),
        hint = m("Na diagonálu patria vlastné čísla, každé toľkokrát, aká je jeho §\\nu_a§."), aim = aim)
}

/** The columns of the eigenvector matrix [s] for the D the student entered at [dAt] (else the ascending one). */
internal fun columnsPart(a: Mat, eig: List<Frac>, x: String, s: String, dAt: Int, aim: Int): (List<Any>) -> Part = { prev ->
    val d = (prev.getOrNull(dAt) as? List<*>)?.filterIsInstance<Frac>()?.takeIf { it.size == eig.size && it.sorted() == eig } ?: eig
    Part(m("Stĺpce matice §$s§ pre §\\mathbf{D}=${diagTex(d)}§, v poradí čísel na diagonále (stačia zložky z §\\mathbb{R}§):"),
        Answer.Vectors(cells(a.n), null, a.n..a.n, entry = "stĺpec", check = { en -> judgeColumns(a, d, en, x, s) }, example = columnsFor(a, d).map { listOf(it) }),
        hint = m("1. stĺpec je vlastný vektor k prvému číslu na diagonále, a tak ďalej; k viacnásobnému vlastnému číslu celá báza jeho vlastného podpriestoru."), aim = aim)
}

fun k6DiagExercise(r: Random): Exercise = k6DiagExercise(r.diagCase())

internal fun k6DiagExercise(c: DiagCase): Exercise {
    val e = c.e; val a = e.a
    val eigenParts: List<(List<Any>) -> Part> = when {
        e.given == null -> listOf({ _ -> eigenvaluesPart(e, 0) }, { _ -> eigenBasesPart(e, 1) })
        e.within -> listOf({ _ -> withinPart(e, 0) }, { _ -> eigenBasesPart(e, 1) })
        else -> listOf({ _ -> eigenBasesPart(e, 1) }, { _ -> nuGPart(e, 1) }, { _ -> nuAPart(e, 1) })
    }
    val k = eigenParts.size
    val eig = e.eigenvalues()
    val diagParts: List<(List<Any>) -> Part> = listOf<(List<Any>) -> Part>({ _ -> decisionPart(c, 2) }) +
        if (c.diagonalisable) listOf({ _ -> relationPart(c.v, 3) }, { _ -> diagonalPart(eig, "B", 3) }, columnsPart(a, eig, "B", c.v.cols, k + 2, 3)) else emptyList()
    return Exercise(
        "la1-k6-diag", "Diagonalizovateľnosť", "Šablóna zo skúšky ${c.v.src}, príklad 1, nové čísla",
        diagSlices(c).joinToString(" "),
        parts = eigenParts + diagParts,
        postup = DiagPostup,
        solution = { prev -> diagSolution(c, true, (prev.getOrNull(k + 2) as? List<*>)?.filterIsInstance<Frac>()?.takeIf { it.sorted() == eig }) },
        hint = "Vlastné čísla a bázy vlastných podpriestorov, potom §\\nu_g§ s §\\nu_a§ pri každom vlastnom čísle; ak sa rovnajú, vlastné vektory do stĺpcov.",
    )
}

private fun SolutionScope.decisionStep(aim: Aim, c: DiagCase) {
    val e = c.e; val a = e.a; val n = a.n
    val mults = e.roots.joinToString(",\\ ") { (l, k) -> "\\nu_g(${l.tex(true)})=${geomMult(a, l)},\\ \\nu_a(${l.tex(true)})=$k" }
    val bad = e.roots.firstOrNull { (l, k) -> geomMult(a, l) < k }
    if (bad == null) aim(if (e.roots.size == n) "Matica má §$n§ rôzne vlastné čísla, preto je diagonalizovateľná (Důsledek 6.36)."
        else "Pri každom vlastnom čísle je §\\nu_g=\\nu_a§, takže matica je diagonalizovateľná (Věta 6.38).", mults)
    else aim("Pri §\\lambda=${bad.first.tex(true)}§ je §\\nu_g<\\nu_a§, takže matica diagonalizovateľná nie je (Věta 6.38).", mults)
}

private fun SolutionScope.relationStep(aim: Aim, c: DiagCase, mine: List<Frac>?) {
    val e = c.e; val a = e.a
    if (!c.diagonalisable) {
        aim("Matica §\\mathbf{B}§ nie je podobná žiadnej diagonálnej matici (Definice 6.33), takže §\\mathbf{D}§ ani §\\mathbf{${c.v.letter}}§ neexistujú.", "\\mathbf{B}\\ \\text{nie je diagonalizovateľná}")
        return
    }
    val d = mine ?: e.eigenvalues()
    val s = Mat.columns(columnsFor(a, d))
    val dm = diagMat(d)
    val check = "\\mathbf{B}\\mathbf{S}=\\mathbf{S}\\mathbf{D}=${Field.R.times(s, dm).tex()}"
    when (c.v) {
        Vztah.PD -> aim("Do stĺpcov §\\mathbf{P}§ dám vlastné vektory v poradí vlastných čísel na diagonále §\\mathbf{D}§. Potom §\\mathbf{BP}=\\mathbf{PD}§, lebo každý stĺpec §\\mathbf{p}_i§ spĺňa §\\mathbf{B}\\mathbf{p}_i=d_{ii}\\mathbf{p}_i§ (Poznámka 6.41).",
            "\\mathbf{D}=${dm.tex()},\\quad \\mathbf{P}=${s.tex()}", check.replace("\\mathbf{S}", "\\mathbf{P}"))
        Vztah.DP, Vztah.DQ -> {
            val x = c.v.letter
            aim("Pre §\\mathbf{S}§ s vlastnými vektormi v stĺpcoch platí §\\mathbf{BS}=\\mathbf{SD}§, teda §\\mathbf{S}^{-1}\\mathbf{B}=\\mathbf{D}\\mathbf{S}^{-1}§. Vzťah §${c.v.rel}§ preto splní §\\mathbf{$x}=\\mathbf{S}^{-1}§, inverziu dopočítať netreba.",
                "\\mathbf{D}=${dm.tex()},\\quad \\mathbf{$x}=${s.tex()}^{-1}", check)
        }
        Vztah.VOLNY -> aim("§\\mathbf{B}§ je podobná diagonálnej §\\mathbf{D}§ s vlastnými číslami na diagonále. Vlastné vektory v tom istom poradí dám do stĺpcov §\\mathbf{P}§: §\\mathbf{BP}=\\mathbf{PD}§, teda §\\mathbf{B}=\\mathbf{PDP}^{-1}§ (Poznámka 6.41).",
            "\\mathbf{B}=\\mathbf{P}\\mathbf{D}\\mathbf{P}^{-1},\\quad \\mathbf{D}=${dm.tex()},\\quad \\mathbf{P}=${s.tex()}", check.replace("\\mathbf{S}", "\\mathbf{P}"))
    }
}

/** The whole solution ([eigen]) or only its diagonalisation; [mine] the student's own diagonal, if they entered one. */
internal fun diagSolution(c: DiagCase, eigen: Boolean, mine: List<Frac>? = null): Solution {
    val (eig, sub, dec, rel) = DiagPostup
    val e = c.e
    return (if (eigen) DiagPostup else DiagOnlyPostup).solve {
        if (eigen) {
            if (e.given == null) { charPolyStep(eig, e); eigenvaluesStep(eig, e) } else givenStep(eig, e)
            for (l in e.spectrum) subspaceStep(sub, e.a, l)
            if (e.given != null && !e.within) nuAStep(sub, e)
        }
        decisionStep(dec, c)
        relationStep(rel, c, mine)
    }
}

/** The result in one line: the verdict and, when diagonalisable, D and the matrix of the relation. */
internal fun diagAnswer(c: DiagCase): String {
    val e = c.e; val a = e.a
    val bad = e.roots.firstOrNull { (l, k) -> geomMult(a, l) < k }
    if (bad != null) return m("Nie je diagonalizovateľná: §\\nu_g(${bad.first.tex(true)})=${geomMult(a, bad.first)}<${bad.second}=\\nu_a(${bad.first.tex(true)})§.")
    val d = e.eigenvalues()
    val s = Mat.columns(columnsFor(a, d)).tex()
    val rel = when (c.v) {
        Vztah.PD -> "\\mathbf{P}=$s"
        Vztah.DP -> "\\mathbf{P}=$s^{-1}"
        Vztah.DQ -> "\\mathbf{Q}=$s^{-1}"
        Vztah.VOLNY -> "\\mathbf{B}=\\mathbf{PDP}^{-1},\\ \\mathbf{P}=$s"
    }
    return m("Diagonalizovateľná: §\\mathbf{D}=${diagTex(d)}§, §$rel§.")
}

/* ---- 2. podobnosť a mocnina matíc 2×2 (19. 1. 2026, 31. 1. 2024, 17. 1. 2024) ---------------------------------- */

/**
 * [ROZNE] as 19. 1. 2026 (Tarski): a triangular M and a general N, both diagonalisable, spectra differ but det equal
 * (the paper's trap), then N^k. [ROVNAKE] as 31. 1. 2024 (Frobenius): a general M and a triangular N with the same
 * spectrum, so similar, and the relation between them. [VEKTORY] as 17. 1. 2024 (Boole, D a E): A^k from two
 * eigenvalues and their eigenvectors.
 */
internal enum class Dvojica(val src: String) {
    ROZNE("19. 1. 2026 (variant Tarski), príklad 1"),
    ROVNAKE("31. 1. 2024 (variant Frobenius), príklad 1 A a B"),
    VEKTORY("17. 1. 2024 (variant Boole), príklad 4 D a E"),
}

/** [m], [n] the two matrices (for [Dvojica.VEKTORY] both A); [pairs] the eigenpairs of the matrix whose power is asked, in the order given. */
internal class MocninaCase(val v: Dvojica, val m: Mat, val n: Mat, val pairs: List<Pair<Frac, Vec>>) {
    val p get() = Mat.columns(pairs.map { it.second })
    val pInv get() = Field.R.inverse(p)!!
    /** §\mathbf{N}^k=\lambda_1^k\mathbf{X}+\lambda_2^k\mathbf{Y}§. */
    val x get() = Field.R.times(Field.R.times(p, diagMat(listOf(Frac.ONE, Frac.ZERO))), pInv)
    val y get() = Field.R.times(Field.R.times(p, diagMat(listOf(Frac.ZERO, Frac.ONE))), pInv)
}

private fun Random.unimodular(lo: Int, hi: Int): List<Vec> {
    while (true) {
        val c = List(2) { List(2) { pick(lo, hi) } }
        val d = c[0][0] * c[1][1] - c[0][1] * c[1][0]
        if ((d == 1 || d == -1) && c.all { v -> v.any { it != 0 } }) return c.map { v -> v.map { it.q() } }
    }
}

/**
 * P·diag(l1, l2)·P⁻¹ with an integer P of det ±1: all four entries nonzero and at most 4, as M of 31. 1. 2024 and N of
 * 19. 1. 2026; null when 200 tries find none. An entry off the diagonal is (l1 − l2) times an integer, so the
 * eigenvalues of a general matrix differ by at most 4 (the papers': 1 and 3).
 */
private fun Random.general(l1: Int, l2: Int): Mat? {
    repeat(200) {
        val p = Mat.columns(unimodular(-2, 2))
        val a = Field.R.times(Field.R.times(p, diagMat(listOf(l1.q(), l2.q()))), Field.R.inverse(p)!!)
        if (a.rows.all { r -> r.all { !it.isZero && kotlin.math.abs(it.num) <= 4 && it.den == 1L } }) return a
    }
    return null
}

/** Triangular with l1, l2 on the diagonal and one entry 1..3 off it, as M of 19. 1. 2026 and N of 31. 1. 2024. */
private fun Random.triangular(l1: Int, l2: Int): Mat {
    val c = listOf(-3, -2, -1, 1, 2, 3).random(this)
    val (a, b) = if (nextBoolean()) l1 to l2 else l2 to l1
    return Field.R.mat(if (nextBoolean()) listOf(listOf(a, 0), listOf(c, b)) else listOf(listOf(a, c), listOf(0, b)))
}

private fun eigenpairs(a: Mat): List<Pair<Frac, Vec>> = intRoots(charPoly(a))!!.map { (l, _) -> l to eigenBasis(a, l).single() }

/** Eigenvalues from −3..3 without 0 (0^k would leave a term of N^k undetermined), two different ones per matrix. */
internal fun Random.mocninaCase(v: Dvojica = Dvojica.entries.random(this)): MocninaCase {
    val vals = listOf(-3, -2, -1, 1, 2, 3)
    when (v) {
        Dvojica.ROZNE -> while (true) {
            val (a, b) = vals.shuffled(this).take(2)
            val (c, d) = vals.shuffled(this).take(2)
            if (a * b != c * d || setOf(a, b) == setOf(c, d) || kotlin.math.abs(c - d) > 4) continue
            val n = general(c, d) ?: continue
            return MocninaCase(v, triangular(a, b), n, eigenpairs(n))
        }
        Dvojica.ROVNAKE -> while (true) {
            val (a, b) = vals.shuffled(this).take(2)
            if (kotlin.math.abs(a - b) > 4) continue
            val m = general(a, b) ?: continue
            val n = triangular(a, b)
            return MocninaCase(v, m, n, eigenpairs(n))
        }
        Dvojica.VEKTORY -> {
            val (a, b) = vals.shuffled(this).take(2)
            val vs = unimodular(-2, 2)
            val p = Mat.columns(vs)
            val am = Field.R.times(Field.R.times(p, diagMat(listOf(a.q(), b.q()))), Field.R.inverse(p)!!)
            return MocninaCase(v, am, am, listOf(a.q() to vs[0], b.q() to vs[1]))
        }
    }
}

private fun pm(x: String) = "\\mathbf{P}_{\\mathbf{$x}}"

private val PairAims = postup(
    "Vlastné čísla" to "Korene §p_\\mathbf{M}(\\lambda)=\\det(\\mathbf{M}-\\lambda\\mathbf{E})§, pri §2\\times 2§ krížom; to isté pre §\\mathbf{N}§.",
    "Vlastné vektory" to "Pre každé §\\lambda§ vyrieš §(\\mathbf{M}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§. Dve rôzne vlastné čísla matice §2\\times 2§ zaručia diagonalizovateľnosť (Důsledek 6.36).",
    "Podobnosť" to "Podobné matice majú rovnaké spektrum (Věta 6.29). Dve matice §2\\times 2§ s tými istými dvoma rôznymi vlastnými číslami sú podobné tej istej §\\mathbf{D}§, a tak aj sebe navzájom (Věta 6.27).",
)

val PodobnostPostup = Postup(PairAims.aims + Aim("Vzťah podobnosti", "§\\mathbf{M}=${pm("M")}\\mathbf{D}${pm("M")}^{-1}§ a §\\mathbf{D}=${pm("N")}^{-1}\\mathbf{N}${pm("N")}§ s tou istou §\\mathbf{D}§: dosaď druhé do prvého."))
val MocninaNPostup = Postup(PairAims.aims + Aim("Mocnina", "§\\mathbf{N}^k=\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}§ (Poznámka 6.40): §\\mathbf{D}^k§ umocní čísla na diagonále, potom roznásob."))
val MocninaPostup = postup(
    "Matice D a P" to "Vlastné čísla na diagonálu §\\mathbf{D}§, ich vlastné vektory do stĺpcov §\\mathbf{P}§ v tom istom poradí: §\\mathbf{AP}=\\mathbf{PD}§ (Poznámka 6.41).",
    "Vzorec" to "§\\mathbf{A}^k=\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}§: vnútorné §\\mathbf{P}^{-1}\\mathbf{P}§ sa v súčine zrušia (Poznámka 6.40).",
    "Vyčíslenie" to "Spočítaj §\\mathbf{P}^{-1}§, umocni čísla na diagonále §\\mathbf{D}§ a roznásob.",
)

/** The task as the paper words it, in its lettered slices. */
internal fun mocninaSlices(c: MocninaCase): List<String> = when (c.v) {
    Dvojica.ROZNE -> listOf(
        "Uvažujme matice z §\\mathbb{C}^{2,2}§ §\\mathbf{M} = ${c.m.tex()} \\quad \\text{a} \\quad \\mathbf{N} = ${c.n.tex()}.§ A) Spočítejte vlastní čísla a příslušné vlastní vektory daných matic a rozhodněte, jestli jsou tyto matice diagonalizovatelné.",
        "B) Dále rozhodněte, jestli jsou §\\mathbf{M}§ a §\\mathbf{N}§ podobné. Jsou-li podobné, napište příslušný „vztah podobnosti“, který mezi nimi platí. Případné součiny a inverze matic nemusíte vyčíslovat.",
        "C) Napište vzorec pro spočtení mocniny §\\mathbf{N}^k§ pro §k \\in \\mathbb{N}§, který využívá diagonalizaci matice §\\mathbf{N}§.",
        "D) Spočtěte (vyčíslete) matici §\\mathbf{N}^k§ pro §k \\in \\mathbb{N}§.",
    )
    Dvojica.ROVNAKE -> listOf(
        "Máme matice z §\\mathbb{C}^{2,2}§: §\\mathbf{M} = ${c.m.tex()}§ a §\\mathbf{N} = ${c.n.tex()}§. A) Spočítejte vlastní čísla a příslušné vlastní vektory daných matic a rozhodněte, jestli jsou tyto matice diagonalizovatelné.",
        "B) Dále rozhodněte, zda jsou si tyto matice podobné. Jestli jsou tyto matice podobné, napište, jaký vztah „podobnosti“ mezi nimi platí, a popište matici zajišťující podobnost. Případnou inverzi nemusíte dopočítávat.",
    )
    Dvojica.VEKTORY -> {
        val (p1, p2) = c.pairs
        listOf(
            "D) Ukažte, jak se diagonalizovatelnost matice dá využít k výpočtu §k§-té mocniny matice §\\mathbf{A}§, tj. §\\mathbf{A}^k§.",
            "E) Vyčíslete §\\mathbf{A}^k§, pokud víte, že §\\mathbf{A} \\in \\mathbb{C}^{2,2}§ má vl. číslo §${p1.first.tex(true)}§ s vl. vektorem §${p1.second.tex()}§ a vl. číslo §${p2.first.tex(true)}§ s vl. vektorem §${p2.second.tex()}§.",
        )
    }
}.map(::m)

private fun pairEigenvaluesPart(x: String, a: Mat, aim: Int): Part {
    val roots = intRoots(charPoly(a))!!
    val eig = roots.map { it.first }
    val p = charPoly(a)
    return Part(m("Vlastné čísla matice §\\mathbf{$x}§ od menšieho:"), Answer.Numbers(listOf("\\lambda_1", "\\lambda_2"), null, eig, m("§\\sigma(\\mathbf{$x})=${spectrumTex(eig)}§"),
        diagnose = { given ->
            val g = given.sorted()
            when {
                g == eig -> m("Čísla sedia, len ich napíš od menšieho.")
                g == eig.map { -it }.sorted() -> m("Znamienka sú naopak: koreň činiteľa §(\\lambda+2)§ je §-2§, koreň §(\\lambda-2)§ je §2§.")
                else -> m("Vlastné čísla sú korene §p_\\mathbf{$x}(\\lambda)=${p.tex("\\lambda")}=${factoredTex(roots, 2)}§ (Věta 6.9).")
            }
        }, ok = { it.sorted() == eig }),
        hint = m("§p_\\mathbf{$x}(\\lambda)=\\det(\\mathbf{$x}-\\lambda\\mathbf{E})§ krížom, potom jeho korene."), aim = aim)
}

private fun pairVectorsPart(x: String, a: Mat, aim: Int): Part {
    val eig = intRoots(charPoly(a))!!.map { it.first }
    return Part(m("Vlastné vektory matice §\\mathbf{$x}§, ku každému vlastnému číslu jeden (stačia zložky z §\\mathbb{R}§):"), Answer.Vectors(cells(2), null, 1..2, entry = "vektor",
        check = { en -> judgeEigenBases(a, eig, en, x) }, example = eig.map { listOf(eigenBasis(a, it).single()) }),
        hint = m("Pre každé §\\lambda§ vyrieš §(\\mathbf{$x}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§."), aim = aim)
}

private fun bothDiagPart(c: MocninaCase, aim: Int): Part {
    val opts = listOf("Obe", "Len §\\mathbf{M}§", "Len §\\mathbf{N}§", "Ani jedna").map(::m)
    val other = "Aj druhá má dve rôzne vlastné čísla, takže je diagonalizovateľná (Důsledek 6.36)."
    return Part(m("Ktoré z matíc §\\mathbf{M}§, §\\mathbf{N}§ sú diagonalizovateľné?"), Answer.Choice(opts, 0,
        m("Každá má dve rôzne vlastné čísla, teda §\\nu_g=\\nu_a=1§ pri každom, a obe sú diagonalizovateľné (Důsledek 6.36)."),
        mapOf(1 to other, 2 to other, 3 to "Matica §2\\times 2§ s dvoma rôznymi vlastnými číslami je diagonalizovateľná (Důsledek 6.36).").mapValues { m(it.value) }),
        hint = m("Koľko rôznych vlastných čísel má každá z nich?"), aim = aim)
}

private fun similarPart(c: MocninaCase, aim: Int): Part {
    val sm = spectrumTex(intRoots(charPoly(c.m))!!.map { it.first }); val sn = spectrumTex(intRoots(charPoly(c.n))!!.map { it.first })
    val dm = Field.R.detByDefinition(c.m).tex(true)
    val opts = listOf("Áno: obe sú podobné tej istej diagonálnej matici", "Nie: majú rôzne spektrá", "Áno: majú rovnaký determinant").map(::m)
    val similar = c.v == Dvojica.ROVNAKE
    val why = if (similar) "§\\sigma(\\mathbf{M})=\\sigma(\\mathbf{N})=$sm§, dve rôzne vlastné čísla, takže obe sú podobné tej istej §\\mathbf{D}§; podobnosť je tranzitívna (Věta 6.27)."
    else "§\\sigma(\\mathbf{M})=$sm\\neq$sn=\\sigma(\\mathbf{N})§, a podobné matice majú rovnaké spektrum (Věta 6.29). Podobné nie sú, hoci §\\det\\mathbf{M}=\\det\\mathbf{N}=$dm§."
    val wrong = if (similar) mapOf(
        1 to "Spektrá sa nelíšia: §\\sigma(\\mathbf{M})=\\sigma(\\mathbf{N})=$sm§.",
        2 to "Záver sedí, dôvod nie: rovnaký determinant podobnosť nezaručí. Podobné sú, lebo obe sú podobné tej istej §\\mathbf{D}§ (Věta 6.27).",
    ) else mapOf(
        0 to "Obe sú diagonalizovateľné, ale k rôznym diagonálnym maticiam: §\\sigma(\\mathbf{M})=$sm§, §\\sigma(\\mathbf{N})=$sn§.",
        2 to "Rovnaký determinant podobnosť nezaručí: podobné matice ho majú rovnaký (Věta 6.28), opačne to neplatí. Spektrá sa líšia, takže podobné nie sú (Věta 6.29).",
    )
    return Part(m("Sú matice §\\mathbf{M}§ a §\\mathbf{N}§ podobné?"), Answer.Choice(opts, if (similar) 0 else 1, m(why), wrong.mapValues { m(it.value) }),
        hint = m("Porovnaj spektrá: podobné matice majú rovnaké (Věta 6.29)."), aim = aim)
}

private fun formulaPart(x: String, aim: Int): Part {
    val opts = listOf("§\\mathbf{$x}^k=\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}§", "§\\mathbf{$x}^k=\\mathbf{P}^{-1}\\mathbf{D}^k\\mathbf{P}§", "§\\mathbf{$x}^k=\\mathbf{P}^k\\mathbf{D}^k\\mathbf{P}^{-k}§").map(::m)
    return Part(m("§\\mathbf{D}§ má na diagonále vlastné čísla §\\mathbf{$x}§ a §\\mathbf{P}§ v stĺpcoch ich vlastné vektory v tom istom poradí. Ktorý vzorec platí vždy, pre každé §k\\in\\mathbb{N}§?"),
        Answer.Choice(opts, 0, m("§\\mathbf{$x}\\mathbf{P}=\\mathbf{PD}§ dáva §\\mathbf{$x}=\\mathbf{PDP}^{-1}§ a v súčine §k§ činiteľov sa vnútorné §\\mathbf{P}^{-1}\\mathbf{P}=\\mathbf{E}§ zrušia (Poznámka 6.40)."),
            mapOf(
                1 to "To by platilo s vlastnými vektormi v stĺpcoch §\\mathbf{P}^{-1}§. So stĺpcami §\\mathbf{P}§ je §\\mathbf{$x}=\\mathbf{PDP}^{-1}§.",
                2 to "Maticové násobenie nie je komutatívne, rovnosť §(\\mathbf{PDP}^{-1})^k=\\mathbf{P}^k\\mathbf{D}^k\\mathbf{P}^{-k}§ vo všeobecnosti neplatí. Vnútorné §\\mathbf{P}^{-1}\\mathbf{P}§ sa zrušia a ostane §\\mathbf{PD}^k\\mathbf{P}^{-1}§.",
            ).mapValues { m(it.value) }),
        hint = m("Z §\\mathbf{$x}\\mathbf{P}=\\mathbf{PD}§ vyjadri §\\mathbf{$x}§ a napíš §\\mathbf{$x}^2=\\mathbf{$x}\\cdot\\mathbf{$x}§."), aim = aim)
}

/** §\mathbf{N}^k=\lambda_1^k\mathbf{X}+\lambda_2^k\mathbf{Y}§: the student writes X and Y, so N^k is entered exactly for every k. */
private fun powerPart(c: MocninaCase, x: String, aim: Int): Part {
    val (l1, l2) = c.pairs.map { it.first }
    val xs = c.x.rows.flatten(); val ys = c.y.rows.flatten()
    val head = "\\mathbf{$x}^k=${powTex(l1) ?: ""}\\mathbf{X}+${powTex(l2) ?: ""}\\mathbf{Y}".replace("+-", "-")
    val labels = listOf("X", "Y").flatMap { n -> listOf("11", "12", "21", "22").map { "${n}_{$it}" } }
    return Part(m("Pre každé §k\\in\\mathbb{N}§ je §$head§. Vyčísli matice §\\mathbf{X}§ a §\\mathbf{Y}§ (po riadkoch):"),
        Answer.Numbers(labels, null, xs + ys, m("§\\mathbf{X}=${c.x.tex()}§, §\\mathbf{Y}=${c.y.tex()}§, §\\mathbf{$x}^k=${powerTex(c)}§"), fractions = true,
            diagnose = diagnosis(Field.R, xs + ys, listOf(ys + xs to "Prehodil si ich: §\\mathbf{X}=\\mathbf{P}${diagTex(listOf(Frac.ONE, Frac.ZERO))}\\mathbf{P}^{-1}§ patrí k §${powTex(l1) ?: "1"}§, k vlastnému číslu §${l1.tex(true)}§.")) {
                "Skontroluj sa: §\\mathbf{X}+\\mathbf{Y}=\\mathbf{P}\\mathbf{E}\\mathbf{P}^{-1}=\\mathbf{E}§ a pri §k=1§ musí vyjsť §${timesTex(l1, "\\mathbf{X}")}+${timesTex(l2, "\\mathbf{Y}")}=\\mathbf{$x}§.".replace("+-", "-")
            }),
        hint = m("§\\mathbf{D}^k§ má na diagonále §${powTex(l1) ?: "1"}§ a §${powTex(l2) ?: "1"}§, takže §\\mathbf{X}=\\mathbf{P}${diagTex(listOf(Frac.ONE, Frac.ZERO))}\\mathbf{P}^{-1}§ a §\\mathbf{Y}=\\mathbf{P}${diagTex(listOf(Frac.ZERO, Frac.ONE))}\\mathbf{P}^{-1}§."), aim = aim)
}

/** N^k entry by entry: §X_{ij}\lambda_1^k+Y_{ij}\lambda_2^k§. */
internal fun powerTex(c: MocninaCase): String {
    val (l1, l2) = c.pairs.map { it.first }
    return "\\begin{pmatrix}" + (0..1).joinToString("\\\\") { i -> (0..1).joinToString("&") { j -> sumTex(listOf(c.x[i, j] to l1, c.y[i, j] to l2)) } } + "\\end{pmatrix}"
}

/** The relation M = R⁻¹ N R through the common D, R = P_N P_M⁻¹. */
private fun pairRelationPart(aim: Int): Part {
    val r1 = "${pm("N")}${pm("M")}^{-1}"; val r2 = "${pm("M")}${pm("N")}^{-1}"
    val opts = listOf("§\\mathbf{M}=\\mathbf{R}^{-1}\\mathbf{N}\\mathbf{R}§ pre §\\mathbf{R}=$r1§", "§\\mathbf{M}=\\mathbf{R}^{-1}\\mathbf{N}\\mathbf{R}§ pre §\\mathbf{R}=$r2§", "§\\mathbf{M}=${pm("M")}^{-1}\\mathbf{N}${pm("M")}§").map(::m)
    return Part(m("§\\mathbf{M}${pm("M")}=${pm("M")}\\mathbf{D}§ a §\\mathbf{N}${pm("N")}=${pm("N")}\\mathbf{D}§ s tou istou §\\mathbf{D}§. Ktorý vzťah podobnosti platí vždy?"),
        Answer.Choice(opts, 0, m("§\\mathbf{M}=${pm("M")}\\mathbf{D}${pm("M")}^{-1}§ a §\\mathbf{D}=${pm("N")}^{-1}\\mathbf{N}${pm("N")}§, teda §\\mathbf{M}=${pm("M")}${pm("N")}^{-1}\\mathbf{N}${pm("N")}${pm("M")}^{-1}=\\mathbf{R}^{-1}\\mathbf{N}\\mathbf{R}§ pre §\\mathbf{R}=$r1§, lebo §($r1)^{-1}=$r2§."),
            mapOf(
                1 to "S týmto §\\mathbf{R}§ vyjde §\\mathbf{R}^{-1}\\mathbf{N}\\mathbf{R}=${pm("N")}${pm("M")}^{-1}\\mathbf{N}${pm("M")}${pm("N")}^{-1}§, a to vo všeobecnosti §\\mathbf{M}§ nie je. Dosaď §\\mathbf{D}=${pm("N")}^{-1}\\mathbf{N}${pm("N")}§ do §\\mathbf{M}=${pm("M")}\\mathbf{D}${pm("M")}^{-1}§.",
                2 to "§${pm("M")}^{-1}\\mathbf{M}${pm("M")}=\\mathbf{D}§, nie §\\mathbf{N}§. Matica §\\mathbf{N}§ potrebuje svoje vlastné vektory, §${pm("N")}§.",
            ).mapValues { m(it.value) }),
        hint = m("Obe sú podobné §\\mathbf{D}§: vyjadri §\\mathbf{D}§ z §\\mathbf{N}§ a dosaď do vzťahu pre §\\mathbf{M}§."), aim = aim)
}

fun k6MocninaExercise(r: Random): Exercise = k6MocninaExercise(r.mocninaCase())

internal fun k6MocninaExercise(c: MocninaCase): Exercise {
    val text = mocninaSlices(c).joinToString(" ")
    val label = "Podobnosť a mocnina matice"
    val src = "Šablóna zo skúšky ${c.v.src}, nové čísla"
    if (c.v == Dvojica.VEKTORY) return Exercise("la1-k6-mocnina", label, src, text,
        parts = listOf({ _ -> formulaPart("A", 1) }, { _ -> powerPart(c, "A", 2) }),
        postup = MocninaPostup, solution = { mocninaSolution(c) },
        hint = "Vlastné vektory do stĺpcov §\\mathbf{P}§, vlastné čísla na diagonálu §\\mathbf{D}§, potom §\\mathbf{A}^k=\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}§.")
    val common: List<(List<Any>) -> Part> = listOf(
        { _ -> pairEigenvaluesPart("M", c.m, 0) }, { _ -> pairEigenvaluesPart("N", c.n, 0) },
        { _ -> pairVectorsPart("M", c.m, 1) }, { _ -> pairVectorsPart("N", c.n, 1) },
        { _ -> bothDiagPart(c, 1) }, { _ -> similarPart(c, 2) },
    )
    val eig = intRoots(charPoly(c.n))!!.map { it.first }
    val rest: List<(List<Any>) -> Part> = if (c.v == Dvojica.ROVNAKE) listOf(
        { _ -> diagonalPart(eig, "M", 3) },
        columnsPart(c.m, eig, "M", pm("M"), 6, 3),
        columnsPart(c.n, eig, "N", pm("N"), 6, 3),
        { _ -> pairRelationPart(3) },
    ) else listOf({ _ -> formulaPart("N", 3) }, { _ -> powerPart(c, "N", 3) })
    return Exercise("la1-k6-mocnina", label, src, text,
        parts = common + rest,
        postup = if (c.v == Dvojica.ROVNAKE) PodobnostPostup else MocninaNPostup,
        solution = { prev -> pairSolution(c, (prev.getOrNull(6) as? List<*>)?.filterIsInstance<Frac>()?.takeIf { it.sorted() == eig }) },
        hint = "Vlastné čísla a vektory oboch matíc, porovnaj spektrá; potom diagonalizácia.")
}

private fun SolutionScope.pairEigen(aim: Aim, x: String, a: Mat) {
    val roots = intRoots(charPoly(a))!!
    aim("Od diagonály §\\mathbf{$x}§ odčítam §\\lambda§ a determinant §2\\times 2§ spočítam krížom. Vlastné čísla sú jeho korene, lebo práve pri nich je §\\mathbf{$x}-\\lambda\\mathbf{E}§ singulárna (Věta 6.9).",
        "p_\\mathbf{$x}(\\lambda)=" + minusLambda(a) + "=${charPoly(a).tex("\\lambda")}=${factoredTex(roots, 2)},\\quad \\sigma(\\mathbf{$x})=${spectrumTex(roots.map { it.first })}")
}

private fun pairSolution(c: MocninaCase, mine: List<Frac>?): Solution {
    val pp = if (c.v == Dvojica.ROVNAKE) PodobnostPostup else MocninaNPostup
    val (eig, vec, sim, last) = pp
    return pp.solve {
        pairEigen(eig, "M", c.m); pairEigen(eig, "N", c.n)
        for ((x, a) in listOf("M" to c.m, "N" to c.n)) for (l in intRoots(charPoly(a))!!.map { it.first }) subspaceStep(vec, a, l, x)
        vec("Každá z matíc má dve rôzne vlastné čísla, preto sú obe diagonalizovateľné (Důsledek 6.36).", "\\mathbf{M},\\ \\mathbf{N}\\ \\text{sú diagonalizovateľné}")
        val sm = spectrumTex(intRoots(charPoly(c.m))!!.map { it.first }); val sn = spectrumTex(intRoots(charPoly(c.n))!!.map { it.first })
        if (c.v == Dvojica.ROVNAKE) {
            sim("Spektrá sú rovnaké a obe matice sú diagonalizovateľné, takže sú podobné tej istej §\\mathbf{D}§, teda aj navzájom (Věta 6.27).", "\\sigma(\\mathbf{M})=\\sigma(\\mathbf{N})=$sm")
            val d = mine ?: intRoots(charPoly(c.n))!!.map { it.first }
            val pM = Mat.columns(columnsFor(c.m, d)); val pN = Mat.columns(columnsFor(c.n, d))
            last("Vlastné vektory v poradí čísel na diagonále §\\mathbf{D}§ dám do stĺpcov §${pm("M")}§ a §${pm("N")}§. Z §\\mathbf{M}=${pm("M")}\\mathbf{D}${pm("M")}^{-1}§ a §\\mathbf{D}=${pm("N")}^{-1}\\mathbf{N}${pm("N")}§ dostanem vzťah; inverziu dopočítať netreba.",
                "\\mathbf{D}=${diagTex(d)},\\quad ${pm("M")}=${pM.tex()},\\quad ${pm("N")}=${pN.tex()}",
                "\\mathbf{M}=\\mathbf{R}^{-1}\\mathbf{N}\\mathbf{R},\\quad \\mathbf{R}=${pm("N")}${pm("M")}^{-1}=${pN.tex()}${pM.tex()}^{-1}")
        } else {
            sim("Podobné nie sú, lebo podobné matice majú rovnaké spektrum (Věta 6.29) a tieto nie. Rovnaký determinant na podobnosť nestačí.",
                "\\sigma(\\mathbf{M})=$sm\\neq$sn=\\sigma(\\mathbf{N}),\\quad \\det\\mathbf{M}=\\det\\mathbf{N}=${Field.R.detByDefinition(c.m).tex(true)}")
            powerSteps(last, c, "N")
        }
    }
}

private fun SolutionScope.powerSteps(aim: Aim, c: MocninaCase, x: String) {
    val (l1, l2) = c.pairs.map { it.first }
    val dk = "\\begin{pmatrix}${powTex(l1) ?: "1"}&0\\\\0&${powTex(l2) ?: "1"}\\end{pmatrix}"
    aim("Vlastné vektory do stĺpcov §\\mathbf{P}§, vlastné čísla v tom istom poradí na diagonálu §\\mathbf{D}§. Potom §\\mathbf{$x}^k=\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}§, lebo vnútorné §\\mathbf{P}^{-1}\\mathbf{P}§ sa v súčine zrušia (Poznámka 6.40).",
        "\\mathbf{P}=${c.p.tex()},\\quad \\mathbf{D}=${diagTex(listOf(l1, l2))},\\quad \\mathbf{P}^{-1}=${c.pInv.tex()}",
        // λ1^k X + λ2^k Y: the entry-by-entry matrix is too wide for a phone
        "\\mathbf{$x}^k=\\mathbf{P}$dk\\mathbf{P}^{-1}=${powTex(l1).orEmpty()}${c.x.tex()}+${powTex(l2).orEmpty()}${c.y.tex()}")
}

private fun mocninaSolution(c: MocninaCase): Solution {
    val (dp, formula, value) = MocninaPostup
    val (l1, l2) = c.pairs.map { it.first }
    return MocninaPostup.solve {
        dp("Vlastné vektory dám do stĺpcov §\\mathbf{P}§, ich vlastné čísla v tom istom poradí na diagonálu §\\mathbf{D}§. Potom §\\mathbf{AP}=\\mathbf{PD}§, lebo každý stĺpec §\\mathbf{p}_i§ spĺňa §\\mathbf{A}\\mathbf{p}_i=d_{ii}\\mathbf{p}_i§ (Poznámka 6.41).",
            "\\mathbf{P}=${c.p.tex()},\\quad \\mathbf{D}=${diagTex(listOf(l1, l2))}")
        formula("Z §\\mathbf{AP}=\\mathbf{PD}§ je §\\mathbf{A}=\\mathbf{PDP}^{-1}§. V súčine §k§ takých činiteľov sa vnútorné §\\mathbf{P}^{-1}\\mathbf{P}=\\mathbf{E}§ zrušia, teda zostane §\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}§ (Poznámka 6.40).",
            "\\mathbf{A}^k=\\mathbf{P}\\mathbf{D}\\mathbf{P}^{-1}\\mathbf{P}\\mathbf{D}\\mathbf{P}^{-1}\\cdots\\mathbf{P}\\mathbf{D}\\mathbf{P}^{-1}=\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}")
        powerSteps(value, c, "A")
    }
}

/* ---- príklad 1 on a generated exam ------------------------------------------------------------------------------ */

private fun eigenRubric(e: EigenCase): List<Rubric> = if (e.given == null) listOf(
    Rubric(m("Vlastné čísla s úplným odôvodnením, spravidla ako korene §\\det(\\mathbf{B}-\\lambda\\mathbf{E})§ (rozvoj, Sarrus či krížom)"), 4, "la1-k6-vlastne"),
    Rubric(m("Bázy vlastných podpriestorov z §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ pre každé vlastné číslo"), 3, "la1-k6-vlastne"),
) else if (e.within) listOf(
    Rubric(m("Ktoré z čísel zo zadania sú vlastné: hodnosť či determinant §\\mathbf{B}-\\lambda\\mathbf{E}§"), 2, "la1-k6-vlastne"),
    Rubric(m("Bázy vlastných podpriestorov z §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ pre každé vlastné číslo"), 5, "la1-k6-vlastne"),
) else listOf(
    Rubric(m("Bázy vlastných podpriestorov z §(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ pre každé vlastné číslo"), 3, "la1-k6-vlastne"),
    Rubric("Geometrické násobnosti: dimenzie vlastných podpriestorov", 2, "la1-k6-vlastne"),
)

private fun decisionRubric(c: DiagCase, pts: Int): Rubric {
    val bad = c.e.roots.firstOrNull { (l, k) -> geomMult(c.e.a, l) < k }
    return if (bad == null) Rubric(m("Rozhodnutie s dôvodom: §\\nu_g=\\nu_a§ pri každom vlastnom čísle (Věta 6.38), prípadne §n§ rôznych vlastných čísel (Důsledek 6.36)"), pts, "la1-k6-diag")
    else Rubric(m("Rozhodnutie s dôvodom: pri §\\lambda=${bad.first.tex(true)}§ je §\\nu_g<\\nu_a§, matica nie je diagonalizovateľná (Věta 6.38)"), pts, "la1-k6-diag")
}

private fun relationRubric(c: DiagCase, pts: Int): Rubric = if (c.v == Vztah.VOLNY)
    Rubric(m("Diagonálna §\\mathbf{D}§, vzťah podobnosti (napríklad §\\mathbf{B}=\\mathbf{PDP}^{-1}§) a §\\mathbf{P}§ z vlastných vektorov v poradí čísel na diagonále"), pts, "la1-k6-diag")
else Rubric(m("§\\mathbf{D}§ s vlastnými číslami na diagonále a §\\mathbf{${c.v.letter}}§ tak, aby platilo §${c.v.rel}§ (vlastné vektory v stĺpcoch §${c.v.cols}§, v poradí čísel na diagonále)"), pts, "la1-k6-diag")

/**
 * The eigen part (7) and the diagonalisation (4) of a 3×3 or a given spectrum; Bolzano 2025 in its four letters. The
 * 11 points are the generated exam's problem 1 (the paper of 15. 1. 2025 gave this problem 13), split by the app.
 */
private fun diagPaper(c: DiagCase): PaperProblem {
    val e = c.e
    val vl = k6VlastneExercise(e)
    val slices = diagSlices(c)
    val bases = e.spectrum.joinToString("; ") { l -> "§\\lambda=${l.tex(true)}§: " + eigenBasis(e.a, l).joinToString(", ") { "§${it.tex()}§" } }
    val eigAnswer = m("§\\sigma(\\mathbf{B})=${spectrumTex(e.spectrum)}§, " + e.roots.joinToString(", ") { (l, k) -> "§\\nu_a(${l.tex(true)})=$k§" } + "; bázy: $bases.")
    val diagRubric = if (c.diagonalisable) listOf(decisionRubric(c, 2), relationRubric(c, 2)) else listOf(decisionRubric(c, 4))
    val parts = if (e.given != null && !e.within) listOf(
        PaperPart("", slices[0], 5, eigenRubric(e), vl.solution(emptyList()),
            m(e.spectrum.joinToString(", ") { l -> "§\\nu_g(${l.tex(true)})=${geomMult(e.a, l)}§" } + "; bázy: $bases.")),
        PaperPart("", slices[1], 2, listOf(decisionRubric(c, 2)), null,
            if (c.diagonalisable) m("Diagonalizovateľná: súčet geometrických násobností z časti A je §${e.a.n}§ (Věta 6.37).") else diagAnswer(c)),
        PaperPart("", slices[2], 2, listOf(relationRubric(c, 2)), diagSolution(c, false), diagAnswer(c)),
        PaperPart("", slices[3], 2, listOf(Rubric("Algebraické násobnosti bez charakteristického polynómu, s odôvodnením (napr. zo súčtu geometrických, Věty 6.11 a 6.22)", 2, "la1-k6-vlastne")), null,
            m(e.roots.joinToString(", ") { (l, k) -> "§\\nu_a(${l.tex(true)})=$k§" } + " (§\\nu_g\\leq\\nu_a§ a §\\sum\\nu_g=${e.a.n}=\\sum\\nu_a§, Věty 6.11 a 6.22)")),
    ) else listOf(
        PaperPart("", slices[0], 7, eigenRubric(e), vl.solution(emptyList()), eigAnswer),
        PaperPart("", slices[1], 4, diagRubric, diagSolution(c, false), diagAnswer(c)),
    )
    return paperProblem(1, "Vlastné čísla a diagonalizácia", 30, parts)
}

/** 19. 1. 2026 (Tarski) in its four letters, 12 points. */
private fun pairPaper(c: MocninaCase): PaperProblem {
    val s = mocninaSlices(c)
    val ex = k6MocninaExercise(c)
    val (l1, l2) = c.pairs.map { it.first }
    fun eig(a: Mat) = spectrumTex(intRoots(charPoly(a))!!.map { it.first })
    fun vecs(x: String, a: Mat) = eigenpairs(a).joinToString(", ") { (l, v) -> "§${v.tex()}§ k §${l.tex(true)}§" } + " pre §\\mathbf{$x}§"
    val fix = "la1-k6-mocnina"
    return paperProblem(1, "Podobnosť a mocnina matice", 30, listOf(
        PaperPart("", s[0], 5, listOf(
            Rubric("Vlastné čísla oboch matíc", 2, fix),
            Rubric("Vlastné vektory oboch matíc", 2, fix),
            Rubric("Obe sú diagonalizovateľné, s dôvodom (dve rôzne vlastné čísla, Důsledek 6.36)", 1, fix),
        ), ex.solution(emptyList()), m("§\\sigma(\\mathbf{M})=${eig(c.m)}§, §\\sigma(\\mathbf{N})=${eig(c.n)}§; ${vecs("M", c.m)}, ${vecs("N", c.n)}; obe sú diagonalizovateľné.")),
        PaperPart("", s[1], 3, listOf(Rubric(m("Nie sú podobné, s dôvodom: rôzne spektrá (Věta 6.29); rovnaký determinant podobnosť nedokazuje"), 3, fix)), null,
            m("Nie sú podobné: §\\sigma(\\mathbf{M})\\neq\\sigma(\\mathbf{N})§.")),
        PaperPart("", s[2], 2, listOf(Rubric(m("§\\mathbf{N}^k=\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}§ s §\\mathbf{P}§ z vlastných vektorov a §\\mathbf{D}§ z vlastných čísel v tom istom poradí"), 2, fix)), null,
            m("§\\mathbf{N}^k=\\mathbf{P}\\mathbf{D}^k\\mathbf{P}^{-1}§, §\\mathbf{P}=${c.p.tex()}§, §\\mathbf{D}=${diagTex(listOf(l1, l2))}§.")),
        PaperPart("", s[3], 2, listOf(Rubric(m("Vyčíslená §\\mathbf{N}^k§: §\\mathbf{P}^{-1}§ a súčin"), 2, fix)), null, m("§\\mathbf{N}^k=${powerTex(c)}§.")),
    ))
}

/**
 * Príklad 1 of the exams: the 3×3 matrix with its diagonalisation in the paper's relation (6 of 10), a given spectrum
 * (3 of 10) or the two 2×2 matrices of 19. 1. 2026 (1 of 10).
 */
internal fun k6GeneratedProblem(r: Random): PaperProblem = when (r.nextInt(10)) {
    in 0..5 -> diagPaper(DiagCase(r.eigenThree(), listOf(Vztah.PD, Vztah.DP, Vztah.DQ).random(r)))
    in 6..8 -> diagPaper(DiagCase(r.eigenGiven(), Vztah.VOLNY))
    else -> pairPaper(r.mocninaCase(Dvojica.ROZNE))
}
