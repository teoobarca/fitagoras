package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.*
import kotlin.random.Random

/*
 * The exam's short questions on eigenvalues outside similarity, in the papers' shapes only (Chapter6FactsTest pins them):
 * the zero matrix (17. 12. 2025 4D, 27. 1. 2025 4D), the smallest spectrum (14. 1. 2026 Eukleides 4D), what the
 * characteristic polynomial tells (15. 1. 2025 Kurzweil 4D), p_G at a number for a matrix with a parameter
 * (17. 12. 2025 1B), an eigenvalue of A² + bA (4. 1. 2024 Abel 4D), whether (A² + bA + cE)x = αx must have a solution
 * (19. 1. 2026 3F, bonus) and the real eigenvalue of a real 3×3 matrix (17. 1. 2024 Boole and Jarník 1D, bonus); and two
 * proofs: A² = E gives σ(A) ⊆ {−1, 1} (31. 1. 2024 4E), n distinct eigenvalues give det A as their product
 * (4. 1. 2024 Dirichlet 4E).
 */

internal val k6pInvolucia = Proof(
    "la1-k6-p-involucia",
    "Ak §\\mathbf{A}^2=\\mathbf{E}§, sú vlastné čísla §\\pm 1§",
    "Skúška 31. 1. 2024 (variant Frobenius), príklad 4E",
    wording(
        listOf(),
        listOf(p("""Dokažte, že je-li §\mathbf{A}^2 = \mathbf{E}§, potom platí §\sigma(\mathbf{A}) \subseteq \{-1, 1\}§.""")),
        core = """\mathbf{A}^2=\mathbf{E}\ \Rightarrow\ \sigma(\mathbf{A})\subseteq\{-1,1\}""",
    ),
    null,
    m("""Myšlienka: na vlastný vektor zapôsob §\mathbf{A}^2§ dvoma spôsobmi. Nech §\mathbf{A}\in\mathbb{C}^{n,n}§ a §\mathbf{A}^2=\mathbf{E}§."""),
    listOf(
        r("Ako začneš?", 2,
            c("""Nech §\lambda\in\{-1,1\}§.""", """To je záver. Treba začať ľubovoľným vlastným číslom a ukázať, že je §\pm 1§."""),
            c("""Nech §\lambda\in\sigma(\mathbf{A})§ a §\mathbf{x}§ je ľubovoľný vektor s §\mathbf{A}\mathbf{x}=\lambda\mathbf{x}§.""", """Rovnosť spĺňa aj §\mathbf{x}=\theta§ pre každé §\lambda§; v závere sa nenulovosť §\mathbf{x}§ použije."""),
            c("""Nech §\lambda\in\sigma(\mathbf{A})§. Podľa definície existuje nenulový §\mathbf{x}\in\mathbb{C}^n§ s §\mathbf{A}\mathbf{x}=\lambda\mathbf{x}§ (Definice 6.3).""")),
        r("Spočítaj §\\mathbf{A}^2\\mathbf{x}§.", 0,
            c("""§\mathbf{A}^2\mathbf{x}=\mathbf{A}(\mathbf{A}\mathbf{x})=\mathbf{A}(\lambda\mathbf{x})=\lambda\mathbf{A}\mathbf{x}=\lambda^2\mathbf{x}§, a zároveň §\mathbf{A}^2\mathbf{x}=\mathbf{E}\mathbf{x}=\mathbf{x}§."""),
            c("""§\mathbf{A}^2\mathbf{x}=2\lambda\mathbf{x}§""", """§\mathbf{A}^2§ je súčin §\mathbf{A}\mathbf{A}§, nie §2\mathbf{A}§: §\mathbf{A}(\lambda\mathbf{x})=\lambda\mathbf{A}\mathbf{x}=\lambda^2\mathbf{x}§."""),
            c("""§\mathbf{A}^2\mathbf{x}=\lambda\mathbf{x}§""", """§\mathbf{A}§ pôsobí dvakrát, každé pôsobenie dá činiteľ §\lambda§.""")),
        r("Záver.", 1,
            c("""§\lambda^2=1§, preto §\lambda=1§.""", """Rovnica §\lambda^2=1§ má dva korene: §1§ aj §-1§."""),
            c("""§\lambda^2\mathbf{x}=\mathbf{x}§, teda §(\lambda^2-1)\mathbf{x}=\theta§. Keďže §\mathbf{x}\neq\theta§, je §\lambda^2-1=0§, teda §\lambda\in\{-1,1\}§."""),
            c("""§(\lambda^2-1)\mathbf{x}=\theta§, preto §\mathbf{x}=\theta§.""", """§\mathbf{x}§ je nenulový z definície. Nulový musí byť skalár §\lambda^2-1§.""")),
    ),
    m("""Každé vlastné číslo §\mathbf{A}§ je §1§ alebo §-1§, teda §\sigma(\mathbf{A})\subseteq\{-1,1\}§."""),
    listOf("Vlastné číslo s nenulovým vlastným vektorom (Definice 6.3)", "§\\mathbf{A}^2\\mathbf{x}=\\lambda^2\\mathbf{x}§ a §\\mathbf{A}^2\\mathbf{x}=\\mathbf{x}§", "Z §\\mathbf{x}\\neq\\theta§ plynie §\\lambda^2=1§, teda §\\lambda=\\pm 1§"),
    goals = listOf("""Vlastný vektor""", """Dva výpočty §\mathbf{A}^2\mathbf{x}§""", """Záver"""),
    minutes = 5,
    warn = m("""Opačne to neplatí: §\begin{pmatrix}1&1\\0&1\end{pmatrix}§ má §\sigma=\{1\}§, ale jej druhá mocnina je §\begin{pmatrix}1&2\\0&1\end{pmatrix}\neq\mathbf{E}§."""),
)

internal val k6pDetSucin = Proof(
    "la1-k6-p-det-sucin",
    "Determinant je súčin vlastných čísel",
    "Skúška 4. 1. 2024 (variant Dirichlet), príklad 4E, bonus 5 b",
    wording(
        listOf(p("""Mějme matici §\mathbf{A} \in \mathbb{C}^{n,n}§, která má §n§ různých vlastních čísel.""")),
        listOf(p("""Dokažte, že determinant této matice je roven součinu jejích vlastních čísel.""")),
        core = """\det\mathbf{A}=\lambda_1\lambda_2\cdots\lambda_n""",
    ),
    null,
    m("""Myšlienka: §\det\mathbf{A}=p_\mathbf{A}(0)§ a §p_\mathbf{A}§ rozložíš na koreňové činitele. Nech §\lambda_1,\dots,\lambda_n§ sú navzájom rôzne vlastné čísla §\mathbf{A}§."""),
    listOf(
        r("Čo vieš o §p_\\mathbf{A}(\\lambda)=\\det(\\mathbf{A}-\\lambda\\mathbf{E})§?", 1,
            c("""Je to polynóm stupňa §n§ s koeficientom §1§ pri §\lambda^n§.""", """Pri §\lambda^n§ je §(-1)^n§: najvyššiu mocninu dá súčin diagonály §(a_{11}-\lambda)\cdots(a_{nn}-\lambda)§."""),
            c("""Je to polynóm stupňa §n§ s koeficientom §(-1)^n§ pri §\lambda^n§ (Tvrzení 6.8), a jeho korene sú práve vlastné čísla (Věta 6.9)."""),
            c("""Je to polynóm stupňa §n-1§.""", """Stupeň je §n§ (Tvrzení 6.8): súčin diagonály matice §\mathbf{A}-\lambda\mathbf{E}§ má §n§ činiteľov s §\lambda§.""")),
        r("Rozlož §p_\\mathbf{A}§.", 0,
            c("""Má §n§ rôznych koreňov §\lambda_1,\dots,\lambda_n§ a stupeň §n§, preto §p_\mathbf{A}(\lambda)=(-1)^n(\lambda-\lambda_1)\cdots(\lambda-\lambda_n)=(\lambda_1-\lambda)\cdots(\lambda_n-\lambda)§ (Věta 6.20)."""),
            c("""§p_\mathbf{A}(\lambda)=(\lambda-\lambda_1)\cdots(\lambda-\lambda_n)§""", """Chýba koeficient §(-1)^n§ pri §\lambda^n§; pri nepárnom §n§ by vyšlo §-\det\mathbf{A}§."""),
            c("""Rozklad netreba, stačí §\det\mathbf{A}=\lambda_1+\dots+\lambda_n§.""", """Súčet vlastných čísel je stopa matice, nie determinant.""")),
        r("Dosaď §\\lambda=0§.", 2,
            c("""§p_\mathbf{A}(0)=0§, lebo §0§ je koreň.""", """§0§ je koreňom len vtedy, keď je §0§ vlastné číslo. Treba dosadiť do rozkladu."""),
            c("""§\det\mathbf{A}=(-1)^n\lambda_1\cdots\lambda_n§""", """Pri dosadení §(\lambda_i-0)=\lambda_i§; znamienko §(-1)^n§ sa už zrušilo s §(-1)^n§ z §(\lambda-\lambda_i)§."""),
            c("""§\det\mathbf{A}=\det(\mathbf{A}-0\mathbf{E})=p_\mathbf{A}(0)=(\lambda_1-0)\cdots(\lambda_n-0)=\lambda_1\lambda_2\cdots\lambda_n§.""")),
    ),
    m("""Determinant matice s §n§ rôznymi vlastnými číslami je ich súčin."""),
    listOf("§p_\\mathbf{A}§ stupňa §n§ s koeficientom §(-1)^n§ pri §\\lambda^n§ (Tvrzení 6.8)", "Vlastné čísla sú korene (Věta 6.9) a rozklad na koreňové činitele", "§\\det\\mathbf{A}=p_\\mathbf{A}(0)=\\lambda_1\\cdots\\lambda_n§"),
    goals = listOf("""Charakteristický polynóm""", """Rozklad""", """Dosadenie nuly"""),
    minutes = 6,
)

internal val K6FactProofs = listOf(k6pInvolucia, k6pDetSucin)

/* ---- the questions ---------------------------------------------------------------------------------------------- */

internal enum class OtazkaKind { NULOVA, SPEKTRUM, POLYNOM, HODNOTA, POLYNOM_MATICE, MUSI_EXISTOVAT, REALNE }

/**
 * [n]: 6 or 7 (zero matrix, as 27. 1. 2025 and 17. 12. 2025), 4 (spectrum, 14. 1. 2026), 5 (degree, 15. 1. 2025), 3
 * (real matrix, 17. 1. 2024); [poly]: the characteristic polynomial's coefficients from λ⁰ (15. 1. 2025: −λ⁵ + 2λ − 4);
 * [g], [at]: the matrix with a + [shift] at [at] on its diagonal (17. 12. 2025: a + 2 at (2, 2)), evaluated at λ = 1;
 * [lambda], [b], [c]: the eigenvalue and A² + bA + cE (4. 1. 2024: 3 and A² + A; 19. 1. 2026: A² − A + E).
 */
internal class OtazkaCase(
    val kind: OtazkaKind, val n: Int = 0, val poly: List<Int> = emptyList(),
    val g: List<List<Int>> = emptyList(), val at: Int = 0, val shift: Int = 0,
    val lambda: Int = 0, val b: Int = 0, val c: Int = 0,
) {
    /** G with a given value of the parameter. */
    fun gAt(a: Int): Mat = Field.R.mat(g.mapIndexed { i, r -> r.mapIndexed { j, x -> if (i == at && j == at) a + shift else x } })
    /** p_G(1) = u + v·a: linear, the parameter stands in one entry. */
    val pAt1: Pair<Frac, Frac> get() {
        val u = charPoly(gAt(0)).eval(Frac.ONE)
        return u to (charPoly(gAt(1)).eval(Frac.ONE) - u)
    }
}

internal fun Random.otazkaCase(kind: OtazkaKind = OtazkaKind.entries.random(this)): OtazkaCase = when (kind) {
    OtazkaKind.NULOVA -> OtazkaCase(kind, n = pick(6, 7))
    OtazkaKind.SPEKTRUM -> OtazkaCase(kind, n = 4)
    OtazkaKind.POLYNOM -> {
        val c = MutableList(6) { 0 }
        c[5] = -1
        c[0] = listOf(-6, -5, -4, -3, -2, 2, 3, 4, 5, 6).random(this)
        c[1] = listOf(-3, -2, -1, 1, 2, 3).random(this) // the paper's shape: −λ⁵ + kλ + c
        OtazkaCase(kind, n = 5, poly = c)
    }
    OtazkaKind.HODNOTA -> hodnotaCase()
    OtazkaKind.POLYNOM_MATICE -> OtazkaCase(kind, n = 4, lambda = listOf(-3, -2, -1, 2, 3, 4, 5).random(this), b = listOf(-2, -1, 1, 2, 3).random(this))
    OtazkaKind.MUSI_EXISTOVAT -> OtazkaCase(kind, b = listOf(-2, -1, 1, 2).random(this), c = listOf(-1, 1, 2).random(this))
    OtazkaKind.REALNE -> OtazkaCase(kind, n = 3)
}

/** As 17. 12. 2025: a 3×3 matrix with small entries and a + shift on its diagonal; p_G(1) depends on a. */
private fun Random.hodnotaCase(): OtazkaCase {
    while (true) {
        val g = List(3) { List(3) { listOf(0, 0, 1, 1, 2, -1).random(this) } }
        val case = OtazkaCase(OtazkaKind.HODNOTA, n = 3, g = g, at = nextInt(3), shift = pick(-2, 2))
        val (u, v) = case.pAt1
        if (v.isZero || kotlin.math.abs(u.num) > 12 || kotlin.math.abs(v.num) > 6) continue
        return case
    }
}

/** §p(\lambda)§ from its coefficients, highest power first. */
internal fun lambdaPolyTex(c: List<Int>): String {
    val sb = StringBuilder()
    for (k in c.indices.reversed()) {
        val x = c[k]; if (x == 0) continue
        val abs = kotlin.math.abs(x)
        val sign = if (x < 0) "-" else if (sb.isEmpty()) "" else "+"
        val coef = if (k > 0 && abs == 1) "" else "$abs"
        sb.append(sign).append(coef).append(if (k == 0) "" else if (k == 1) "\\lambda" else "\\lambda^$k")
    }
    return sb.toString()
}

/** §\mathbf{A}^2+b\mathbf{A}+c\mathbf{E}§ or the same in t. */
internal fun quadTex(b: Int, c: Int, x: String, one: String): String {
    fun term(k: Int, s: String) = when (k) { 0 -> ""; 1 -> "+$s"; -1 -> "-$s"; else -> (if (k > 0) "+" else "-") + kotlin.math.abs(k) + s }
    // a plain number has no unit symbol after it: c, not c·1 (with c = 2 that read "21")
    val constant = if (one == "1" || one == "") (if (c == 0) "" else if (c > 0) "+$c" else "$c") else term(c, one)
    return "$x^2" + term(b, x) + constant
}

/** A matrix of C^{4,4} with one eigenvalue: p_A(λ) = (c − λ)⁴ with c = tr A / 4. */
internal fun judgeOneEigenvalue(entries: List<List<Vec>>): VectorsResult {
    val a = Mat(entries[0])
    val c = (0 until 4).fold(Frac.ZERO) { s, i -> s + a[i, i] } / Frac.of(4)
    val lin = Poly(listOf(c, -Frac.ONE))
    val ok = charPoly(a) == lin * lin * lin * lin
    return VectorsResult(ok, m(if (ok) "Správne: §p_\\mathbf{A}(\\lambda)=(${c.tex(true)}-\\lambda)^4§, spektrum je §\\{${c.tex(true)}\\}§."
        else "Táto matica má viac vlastných čísel: §p_\\mathbf{A}§ nie je štvrtá mocnina jedného koreňového činiteľa. Skús trojuholníkovú maticu s rovnakou diagonálou."), listOf(null))
}

val NulovaPostup = postup(
    "Vlastné čísla" to "§\\Theta\\mathbf{x}=\\theta=0\\cdot\\mathbf{x}§ pre každé §\\mathbf{x}§; charakteristický polynóm je §(-\\lambda)^n§.",
    "Vlastné vektory" to "Vlastný vektor je nenulový vektor s §\\mathbf{A}\\mathbf{x}=\\lambda\\mathbf{x}§ (Definice 6.3).",
)
val NajmensieSpektrumPostup = postup(
    "Najmenej prvkov" to "Komplexná matica má vlastné číslo (Věta 6.22), preto spektrum nie je prázdne.",
    "Príklad" to "Trojuholníková matica má vlastné čísla na diagonále: rovnaká diagonála dá jediné vlastné číslo.",
)
val CharPolyPostup = postup(
    "Rozmery" to "§p_\\mathbf{A}§ matice §n\\times n§ má stupeň §n§ (Tvrzení 6.8).",
    "Determinant" to "§\\det\\mathbf{A}=\\det(\\mathbf{A}-0\\cdot\\mathbf{E})=p_\\mathbf{A}(0)§, absolútny člen polynómu.",
)
val HodnotaPostup = postup(
    "Dosaď" to "§p_\\mathbf{G}(1)=\\det(\\mathbf{G}-\\mathbf{E})§: od diagonály odčítaj §1§.",
    "Determinant" to "Determinant §3\\times 3§ Sarrusovým pravidlom; parameter ostane vo výsledku.",
)
val PolynomMaticePostup = postup(
    "Vlastný vektor" to "Vezmi vlastný vektor §\\mathbf{x}\\neq\\theta§ k danému vlastnému číslu.",
    "Pôsob polynómom" to "§\\mathbf{A}^2\\mathbf{x}=\\lambda^2\\mathbf{x}§, preto §(\\mathbf{A}^2+b\\mathbf{A})\\mathbf{x}=(\\lambda^2+b\\lambda)\\mathbf{x}§.",
)
val MusiExistovatPostup = postup(
    "Vlastné číslo A" to "Komplexná matica má vlastné číslo §\\lambda§ s vlastným vektorom §\\mathbf{x}\\neq\\theta§ (Věta 6.22).",
    "Pôsob polynómom" to "§\\mathbf{A}^2\\mathbf{x}=\\lambda^2\\mathbf{x}§ a §\\mathbf{E}\\mathbf{x}=\\mathbf{x}§: polynóm v §\\mathbf{A}§ pôsobí na §\\mathbf{x}§ ako ten polynóm v §\\lambda§.",
    "Záver" to "Napíš §\\alpha§ a §\\mathbf{x}§.",
)
val RealnePostup = postup(
    "Charakteristický polynóm" to "§p_\\mathbf{H}§ má stupeň §3§ (Tvrzení 6.8) a reálne koeficienty; vlastné čísla sú jeho korene (Věta 6.9).",
    "Združené korene" to "Pre reálne koeficienty §p(\\overline{\\lambda})=\\overline{p(\\lambda)}§, takže nereálne korene sú v pároch §\\lambda§, §\\overline{\\lambda}§.",
    "Záver" to "Korene s násobnosťami sú tri (Věta 6.22); nereálnych je párny počet, takže aspoň jeden je reálny.",
)

internal fun musiRubric() = listOf(
    Rubric(m("Odpoveď: musí existovať"), 1, "la1-k6-otazky"),
    Rubric(m("Zdôvodnenie z vety o existencii vlastného čísla komplexnej matice: použitej na §\\mathbf{A}§ (vlastný vektor §\\mathbf{x}§) alebo priamo na maticu z otázky"), 1, "la1-k6-otazky"),
    Rubric(m("Konkrétne §\\alpha§ a §\\mathbf{x}\\neq\\theta§ s overením rovnosti, napríklad §(\\mathbf{A}^2+b\\mathbf{A}+c\\mathbf{E})\\mathbf{x}=(\\lambda^2+b\\lambda+c)\\mathbf{x}§, alebo vlastné číslo matice z otázky ako §\\alpha§"), 2, "la1-k6-otazky"),
)

internal fun realneRubric() = listOf(
    Rubric(m("Odpoveď: reálne vlastné číslo existuje vždy"), 1, "la1-k6-otazky"),
    Rubric(m("Zdôvodnenie: §p_\\mathbf{H}§ má stupeň §3§ a reálne koeficienty, nereálne korene sú v pároch, takže jeden koreň je reálny"), 2, "la1-k6-otazky"),
    Rubric(m("Vzťah: nereálne vlastné čísla sú navzájom komplexne združené"), 1, "la1-k6-otazky"),
)

fun k6OtazkyExercise(r: Random): Exercise = k6OtazkyExercise(r.otazkaCase())

internal fun k6OtazkyExercise(c: OtazkaCase): Exercise = when (c.kind) {
    OtazkaKind.NULOVA -> {
        val n = c.n
        Exercise(
            "la1-k6-otazky", "Vlastné čísla nulovej matice", "Šablóna zo skúšok 17. 12. 2025 (príklad 4D, §n=7§) a 27. 1. 2025 (príklad 4D, §n=6§)".replace('§', '$'),
            "Uvažujme nulovou matici \$\\Theta\\in\\mathbb{C}^{$n,$n}$. Jaká má tato matice vlastní čísla? A jaké jsou **všechny** k nim příslušné vlastní vektory?",
            parts = listOf(
                { _ -> Part(m("Spektrum je §\\sigma(\\Theta)=\\{\\lambda\\}§ s §\\lambda=§"), Answer.Numbers(listOf("\\lambda"), null, listOf(Frac.ZERO), "\$\\sigma(\\Theta)=\\{0\\}$",
                    diagnose = { _ -> m("§\\Theta\\mathbf{x}=\\theta=0\\cdot\\mathbf{x}§ pre každý vektor, a §\\det(\\Theta-\\lambda\\mathbf{E})=(-\\lambda)^$n§ má jediný koreň §0§.") }),
                    hint = m("Čo je §\\Theta\\mathbf{x}§ pre ľubovoľné §\\mathbf{x}§?"), aim = 0) },
                { _ -> Part(m("Všetky vlastné vektory k §\\lambda=0§:"), Answer.Choice(listOf(
                    m("Všetky nenulové vektory z §\\mathbb{C}^{$n}§"), m("Všetky vektory z §\\mathbb{C}^{$n}§ vrátane §\\theta§"), m("Len §\\mathbf{e}_1,\\dots,\\mathbf{e}_{$n}§"), m("Žiadne, lebo §\\Theta\\mathbf{x}=\\theta§")), 0,
                    m("Každý nenulový §\\mathbf{x}§ spĺňa §\\Theta\\mathbf{x}=0\\cdot\\mathbf{x}§, a vlastný vektor je podľa definície nenulový (Definice 6.3)."),
                    wrong = mapOf(
                        1 to m("§\\theta§ vlastný vektor nie je: definícia chce nenulový §\\mathbf{x}§, inak by každé číslo bolo vlastné."),
                        2 to m("Aj §\\mathbf{e}_1+\\mathbf{e}_2§ spĺňa §\\Theta\\mathbf{x}=0\\cdot\\mathbf{x}§. Zadanie chce všetky, nie bázu."),
                        3 to m("Práve §\\Theta\\mathbf{x}=\\theta=0\\cdot\\mathbf{x}§ hovorí, že každý nenulový §\\mathbf{x}§ je vlastný k §0§."),
                    )), hint = m("Vlastný vektor k §0§ je nenulový §\\mathbf{x}§ s §\\Theta\\mathbf{x}=0\\cdot\\mathbf{x}§."), aim = 1) },
            ),
            postup = NulovaPostup,
            solution = {
                val (vals, vecs) = NulovaPostup
                NulovaPostup.solve {
                    vals("§\\Theta\\mathbf{x}=\\theta=0\\cdot\\mathbf{x}§ pre každé §\\mathbf{x}§, preto je §0§ vlastné číslo. Iné nie je, lebo §p_\\Theta(\\lambda)=\\det(-\\lambda\\mathbf{E})=(-\\lambda)^$n§ má jediný koreň (Věta 6.9).", "\\sigma(\\Theta)=\\{0\\},\\quad \\nu_a(0)=$n")
                    vecs("Vlastný vektor musí byť nenulový, lebo tak ho definuje Definice 6.3. Rovnosť §\\Theta\\mathbf{x}=0\\cdot\\mathbf{x}§ platí pre každý vektor.", "\\text{vlastné vektory k }0:\\ \\mathbb{C}^{$n}\\setminus\\{\\theta\\}")
                }
            },
            hint = "Nulová matica posiela každý vektor na §\\theta§; vlastný vektor je nenulový.",
        )
    }
    OtazkaKind.SPEKTRUM -> {
        val ex = Mat(List(4) { i -> List(4) { j -> if (i == j) Frac.of(2) else if (j == i + 1) Frac.ONE else Frac.ZERO } })
        Exercise(
            "la1-k6-otazky", "Najmenšie spektrum", "Skúška 14. 1. 2026 (variant Eukleides), príklad 4D, 3 b",
            "Kolik nejméně prvků může mít spektrum matice \$\\mathbf{A} \\in \\mathbb{C}^{4,4}$? Napište příklad takové matice.",
            parts = listOf(
                { _ -> Part("Najmenší počet prvkov spektra:", Answer.Numbers(listOf("|\\sigma(\\mathbf{A})|"), null, listOf(Frac.ONE), "\$1$",
                    diagnose = diagnosis(Field.R, listOf(Frac.ONE), listOf(listOf(Frac.ZERO) to "Prázdne spektrum komplexná matica nemá: vlastné číslo vždy existuje (Věta 6.22).", listOf(Frac.of(4)) to "Štyri sú najviac. Vlastné číslo sa môže opakovať: §\\mathbf{E}§ má spektrum §\\{1\\}§.")) {
                        "Spektrum nie je prázdne (Věta 6.22), a jeden prvok stačí, napríklad pre §\\mathbf{E}§."
                    }), hint = m("Môže byť spektrum komplexnej matice prázdne? Aké spektrum má §\\mathbf{E}§?"), aim = 0) },
                { _ -> Part(m("Príklad matice §\\mathbf{A}\\in\\mathbb{R}^{4,4}\\subseteq\\mathbb{C}^{4,4}§ s jednoprvkovým spektrom, riadok po riadku:"), Answer.Vectors(List(4) { "a_{i${it + 1}}" }, null, 1..1, group = 4, entry = "maticu",
                    check = ::judgeOneEigenvalue, example = listOf(ex.rows)),
                    hint = m("Trojuholníková matica má vlastné čísla na diagonále (Věta 5.17)."), aim = 1) },
            ),
            postup = NajmensieSpektrumPostup,
            solution = {
                val (least, example) = NajmensieSpektrumPostup
                NajmensieSpektrumPostup.solve {
                    least("Spektrum nie je prázdne, lebo každá komplexná matica má vlastné číslo (Věta 6.22). Jeden prvok nastane, napríklad pre §\\mathbf{E}§.", "\\min|\\sigma(\\mathbf{A})|=1")
                    example("Pre hornú trojuholníkovú maticu je §p_\\mathbf{A}§ súčin diagonály matice §\\mathbf{A}-\\lambda\\mathbf{E}§, lebo tá je tiež trojuholníková (Věta 5.17).", "\\mathbf{A}=${ex.tex()},\\quad p_\\mathbf{A}(\\lambda)=(2-\\lambda)^4,\\quad \\sigma(\\mathbf{A})=\\{2\\}")
                }
            },
            hint = "Spektrum komplexnej matice nie je prázdne; trojuholníková matica má vlastné čísla na diagonále.",
        )
    }
    OtazkaKind.POLYNOM -> {
        val p = lambdaPolyTex(c.poly); val d = c.poly[0]
        Exercise(
            "la1-k6-otazky", "Čo prezradí charakteristický polynóm", "Šablóna zo skúšky 15. 1. 2025 (variant Kurzweil), príklad 4D, 3 b, nové čísla",
            "Matice \$\\mathbf{A}$ má charakteristický polynom \$$p$. Jaké jsou rozměry matice \$\\mathbf{A}$? Čemu je roven \$\\det \\mathbf{A}$?",
            parts = listOf(
                { _ -> Part(m("§\\mathbf{A}\\in\\mathbb{C}^{n,n}§, §n=§"), Answer.Numbers(listOf("n"), null, listOf(Frac.of(5)), "\$n=5$, \$\\mathbf{A}\\in\\mathbb{C}^{5,5}$",
                    diagnose = { _ -> m("Stupeň §p_\\mathbf{A}§ je rozmer matice (Tvrzení 6.8); najvyššia mocnina je §\\lambda^5§.") }),
                    hint = m("Aký stupeň má charakteristický polynóm matice §n\\times n§?"), aim = 0) },
                { _ -> Part(m("Determinant matice §\\mathbf{A}\\in\\mathbb{C}^{n,n}§: §\\det\\mathbf{A}=§"), Answer.Numbers(listOf("\\det\\mathbf{A}"), null, listOf(Frac.of(d)), "\$\\det\\mathbf{A}=p_\\mathbf{A}(0)=$d$",
                    diagnose = diagnosis(Field.R, listOf(Frac.of(d)), listOf(listOf(Frac.of(-d)) to "Znamienko: §\\det\\mathbf{A}=p_\\mathbf{A}(0)§ priamo, bez §(-1)^n§; ten patrí k §\\lambda^n§.")) {
                        "§\\det\\mathbf{A}=\\det(\\mathbf{A}-0\\cdot\\mathbf{E})=p_\\mathbf{A}(0)§, teda absolútny člen §$d§."
                    }), hint = m("Dosaď §\\lambda=0§ do §p_\\mathbf{A}(\\lambda)=\\det(\\mathbf{A}-\\lambda\\mathbf{E})§."), aim = 1) },
            ),
            postup = CharPolyPostup,
            solution = {
                val (size, det) = CharPolyPostup
                CharPolyPostup.solve {
                    size("Polynóm má stupeň §5§, a to je rozmer matice, lebo §p_\\mathbf{A}§ matice §n\\times n§ má stupeň §n§ (Tvrzení 6.8).", "\\mathbf{A}\\in\\mathbb{C}^{5,5}")
                    det("Dosadím §\\lambda=0§, lebo §p_\\mathbf{A}(\\lambda)=\\det(\\mathbf{A}-\\lambda\\mathbf{E})§ (Definice 6.7).", "\\det\\mathbf{A}=p_\\mathbf{A}(0)=$d")
                }
            },
            hint = "Stupeň je rozmer matice; §\\det\\mathbf{A}=p_\\mathbf{A}(0)§.",
        )
    }
    OtazkaKind.HODNOTA -> {
        val (u, v) = c.pAt1
        val g = c.g; val at = c.at
        fun cell(i: Int, j: Int, minus: Int): String = if (i == at && j == at) {
            val k = c.shift - minus
            if (k == 0) "a" else if (k > 0) "a+$k" else "a-${-k}"
        } else Frac.of(g[i][j] - if (i == j) minus else 0).tex(true)
        fun matTex(minus: Int, bars: Boolean) = (if (bars) "\\begin{vmatrix}" else "\\begin{pmatrix}") + (0 until 3).joinToString("\\\\") { i -> (0 until 3).joinToString("&") { j -> cell(i, j, minus) } } + (if (bars) "\\end{vmatrix}" else "\\end{pmatrix}")
        val res = linTex(u, v)
        Exercise(
            "la1-k6-otazky", "Charakteristický polynóm v bode", "Šablóna zo skúšky 17. 12. 2025 (variant Frobenius), príklad 1B, nové čísla",
            "Mějme matici s parametrem \$a\\in\\mathbb{C}$: \$\\mathbf{G}=${matTex(0, false)}\\in\\mathbb{C}^{3,3}$. Spočítejte \$p_\\mathbf{G}(1)$.",
            parts = listOf({ _ -> Part(m("§p_\\mathbf{G}(1)=u+v\\,a§:"), Answer.Numbers(listOf("u", "v"), null, listOf(u, v), "\$p_\\mathbf{G}(1)=$res$",
                diagnose = diagnosis(Field.R, listOf(u, v), listOf(listOf(-u, -v) to "Znamienko: §p_\\mathbf{G}(1)=\\det(\\mathbf{G}-\\mathbf{E})§, nie §\\det(\\mathbf{E}-\\mathbf{G})§.")) {
                    "Od každého prvku diagonály odčítaj §1§ a spočítaj determinant §3\\times 3§; vyjde §$res§."
                }), hint = m("§p_\\mathbf{G}(1)=\\det(\\mathbf{G}-\\mathbf{E})§."), aim = 0) }),
            postup = HodnotaPostup,
            solution = {
                val (sub, det) = HodnotaPostup
                HodnotaPostup.solve {
                    sub("Dosadím §\\lambda=1§, lebo §p_\\mathbf{G}(\\lambda)=\\det(\\mathbf{G}-\\lambda\\mathbf{E})§ (Definice 6.7). Od diagonály odčítam §1§.", "p_\\mathbf{G}(1)=${matTex(1, true)}")
                    det("Sarrusovým pravidlom: tri súčiny po diagonálach s plusom, tri po antidiagonálach s mínusom. Nulové súčiny vynechám.", "p_\\mathbf{G}(1)=${sarrusTex(c.g.mapIndexed { i, r -> r.mapIndexed { j, x -> x - if (i == j) 1 else 0 } }, at, c.shift - 1)}=$res")
                }
            },
            hint = "§p_\\mathbf{G}(1)=\\det(\\mathbf{G}-\\mathbf{E})§; parameter ostane vo výsledku.",
        )
    }
    OtazkaKind.POLYNOM_MATICE -> {
        val l = c.lambda; val b = c.b; val res = l * l + b * l
        val q = quadTex(b, 0, "\\mathbf{A}", "\\mathbf{E}")
        val lt = if (l < 0) "($l)" else "$l"
        val bt = when (b) { 1 -> "+$lt"; -1 -> "-$lt"; else -> (if (b > 0) "+" else "-") + kotlin.math.abs(b) + "\\cdot " + lt }
        Exercise(
            "la1-k6-otazky", "Vlastné číslo polynómu v matici", "Šablóna zo skúšky 4. 1. 2024 (variant Abel), príklad 4D, 4 b, nové čísla",
            "Mějme \$\\mathbf{A} \\in \\mathbb{C}^{4,4}$, která má vlastní číslo \$$l\$. Nalezněte nějaké vlastní číslo matice \$$q$.",
            parts = listOf({ _ -> Part(m("Vlastné číslo matice §$q§:"), Answer.Numbers(listOf("\\mu"), null, listOf(Frac.of(res)), "\$$lt^2$bt=$res$",
                diagnose = diagnosis(Field.R, listOf(Frac.of(res)), listOf(
                    listOf(Frac.of(l)) to "To je vlastné číslo §\\mathbf{A}§. Matica §$q§ pôsobí na vlastný vektor ako §${quadTex(b, 0, "\\lambda", "")}§.",
                    listOf(Frac.of(l * l + b)) to "Člen s §\\mathbf{A}§ dá §${b * l}§, lebo §\\mathbf{A}\\mathbf{x}=$l\\mathbf{x}§; nie §$b§.",
                ).filter { it.first != listOf(Frac.of(res)) }) { "§\\mathbf{A}\\mathbf{x}=$l\\mathbf{x}§ dáva §\\mathbf{A}^2\\mathbf{x}=${l * l}\\mathbf{x}§, preto §($q)\\mathbf{x}=$res\\mathbf{x}§." }),
                hint = m("Vezmi vlastný vektor §\\mathbf{x}§ k §$l§ a spočítaj §\\mathbf{A}^2\\mathbf{x}§."), aim = 0) }),
            postup = PolynomMaticePostup,
            solution = {
                val (vec, poly) = PolynomMaticePostup
                PolynomMaticePostup.solve {
                    vec("Vezmem nenulový §\\mathbf{x}§ s §\\mathbf{A}\\mathbf{x}=$l\\mathbf{x}§, lebo taký k vlastnému číslu podľa definície existuje (Definice 6.3).", "\\mathbf{A}^2\\mathbf{x}=\\mathbf{A}($l\\mathbf{x})=$l\\mathbf{A}\\mathbf{x}=${l * l}\\mathbf{x}")
                    poly("Sčítam, a lebo §\\mathbf{x}\\neq\\theta§, je §$res§ vlastné číslo matice §$q§.", "($q)\\mathbf{x}=${l * l}\\mathbf{x}${if (b * l >= 0) "+" else ""}${b * l}\\mathbf{x}=$res\\mathbf{x}")
                }
            },
            hint = "Na vlastný vektor pôsobí §\\mathbf{A}^2§ ako §\\lambda^2§.",
        )
    }
    OtazkaKind.MUSI_EXISTOVAT -> {
        val q = quadTex(c.b, c.c, "\\mathbf{A}", "\\mathbf{E}"); val ql = quadTex(c.b, c.c, "\\lambda", "1")
        Exercise(
            "la1-k6-otazky", "Musí existovať vlastný vektor polynómu v matici?", "Šablóna zo skúšky 19. 1. 2026 (variant Tarski), príklad 3F, bonus 4 b, nové čísla",
            "Uvažujme \$\\mathbf{A} \\in \\mathbb{C}^{n,n}$. Rozhodněte, zda musí existovat nějaké \$\\alpha \\in \\mathbb{C}$ a nenulový vektor \$\\mathbf{x}$ tak, že \$($q)\\mathbf{x} = \\alpha\\mathbf{x}$. Zdůvodněte svou odpověď.",
            parts = listOf(
                { _ -> Part("Musí také §\\alpha§ a §\\mathbf{x}§ existovať?".replace('§', '$'), Answer.Choice(listOf("Musí", "Nemusí"), 0,
                    m("Musí: vlastný vektor §\\mathbf{x}§ matice §\\mathbf{A}§ k §\\lambda§ spĺňa §($q)\\mathbf{x}=($ql)\\mathbf{x}§."),
                    wrong = mapOf(1 to m("Komplexná matica má vždy vlastné číslo (Věta 6.22). Jeho vlastný vektor poslúži aj pre §$q§."))),
                    hint = m("Má §\\mathbf{A}\\in\\mathbb{C}^{n,n}§ vždy vlastné číslo? Čo urobí §$q§ s jeho vlastným vektorom?"), aim = 0) },
                { _ -> Part("Na papier: zdôvodnenie s konkrétnym §\\alpha§.".replace('§', '$'), paperOf(musiSolution(c), musiRubric(), m("Zdôvodnenie musí ukázať §\\alpha§ a nenulový §\\mathbf{x}§. Stačí vlastné číslo §\\lambda§ matice §\\mathbf{A}§ s §\\alpha=$ql§, alebo rovno vlastné číslo matice §$q§ (Věta 6.22).")),
                    hint = m("Vezmi vlastné číslo §\\lambda§ matice §\\mathbf{A}§ a jeho vlastný vektor."), aim = 2) },
            ),
            postup = MusiExistovatPostup,
            solution = { musiSolution(c) },
            hint = "Komplexná matica má vlastné číslo; polynóm v §\\mathbf{A}§ pôsobí na jeho vlastný vektor ako ten polynóm v §\\lambda§.",
        )
    }
    OtazkaKind.REALNE -> Exercise(
        "la1-k6-otazky", "Reálne vlastné číslo reálnej matice §3\\times 3§".replace('§', '$'), "Skúšky 17. 1. 2024 (varianty Boole a Jarník), príklad 1D, bonus 4 b",
        "Mějme matici \$\\mathbf{H} \\in \\mathbb{R}^{3,3}$. Existuje nutně nějaké reálné vlastní číslo matice \$\\mathbf{H}$? Zdůvodněte. V jakém vztahu jsou případná nereálná vlastní čísla této matice?",
        parts = listOf(
            { _ -> Part("Existuje nutne reálne vlastné číslo?", Answer.Choice(listOf("Áno, vždy", "Nie vždy"), 0,
                m("Áno: §p_\\mathbf{H}§ má stupeň §3§ a reálne koeficienty, nereálne korene sú v pároch, takže aspoň jeden je reálny."),
                wrong = mapOf(1 to m("Nereálne korene reálneho polynómu idú v pároch §\\lambda,\\overline{\\lambda}§. Pri troch koreňoch preto jeden ostane reálny."))),
                hint = m("Aký stupeň má §p_\\mathbf{H}§ a aké má koeficienty?"), aim = 0) },
            { _ -> Part("Vzťah nereálnych vlastných čísel:", Answer.Choice(listOf(m("Sú navzájom komplexne združené: §\\lambda§ a §\\overline{\\lambda}§"), m("Sú navzájom opačné: §\\lambda§ a §-\\lambda§"), m("Sú navzájom prevrátené: §\\lambda§ a §\\frac{1}{\\lambda}§")), 0,
                m("§p_\\mathbf{H}(\\overline{\\lambda})=\\overline{p_\\mathbf{H}(\\lambda)}=0§, lebo koeficienty sú reálne. Nereálne vlastné čísla sú preto komplexne združené."),
                wrong = mapOf(
                    1 to m("Opačné byť môžu (napríklad §\\mathrm{i}§ a §-\\mathrm{i}§), ale vždy to neplatí. Vždy platí len to, čo dávajú reálne koeficienty, §p(\\overline{\\lambda})=\\overline{p(\\lambda)}§: s §\\lambda§ je koreňom aj §\\overline{\\lambda}§."),
                    2 to m("Prevrátené byť môžu (napríklad §\\mathrm{i}§ a §-\\mathrm{i}§), ale vždy to neplatí. Vždy platí len to, čo dávajú reálne koeficienty, §p(\\overline{\\lambda})=\\overline{p(\\lambda)}§: s §\\lambda§ je koreňom aj §\\overline{\\lambda}§."),
                )), hint = m("Ak §p§ má reálne koeficienty a §p(\\lambda)=0§, čo je §p(\\overline{\\lambda})§?"), aim = 1) },
            { _ -> Part("Na papier: zdôvodnenie.", paperOf(realneSolution(), realneRubric(), m("Zdôvodnenie stojí na stupni §3§ a reálnych koeficientoch §p_\\mathbf{H}§: nereálne korene sú v združených pároch, takže jeden koreň je reálny.")),
                hint = m("Stupeň §p_\\mathbf{H}§, reálne koeficienty a združené korene."), aim = 2) },
        ),
        postup = RealnePostup,
        solution = { realneSolution() },
        hint = "§p_\\mathbf{H}§ je reálny polynóm stupňa §3§; nereálne korene reálneho polynómu sú v združených pároch.",
    )
}

/** §u+v\,a§ with the usual signs. */
internal fun linTex(u: Frac, v: Frac): String {
    val va = when (v) { Frac.ONE -> "a"; -Frac.ONE -> "-a"; else -> v.tex(true) + "a" }
    return when {
        u.isZero -> va
        v > Frac.ZERO -> u.tex(true) + "+" + va
        else -> u.tex(true) + va
    }
}

/**
 * The nonzero Sarrus products of a 3×3 determinant whose entry ([at], [at]) is a + [shift] and the rest [m] (its value
 * there ignored), each multiplied out: "2(a-1)", "-3". All zero: "0".
 */
internal fun sarrusTex(m: List<List<Int>>, at: Int, shift: Int): String {
    val par = if (shift == 0) "a" else if (shift > 0) "a+$shift" else "a-${-shift}"
    val diagonals = (0 until 3).map { k -> 1 to List(3) { i -> i to (i + k) % 3 } } + (0 until 3).map { k -> -1 to List(3) { i -> i to (k - i + 3) % 3 } }
    val terms = diagonals.mapNotNull { (sign, cells) ->
        val withA = cells.any { (i, j) -> i == at && j == at }
        val k = sign * cells.filter { (i, j) -> !(i == at && j == at) }.fold(1) { acc, (i, j) -> acc * m[i][j] }
        when {
            k == 0 -> null
            !withA -> "$k"
            shift == 0 -> if (k == 1) "a" else if (k == -1) "-a" else "${k}a"
            else -> if (k == 1) "($par)" else if (k == -1) "-($par)" else "$k($par)"
        }
    }
    if (terms.isEmpty()) return "0"
    return terms.mapIndexed { i, t -> if (i > 0 && !t.startsWith("-")) "+$t" else t }.joinToString("")
}

private fun musiSolution(c: OtazkaCase): Solution {
    val (eig, act, end) = MusiExistovatPostup
    val q = quadTex(c.b, c.c, "\\mathbf{A}", "\\mathbf{E}"); val ql = quadTex(c.b, c.c, "\\lambda", "1")
    return MusiExistovatPostup.solve {
        eig("Matica §\\mathbf{A}\\in\\mathbb{C}^{n,n}§ má vlastné číslo §\\lambda§, lebo spektrum komplexnej matice nie je prázdne (Věta 6.22). K nemu existuje nenulový §\\mathbf{x}§ s §\\mathbf{A}\\mathbf{x}=\\lambda\\mathbf{x}§.")
        act("Na ten vektor pôsobí §\\mathbf{A}^2§ ako §\\lambda^2§, lebo §\\mathbf{A}(\\lambda\\mathbf{x})=\\lambda\\mathbf{A}\\mathbf{x}§.", "\\mathbf{A}^2\\mathbf{x}=\\mathbf{A}(\\lambda\\mathbf{x})=\\lambda\\mathbf{A}\\mathbf{x}=\\lambda^2\\mathbf{x}", "($q)\\mathbf{x}=($ql)\\mathbf{x}")
        end("Také §\\alpha§ a §\\mathbf{x}§ existovať musia: §\\alpha=$ql§ a §\\mathbf{x}§ je vlastný vektor §\\mathbf{A}§ k §\\lambda§.", "\\alpha=$ql,\\quad \\mathbf{x}\\neq\\theta")
    }
}

private fun realneSolution(): Solution {
    val (poly, pairs, end) = RealnePostup
    return RealnePostup.solve {
        poly("§p_\\mathbf{H}(\\lambda)=\\det(\\mathbf{H}-\\lambda\\mathbf{E})§ je polynóm stupňa §3§, lebo matica je §3\\times 3§ (Tvrzení 6.8). Koeficienty má reálne, lebo determinant sčíta súčiny reálnych prvkov a §\\lambda§.", "p_\\mathbf{H}(\\lambda)=-\\lambda^3+c_2\\lambda^2+c_1\\lambda+c_0,\\quad c_i\\in\\mathbb{R}")
        pairs("Pre reálne koeficienty je §p(\\overline{\\lambda})=\\overline{p(\\lambda)}§, lebo konjugácia zachováva súčet aj súčin a reálne čísla nemení. S nereálnym koreňom §\\lambda§ je preto koreňom aj §\\overline{\\lambda}\\neq\\lambda§.", "p_\\mathbf{H}(\\lambda)=0\\ \\Rightarrow\\ p_\\mathbf{H}(\\overline{\\lambda})=\\overline{p_\\mathbf{H}(\\lambda)}=0")
        end("Korene s násobnosťami sú tri, lebo súčet algebraických násobností je §3§ (Věta 6.22). Nereálne idú v pároch, preto ich je §0§ alebo §2§ a aspoň jeden koreň je reálny. Nereálne vlastné čísla sú navzájom komplexne združené.", "\\sigma(\\mathbf{H})\\cap\\mathbb{R}\\neq\\emptyset")
    }
}

internal val K6FactGenerators: Map<String, (Random) -> Exercise> = mapOf("la1-k6-otazky" to ::k6OtazkyExercise)

internal val K6FactTemplates = listOf(
    TemplateInfo("la1-k6-otazky", "Krátke otázky o vlastných číslach", "Nulová matica, najmenšie spektrum, čo prezradí §p_\\mathbf{A}§, §p_\\mathbf{G}(1)§, vlastné číslo §\\mathbf{A}^2+b\\mathbf{A}§, reálna matica §3\\times 3§; skúška"),
)
