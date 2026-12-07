package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.la.*
import kotlin.random.Random

/*
 * Counting matrices over Z_p, only as the exams asked (Chapter3CountsTest pins it and checks every count by brute force):
 * 1×1 of rank 1 (17. 12. 2025 3A, p = 7), 3×3 of rank 2 (bonus, 19. 12. 2024 Riemann 4E, p = 5), regular 2×2
 * without a zero entry (bonus, 2. 2. 2026 4E, p = 7), the same with det 1 (bonus, 26. 1. 2026 Hilbert 3E and Riemann 3D,
 * p = 7) and regular 3×3 with the corner entry zero or nonzero (bonus, 15. 1. 2025 Bolzano and Kurzweil 3E, p = 7).
 */

internal enum class CountKind { RANK1_1X1, RANK2_3X3, NONZERO_REGULAR, NONZERO_DET1, CORNER_ZERO, CORNER_NONZERO }

internal class CountCase(val kind: CountKind, val p: Int)

/** p: the papers' 7 (5 for 3×3 of rank 2), and 5 or 11 next to them. */
internal fun Random.countCase(kind: CountKind = CountKind.entries.random(this)): CountCase = CountCase(kind, when (kind) {
    CountKind.RANK1_1X1 -> listOf(5, 7, 7, 11).random(this)
    CountKind.RANK2_3X3 -> 5
    else -> listOf(5, 7, 7).random(this)
})

private fun pw3(p: Long) = p * p * p

/** The answers of the parts, in order. */
internal fun countAnswers(c: CountCase): List<Long> {
    val p = c.p.toLong()
    return when (c.kind) {
        CountKind.RANK1_1X1 -> listOf(p - 1)
        CountKind.RANK2_3X3 -> {
            val all = pw3(p) * pw3(p) * pw3(p)
            val reg = (pw3(p) - 1) * (pw3(p) - p) * (pw3(p) - p * p)
            val one = (pw3(p) - 1) * (pw3(p) - 1) / (p - 1)
            listOf(all, reg, one, all - reg - one - 1)
        }
        CountKind.NONZERO_REGULAR -> listOf((p - 1) * (p - 1) * (p - 1) * (p - 1), (p - 1) * (p - 1) * (p - 1), (p - 1) * (p - 1) * (p - 1) * (p - 2))
        CountKind.NONZERO_DET1 -> listOf((p - 1) * (p - 2), (p - 1) * (p - 1) * (p - 2))
        CountKind.CORNER_ZERO, CountKind.CORNER_NONZERO -> {
            val first = if (c.kind == CountKind.CORNER_ZERO) p * p - 1 else pw3(p) - p * p
            listOf(first, pw3(p) - p, pw3(p) - p * p, first * (pw3(p) - p) * (pw3(p) - p * p))
        }
    }
}

private fun numPart(q: String, label: String, value: Long, shown: String, hint: String, aim: Int, wrong: List<Pair<Long, String>>, fallback: String): (List<Any>) -> Part = { _ ->
    Part(m(q), Answer.Numbers(listOf(label), null, listOf(Frac.of(value)), shown,
        diagnose = diagnosis(Field.R, listOf(Frac.of(value)), wrong.filter { it.first != value }.distinctBy { it.first }.map { listOf(Frac.of(it.first)) to it.second }) { fallback }),
        hint = m(hint), aim = aim)
}

val K3CountRankPostup = postup(
    "Definícia hodnosti" to "Hodnosť je dimenzia obalu riadkov.",
    "Ktoré matice majú hodnosť §1§?" to "Riadok generuje priestor dimenzie §1§ práve vtedy, keď je nenulový.",
    "Spočítaj" to "Spočítaj také matice.",
)
val K3CountRank2Postup = postup(
    "Všetky matice" to "Matica §3\\times 3§ nad §\\mathbb{Z}_p§ je deväť čísel, každé z §p§ možností.",
    "Regulárne" to "Regulárna má LN riadky: prvý nenulový, druhý mimo obalu prvého, tretí mimo obalu prvých dvoch.",
    "Hodnosť 1" to "Hodnosť §1§: riadky sú násobky jedného nenulového vektora, nie všetky nulové.",
    "Odčítaj" to "Hodnosť §2§ majú tie, čo nemajú hodnosť §3§, §1§ ani §0§.",
)
val K3CountNonzeroPostup = postup(
    "Bez nuly" to "Každý zo štyroch prvkov je jedno z §p-1§ nenulových čísel.",
    "Singulárne" to "§ad=bc§: pri nenulových §a,b,c§ je §d=a^{-1}bc§ určené a nenulové.",
    "Regulárne" to "Od všetkých matíc bez nuly odčítaj singulárne.",
)
val K3CountDet1Postup = postup(
    "Dopočítaj d" to "Pri nenulových §a,b,c§ je §d=a^{-1}(1+bc)§ určené jednoznačne; nenulové je, keď §bc\\neq -1§.",
    "Spočítaj" to "Vynásob voľby §a§ voľbami dvojíc §(b,c)§ s §bc\\neq-1§.",
)
val K3CountCornerPostup = postup(
    "Prvý riadok" to "Regulárna má LN riadky; prvý je nenulový a spĺňa podmienku na rohový prvok.",
    "Druhý riadok" to "Druhý mimo obalu prvého, ten má §p§ prvkov.",
    "Tretí riadok" to "Tretí mimo obalu prvých dvoch, ten má §p^2§ prvkov.",
    "Vynásob" to "Počty možností pre jednotlivé riadky vynásob.",
)

fun k3CountExercise(r: Random): Exercise = k3CountExercise(r.countCase())

internal fun k3CountExercise(c: CountCase): Exercise {
    val p = c.p; val ans = countAnswers(c); val pl = p.toLong()
    return when (c.kind) {
        CountKind.RANK1_1X1 -> Exercise(
            "la1-k3-count", "Matice hodnosti 1 v §\\mathbb{Z}_p^{1,1}§".replace('§', '$'), "Šablóna zo skúšky 17. 12. 2025 (variant Frobenius), príklad 3A (tam §p=7§)".replace('§', '$'),
            "Kolik existuje matic v \$\\mathbb{Z}_{$p}^{1,1}$ s hodností 1?",
            parts = listOf(numPart("Počet:", "\\#", ans[0], "\$${ans[0]}$", "Definícia: dimenzia obalu riadkov. Kedy je obal jedného čísla celý priestor?", 2, listOf(
                pl to "Matica §(0)§ má hodnosť §0§: jej riadok generuje len §\\{\\theta\\}§. Nulu treba vynechať.",
                1L to "Hodnosť §1§ má každá nenulová matica §(c)§, nie len §(1)§. Riadok §(c)§ s §c\\neq 0§ generuje celé §\\mathbb{Z}_{$p}^1§.",
            ), "Matica §1\\times 1§ je jedno číslo. Hodnosť §1§ má, keď je jej riadok nenulový.")),
            postup = K3CountRankPostup,
            solution = {
                val (def, which, count) = K3CountRankPostup
                K3CountRankPostup.solve {
                    def("Hodnosť je dimenzia obalu riadkov, chápaných transpozíciou ako vektory z §T^n§ (Definice 3.1). Matica §(c)§ má jediný riadok §(c)§.")
                    which("Pre §c\\neq 0§ je §\\langle(c)\\rangle=\\mathbb{Z}_{$p}^1§ dimenzie §1§, pre §c=0§ je to §\\{\\theta\\}§ dimenzie §0§.")
                    count("Hodnosť §1§ majú teda všetky nenulové čísla zo §\\mathbb{Z}_{$p}§.", "$p-1=${ans[0]}")
                }
            },
            hint = "Definícia: dimenzia obalu riadkov. Kedy je obal jedného čísla celý priestor?",
        )
        CountKind.RANK2_3X3 -> Exercise(
            "la1-k3-count", "Matice hodnosti 2 v §\\mathbb{Z}_5^{3,3}§".replace('§', '$'), "Skúška 19. 12. 2024 (variant Riemann), príklad 4E, bonus 6 b",
            "Spočtěte, kolik existuje matic ze \$\\mathbb{Z}_{$p}^{3,3}$, které mají hodnost 2.",
            parts = listOf(
                numPart("Všetkých matíc v §\\mathbb{Z}_{$p}^{3,3}§:", "\\#", ans[0], "\$$p^9=${ans[0]}$", "Deväť prvkov, každý z §$p§ možností.", 0,
                    listOf(9L * p to "Možnosti sa násobia, nie sčítajú: §$p§ pre každý z deviatich prvkov."), "§$p^9§: každý z deviatich prvkov nezávisle."),
                numPart("Z nich regulárnych (hodnosť §3§):", "\\#", ans[1], "\$($p^3-1)($p^3-$p)($p^3-$p^2)=${ans[1]}$", "Prvý riadok nenulový, druhý mimo obalu prvého, tretí mimo obalu prvých dvoch.", 1,
                    listOf((pw3(pl) - 1) * (pw3(pl) - 2) * (pw3(pl) - 3) to "Riadok sa nesmie len líšiť od predchádzajúcich, musí byť mimo ich obalu: ten má §$p§, resp. §$p^2§ prvkov."),
                    "§($p^3-1)($p^3-$p)($p^3-$p^2)§: každý riadok mimo obalu predchádzajúcich."),
                numPart("Hodnosti §1§:", "\\#", ans[2], "\$\\frac{($p^3-1)^2}{$p-1}=${ans[2]}$", "Riadky sú násobky jedného nenulového vektora; koľko je takých priamok a koľko trojíc násobkov?", 2,
                    listOf((pw3(pl) - 1) * (pw3(pl) - 1) to "Rovnaký riadkový priestor dá §$p-1§ rôznych smerových vektorov: počet priamok je §\\frac{$p^3-1}{$p-1}§.", (pw3(pl) - 1) * pw3(pl) to "Trojica násobkov nesmie byť celá nulová, to by bola nulová matica."),
                    "Priamok v §\\mathbb{Z}_{$p}^3§ je §\\frac{$p^3-1}{$p-1}§; pre každú §$p^3-1§ nenulových trojíc násobkov."),
                numPart("Hodnosti §2§:", "\\#", ans[3], "\$${ans[0]}-${ans[1]}-${ans[2]}-1=${ans[3]}$", "Od všetkých odčítaj regulárne, hodnosti §1§ a nulovú.", 3,
                    listOf(ans[0] - ans[1] - ans[2] to "Ešte nulová matica: má hodnosť §0§.", ans[0] - ans[1] to "Odčítaj aj matice hodnosti §1§ a nulovú."),
                    "Hodnosť §2§ majú všetky okrem matíc s hodnosťou §3§, §1§ a §0§."),
            ),
            postup = K3CountRank2Postup,
            solution = {
                val (all, reg, one, sub) = K3CountRank2Postup
                K3CountRank2Postup.solve {
                    all("Každý z deviatich prvkov je jedno z §$p§ čísel, preto možnosti násobím.", "$p^9=${ans[0]}")
                    reg("Regulárna má LN riadky, lebo hodnosť §3§ je dimenzia obalu troch riadkov (Definice 3.1). Obal jedného nenulového riadku má §$p§ prvkov, dvoch LN riadkov §$p^2§.", "($p^3-1)($p^3-$p)($p^3-$p^2)=${pw3(pl) - 1}\\cdot ${pw3(pl) - p}\\cdot ${pw3(pl) - pl * pl}=${ans[1]}")
                    one("Hodnosť §1§ má obal riadkov priamku §\\langle\\mathbf{v}\\rangle§. Priamok je §\\frac{$p^3-1}{$p-1}§, lebo každú generuje §$p-1§ nenulových vektorov. Riadky sú §a\\mathbf{v},b\\mathbf{v},c\\mathbf{v}§ s §(a,b,c)\\neq(0,0,0)§.", "\\frac{$p^3-1}{$p-1}\\cdot($p^3-1)=${(pw3(pl) - 1) / (pl - 1)}\\cdot ${pw3(pl) - 1}=${ans[2]}")
                    sub("Ostatné matice majú hodnosť §2§, lebo hodnosť matice §3\\times 3§ je §0§ až §3§ a hodnosť §0§ má len nulová.", "${ans[0]}-${ans[1]}-${ans[2]}-1=${ans[3]}")
                }
            },
            hint = "Odčítaj od všetkých matíc regulárne, hodnosti §1§ a nulovú.",
        )
        CountKind.NONZERO_REGULAR -> Exercise(
            "la1-k3-count", "Regulárne matice bez nulového prvku", "Šablóna zo skúšky 2. 2. 2026 (variant Bolzano), príklad 4E, bonus 5 b (tam §p=7§)".replace('§', '$'),
            "Určete, kolik existuje různých regulárních matic \$\\mathbf{B}\\in\\mathbb{Z}_{$p}^{2,2}$ takových, že žádná jejich složka není nulová.",
            parts = listOf(
                numPart("Matíc §\\begin{pmatrix}a&b\\\\c&d\\end{pmatrix}§ bez nulového prvku:", "\\#", ans[0], "\$($p-1)^4=${ans[0]}$", "Každý prvok je jedno z §$p-1§ nenulových čísel.", 0,
                    listOf(pl * pl * pl * pl to "Nulu nesmie mať žiadny prvok: každý má len §$p-1§ možností."), "§($p-1)^4§: štyri prvky, každý nenulový."),
                numPart("Z nich singulárnych (§ad=bc§):", "\\#", ans[1], "\$($p-1)^3=${ans[1]}$", "Zvoľ §a,b,c§ nenulové; koľko je možností pre §d§?", 1,
                    listOf((pl - 1) * (pl - 1) to "Voľné sú tri prvky §a,b,c§, štvrtý §d=a^{-1}bc§ je potom určený."), "§a,b,c§ voľne, §d=a^{-1}bc§ je určené a nenulové: §($p-1)^3§."),
                numPart("Regulárnych bez nulového prvku:", "\\#", ans[2], "\$($p-1)^4-($p-1)^3=${ans[2]}$", "Od všetkých bez nuly odčítaj singulárne.", 2,
                    listOf((pl * pl - 1) * (pl * pl - pl) to "To sú všetky regulárne, aj s nulami. Zadanie chce len tie bez nulového prvku."), "§($p-1)^4-($p-1)^3=($p-1)^3($p-2)§."),
            ),
            postup = K3CountNonzeroPostup,
            solution = {
                val (all, sing, reg) = K3CountNonzeroPostup
                K3CountNonzeroPostup.solve {
                    all("Matica §\\begin{pmatrix}a&b\\\\c&d\\end{pmatrix}§ nemá nulu, keď je každý zo štyroch prvkov jedno z §$p-1§ nenulových čísel.", "($p-1)^4=${ans[0]}")
                    sing("Singulárna je práve pri §ad-bc=0§, lebo regulárne majú nenulový determinant (Věta 5.24). Pri nenulových §a,b,c§ je §d=a^{-1}bc§ jediné a nenulové.", "($p-1)^3=${ans[1]}")
                    reg("Regulárne bez nuly sú ostatné.", "($p-1)^4-($p-1)^3=($p-1)^3($p-2)=${ans[2]}")
                }
            },
            hint = "Spočítaj matice bez nuly a odčítaj singulárne: pri §ad=bc§ je §d§ určené ostatnými.",
        )
        CountKind.NONZERO_DET1 -> Exercise(
            "la1-k3-count", "Matice bez nuly s determinantom 1", "Šablóna zo skúšok 26. 1. 2026 (varianty Hilbert, 3E, a Riemann, 3D), bonus 5 b (tam §p=7§)".replace('§', '$'),
            "Určete, kolik existuje různých regulárních matic \$\\mathbf{G}\\in\\mathbb{Z}_{$p}^{2,2}$ takových, že všechny jejich prvky jsou nenulové a \$\\det\\mathbf{G}=1$.",
            parts = listOf(
                numPart("Dvojíc nenulových §(b,c)§ s §bc\\neq -1§:", "\\#", ans[0], "\$($p-1)^2-($p-1)=${ans[0]}$", "Pre každé nenulové §b§ je jediné §c§ s §bc=-1§.", 0,
                    listOf((pl - 1) * (pl - 1) to "Pre každé §b§ treba vylúčiť jedno §c=-b^{-1}§, inak vyjde §d=0§."), "§($p-1)^2§ dvojíc mínus §$p-1§ s §bc=-1§."),
                numPart("Matíc bez nuly s §\\det\\mathbf{G}=1§:", "\\#", ans[1], "\$($p-1)\\cdot ${ans[0]}=${ans[1]}$", "§a§ ľubovoľné nenulové, §(b,c)§ z predošlej časti, §d§ je určené.", 1,
                    listOf((pl - 1) * (pl - 1) * (pl - 1) to "Pri §bc=-1§ vyjde §d=a^{-1}(1+bc)=0§, také treba vylúčiť.", (pl * pl - 1) * (pl * pl - pl) / (pl - 1) to "To sú všetky s determinantom §1§, aj s nulami. Zadanie chce len tie bez nulového prvku."),
                    "§a§: §$p-1§ možností, §(b,c)§: §${ans[0]}§, §d§ určené."),
            ),
            postup = K3CountDet1Postup,
            solution = {
                val (d, count) = K3CountDet1Postup
                K3CountDet1Postup.solve {
                    d("Z §ad-bc=1§ plynie §d=a^{-1}(1+bc)§, lebo §a\\neq 0§ má inverziu v telese §\\mathbb{Z}_{$p}§. To je nenulové práve pri §bc\\neq -1§.", "d=a^{-1}(1+bc)\\neq 0\\iff bc\\neq -1")
                    count("Pre každé §b\\neq 0§ je §bc=-1§ len pre §c=-b^{-1}§, preto je dobrých dvojíc §($p-1)^2-($p-1)§. Matica s determinantom §1§ je regulárna, lebo jej determinant je nenulový (Věta 5.24).", "($p-1)\\cdot\\big(($p-1)^2-($p-1)\\big)=${pl - 1}\\cdot ${ans[0]}=${ans[1]}")
                }
            },
            hint = "Zvoľ §a,b,c§ nenulové; §d§ je určené a nenulové len pri §bc\\neq -1§.",
        )
        CountKind.CORNER_ZERO, CountKind.CORNER_NONZERO -> {
            val zero = c.kind == CountKind.CORNER_ZERO
            val name = if (zero) "G" else "B"
            val cond = if (zero) "g_{11}=0" else "b_{11}\\neq 0"
            val firstTex = if (zero) "$p^2-1" else "$p^3-$p^2"
            Exercise(
                "la1-k3-count", "Regulárne matice §3\\times 3§ s podmienkou na roh".replace('§', '$'),
                (if (zero) "Šablóna zo skúšky 15. 1. 2025 (variant Bolzano), príklad 3E" else "Šablóna zo skúšky 15. 1. 2025 (variant Kurzweil), príklad 3E") + ", bonus 6 b (tam \$p=7$)",
                "Určete, kolik existuje různých regulárních matic \$\\mathbf{$name}\\in\\mathbb{Z}_{$p}^{3,3}$ takových, že \$$cond$.",
                parts = listOf(
                    numPart("Možností pre prvý riadok:", "\\#", ans[0], "\$$firstTex=${ans[0]}$", if (zero) "Prvý prvok je §0§, ostatné dva nie oba nulové." else "Prvý prvok nenulový, ostatné dva ľubovoľné.", 0,
                        listOf((if (zero) pl * pl else pw3(pl) - 1) to (if (zero) "Riadok §(0,0,0)§ do regulárnej matice nepatrí." else "Podmienka §$cond§ vylučuje riadky s nulou na začiatku.")),
                        if (zero) "§(0,x,y)§ s §(x,y)\\neq(0,0)§: §$p^2-1§." else "§(x,y,z)§ s §x\\neq 0§: §($p-1)$p^2=$p^3-$p^2§."),
                    numPart("Pre druhý riadok:", "\\#", ans[1], "\$$p^3-$p=${ans[1]}$", "Mimo obalu prvého riadku, ten má §$p§ prvkov.", 1,
                        listOf(pw3(pl) - 1 to "Nestačí nenulový: násobok prvého riadku by dal LZ riadky.", pw3(pl) - 2 to "Obal prvého riadku má §$p§ prvkov, nie len §\\theta§ a riadok sám."), "§$p^3-$p§: mimo obalu prvého riadku."),
                    numPart("Pre tretí riadok:", "\\#", ans[2], "\$$p^3-$p^2=${ans[2]}$", "Mimo obalu prvých dvoch, ten má §$p^2§ prvkov.", 2,
                        listOf(pw3(pl) - pl to "Obal dvoch LN riadkov má §$p^2§ prvkov, nie §$p§."), "§$p^3-$p^2§: mimo obalu prvých dvoch riadkov."),
                    numPart("Regulárnych matíc s §$cond§:", "\\#", ans[3], "\$${ans[0]}\\cdot ${ans[1]}\\cdot ${ans[2]}=${ans[3]}$", "Vynásob počty možností pre riadky.", 3,
                        listOf((pw3(pl) - 1) * (pw3(pl) - pl) * (pw3(pl) - pl * pl) to "To sú všetky regulárne. Prvý riadok musí spĺňať §$cond§."), "Súčin počtov pre tri riadky."),
                ),
                postup = K3CountCornerPostup,
                solution = {
                    val (r1, r2, r3, prod) = K3CountCornerPostup
                    K3CountCornerPostup.solve {
                        r1("Regulárna má LN riadky, lebo má hodnosť §3§ (Věta 3.35); prvý riadok je preto nenulový. Podľa zadania ${if (zero) "začína nulou" else "začína nenulovým číslom"}.", "$firstTex=${ans[0]}")
                        r2("Druhý nesmie byť násobkom prvého, lebo by boli LZ. Obal prvého riadku má §$p§ prvkov.", "$p^3-$p=${ans[1]}")
                        r3("Tretí nesmie byť kombináciou prvých dvoch, lebo by boli LZ. Ich obal má §$p^2§ prvkov.", "$p^3-$p^2=${ans[2]}")
                        prod("Ktoré riadky sú dovolené, závisí od predošlých, ich počet však nie. Pri každej voľbe prvého je druhých rovnako veľa, pri každej dvojici rovnako veľa tretích. Preto počty vynásobím.", "${ans[0]}\\cdot ${ans[1]}\\cdot ${ans[2]}=${ans[3]}")
                    }
                },
                hint = "Riadky po jednom: prvý s podmienkou na roh, každý ďalší mimo obalu predchádzajúcich.",
            )
        }
    }
}
