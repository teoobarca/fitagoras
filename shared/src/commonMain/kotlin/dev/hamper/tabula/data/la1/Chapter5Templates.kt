package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.*
import kotlin.random.Random

/*
 * Exercises of kapitola 5 with new numbers, each as the exams and MARAST ask it and computed by la/Det.kt:
 * inversions, sign, inverse and composition of a permutation (MARAST 13876, 13920; Proseminář 4 22/23); the summands of
 * the definition (skúšky 6. 1. 2025, 14. 1. 2026, 11. 1. 2024, 19. 1. 2026; MARAST 13919, 13922); the determinant by
 * GEM over R and Z_p (Postup 5.29; MARAST 13877, 13931, 13938, skúška 27. 1. 2025) and regularity (Věta 5.24); the
 * determinant of a product, inverse, transpose and multiple (skúšky 6. 1. 2025 až 2. 2. 2026, otázka za Důsledkom 5.27);
 * the expansion along a row or a column (Věta 5.34; MARAST 13956, Příklad 5.37).
 */

private fun Random.perm(n: Int): Perm = (1..n).shuffled(this)
private fun signTex(s: Int) = if (s == 1) "1" else "-1"
private fun pred(k: Int) = if (k == 1) "pred §1§ menším" else "pred §$k§ menšími"
private val Letters = listOf("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p")
/** a_{ij} as the letter the exams write in a 4×4 matrix: a, b, c, d in the first row. */
private fun letter(i: Int, j: Int) = Letters[4 * i + j]
private val LetterMatrix = "\\begin{pmatrix}" + (0 until 4).joinToString("\\\\") { i -> (0 until 4).joinToString("&") { j -> letter(i, j) } } + "\\end{pmatrix}"
private fun parens(x: Frac) = if (x < Frac.ZERO) "(" + x.tex(true) + ")" else x.tex(true)

/* ---- 1. inversions, sign, inverse permutation, composition ---------------------------------------------------- */

val ZnamienkoPostup = postup(
    "Spočítaj inverzie" to "Pri každom čísle zápisu spočítaj menšie čísla, ktoré stoja za ním, a sčítaj.",
    "Urči znamienko" to "§\\sgn\\pi=(-1)^{I_\\pi}§: párny počet inverzií dá §1§, nepárny §-1§.",
    "Inverzná permutácia" to "§\\pi^{-1}(k)§ je poradie, na ktorom v zápise §\\pi§ stojí číslo §k§.",
    "Zlož permutácie" to "§(\\pi\\circ\\rho)(k)=\\pi(\\rho(k))§: najprv §\\rho§, potom §\\pi§.",
)

/** The inversions of [p] as a display formula, breaking between pairs on a narrow screen. */
internal fun inversionsTex(p: Perm) = p.inversions().joinToString(",\\softbreak[2] ") { "(${it.first},${it.second})" }

/** How many smaller numbers stand after each number of [p] that has some: the count of Kleprlík's "předbíhání". */
private fun perNumber(p: Perm) = p.indices.mapNotNull { i -> p.drop(i + 1).count { it < p[i] }.takeIf { it > 0 }?.let { p[i] to it } }

internal fun SolutionScope.inversionSteps(p: Perm, name: String, count: Aim, sign: Aim) {
    val k = p.inversions().size
    val per = perNumber(p)
    count("Pri každom čísle spočítam menšie čísla, ktoré stoja za ním; sú to inverzie.",
        listOf(Formula(inversionsTex(p)), Formula("I_{$name}=" + (if (per.size > 1) per.joinToString("+") { it.second.toString() } + "=" else "") + "$k", per.joinToString(", ") { (x, c) -> "§$x§ stojí ${pred(c)}" })))
    sign("Počet inverzií §$k§ je " + (if (k % 2 == 0) "párny" else "nepárny") + ", preto je znamienko " + (if (k % 2 == 0) "§1§." else "§-1§."),
        "\\sgn $name=" + (if (k == 1) "" else "(-1)^{$k}=") + signTex(p.sgn()))
}

fun k5ZnamienkoExercise(r: Random): Exercise {
    while (true) {
        val n = r.pick(4, 6)
        val p = r.perm(n)
        val k = p.inversions().size
        if (k < 3 || k > n * (n - 1) / 2 - 2) continue
        val rho = r.perm(n)
        if (rho == (1..n).toList() || rho == p.inverse() || rho == p) continue
        val inv = p.inverse()
        val comp = p after rho
        val wrongComp = rho after p
        if (comp == wrongComp || inv == p.reversed()) continue
        val total = n * (n - 1) / 2
        val adjacent = (0 until n - 1).count { p[it] > p[it + 1] }
        val sgn = p.sgn()
        val text = "Zjistěte počet inverzí v permutaci \$\\pi=${p.tex()}\\in S_{$n}$ a její znaménko. Najděte inverzní permutaci \$\\pi^{-1}$ a permutaci \$\\pi\\circ\\rho$, kde \$\\rho=${rho.tex()}\\in S_{$n}$."
        val (first, firstCount) = perNumber(p).first()
        return Exercise(
            "la1-k5-znamienko", "Inverzie a znamienko permutácie", "Šablóna podľa MARAST 13876 a 13920 a Proseminára 4 (22/23), nové čísla",
            text,
            parts = listOf(
                { _ -> Part("Počet inverzí \$I_\\pi=$", Answer.Numbers(listOf("I_\\pi"), null, listOf(k.q()), "\$I_\\pi=$k$", diagnose = diagnosis(Field.R, listOf(k.q()), listOf(
                    (if (total - k != adjacent) listOf((total - k).q()) else null) to "Spočítal si dvojice v správnom poradí. Inverzia je dvojica, v ktorej väčšie číslo stojí pred menším (Definice 5.6).",
                    (if (total - k != adjacent) listOf(adjacent.q()) else null) to "Inverzia nie je len medzi susednými číslami. Rátaj každú dvojicu, v ktorej väčšie číslo stojí kdekoľvek pred menším.",
                    listOf(total.q()) to "§${total}§ sú všetky dvojice. Inverzie sú len tie, kde väčšie číslo stojí pred menším.",
                )) { "Pri každom čísle zápisu spočítaj menšie čísla, ktoré stoja za ním; napríklad §$first§ stojí ${pred(firstCount)}." }),
                    hint = "Pri každom čísle zápisu spočítaj menšie čísla, ktoré stoja za ním, a sčítaj.", aim = 0) },
                { _ -> Part("\$\\sgn\\pi=$", Answer.Choice(listOf("$1$", "$-1$"), if (sgn == 1) 0 else 1,
                    "Inverzií je \$$k$, " + (if (k % 2 == 0) "párny počet, \$\\sgn\\pi=(-1)^{$k}=1$." else "nepárny počet, \$\\sgn\\pi=(-1)^{$k}=-1$."),
                    wrong = mapOf((if (sgn == 1) 1 else 0) to ("Znamienko je §(-1)^{I_\\pi}§ a §I_\\pi=$k§ je " + (if (k % 2 == 0) "párne, teda §1§." else "nepárne, teda §-1§.")).replace('§', '$'))),
                    hint = "§\\sgn\\pi=(-1)^{I_\\pi}§: párny počet inverzií dá §1§, nepárny §-1§.".replace('§', '$'), aim = 1) },
                { _ -> Part("Inverzní permutace \$\\pi^{-1}=$", Answer.Numbers((1..n).map { "\\pi^{-1}($it)" }, null, inv.map { it.q() }, "\$\\pi^{-1}=${inv.tex()}$", diagnose = diagnosis(Field.R, inv.map { it.q() }, listOf(
                    p.map { it.q() } to "To je §\\pi§ samo. Inverzná permutácia vracia: §\\pi^{-1}(k)§ je poradie, na ktorom v zápise §\\pi§ stojí §k§.",
                    p.reversed().map { it.q() } to "Obrátil si poradie zápisu. Inverzná permutácia je inverzné zobrazenie: §\\pi(i)=k§ práve keď §\\pi^{-1}(k)=i§.",
                )) { g -> val kk = (1..n).first { g.getOrNull(it - 1) != inv[it - 1].q() }; "Číslo §$kk§ stojí v zápise §\\pi§ na mieste §${inv[kk - 1]}§, preto §\\pi^{-1}($kk)=${inv[kk - 1]}§." }),
                    hint = "§\\pi^{-1}(k)§ je poradie, na ktorom v zápise §\\pi§ stojí číslo §k§.".replace('§', '$'), aim = 2) },
                { _ -> Part("\$\\pi\\circ\\rho=$", Answer.Numbers((1..n).map { "(\\pi\\circ\\rho)($it)" }, null, comp.map { it.q() }, "\$\\pi\\circ\\rho=${comp.tex()}$", diagnose = diagnosis(Field.R, comp.map { it.q() }, listOf(
                    wrongComp.map { it.q() } to "To je §\\rho\\circ\\pi§. Pri §\\pi\\circ\\rho§ sa najprv použije §\\rho§, potom §\\pi§: §(\\pi\\circ\\rho)(k)=\\pi(\\rho(k))§.",
                )) { g -> val kk = (1..n).first { g.getOrNull(it - 1) != comp[it - 1].q() }; "§(\\pi\\circ\\rho)($kk)=\\pi(\\rho($kk))=\\pi(${rho[kk - 1]})=${comp[kk - 1]}§." }),
                    hint = "§(\\pi\\circ\\rho)(k)=\\pi(\\rho(k))§: najprv §\\rho§, potom §\\pi§.".replace('§', '$'), aim = 3) },
            ),
            postup = ZnamienkoPostup,
            solution = {
                val (count, sign, inverse, compose) = ZnamienkoPostup
                ZnamienkoPostup.solve {
                    inversionSteps(p, "\\pi", count, sign)
                    inverse("§\\pi(i)=k§ práve vtedy, keď §\\pi^{-1}(k)=i§: na miesto §k§ píšem poradie, na ktorom v zápise §\\pi§ stojí §k§.",
                        "\\pi^{-1}=${inv.tex()}")
                    compose("Najprv použijem §\\rho§, potom §\\pi§, lebo §(\\pi\\circ\\rho)(k)=\\pi(\\rho(k))§.",
                        listOf(Formula("\\begin{aligned}" + (1..n).joinToString("\\\\") { kk -> "(\\pi\\circ\\rho)($kk)&=\\pi(${rho[kk - 1]})=${comp[kk - 1]}" } + "\\end{aligned}"),
                            Formula("\\pi\\circ\\rho=${comp.tex()}")))
                }
            },
            hint = "Inverzie: menšie čísla za každým číslom. Znamienko: §(-1)^{I_\\pi}§. Inverzná: poradie čísla §k§ v zápise. Zloženie: najprv §\\rho§.".replace('§', '$'),
        )
    }
}

/* ---- 2. the summands of the definition ---------------------------------------------------------------------- */

val ScitanecPostup = postup(
    "Prečítaj permutáciu" to "V sčítanci je z riadku §k§ prvok zo stĺpca §\\pi(k)§: zoraď činitele podľa riadkov a prečítaj stĺpce.",
    "Urči znamienko" to "Spočítaj inverzie v §\\pi§; sčítanec ide do §\\det\\mathbf{B}§ so znamienkom §\\sgn\\pi=(-1)^{I_\\pi}§.",
    "Sčítanec s opačným znamienkom" to "Prehoď v §\\pi§ dve čísla: transpozícia znamienko otočí (Věta 5.47).",
)

val RozmerPostup = postup(
    "Koľko je sčítancov" to "Sčítanec je jeden za každú permutáciu z §S_n§, a tých je §n!§.",
    "Najmenšie §n§" to "Nájdi najmenšie §n§, pre ktoré §n!§ prekročí zadané číslo.",
)

val NenuloveSucinyPostup = postup(
    "Koľko je sčítancov" to "Sčítanec je jeden za každú permutáciu z §S_4§, a tých je §4!=24§.",
    "Ktoré sú nulové" to "Sčítanec s nulou na mieste §(i,j)§ patrí permutácii s §\\pi(i)=j§; ak ich zarátaš pri dvoch nulách, vráť ich späť.",
    "Záver" to "Od všetkých sčítancov odčítaj nulové.",
)

val ZapornyPostup = postup(
    "Nenulové sčítance" to "Z každého riadku vyber nenulový prvok tak, aby sa stĺpce neopakovali.",
    "Znamienka" to "Ku každému prečítaj permutáciu a spočítaj jej inverzie: §\\sgn\\pi=(-1)^{I_\\pi}§.",
    "Vyber sčítanec" to "Vezmi nenulový sčítanec permutácie s nepárnym počtom inverzií.",
)

val ZDefinicePostup = postup(
    "Nenulové sčítance" to "Z každého riadku vyber nenulový prvok tak, aby sa stĺpce neopakovali; ostatné sčítance sú nulové.",
    "Znamienka" to "Ku každému vybranému súčinu prečítaj permutáciu §\\pi§ a spočítaj jej inverzie: §\\sgn\\pi=(-1)^{I_\\pi}§.",
    "Súčet" to "Sčítaj súčiny so znamienkami, nad §\\mathbb{Z}_p§ modulo §p§.",
)

/** A product of entries in the order the exam writes it (shuffled): "d\cdot g\cdot m\cdot j". */
private fun productTex(p: Perm, order: List<Int>) = order.joinToString("\\cdot ") { i -> letter(i, p[i] - 1) }

/** The summands of Definice 5.12 that are not zero, each with its permutation: the solution of "z definice". */
internal fun SolutionScope.definitionSteps(f: Field, a: Mat, pick: Aim, signs: Aim, sum: Aim) {
    val n = a.n
    val nz = permutations(n).filter { !f.summand(a, it).isZero }
    val mod = if (f is Field.Zp) " Počítam modulo §${f.p}§." else ""
    if (nz.isEmpty()) {
        pick("Každá permutácia trafí aspoň jeden nulový prvok, takže všetky sčítance sú nulové.")
        sum("Súčet samých núl je nula.", "\\det\\mathbf{A}=0")
        return
    }
    pick(if (nz.size == factorial(n).toInt()) "Matica nemá nulový prvok, preto sú nenulové všetky §${nz.size}§ sčítance." else "Nenulové sú len sčítance permutácií, ktoré z každého riadku vyberú nenulový prvok; je ich §${nz.size}§.",
        nz.map { pi -> Formula("\\pi=${pi.tex()}:\\quad " + pi.indices.joinToString("\\cdot ") { i -> parens(a[i, pi[i] - 1]) }) })
    signs("Znamienko je §(-1)^{I_\\pi}§, preto pri každej permutácii spočítam inverzie.",
        nz.map { pi -> Formula("I_{${pi.tex()}}=${pi.inversions().size},\\quad \\sgn=${signTex(pi.sgn())}") })
    val terms = nz.map { pi -> val s = f.summand(a, pi); if (pi.sgn() == 1) s else f.neg(s) }
    val raw = nz.fold(Frac.ZERO) { acc, pi -> val s = pi.indices.fold(Frac.ONE) { x, i -> x * a[i, pi[i] - 1] }; if (pi.sgn() == 1) acc + s else acc - s }
    val signed = nz.joinToString("") { pi -> val s = pi.indices.fold(Frac.ONE) { x, i -> x * a[i, pi[i] - 1] }; (if (pi.sgn() == 1) "+" else "-") + parens(s) }.removePrefix("+")
    val det = terms.fold(Frac.ZERO) { acc, t -> f.add(acc, t) }
    sum("Sčítam súčiny so znamienkami.$mod", if (f is Field.Zp && raw != det) "\\det\\mathbf{A}=$signed=${raw.tex(true)}\\equiv ${det.tex(true)}\\pmod{${f.p}}" else "\\det\\mathbf{A}=$signed=${det.tex(true)}")
}

/** Judges a permutation the student wrote (π(1), …, π(n)) by its property: a permutation, and [want] of it. */
private fun judgePerm(n: Int, entries: List<List<Vec>>, want: (Perm) -> String?): VectorsResult {
    val v = entries.firstOrNull()?.firstOrNull() ?: return VectorsResult(false, "Napíš permutáciu.", listOf(null))
    if (v.any { !it.isInt }) return VectorsResult(false, m("Permutácia má len celé čísla od §1§ po §$n§."), listOf(m("Celé čísla od §1§ po §$n§.")))
    val p = v.map { it.num.toInt() }
    if (!p.isPermutation()) return VectorsResult(false, m("To nie je permutácia: každé z čísel §1,\\dots,$n§ musí byť v zápise práve raz."), listOf(m("Číslo sa opakuje alebo chýba.")))
    val bad = want(p) ?: return VectorsResult(true, m("Správne: §\\pi=${p.tex()}§ má §${p.inversions().size}§ inverzií, §\\sgn\\pi=${signTex(p.sgn())}§."), listOf(null))
    return VectorsResult(false, m(bad), listOf(m(bad)))
}

fun k5ScitanecExercise(r: Random): Exercise = when (r.nextInt(4)) {
    0 -> k5ProductVariant(r)
    1 -> k5NegativeVariant(r)
    2 -> k5CountVariant(r)
    else -> k5DefinitionVariant(r)
}

/** Skúška 6. 1. 2025 a 14. 1. 2026, B: the permutation of a product of letters, its sign, a summand of the other sign. */
private fun k5ProductVariant(r: Random): Exercise {
    val (p, order) = r.productDraw()
    return k5ProductVariant(p, order)
}

/** A permutation of S_4 with an inversion and the order the exam writes its product in. */
private fun Random.productDraw(): Pair<Perm, List<Int>> {
    var p = perm(4)
    while (p.inversions().isEmpty()) p = perm(4)
    return p to (0 until 4).shuffled(this)
}

/** The product variant for the permutation [p] of the product written in [order]. */
private fun k5ProductVariant(p: Perm, order: List<Int>): Exercise {
    val sgn = p.sgn()
    val prod = productTex(p, order)
    // the exam's further questions (its sign, a summand of the other sign) are the parts below, so the first answer stays on screen
    val text = "Uvažujme matici \$\\mathbf{B}=$LetterMatrix\\in\\mathbb{R}^{4,4}$. Která permutace odpovídá součinu \$$prod$?"
    val asWritten = order.map { p[it] }
    val colsToRows = p.inverse()
    val swapped = p.toMutableList().also { val t = it[0]; it[0] = it[1]; it[1] = t }
    return Exercise(
        "la1-k5-scitanec", "Sčítanec z definície determinantu", "Skúšky 6. 1. 2025 a 14. 1. 2026, príklad B",
        text,
        parts = listOf(
            { _ -> Part("Permutace, která odpovídá součinu:", Answer.Numbers((1..4).map { "\\pi($it)" }, null, p.map { it.q() }, "\$\\pi=${p.tex()}$", diagnose = diagnosis(Field.R, p.map { it.q() }, listOf(
                (if (asWritten != p) asWritten.map { it.q() } else null) to "Stĺpce si čítal v poradí činiteľov. Činitele zoraď podľa riadkov: §\\pi(k)§ je stĺpec prvku z §k§-teho riadku.",
                (if (colsToRows != p) colsToRows.map { it.q() } else null) to "Prečítal si riadky podľa stĺpcov, to je §\\pi^{-1}§. Na mieste §k§ má byť stĺpec prvku z §k§-teho riadku.",
            )) { "Na mieste §k§ je stĺpec prvku z §k§-teho riadku. Napríklad §${letter(0, p[0] - 1)}§ je v 1. riadku a ${p[0]}. stĺpci." }),
                hint = "Zoraď činitele podľa riadkov: z riadku §k§ je prvok zo stĺpca §\\pi(k)§.".replace('§', '$'), aim = 0) },
            { _ -> Part("Znaménko sčítance \$$prod$ v \$\\det\\mathbf{B}$:", Answer.Choice(listOf("\$+$, \$\\sgn\\pi=1$", "\$-$, \$\\sgn\\pi=-1$"), if (sgn == 1) 0 else 1,
                "\$\\pi=${p.tex()}$ má \$${p.inversions().size}$ inverzií, \$\\sgn\\pi=${signTex(sgn)}$.",
                wrong = mapOf((if (sgn == 1) 1 else 0) to "Inverzií je \$${p.inversions().size}$: \$${p.inversions().joinToString(",") { "(${it.first},${it.second})" }}$. Preto \$\\sgn\\pi=${signTex(sgn)}$.")),
                hint = "Spočítaj inverzie permutácie: §\\sgn\\pi=(-1)^{I_\\pi}§.".replace('§', '$'), aim = 1) },
            { _ -> Part("Permutace sčítance s opačným znaménkem:", Answer.Vectors((1..4).map { "\\pi($it)" }, null, 1..1, entry = "permutáciu",
                check = { e -> judgePerm(4, e) { q -> if (q.sgn() == sgn) "§\\sgn${q.tex()}=${signTex(q.sgn())}§, rovnaké ako pri §\\pi§. Prehoď v §\\pi§ dve čísla, to znamienko otočí (Věta 5.47)." else null } },
                example = listOf(listOf(swapped.map { it.q() }))),
                hint = "Prehoď v §\\pi§ dve čísla: transpozícia znamienko otočí.".replace('§', '$'), aim = 2) },
        ),
        postup = ScitanecPostup,
        solution = {
            val (read, sign, other) = ScitanecPostup
            ScitanecPostup.solve {
                read("Zoradím činitele podľa riadkov a prečítam ich stĺpce, lebo z riadku §k§ je prvok zo stĺpca §\\pi(k)§.",
                    "${(0 until 4).joinToString("\\cdot ") { letter(it, p[it] - 1) }}=" + (0 until 4).joinToString("") { "b_{${it + 1}${p[it]}}" } + ",\\quad \\pi=${p.tex()}")
                sign("Inverzie sú §${p.inversions().joinToString(",") { "(${it.first},${it.second})" }}§, ich počet §${p.inversions().size}§ je " + (if (sgn == 1) "párny, preto sčítanec ide s plusom." else "nepárny, preto sčítanec ide s mínusom."),
                    "\\sgn\\pi=" + (if (p.inversions().size == 1) "" else "(-1)^{${p.inversions().size}}=") + signTex(sgn))
                other("Prehodím prvé dve čísla permutácie, lebo transpozícia znamienko otočí (Věta 5.47). Každá permutácia s opačným znamienkom je správna.",
                    "\\sigma=${swapped.tex()},\\quad ${(0 until 4).joinToString("\\cdot ") { letter(it, swapped[it] - 1) }},\\quad \\sgn\\sigma=${signTex(swapped.sgn())}")
            }
        },
        hint = "Zoraď činitele podľa riadkov a prečítaj stĺpce; znamienko z počtu inverzií; opačné znamienko dá prehodenie dvoch čísel.",
    )
}

/**
 * A real matrix with zeros where [zeros] say and positive numbers elsewhere, as on the exam (14. 1. 2026): a summand
 * with a minus sign is then also a negative number, so "záporné znaménko" reads one way only.
 */
private fun Random.sparse(n: Int, zeros: Set<Pair<Int, Int>>): Mat = Mat(List(n) { i -> List(n) { j -> if (i to j in zeros) Frac.ZERO else pick(1, 9).q() } })

/** Skúška 14. 1. 2026 (variant Kurzweil), B: a nonzero summand with a minus sign, and how many summands are nonzero. */
private fun k5NegativeVariant(r: Random): Exercise {
    while (true) {
        val zeros = (0 until 4).flatMap { i -> (0 until 4).map { j -> i to j } }.shuffled(r).take(r.pick(5, 8)).toSet()
        val a = r.sparse(4, zeros)
        val nz = permutations(4).filter { pi -> pi.indices.all { i -> !a[i, pi[i] - 1].isZero } }
        val neg = nz.filter { it.sgn() == -1 }
        if (neg.isEmpty() || nz.size == neg.size || nz.size > 8) continue
        val text = "Uvažujme matici \$\\mathbf{B}=${a.tex()}\\in\\mathbb{R}^{4,4}$. Napište nějaký sčítanec z definice determinantu, který je nenulový a má záporné znaménko. Jaké permutaci odpovídá?"
        return Exercise(
            "la1-k5-scitanec", "Sčítanec z definície determinantu", "Šablóna zo skúšky 14. 1. 2026 (variant Kurzweil), príklad B",
            text,
            parts = listOf(
                { _ -> Part("Permutace nenulového sčítance se záporným znaménkem:", Answer.Vectors((1..4).map { "\\pi($it)" }, null, 1..1, entry = "permutáciu",
                    check = { e -> judgePerm(4, e) { q ->
                        val zeroAt = q.indices.firstOrNull { i -> a[i, q[i] - 1].isZero }
                        when {
                            zeroAt != null -> "Sčítanec je nulový: z ${zeroAt + 1}. riadku berie prvok §b_{${zeroAt + 1}${q[zeroAt]}}=0§."
                            q.sgn() == 1 -> "Sčítanec je nenulový, ale §${q.tex()}§ má §${q.inversions().size}§ inverzií, teda kladné znamienko. Nájdi inú permutáciu s nepárnym počtom inverzií, ktorá z každého riadku vyberie nenulový prvok; jedno prehodenie nemusí stačiť."
                            else -> null
                        }
                    } }, example = listOf(listOf(neg.first().map { it.q() }))),
                    hint = "Z každého riadku vyber nenulový prvok tak, aby sa stĺpce neopakovali; potom over, že permutácia má nepárny počet inverzií.", aim = 2) },
                { _ -> Part("Kolik nenulových sčítanců má součet z definice \$\\det\\mathbf{B}$?", Answer.Numbers(listOf("\\text{počet}"), null, listOf(nz.size.q()), "\$${nz.size}$", diagnose = diagnosis(Field.R, listOf(nz.size.q()), listOf(
                    listOf(24.q()) to "§24=4!§ sú všetky sčítance. Nulový prvok v sčítanci ho celý vynuluje.",
                    listOf(neg.size.q()) to "To sú len tie so záporným znamienkom. Pýtame sa na všetky nenulové.",
                )) { "Prejdi permutácie z §S_4§ a nechaj tie, ktoré z každého riadku vyberú nenulový prvok." }),
                    hint = "Sčítanec je nenulový, keď z každého riadku berie nenulový prvok.", aim = 0) },
            ),
            postup = ZapornyPostup,
            solution = {
                val (pick, signs, sum) = ZapornyPostup
                ZapornyPostup.solve {
                    pick("Nenulové sú len sčítance permutácií, ktoré z každého riadku vyberú nenulový prvok; je ich §${nz.size}§.",
                        nz.map { pi -> Formula("\\pi=${pi.tex()}:\\quad " + pi.indices.joinToString("\\cdot ") { i -> parens(a[i, pi[i] - 1]) }) })
                    signs("Znamienko je §(-1)^{I_\\pi}§, preto pri každej permutácii spočítam inverzie.", nz.map { pi -> Formula("I_{${pi.tex()}}=${pi.inversions().size},\\quad \\sgn=${signTex(pi.sgn())}") })
                    sum("So záporným znamienkom sú §${neg.size}§ z nich, každý je správna odpoveď; napríklad permutácia §${neg.first().tex()}§.",
                        "-" + neg.first().indices.joinToString("\\cdot ") { i -> "b_{${i + 1}${neg.first()[i]}}" })
                }
            },
            hint = "Nenulový sčítanec obíde všetky nuly; záporné znamienko má permutácia s nepárnym počtom inverzií.",
        )
    }
}

/** MARAST 13919 a 13922, skúška 11. 1. 2024 (varianty Stirling a Heine): how many summands. */
private fun k5CountVariant(r: Random): Exercise {
    val choice = r.nextInt(2)
    if (choice == 0) {
        val n = r.pick(4, 7)
        val bound = r.pick((factorial(n - 1) + 1).toInt(), (factorial(n) - 1).toInt())
        val text = "O matici \$\\mathbf{A}$ víme, že při počítání jejího determinantu z definice jsme potřebovali více než \$$bound$ sčítanců. Jaké nejmenší rozměry mohla matice \$\\mathbf{A}$ mít?"
        return Exercise(
            "la1-k5-scitanec", "Sčítance z definície determinantu", "Šablóna zo skúšky 11. 1. 2024 (varianty Stirling a Heine), príklad C a E",
            text,
            parts = listOf({ _ -> Part("Nejmenší \$n$, pro které má \$\\mathbf{A}\\in T^{n,n}$ víc než \$$bound$ sčítanců:", Answer.Numbers(listOf("n"), null, listOf(n.q()), "\$n=$n$, lebo \$${n - 1}!=${factorial(n - 1)}\\leq $bound<$n!=${factorial(n)}$", diagnose = diagnosis(Field.R, listOf(n.q()), listOf(
                listOf((n - 1).q()) to "Matica §${n - 1}\\times ${n - 1}§ má §${n - 1}!=${factorial(n - 1)}§ sčítancov, a to nie je viac než §$bound§.",
                listOf((n + 1).q()) to "§$n!=${factorial(n)}§ už je viac než §$bound§, takže stačí §$n\\times $n§.",
            )) { "Sčítancov je §n!§, jeden za každú permutáciu. Hľadaj najmenšie §n§ s §n!>$bound§." }),
                hint = "Sčítancov je §n!§: hľadaj najmenšie §n§, pre ktoré §n!§ prekročí zadané číslo.".replace('§', '$')) }),
            postup = RozmerPostup,
            solution = {
                val (perms, end) = RozmerPostup
                RozmerPostup.solve {
                    perms("Súčet v definícii má jeden sčítanec za každú permutáciu z §S_n§, a tých je §n!§.", "\\big|S_n\\big|=n!")
                    end("Hľadám najmenšie §n§ s §n!>$bound§; §${n - 1}!§ ešte nestačí.", "${n - 1}!=${factorial(n - 1)}\\leq $bound<${factorial(n)}=$n!", "\\mathbf{A}\\in T^{$n,$n}")
                }
            },
            hint = "Sčítancov je n!, jeden za každú permutáciu.",
        )
    }
    val n = 4
    val k = r.pick(1, 3)
    val rows = (0 until n).shuffled(r).take(k); val cols = (0 until n).shuffled(r).take(k)
    val zeros = rows.indices.map { rows[it] to cols[it] }.toSet()
    val count = permutations(n).count { pi -> pi.indices.none { i -> i to pi[i] - 1 in zeros } }
    val zw = when (k) { 1 -> "právě jednu nulu"; 2 -> "právě dvě nuly, které nejsou ve stejném řádku ani sloupci"; else -> "právě tři nuly, žádné dvě ve stejném řádku ani sloupci" }
    val text = "Matice z \$\\mathbb{R}^{4,4}$ obsahuje $zw; ostatní prvky jsou nenulové. Kolik nenulových součinů bude obsahovat rozpis determinantu dle definice?"
    return Exercise(
        "la1-k5-scitanec", "Sčítance z definície determinantu", "Šablóna podľa MARAST 13922, nové čísla",
        text,
        parts = listOf({ _ -> Part("Počet nenulových součinů:", Answer.Numbers(listOf("\\text{počet}"), null, listOf(count.q()), "\$$count$", diagnose = diagnosis(Field.R, listOf(count.q()), listOf(
            listOf(24.q()) to "§24§ sú všetky sčítance. Tie, ktoré obsahujú nulu, sú nulové.",
            listOf((24 - 6 * k).q()) to "Odčítal si sčítance s každou nulou, ale tie, ktoré obsahujú dve nuly naraz, si odčítal dvakrát. Pripočítaj ich späť.",
        )) { "Sčítanec s nulou v §(i,j)§ je permutácia s §\\pi(i)=j§: takých je §3!=6§. Sčítance s dvoma nulami naraz nerátaj dvakrát." }),
            hint = "Spočítaj permutácie, ktoré netrafia žiadnu nulu: od §24§ odčítaj tie s nulou, a čo si odčítal dvakrát, vráť.".replace('§', '$')) }),
        postup = NenuloveSucinyPostup,
        solution = {
            val (perms, nonzero, end) = NenuloveSucinyPostup
            NenuloveSucinyPostup.solve {
                perms("Súčet v definícii má jeden sčítanec za každú permutáciu z §S_4§, a tých je §4!§.", "\\big|S_4\\big|=4!=24")
                val one = 6 * k
                val two = if (k >= 2) (k * (k - 1) / 2) * 2 else 0
                val three = if (k == 3) 1 else 0
                nonzero("Sčítanec s nulou na mieste §(i,j)§ patrí permutácii s §\\pi(i)=j§; pre jednu nulu je ich §3!=6§. " +
                    (if (k >= 2) "Nuly nie sú v spoločnom riadku ani stĺpci, preto dve naraz obsahuje §2!=2§ permutácií" + (if (k == 3) " a tri naraz §1§" else "") + "; tie by som inak odčítal viackrát." else "Ostatné sčítance nulu neobsahujú."),
                    when (k) { 1 -> "24-6=$count"; 2 -> "24-2\\cdot 6+$two=$count"; else -> "24-3\\cdot 6+3\\cdot 2-$three=$count" })
                end("Odčítam nulové sčítance od všetkých, nenulových súčinov je §$count§.", "$count")
            }
        },
        hint = "Sčítanec je nulový, keď obsahuje nulu. Rátaj permutácie, ktoré všetky nuly obídu.",
    )
}

/** Skúška 4. 1. 2024 (variant Abel) a 19. 1. 2026 (variant Tarski), B: a sparse matrix, its determinant from the definition. */
private fun k5DefinitionVariant(r: Random): Exercise {
    while (true) {
        val f: Field = if (r.nextBoolean()) Field.R else Field.Zp(listOf(5, 7).random(r))
        val n = r.pick(4, 5)
        val base = r.perm(n); val second = if (r.nextBoolean()) r.perm(n) else base
        val lo = if (f is Field.Zp) 1 else -3; val hi = if (f is Field.Zp) f.p - 1 else 4
        val rows = List(n) { i -> MutableList(n) { 0 } }
        for (pi in listOf(base, second)) for (i in 0 until n) rows[i][pi[i] - 1] = r.nonzero(lo, hi)
        val a = f.mat(rows)
        val nz = permutations(n).filter { !f.summand(a, it).isZero }
        if (nz.isEmpty() || nz.size > 3 || a.rows.flatten().count { !it.isZero } > 2 * n) continue
        val det = f.detByDefinition(a)
        val dom = matSpace(f, n, n)
        val text = "Spočtěte z definice determinant matice \$\\mathbf{A}=${a.tex()}\\in $dom$. Nulové sčítance nemusíte vypisovat."
        val p = (f as? Field.Zp)?.p
        val unsigned = nz.fold(Frac.ZERO) { acc, pi -> f.add(acc, f.summand(a, pi)) }
        return Exercise(
            "la1-k5-scitanec", "Determinant z definície", "Šablóna zo skúšok 4. 1. 2024 (variant Abel) a 19. 1. 2026 (variant Tarski), príklad B",
            text,
            parts = listOf({ _ -> Part("\$\\det\\mathbf{A}=$", Answer.Numbers(listOf("\\det\\mathbf{A}"), p, listOf(det), "\$\\det\\mathbf{A}=${det.tex(true)}$", diagnose = diagnosis(f, listOf(det), listOf(
                listOf(unsigned) to "Sčítal si súčiny bez znamienok. Každý ide so znamienkom svojej permutácie, §\\sgn\\pi=(-1)^{I_\\pi}§.",
                listOf(f.neg(det)) to "Znamienko výsledku nesedí: skontroluj počet inverzií pri každej permutácii.",
            )) { "Nájdi permutácie, ktoré z každého riadku vyberú nenulový prvok, a každý súčin vezmi so znamienkom svojej permutácie." + (if (p != null) " Počítaj modulo §$p§." else "") }),
                hint = "Nenulové sú len sčítance permutácií, ktoré obídu všetky nuly; každý so znamienkom svojej permutácie.") }),
            postup = ZDefinicePostup,
            solution = { val (pick, signs, sum) = ZDefinicePostup; ZDefinicePostup.solve { definitionSteps(f, a, pick, signs, sum) } },
            hint = "Nenulové sčítance: z každého riadku nenulový prvok, stĺpce sa neopakujú. Znamienko z inverzií.",
        )
    }
}

/* ---- 3. the determinant by GEM (Postup 5.29) and regularity (Věta 5.24) ----------------------------------------- */

val DetPostup = postup(
    "Uprav na hornú trojuholníkovú" to "Riadkovými úpravami GEM vynuluj prvky pod diagonálou.",
    "Zaznamenaj zmeny determinantu" to "(G1) zmení znamienko, pri (G2) s číslom §\\alpha§ vynásob determinant §\\alpha^{-1}§, (G3) ho nemení.",
    "Vynásob diagonálu" to "Determinant hornej trojuholníkovej matice je súčin diagonály; vynásob ho zaznamenanými činiteľmi.",
    "Regularita" to "Matica je regulárna práve vtedy, keď jej determinant nie je nula (Věta 5.24).",
)

/** "−\tfrac{1}{3}\cdot " as the factor in front of a determinant, nothing for 1. */
private fun factorTex(c: Frac) = when (c) { Frac.ONE -> ""; -Frac.ONE -> "-"; else -> c.tex(true) + "\\cdot " }

/** The factor as written on paper: over Z_p only swaps happen (no (G2)), so it is ±1, never p - 1. */
private fun shownFactor(w: DetWalk): Frac = if (w.f is Field.Zp && w.scales.isEmpty()) (if (w.swaps % 2 == 1) -Frac.ONE else Frac.ONE) else w.factor

/** Postup 5.29 on the walk [w], step by step, and whether the matrix is regular. */
internal fun SolutionScope.detSteps(w: DetWalk, name: String = "\\mathbf{A}") {
    val (gem, note, diag, reg) = DetPostup
    val f = w.f
    val mod = if (f is Field.Zp) " Počítam modulo §${f.p}§." else ""
    if (w.steps.isEmpty()) gem("Matica už je horná trojuholníková, upravovať netreba.$mod")
    else gem("Riadkovými úpravami GEM vynulujem prvky pod diagonálou.$mod", Formula(w.walk()))
    val swaps = w.swaps
    val scales = w.scales
    val says = buildList {
        if (swaps > 0) add((if (swaps == 1) "Raz som prehodil riadky (G1), preto determinant zmení znamienko" else "Riadky som prehodil §$swaps§-krát (G1), a keďže každé prehodenie mení znamienko, ${if (swaps % 2 == 0) "znamienko ostane" else "znamienko sa zmení"}") + " (Důsledek 5.21, bod 2).")
        for (s in scales) add("Riadok §\\text{ř}${s.i + 1}§ som vynásobil číslom §${s.k.tex(true)}§ (G2), preto pred determinant píšem §${f.inv(s.k).tex(true)}§ (Věta 5.19, bod 2).")
        if (w.steps.any { st -> st.ops.any { it is Combine } }) add("Pripočítanie násobku iného riadku (G3) determinant nemení, lebo sa rozpadne na pôvodný a nulový (Důsledek 5.21, bod 1).")
    }
    if (says.isEmpty()) note("Žiadny krok determinant nemenil.", "\\det$name=\\det${w.end.tex()}")
    else note(says.joinToString(" "), "\\det$name=${factorTex(shownFactor(w))}\\det${w.end.tex()}")
    val d = w.diagonal
    val prod = d.joinToString("\\cdot ") { parens(it) }
    val rawProd = d.fold(Frac.ONE) { acc, x -> acc * x }
    val c = shownFactor(w)
    val rawDet = c * rawProd
    val head = if (d.any { it.isZero }) "Na diagonále je nula, preto je súčin diagonály nula (Věta 5.17, bod 2)." else "Matica je horná trojuholníková, preto je jej determinant súčin diagonály (Věta 5.17, bod 2)."
    val calc = "\\det$name=${factorTex(c)}" + (if (c == Frac.ONE) prod else "($prod)") + "=" + (if (f is Field.Zp && rawDet != w.det) "${rawDet.tex(true)}\\equiv ${w.det.tex(true)}\\pmod{${f.p}}" else w.det.tex(true))
    diag(head, calc)
    if (w.det.isZero) reg("Determinant je nula, preto matica nie je regulárna (Věta 5.24).", "\\det$name=0")
    else reg("Determinant nie je nula, preto je matica regulárna (Věta 5.24).", "\\det$name=${w.det.tex(true)}\\neq 0")
}

/** A worked determinant: Postup 5.29 on [w] and the regularity. */
internal fun detSolution(w: DetWalk): Solution = DetPostup.solve { detSteps(w) }

/** The determinant if (G1) signs or (G2) factors are forgotten: the usual mistakes. */
private fun withoutSwaps(w: DetWalk): Frac = w.f.mul(w.det, if (w.swaps % 2 == 1) -Frac.ONE else Frac.ONE)
private fun withoutScales(w: DetWalk): Frac = w.scales.fold(w.det) { acc, s -> w.f.mul(acc, s.k) }

/** What "Sarrus" on a 4×4 matrix gives: the four diagonals with plus, the four antidiagonals with minus. */
private fun fakeSarrus(f: Field, a: Mat): Frac {
    val n = a.n
    var s = Frac.ZERO
    for (k in 0 until n) {
        s = f.add(s, (0 until n).fold(Frac.ONE) { acc, i -> f.mul(acc, a[i, (i + k) % n]) })
        s = f.sub(s, (0 until n).fold(Frac.ONE) { acc, i -> f.mul(acc, a[i, (n - 1 - i + k) % n]) })
    }
    return s
}

private fun Random.detMatrix(f: Field, n: Int): Mat {
    val lo = if (f is Field.Zp) 0 else -3; val hi = if (f is Field.Zp) f.p - 1 else 4
    val rows = MutableList(n) { MutableList(n) { if (nextInt(5) == 0) 0 else pick(lo, hi) } }
    if (nextInt(5) == 0) { // a singular one: a row is a combination of two others
        val (a, b, c) = (0 until n).shuffled(this).take(3)
        val x = nonzero(-1, 2); val y = pick(-1, 1)
        rows[c] = MutableList(n) { j -> x * rows[a][j] + y * rows[b][j] }
    }
    return f.mat(rows)
}

fun k5DetExercise(r: Random): Exercise {
    while (true) {
        val f: Field = listOf(Field.R, Field.R, Field.Zp(5), Field.Zp(7), Field.Zp(3)).random(r)
        val n = if (f is Field.Zp && f.p == 3) 4 else r.pick(3, 4)
        val a = r.detMatrix(f, n)
        if (a.rows.any { row -> row.all { it.isZero } } || a.rows.toSet().size < n) continue
        val w = f.detWalk(a)
        if (w.steps.size < 2) continue
        if (f is Field.R && (w.det.isInt.not() || kotlin.math.abs(w.det.num) > 120 || w.steps.any { s -> s.after.rows.flatten().any { !it.isInt || kotlin.math.abs(it.num) > 60 } })) continue
        if (w.scales.size > 2) continue
        val p = (f as? Field.Zp)?.p
        val dom = matSpace(f, n, n)
        val det = w.det
        val text = "Spočítejte determinant matice \$\\mathbf{A}=${a.tex()}\\in $dom$. Je matice \$\\mathbf{A}$ regulární?"
        val sar = if (n == 4) fakeSarrus(f, a) else null
        val regular = !det.isZero
        return Exercise(
            "la1-k5-det", "Determinant cez GEM", "Postup 5.29; šablóna podľa MARAST 13877, 13931 a skúšky 27. 1. 2025 (variant Möbius), nové čísla",
            text,
            parts = listOf(
                { _ -> Part("\$\\det\\mathbf{A}=$", Answer.Numbers(listOf("\\det\\mathbf{A}"), p, listOf(det), "\$\\det\\mathbf{A}=${det.tex(true)}$", fractions = p == null, diagnose = diagnosis(f, listOf(det), listOf(
                    (if (w.swaps % 2 == 1) listOf(withoutSwaps(w)) else null) to "Zabudol si na prehodenie riadkov: (G1) mení znamienko determinantu (Důsledek 5.21, bod 2).",
                    (if (w.scales.isNotEmpty()) listOf(withoutScales(w)) else null) to "Vynásobenie riadku číslom (G2) determinant vynásobí; výsledok treba tým číslom vydeliť (Věta 5.19, bod 2).",
                    (if (w.scales.isNotEmpty() && w.swaps % 2 == 1) listOf(w.f.mul(withoutScales(w), -Frac.ONE)) else null) to "Chýba aj znamienko za prehodenie riadkov, aj delenie číslom, ktorým si násobil riadok.",
                    (sar?.let { listOf(it) }) to "Toto dá „Sarrus“ na matici §4\\times 4§: len §8§ z §24§ sčítancov. Pre §4\\times 4§ žiadne také pravidlo nie je (Varování 5.15).",
                )) { "Uprav maticu GEM na hornú trojuholníkovú a zapisuj si, ako kroky menia determinant; nakoniec vynásob diagonálu." + (if (p != null) " Počítaj modulo §$p§." else "") }),
                    hint = "Riadkovými úpravami do hornej trojuholníkovej matice; prehodenie riadkov mení znamienko, násobok riadku treba vydeliť, (G3) nemení nič.", aim = 2) },
                { _ -> Part("Je matice \$\\mathbf{A}$ regulární?", Answer.Choice(listOf("Áno", "Nie"), if (regular) 0 else 1,
                    if (regular) "Áno: \$\\det\\mathbf{A}=${det.tex(true)}\\neq 0$ (Věta 5.24)." else "Nie: \$\\det\\mathbf{A}=0$ (Věta 5.24).",
                    wrong = if (regular) mapOf(1 to "Determinant nie je nula, a matica s nenulovým determinantom je regulárna (Věta 5.24).")
                    else mapOf(0 to "Determinant je nula, a taká matica regulárna nie je (Věta 5.24): GEM z nej dá nulový riadok.")),
                    hint = "Matica je regulárna práve vtedy, keď jej determinant nie je nula.", aim = 3) },
            ),
            postup = DetPostup,
            solution = { detSolution(w) },
            hint = "GEM do hornej trojuholníkovej matice, zapisuj zmeny determinantu, vynásob diagonálu.",
        )
    }
}

/* ---- 4. product, inverse, transpose and multiple (Věta 5.25, Důsledek 5.27, Věta 5.28, Věta 5.19) --------------- */

val PravidlaPostup = postup(
    "Rozlož na determinanty" to "Determinant súčinu je súčin determinantov, transpozícia ho nemení, inverzia dá §(\\det\\mathbf{A})^{-1}§.",
    "Vytkni násobok" to "§\\alpha\\mathbf{A}§ má každý z §n§ riadkov vynásobený §\\alpha§, preto §\\det(\\alpha\\mathbf{A})=\\alpha^n\\det\\mathbf{A}§.",
    "Dopočítaj v telese" to "Počítaj v telese zo zadania: nad §\\mathbb{Z}_p§ modulo §p§ a inverziu ako inverzný prvok.",
)

/** One task: the expression, its value, and the usual wrong values. */
private class Rule(val expr: String, val value: Frac, val mistakes: List<Pair<Frac, String>>, val split: String, val splitSay: String)

fun k5PravidlaExercise(r: Random): Exercise = k5PravidlaExercise(r, exam = false)

/**
 * [exam]: only what the exams' problem D asks (skúšky 6. 1. 2025, 14. 1. 2026, 2. 2. 2026): over Z_p, a multiple of
 * A^{-1}, A^T A or A^T. The draws are the same as without it, a draw outside that is skipped.
 */
private fun k5PravidlaExercise(r: Random, exam: Boolean): Exercise {
    while (true) {
        val f: Field = listOf(Field.Zp(5), Field.Zp(7), Field.Zp(3), Field.R).random(r)
        val n = r.pick(2, 4)
        val p = (f as? Field.Zp)?.p
        val d = if (f is Field.Zp) r.pick(1, f.p - 1).q() else r.nonzero(-3, 3).q()
        val al = if (f is Field.Zp) r.pick(2, f.p - 1).q() else r.pick(2, 3).q()
        if (f is Field.Zp && f.p == 3 && al == 2.q() && n == 2) continue
        fun pw(x: Frac, e: Int) = (1..e).fold(Frac.ONE) { acc, _ -> f.mul(acc, x) }
        val aN = pw(al, n)
        val kind = r.nextInt(5)
        val e = if (f is Field.Zp) r.pick(1, f.p - 1).q() else r.nonzero(-3, 3).q()
        val k = r.pick(2, 3)
        val alT = al.tex(true)
        val rule = when (kind) {
            0 -> Rule("\\det($alT\\mathbf{A}^{-1})", f.mul(aN, f.inv(d)), listOf(f.mul(al, f.inv(d)) to "§\\alpha\\mathbf{A}^{-1}§ má vynásobené všetky §$n§ riadky, preto §$alT^{$n}§, nie §$alT§.", f.mul(aN, d) to "§\\det\\mathbf{A}^{-1}=(\\det\\mathbf{A})^{-1}§ (Důsledek 5.27), nie §\\det\\mathbf{A}§."),
                "\\det($alT\\mathbf{A}^{-1})=$alT^{$n}\\det\\mathbf{A}^{-1}=$alT^{$n}(\\det\\mathbf{A})^{-1}", "Výraz rozložím, lebo inverzná matica má prevrátený determinant (Důsledek 5.27). Násobok sa vytkne z každého riadku, preto vznikne mocnina (Věta 5.19, bod 2).")
            1 -> Rule("\\det($alT\\mathbf{A}^T\\mathbf{A})", f.mul(aN, f.mul(d, d)), listOf(f.mul(al, f.mul(d, d)) to "Násobok §$alT§ sa vytkne z každého z §$n§ riadkov: §$alT^{$n}§, nie §$alT§.", f.mul(aN, d) to "§\\det(\\mathbf{A}^T\\mathbf{A})=\\det\\mathbf{A}^T\\det\\mathbf{A}=(\\det\\mathbf{A})^2§ (Věta 5.25 a 5.28)."),
                "\\det($alT\\mathbf{A}^T\\mathbf{A})=$alT^{$n}\\det\\mathbf{A}^T\\det\\mathbf{A}=$alT^{$n}(\\det\\mathbf{A})^2", "Výraz rozložím, lebo determinant súčinu je súčin determinantov (Věta 5.25). Transpozícia determinant nemení, preto §\\det\\mathbf{A}^T=\\det\\mathbf{A}§ (Věta 5.28). Násobok sa vytkne z každého riadku, preto vznikne mocnina (Věta 5.19, bod 2).")
            2 -> Rule("\\det($alT\\mathbf{A}^T)", f.mul(aN, d), listOf(f.mul(al, d) to "Násobok §$alT§ sa vytkne z každého z §$n§ riadkov: §$alT^{$n}§, nie §$alT§.", f.mul(aN, f.inv(d)) to "Transpozícia determinant nemení (Věta 5.28), nič sa neinvertuje."),
                "\\det($alT\\mathbf{A}^T)=$alT^{$n}\\det\\mathbf{A}^T=$alT^{$n}\\det\\mathbf{A}", "Výraz rozložím, lebo transpozícia determinant nemení (Věta 5.28). Násobok sa vytkne z každého riadku, preto vznikne mocnina (Věta 5.19, bod 2).")
            3 -> Rule("\\det($alT\\mathbf{A}^{$k})", f.mul(aN, pw(d, k)), listOf(f.mul(al, pw(d, k)) to "Násobok §$alT§ sa vytkne z každého z §$n§ riadkov: §$alT^{$n}§, nie §$alT§.", f.mul(aN, f.mul(k.q(), d)) to "§\\det\\mathbf{A}^{$k}=(\\det\\mathbf{A})^{$k}§, nie §$k\\det\\mathbf{A}§ (Věta 5.25)."),
                "\\det($alT\\mathbf{A}^{$k})=$alT^{$n}(\\det\\mathbf{A})^{$k}", "Mocnina je súčin, preto je jej determinant mocnina determinantu (Věta 5.25). Násobok sa vytkne z každého riadku, preto vznikne mocnina (Věta 5.19, bod 2).")
            else -> Rule("\\det(\\mathbf{A}^{$k}\\mathbf{B}^{-1})", f.mul(pw(d, k), f.inv(e)), listOf(f.mul(pw(d, k), e) to "§\\det\\mathbf{B}^{-1}=(\\det\\mathbf{B})^{-1}§ (Důsledek 5.27), nie §\\det\\mathbf{B}§.", pw(d, k) to "Chýba činiteľ §\\det\\mathbf{B}^{-1}§: determinant súčinu je súčin všetkých determinantov (Věta 5.25)."),
                "\\det(\\mathbf{A}^{$k}\\mathbf{B}^{-1})=(\\det\\mathbf{A})^{$k}(\\det\\mathbf{B})^{-1}", "Výraz rozložím, lebo determinant súčinu je súčin determinantov (Věta 5.25). Inverzná matica má prevrátený determinant, preto §\\det\\mathbf{B}^{-1}=(\\det\\mathbf{B})^{-1}§ (Důsledek 5.27).")
        }
        if (kind == 4 && e.isZero) continue
        if (exam && (f !is Field.Zp || kind > 2)) continue
        // a mistake that lands on the right number would pass unnoticed (α^n = α, d = d⁻¹ in a small field)
        if (rule.mistakes.any { (v, _) -> f.norm(v) == f.norm(rule.value) }) continue
        if (f is Field.R && (!rule.value.isInt && rule.value.den > 9)) continue
        val dom = matSpace(f, n, n)
        val given = if (kind == 4) "Mějme \$\\mathbf{A},\\mathbf{B}\\in $dom$ takové, že \$\\det\\mathbf{A}=${d.tex(true)}$ a \$\\det\\mathbf{B}=${e.tex(true)}$." else "Mějme \$\\mathbf{A}\\in $dom$ splňující \$\\det\\mathbf{A}=${d.tex(true)}$."
        val text = "$given Spočítejte, čemu je rovno \$${rule.expr}$."
        val value = rule.value
        val inv = if (kind == 0) d else if (kind == 4) e else null
        return Exercise(
            "la1-k5-pravidla", "Determinant súčinu, inverzie a násobku", "Šablóna zo skúšok 6. 1. 2025, 14. 1. 2026 a 2. 2. 2026 (príklad D) a otázky za Důsledkom 5.27, nové čísla",
            text,
            parts = listOf({ _ -> Part("\$${rule.expr}=$", Answer.Numbers(listOf(rule.expr), p, listOf(value), "\$${rule.expr}=${value.tex(true)}$", fractions = p == null, diagnose = diagnosis(f, listOf(value), rule.mistakes.map { (v, s) -> listOf(v) to s }) {
                "Rozlož výraz na determinanty, vytkni §$alT^{$n}§ tam, kde je násobok matice" + (if (p != null) ", a počítaj modulo §$p§." else ".")
            }), hint = "Determinant súčinu je súčin determinantov; §\\det(\\alpha\\mathbf{A})=\\alpha^n\\det\\mathbf{A}§.".replace('§', '$')) }),
            postup = PravidlaPostup,
            solution = {
                val (split, factor, compute) = PravidlaPostup
                PravidlaPostup.solve {
                    split(rule.splitSay, rule.split)
                    if (kind != 4) factor("Matica je §$n\\times $n§ a násobok §$alT§ sa vytkne z každého riadku, preto §$alT^{$n}=${aN.tex(true)}§" + (if (p != null) " v §\\mathbb{Z}_{$p}§." else "."), "$alT^{$n}=${aN.tex(true)}")
                    val invSay = inv?.let { x -> if (f is Field.Zp) " Inverzný prvok k §${x.tex(true)}§ je §${f.inv(x).tex(true)}§, lebo §${x.tex(true)}\\cdot ${f.inv(x).tex(true)}\\equiv 1\\pmod{$p}§." else "" } ?: ""
                    compute("Dosadím a dopočítam" + (if (p != null) " modulo §$p§." else ".") + invSay, "${rule.expr}=${value.tex(true)}")
                }
            },
            hint = "Determinant súčinu je súčin determinantov; inverzia dá prevrátenú hodnotu; transpozícia nič nemení; §\\alpha\\mathbf{A}§ dá §\\alpha^n§.".replace('§', '$'),
        )
    }
}

/* ---- 5. a 3×3 determinant with a parameter (skúšky 22. 1. 2024 a 15. 1. 2025, príklad A a B) -------------------- */

val ParameterPostup = postup(
    "Sarrusovo pravidlo" to "Tri súčiny na diagonále a jej posunutiach s plusom, tri na antidiagonále a jej posunutiach s mínusom.",
    "Roznásob a sčítaj" to "Súčiny roznásob ako mnohočleny v §a§ a sčítaj podľa mocnín §a§.",
    "Regularita" to "Matica je regulárna práve vtedy, keď §\\det\\mathbf{A}\\neq 0§: vylúč korene mnohočlena (Věta 5.24).",
)

private fun pTex(x: Poly) = x.tex().let { t -> if (t.drop(1).any { it == '+' || it == '-' } || t.startsWith("-")) "($t)" else t }

/** The six Sarrus products of a 3×3 matrix of polynomials, in the textbook's order (Obrázok pri Sarrusovom pravidle). */
private val SarrusPlus = listOf(listOf(0 to 0, 1 to 1, 2 to 2), listOf(0 to 1, 1 to 2, 2 to 0), listOf(0 to 2, 1 to 0, 2 to 1))
private val SarrusMinus = listOf(listOf(0 to 0, 1 to 2, 2 to 1), listOf(0 to 1, 1 to 0, 2 to 2), listOf(0 to 2, 1 to 1, 2 to 0))

fun k5ParameterExercise(r: Random): Exercise {
    while (true) {
        // no entry 1: a product "2·1·a" reads as an unwritten coefficient
        val m = List(3) { MutableList(3) { Poly.of(if (r.nextInt(4) == 0) 0 else listOf(-2, -1, 2, 3, 4).random(r)) } }
        // two or three entries depend on a, as on the exams (1+a, -2+a, 2a, a-2)
        for ((i, j) in (0 until 9).shuffled(r).take(r.pick(2, 3)).map { it / 3 to it % 3 }) m[i][j] = Poly.lin(r.pick(-2, 2), r.nonzero(-2, 2))
        fun prod(cells: List<Pair<Int, Int>>) = cells.fold(Poly.of(1)) { acc, (i, j) -> acc * m[i][j] }
        val det = SarrusPlus.fold(Poly.of(0)) { acc, c -> acc + prod(c) } - SarrusMinus.fold(Poly.of(0)) { acc, c -> acc + prod(c) }
        if (det.degree < 1 || det.degree > 2 || det.c.any { !it.isInt || kotlin.math.abs(it.num) > 40 }) continue
        val roots = det.rationalRoots() ?: continue
        if (roots.isEmpty() || roots.any { !it.isInt }) continue
        // the same determinant by the definition at three values of a: the polynomial is right
        if ((-2..2).any { a -> Field.R.detByDefinition(Mat(m.map { row -> row.map { it.eval(a.q()) } })) != det.eval(a.q()) }) continue
        val coef = (0..2).map { det.c.getOrNull(it) ?: Frac.ZERO }.reversed()
        val matTex = "\\begin{pmatrix}" + m.joinToString("\\\\") { row -> row.joinToString("&") { it.tex() } } + "\\end{pmatrix}"
        val text = "Uvažujme matici \$\\mathbf{A}$ s parametrem \$a\\in\\mathbb{R}$: \$\\mathbf{A}=$matTex\\in\\mathbb{R}^{3,3}$. Spočtěte determinant matice \$\\mathbf{A}$. Určete, pro které hodnoty parametru \$a$ je matice \$\\mathbf{A}$ regulární."
        val rootsTex = roots.joinToString(",") { it.tex(true) }
        val signs = SarrusPlus.fold(Poly.of(0)) { acc, c -> acc + prod(c) } + SarrusMinus.fold(Poly.of(0)) { acc, c -> acc + prod(c) }
        val signCoef = (0..2).map { signs.c.getOrNull(it) ?: Frac.ZERO }.reversed()
        val order = listOf(0, 1, 2).shuffled(r)
        val opts = listOf("\$a\\notin\\{$rootsTex\\}$", "\$a\\in\\{$rootsTex\\}$", "Pro všechna \$a\\in\\mathbb{R}$")
        return Exercise(
            "la1-k5-parameter", "Determinant s parametrom", "Šablóna zo skúšok 22. 1. 2024 (variant Hilbert) a 15. 1. 2025 (variant Bolzano), príklad A a B",
            text,
            parts = listOf(
                { _ -> Part("\$\\det\\mathbf{A}=\\square a^2+\\square a+\\square$", Answer.Numbers(listOf("a^2", "a", "1"), null, coef, "\$\\det\\mathbf{A}=${det.tex()}$", diagnose = diagnosis(Field.R, coef, listOf(
                    signCoef to "Všetkých šesť súčinov si sčítal. Tri na antidiagonále a jej posunutiach idú s mínusom (Sarrusovo pravidlo).",
                    coef.map { -it } to "Znamienka sú naopak: s plusom ide hlavná diagonála a jej posunutia.",
                )) { "Roznásob šesť súčinov Sarrusovho pravidla a sčítaj koeficienty pri §a^2§, §a§ a konštanty." }),
                    hint = "Sarrusovo pravidlo: tri súčiny s plusom, tri s mínusom; mnohočleny roznásob.", aim = 1) },
                { _ -> Part("Pro která \$a\\in\\mathbb{R}$ je \$\\mathbf{A}$ regulární?", Answer.Choice(order.map { opts[it] }, order.indexOf(0),
                    "\$\\det\\mathbf{A}=${det.tex()}$ je nula práve pre \$a\\in\\{$rootsTex\\}$; inde je matica regulárna (Věta 5.24).",
                    wrong = mapOf(order.indexOf(1) to "Pre tieto §a§ je §\\det\\mathbf{A}=0§, a taká matica regulárna nie je (Věta 5.24). Regulárna je pre všetky ostatné.".replace('§', '$'),
                        order.indexOf(2) to "§\\det\\mathbf{A}=${det.tex()}§ má korene §$rootsTex§; pre ne je determinant nula a matica nie je regulárna.".replace('§', '$'))),
                    hint = "Regulárna práve vtedy, keď §\\det\\mathbf{A}\\neq 0§: nájdi korene mnohočlena.".replace('§', '$'), aim = 2) },
            ),
            postup = ParameterPostup,
            solution = {
                val (sarrus, expand, reg) = ParameterPostup
                ParameterPostup.solve {
                    sarrus("Matica je §3\\times 3§, preto použijem Sarrusovo pravidlo: tri súčiny s plusom, tri s mínusom.",
                        "\\det\\mathbf{A}=" + SarrusPlus.joinToString("+") { c -> c.joinToString("\\cdot ") { (i, j) -> pTex(m[i][j]) } } + "\\softbreak[1]-" + SarrusMinus.joinToString("-") { c -> c.joinToString("\\cdot ") { (i, j) -> pTex(m[i][j]) } })
                    expand("Súčiny roznásobím a sčítam podľa mocnín §a§.",
                        Formula("\\det\\mathbf{A}=" + (SarrusPlus.map { "+" to prod(it) } + SarrusMinus.map { "-" to prod(it) }).filter { !it.second.isZero }
                            .mapIndexed { i, (sg, x) -> (if (i == 0 && sg == "+") "" else sg) + pTex(x) }.joinToString("").ifEmpty { "0" }), Formula("\\det\\mathbf{A}=${det.tex()}"))
                    reg("Determinant je nula pre §a\\in\\{$rootsTex\\}§, preto je matica regulárna práve pre ostatné §a§ (Věta 5.24).", "a\\in\\mathbb{R}\\setminus\\{$rootsTex\\}")
                }
            },
            hint = "Sarrusovo pravidlo s mnohočlenmi, potom korene: regulárna je mimo nich.",
        )
    }
}

/* ---- 6. expansion along a row or a column (Věta 5.34; MARAST 13956, Příklad 5.37, prednášky 1. a 2. 12.) -------- */

val RozvojPostup = postup(
    "Riadok alebo stĺpec" to "Rozvíjaj podľa riadku či stĺpca zo zadania; nulový prvok dá nulový sčítanec, ten netreba počítať.",
    "Znamienka" to "Pri prvku §a_{ik}§ je znamienko §(-1)^{i+k}§: v ľavom hornom rohu plus, ďalej sa striedajú ako na šachovnici.",
    "Menšie determinanty" to "§\\det\\mathbf{A}(i,k)§ je determinant matice bez §i§-tého riadku a §k§-tého stĺpca (Poznámka 5.32).",
    "Sčítaj" to "Determinant je súčet sčítancov §(-1)^{i+k}a_{ik}\\det\\mathbf{A}(i,k)§ (Věta 5.34, pre riadok Poznámka 5.35).",
)

private val Ordinal = listOf("prvního", "druhého", "třetího", "čtvrtého")

/** The matrix without row [i] and column [k] (0-based): §\mathbf{A}(i+1,k+1)§ of Poznámka 5.32. */
internal fun Mat.minor(i: Int, k: Int): Mat = Mat(rows.filterIndexed { r, _ -> r != i }.map { row -> row.filterIndexed { c, _ -> c != k } })

/** A determinant written with bars, as on paper. */
internal fun Mat.vtex(): String = tex().replace("pmatrix", "vmatrix")

/** (-1)^{i+k} for 1-based i and k. */
private fun expSign(i: Int, k: Int) = if ((i + k) % 2 == 0) Frac.ONE else -Frac.ONE

/** One nonzero summand of the expansion: 1-based [i], [k], the entry, the minor and its determinant. */
private class Summand(val i: Int, val k: Int, val a: Frac, val minor: Mat, val det: Frac) {
    val sign get() = expSign(i, k)
    val value get() = sign * a * det
}

fun k5RozvojExercise(r: Random): Exercise {
    while (true) {
        val n = r.pick(3, 4)
        val byRow = r.nextBoolean()
        val line = r.nextInt(n)
        // 3×3 as MARAST 13956 (one zero in the row), 4×4 as Příklad 5.37 and the lectures (two zeros in the line)
        val lo = if (n == 3) -4 else -3; val hi = 4
        val rows = MutableList(n) { MutableList(n) { if (n == 4 && r.nextInt(4) == 0) 0 else r.pick(lo, hi) } }
        val zeroAt = (0 until n).shuffled(r).take(n - 2).toSet()
        for (j in 0 until n) { val v = if (j in zeroAt) 0 else r.nonzero(lo, hi); if (byRow) rows[line][j] = v else rows[j][line] = v }
        val a = Field.R.mat(rows)
        val cells = (0 until n).map { j -> if (byRow) line to j else j to line }
        val terms = cells.filter { (i, k) -> !a[i, k].isZero }.map { (i, k) -> a.minor(i, k).let { m -> Summand(i + 1, k + 1, a[i, k], m, Field.R.detByDefinition(m)) } }
        val det = Field.R.detByDefinition(a)
        check(terms.fold(Frac.ZERO) { acc, t -> acc + t.value } == det) { "Věta 5.34 does not hold on ${a.tex()}" }
        if (terms.any { kotlin.math.abs(it.det.num) > 60 } || kotlin.math.abs(det.num) > 150) continue
        // the usual mistakes must give another number, so that they can be told apart from the right one
        val unsigned = terms.fold(Frac.ZERO) { acc, t -> acc + t.a * t.det }
        if (unsigned == det || det.isZero) continue
        val where = if (byRow) "řádku" else "sloupce"
        val text = "Pomocí rozvoje podle ${Ordinal[line]} $where vypočítejte determinant matice \$\\mathbf{A}=${a.tex()}\\in\\mathbb{R}^{$n,$n}$."
        val minorLabels = terms.map { "\\det\\mathbf{A}(${it.i},${it.k})" }
        val minors = terms.map { it.det }
        return Exercise(
            "la1-k5-rozvoj", "Rozvoj determinantu", "Věta 5.34; šablóna podľa MARAST 13956, Příkladu 5.37 a prednášok 1. a 2. 12., nové čísla",
            text,
            parts = listOf(
                { _ -> Part("Determinanty menších matíc pri nenulových prvkoch ${if (byRow) "riadku" else "stĺpca"}:", Answer.Numbers(minorLabels, null, minors,
                    terms.joinToString(", ") { "\$\\det\\mathbf{A}(${it.i},${it.k})=${it.det.tex(true)}$" }, diagnose = diagnosis(Field.R, minors, listOf(
                        minors.map { -it } to "Znamienka patria k sčítancom, nie k determinantom menších matíc. Tu chceme samotné §\\det\\mathbf{A}(i,k)§.",
                    )) { "§\\mathbf{A}(i,k)§ vznikne z §\\mathbf{A}§ vynechaním §i§-tého riadku a §k§-tého stĺpca (Poznámka 5.32); jej determinant spočítaj krížom alebo Sarrusom." }),
                    hint = "Pri každom nenulovom prvku §a_{ik}§ vynechaj jeho riadok a stĺpec a spočítaj determinant toho, čo ostane.", aim = 2) },
                { _ -> Part("\$\\det\\mathbf{A}=$", Answer.Numbers(listOf("\\det\\mathbf{A}"), null, listOf(det), "\$\\det\\mathbf{A}=${det.tex(true)}$", diagnose = diagnosis(Field.R, listOf(det), listOf(
                    listOf(unsigned) to "Chýbajú znamienka §(-1)^{i+k}§: sčítanec je §(-1)^{i+k}a_{ik}\\det\\mathbf{A}(i,k)§ (Věta 5.34).",
                    listOf(-det) to "Znamienka sú naopak: pri §a_{11}§ je plus, §(-1)^{1+1}=1§, a ďalej sa striedajú.",
                )) { "Sčítaj §(-1)^{i+k}a_{ik}\\det\\mathbf{A}(i,k)§ cez nenulové prvky ${if (byRow) "riadku" else "stĺpca"} (Věta 5.34)." }),
                    hint = "Každý sčítanec je znamienko §(-1)^{i+k}§ krát prvok krát determinant menšej matice.", aim = 3) },
            ),
            postup = RozvojPostup,
            solution = {
                val (pick, signs, small, sum) = RozvojPostup
                RozvojPostup.solve {
                    val zeros = cells.filter { (i, k) -> a[i, k].isZero }.joinToString(", ") { (i, k) -> "§a_{${i + 1}${k + 1}}§" }
                    pick("Rozvíjam podľa ${line + 1}. ${if (byRow) "riadku" else "stĺpca"}; ${if (zeros.contains(',')) "prvky $zeros sú nulové, ich sčítance sú nulové" else "prvok $zeros je nulový, jeho sčítanec je nulový"}.",
                        "\\det\\mathbf{A}=" + terms.joinToString("+") { t -> "(-1)^{${t.i}+${t.k}}\\cdot " + (if (t.a == Frac.ONE) "" else "${parens(t.a)}\\cdot") + "\\det\\mathbf{A}(${t.i},${t.k})" })
                    signs("Znamienka: " + terms.joinToString(", ") { t -> "§(-1)^{${t.i}+${t.k}}=${signTex(t.sign.num.toInt())}§" } + ".",
                        "\\det\\mathbf{A}=" + terms.mapIndexed { idx, t -> val c = t.sign * t.a; (if (idx > 0 && c > Frac.ZERO) "+" else "") + factorTex(c) + t.minor.vtex() }.joinToString(""))
                    small("Determinanty menších matíc ${if (n == 3) "krížom" else "Sarrusovým pravidlom"}.", terms.map { t -> Formula("\\det\\mathbf{A}(${t.i},${t.k})=${t.minor.vtex()}=${t.det.tex(true)}") })
                    sum("Sčítam sčítance.", "\\det\\mathbf{A}=" + terms.mapIndexed { idx, t -> val c = t.sign * t.a; (if (idx > 0 && c > Frac.ZERO) "+" else "") + factorTex(c) + parens(t.det) }.joinToString("") + "=${det.tex(true)}")
                }
            },
            hint = "Sčítance §(-1)^{i+k}a_{ik}\\det\\mathbf{A}(i,k)§ cez riadok či stĺpec zo zadania; nulové prvky vynechaj.",
        )
    }
}

/* ---- the determinant on a generated exam ---------------------------------------------------------------------- */

/**
 * A problem of a generated exam: the parts of skúška 14. 1. 2026 (Jarník), príklad 4, that have numbers, B (4 b) and
 * C (3 b), with new ones, as kapitola 4 takes 17. 12. 2025, př. 2B. The definition (A) and the proof of Důsledek 5.27
 * (D) stay with the cards and the proofs; expansion along a column, the adjugate and Cramer are not lectured yet.
 */
internal fun k5GeneratedProblem(r: Random): PaperProblem {
    val (p, order) = r.productDraw()
    val sum = k5ProductVariant(p, order)
    val swapped = p.toMutableList().also { val t = it[0]; it[0] = it[1]; it[1] = t }
    val rules = k5PravidlaExercise(r, exam = true)
    val value = (rules.parts[0](emptyList()).answer as Answer.Numbers).shown
    return paperProblem(1, "Determinant: sčítanec a pravidlá", 16, listOf(
        PaperPart(
            "", sum.prompt + " Jaké má znaménko? Napište ještě nějaký jeden sčítanec, který má opačné znaménko. Které permutaci odpovídá?", 4,
            listOf(
                Rubric("Permutácia súčinu: činitele zoradené podľa riadkov, §\\pi(k)§ je stĺpec prvku z §k§-teho riadku".replace('§', '$'), 2, "la1-k5-scitanec"),
                Rubric("Znamienko z počtu inverzií, §\\sgn\\pi=(-1)^{I_\\pi}§".replace('§', '$'), 1, "la1-k5-scitanec"),
                Rubric("Sčítanec s opačným znamienkom a jeho permutácia (napríklad prehodením dvoch čísel)", 1, "la1-k5-scitanec"),
            ),
            sum.solution(emptyList()),
            m("§\\pi=${p.tex()}§, §I_\\pi=${p.inversions().size}§, §\\sgn\\pi=${signTex(p.sgn())}§; s opačným znamienkom napríklad §${(0 until 4).joinToString("\\cdot ") { letter(it, swapped[it] - 1) }}§ pre §\\sigma=${swapped.tex()}§ (správna je každá permutácia s opačným znamienkom)."),
            estimate = false,
        ),
        PaperPart(
            "", rules.prompt, 3,
            listOf(
                Rubric("Rozklad na determinanty: súčin (Věta 5.25), transpozícia (Věta 5.28), inverzia (Důsledek 5.27)", 1, "la1-k5-pravidla"),
                Rubric("Násobok matice §n\\times n§ dá §\\alpha^n§, nie §\\alpha§".replace('§', '$'), 1, "la1-k5-pravidla"),
                Rubric("Dopočítané v telese zo zadania (modulo §p§, inverzný prvok)".replace('§', '$'), 1, "la1-k5-pravidla"),
            ),
            rules.solution(emptyList()),
            value + ".",
            estimate = false,
        ),
    ))
}

internal val K5Generators: Map<String, (Random) -> Exercise> = mapOf(
    "la1-k5-znamienko" to ::k5ZnamienkoExercise,
    "la1-k5-scitanec" to ::k5ScitanecExercise,
    "la1-k5-det" to ::k5DetExercise,
    "la1-k5-pravidla" to ::k5PravidlaExercise,
    "la1-k5-parameter" to ::k5ParameterExercise,
    "la1-k5-rozvoj" to ::k5RozvojExercise,
)

internal val K5Templates = listOf(
    TemplateInfo("la1-k5-znamienko", "Inverzie a znamienko permutácie", "Počet inverzií, §\\sgn\\pi§, inverzná permutácia a zloženie; MARAST"),
    TemplateInfo("la1-k5-scitanec", "Sčítance z definície determinantu", "Permutácia súčinu, znamienko, počet sčítancov, determinant z definície; skúška"),
    TemplateInfo("la1-k5-det", "Determinant cez GEM", "Postup 5.29 nad §\\mathbb{R}§ a §\\mathbb{Z}_p§ a regularita; skúška"),
    TemplateInfo("la1-k5-parameter", "Determinant s parametrom", "Matica §3\\times 3§ nad §\\mathbb{R}§ s parametrom §a§: Sarrus a regularita; skúška"),
    TemplateInfo("la1-k5-rozvoj", "Rozvoj determinantu", "Rozvoj podľa riadku či stĺpca (Věta 5.34), §3\\times 3§ a §4\\times 4§ nad §\\mathbb{R}§; MARAST"),
    TemplateInfo("la1-k5-pravidla", "Determinant súčinu, inverzie a násobku", "§\\det(\\alpha\\mathbf{A}^{-1})§, §\\det(\\alpha\\mathbf{A}^T\\mathbf{A})§ nad §\\mathbb{Z}_p§ a §\\mathbb{R}§; skúška, 2 až 3 b"),
)
