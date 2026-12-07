package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.*
import kotlin.random.Random

/*
 * The exam's short matrix questions of kapitola 3 (and the determinant facts they lean on), only in the papers' shapes
 * (Chapter3ExamTest pins them): is a statement about a product of regular or singular matrices true (19. 1. 2026 3E,
 * 15. 1. 2025 Bolzano and Kurzweil 3D); a matrix with a given property: of a rank without a zero entry (14. 1. 2026
 * Eukleides 3, 11. 1. 2024 Stirling 3), every regular or singular matrix of Z_2^{2,2} (27. 1. 2025 3, 22. 1. 2024 3), the
 * smallest singular matrix of a rank (19. 12. 2024 4B), the zeros of a diagonal matrix (7. 2. 2024 3B), the determinants
 * of regular matrices of Z_3^{2,2} (4. 1. 2024 Abel 3C), an integer matrix with det(A²) a non-square (4. 1. 2024 Abel 3E);
 * and the matrix equation after an inverse (14. 1. 2026 Jarník and Kurzweil 2B).
 */

private fun mm(t: String) = m(t)

/** A matrix written as its rows, one entry of an [Answer.Vectors] list. */
private fun Mat.entry(): List<Vec> = rows
private fun matOf(rows: List<Vec>) = Mat(rows)

/* ---- 1. pravdivosť tvrdenia o súčine (19. 1. 2026, 3E; 15. 1. 2025, 3D) ----------------------------------------- */

internal val k3pSucinRegularny = Proof(
    "la1-k3-p-sucin-regularny",
    "Regulárny súčin má regulárne činitele",
    "Skúška 19. 1. 2026 (variant Tarski), príklad 3E, 4 b (zadanie podľa prepisu z fit-wiki)",
    wording(
        listOf(p("""Mějme matice §\mathbf{A}§ a §\mathbf{B}§ z §T^{n,n}§ takové, že součin §\mathbf{A}\mathbf{B}§ je regulární matice.""")),
        listOf(p("""Potom jsou matice §\mathbf{A}§ i §\mathbf{B}§ regulární.""")),
        core = """\mathbf{A}\mathbf{B}\text{ regulárna}\ \Rightarrow\ \mathbf{A},\mathbf{B}\text{ regulárne}""",
    ),
    null,
    m("""Myšlienka: hodnosť súčinu nie je väčšia ako hodnosť činiteľa, a regulárna matica má hodnosť §n§. Nech §\mathbf{A},\mathbf{B}\in T^{n,n}§ a §\mathbf{A}\mathbf{B}§ je regulárna."""),
    listOf(
        r("Čo vieš o §\\mathbf{A}\\mathbf{B}§?", 1,
            c("""§\mathbf{A}\mathbf{B}=\mathbf{E}§""", """Regulárna matica nemusí byť jednotková. Regulárna znamená, že má inverziu, teda hodnosť §n§."""),
            c("""§h(\mathbf{A}\mathbf{B})=n§, lebo regulárna matica má plnú hodnosť (Věta 3.35)."""),
            c("""§\mathbf{A}\mathbf{B}=\mathbf{B}\mathbf{A}§""", """Násobenie matíc nie je komutatívne a regularita to nezmení. Z predpokladu plynie hodnosť §\mathbf{A}\mathbf{B}§.""")),
        r("Odhadni hodnosti činiteľov.", 0,
            c("""§n=h(\mathbf{A}\mathbf{B})\leq h(\mathbf{A})§ a §n=h(\mathbf{A}\mathbf{B})\leq h(\mathbf{B})§, lebo hodnosť súčinu nie je väčšia ako hodnosť činiteľa (Věta 3.19)."""),
            c("""§h(\mathbf{A}\mathbf{B})=h(\mathbf{A})+h(\mathbf{B})§""", """Taký vzorec neplatí. Věta 3.19 dáva len odhad zhora: §h(\mathbf{A}\mathbf{B})\leq\min\{h(\mathbf{A}),h(\mathbf{B})\}§."""),
            c("""§h(\mathbf{A})\leq h(\mathbf{A}\mathbf{B})§""", """Nerovnosť je opačne: násobením hodnosť nerastie (Věta 3.19), takže súčin má hodnosť najviac takú ako činiteľ.""")),
        r("Záver.", 2,
            c("""§\mathbf{A}=\mathbf{B}^{-1}§""", """To neplatí: §\mathbf{A}\mathbf{B}§ je regulárna, nie jednotková. Netreba to, stačia hodnosti."""),
            c("""Regulárna je len §\mathbf{A}§, o §\mathbf{B}§ nevieme nič.""", """Odhad z Věty 3.19 platí pre oba činitele: §n\leq h(\mathbf{B})§ tiež."""),
            c("""Matica typu §n\times n§ má hodnosť najviac §n§, preto §h(\mathbf{A})=h(\mathbf{B})=n§ a obe sú regulárne (Věta 3.35).""")),
    ),
    m("""Tvrdenie platí: §\mathbf{A}§ aj §\mathbf{B}§ sú regulárne."""),
    listOf("Regulárny súčin má hodnosť §n§", "Odhad hodnosti súčinu pre oba činitele (Věta 3.19)", "Plná hodnosť, teda regularita oboch (Věta 3.35)"),
    goals = listOf("""Hodnosť §\mathbf{A}\mathbf{B}§""", """Odhad hodnosti""", """Záver"""),
    minutes = 5,
)

internal val k3pSucinSingularny = Proof(
    "la1-k3-p-sucin-singularny",
    "Singulárny súčin má singulárny činiteľ",
    "Skúška 15. 1. 2025 (variant Kurzweil), príklad 3D, 4 b (zadanie podľa prepisu z fit-wiki)",
    wording(
        listOf(p("""Mějme matice §\mathbf{A}§ a §\mathbf{B}§ z §T^{n,n}§.""")),
        listOf(p("""Je-li matice §\mathbf{A}\mathbf{B}§ singulární, potom je §\mathbf{A}§ nebo §\mathbf{B}§ singulární matice.""")),
        core = """\mathbf{A}\mathbf{B}\text{ singulárna}\ \Rightarrow\ \mathbf{A}\text{ alebo }\mathbf{B}\text{ singulárna}""",
    ),
    null,
    m("""Myšlienka: obmena. Keď sú obe matice regulárne, inverziu súčinu napíšeš. Nech §\mathbf{A},\mathbf{B}\in T^{n,n}§."""),
    listOf(
        r("Čo dokážeš namiesto tvrdenia?", 1,
            c("""Ak §\mathbf{A}\mathbf{B}§ je regulárna, sú regulárne §\mathbf{A}§ aj §\mathbf{B}§.""", """To je obrátené tvrdenie (z §Q§ plynie §P§), nie obmena. Obmena tvrdenia „z §P§ plynie §Q§“ je „z non §Q§ plynie non §P§“."""),
            c("""Obmenu: ak §\mathbf{A}§ ani §\mathbf{B}§ nie je singulárna, nie je singulárna ani §\mathbf{A}\mathbf{B}§."""),
            c("""Ak sú §\mathbf{A}§ aj §\mathbf{B}§ singulárne, je singulárna §\mathbf{A}\mathbf{B}§.""", """To je iné tvrdenie. Treba vylúčiť prípad, keď sú obe regulárne a súčin singulárny.""")),
        r("§\\mathbf{A}§ a §\\mathbf{B}§ sú regulárne. Čo z toho máš?", 0,
            c("""Existujú §\mathbf{A}^{-1}§ a §\mathbf{B}^{-1}§ (Definice 3.23)."""),
            c("""§\mathbf{A}=\mathbf{B}=\mathbf{E}§""", """Regulárnych matíc je veľa, nielen jednotková. Regularita dáva existenciu inverzie."""),
            c("""§\mathbf{A}\mathbf{B}=\mathbf{E}§""", """Súčin dvoch regulárnych matíc nemusí byť jednotkový. Z predpokladu máš len inverzie oboch."""),
            given = "Nech §\\mathbf{A}§ ani §\\mathbf{B}§ nie je singulárna, teda obe sú regulárne."),
        r("Nájdi inverziu súčinu.", 2,
            c("""§(\mathbf{A}\mathbf{B})(\mathbf{A}^{-1}\mathbf{B}^{-1})=\mathbf{E}§""", """Poradie nesedí: §\mathbf{A}\mathbf{B}\mathbf{A}^{-1}\mathbf{B}^{-1}§ sa vo všeobecnosti nezjednoduší, lebo násobenie nie je komutatívne. §\mathbf{E}§ vyjde len vtedy, keď §\mathbf{A}§ a §\mathbf{B}§ komutujú."""),
            c("""§(\mathbf{A}\mathbf{B})^{-1}=\mathbf{A}^{-1}+\mathbf{B}^{-1}§""", """Súčet inverzií inverziou súčinu nie je. Treba súčin v opačnom poradí."""),
            c("""§(\mathbf{A}\mathbf{B})(\mathbf{B}^{-1}\mathbf{A}^{-1})=\mathbf{A}(\mathbf{B}\mathbf{B}^{-1})\mathbf{A}^{-1}=\mathbf{A}\mathbf{A}^{-1}=\mathbf{E}§ a rovnako §(\mathbf{B}^{-1}\mathbf{A}^{-1})(\mathbf{A}\mathbf{B})=\mathbf{E}§, lebo násobenie je asociatívne.""")),
        r("Záver.", 0,
            c("""§\mathbf{A}\mathbf{B}§ má inverziu, je teda regulárna (Definice 3.23). Obmena platí, a s ňou aj tvrdenie."""),
            c("""Tvrdenie neplatí, lebo súčin regulárnych je regulárny.""", """Práve to dokazuje obmenu tvrdenia, a obmena je s tvrdením ekvivalentná."""),
            c("""§\mathbf{A}\mathbf{B}§ je singulárna.""", """Vyšiel opak: §\mathbf{A}\mathbf{B}§ má inverziu §\mathbf{B}^{-1}\mathbf{A}^{-1}§, je regulárna.""")),
    ),
    m("""Tvrdenie platí: keď je §\mathbf{A}\mathbf{B}§ singulárna, je singulárna aspoň jedna z matíc §\mathbf{A}§, §\mathbf{B}§."""),
    listOf("Obmena tvrdenia", "Inverzie §\\mathbf{A}^{-1}§ a §\\mathbf{B}^{-1}§ z regularity", "§(\\mathbf{A}\\mathbf{B})^{-1}=\\mathbf{B}^{-1}\\mathbf{A}^{-1}§ overená asociativitou", "Záver: súčin je regulárny, obmena platí"),
    goals = listOf("""Obmena""", """Inverzie""", """Inverzia súčinu""", """Záver"""),
    minutes = 6,
)

internal val K3ExamProofs = listOf(k3pSucinRegularny, k3pSucinSingularny)

internal enum class Tvrdenie(val czech: String, val holds: Boolean, val src: String) {
    REGULAR_FACTORS("Mějme matice §\\mathbf{A}§ a §\\mathbf{B}§ z §T^{n,n}§ takové, že součin §\\mathbf{A}\\mathbf{B}§ je regulární matice. Potom jsou matice §\\mathbf{A}§ i §\\mathbf{B}§ regulární.", true, "19. 1. 2026 (variant Tarski), príklad 3E"),
    BOTH_SINGULAR("Mějme matice §\\mathbf{A}§ a §\\mathbf{B}§ z §T^{n,n}§. Je-li matice §\\mathbf{A}\\mathbf{B}§ singulární, potom jsou matice §\\mathbf{A}§ a §\\mathbf{B}§ singulární.", false, "15. 1. 2025 (variant Bolzano), príklad 3D"),
    ONE_SINGULAR("Mějme matice §\\mathbf{A}§ a §\\mathbf{B}§ z §T^{n,n}§. Je-li matice §\\mathbf{A}\\mathbf{B}§ singulární, potom je §\\mathbf{A}§ nebo §\\mathbf{B}§ singulární matice.", true, "15. 1. 2025 (variant Kurzweil), príklad 3D"),
}

val TvrdeniePostup = postup(
    "Čo tvrdenie hovorí" to "Oddeľ predpoklad a záver; regulárna či singulárna je len štvorcová matica (Definice 3.23).",
    "Dôkaz alebo protipríklad" to "Platí: odvoď záver z hodností alebo inverzií. Neplatí: konkrétne matice, ktoré spĺňajú predpoklad, ale nie záver.",
    "Záver" to "Napíš, či tvrdenie platí; pri protipríklade výpočtom over predpoklad aj to, že záver neplatí.",
)

/** The rubric of a statement to judge (4 b on both papers; the split is the app's estimate). */
internal fun tvrdenieRubric(holds: Boolean) = if (holds) listOf(
    Rubric(mm("Rozhodnutie: tvrdenie platí"), 1, "la1-k3-tvrdenie"),
    Rubric(mm("Dôkaz pre ľubovoľné matice §\\mathbf{A},\\mathbf{B}\\in T^{n,n}§, nie na príklade: každý krok zdôvodnený (hodnosť súčinu, inverzia, determinant súčinu)"), 3, "la1-k3-tvrdenie"),
) else listOf(
    Rubric(mm("Rozhodnutie: tvrdenie neplatí"), 1, "la1-k3-tvrdenie"),
    Rubric(mm("Konkrétny protipríklad: matice §\\mathbf{A},\\mathbf{B}§ s §\\mathbf{A}\\mathbf{B}§ singulárnou, z ktorých aspoň jedna je regulárna"), 2, "la1-k3-tvrdenie"),
    Rubric(mm("Overenie výpočtom: súčin a regularita či singularita každej matice"), 1, "la1-k3-tvrdenie"),
)

/** A counterexample to "AB singular ⇒ A and B singular": two 2×2 matrices over R with AB singular and one of them regular. */
internal fun judgeCounterexample(entries: List<List<Vec>>): VectorsResult {
    val f = Field.R
    val (a, b) = entries.map(::matOf)
    val ab = f.times(a, b)
    val sing = { x: Mat -> f.rankOf(x) < 2 }
    val ok = sing(ab) && !(sing(a) && sing(b))
    val head = when {
        !sing(ab) -> "Súčin §\\mathbf{A}\\mathbf{B}=${ab.tex()}§ je regulárny, predpoklad tvrdenia nie je splnený."
        sing(a) && sing(b) -> "Obe matice sú singulárne, takže pre ne tvrdenie platí. Protipríklad potrebuje aspoň jednu regulárnu."
        else -> "Správne: §\\mathbf{A}\\mathbf{B}=${ab.tex()}§ je singulárna, ale ${if (!sing(a)) "§\\mathbf{A}§" else "§\\mathbf{B}§"} je regulárna. Tvrdenie neplatí."
    }
    return VectorsResult(ok, mm(head), listOf(null, null))
}

fun k3TvrdenieExercise(r: Random): Exercise = k3TvrdenieExercise(Tvrdenie.entries.random(r))

internal fun k3TvrdenieExercise(t: Tvrdenie): Exercise {
    val text = "Rozhodněte o pravdivosti tvrzení: „${t.czech}“ Tj. buď dokažte tvrzení, nebo vyvraťte tvrzení protipříkladem.".replace('§', '$')
    val first: (List<Any>) -> Part = { _ ->
        Part("Platí tvrdenie?", Answer.Choice(listOf("Platí", "Neplatí"), if (t.holds) 0 else 1,
            mm(when (t) {
                Tvrdenie.REGULAR_FACTORS -> "Platí: §n=h(\\mathbf{A}\\mathbf{B})§ je najviac §h(\\mathbf{A})§ aj §h(\\mathbf{B})§ (Věta 3.19)."
                Tvrdenie.BOTH_SINGULAR -> "Neplatí: §\\mathbf{E}\\Theta=\\Theta§ je singulárna, ale §\\mathbf{E}§ je regulárna."
                Tvrdenie.ONE_SINGULAR -> "Platí: súčin dvoch regulárnych matíc je regulárny, s inverziou §\\mathbf{B}^{-1}\\mathbf{A}^{-1}§."
            }),
            wrong = mapOf((if (t.holds) 1 else 0) to mm(when (t) {
                Tvrdenie.REGULAR_FACTORS -> "Protipríklad neexistuje: hodnosť súčinu nie je väčšia ako hodnosť činiteľa (Věta 3.19), takže oba činitele majú hodnosť §n§."
                Tvrdenie.BOTH_SINGULAR -> "Stačí jedna singulárna: §\\mathbf{E}\\Theta=\\Theta§ je singulárna, hoci §\\mathbf{E}§ je regulárna."
                Tvrdenie.ONE_SINGULAR -> "Keby boli obe regulárne, súčin by mal inverziu §\\mathbf{B}^{-1}\\mathbf{A}^{-1}§ a singulárny by nebol."
            }))), hint = mm("Skús malé matice, napríklad §\\mathbf{E}§ a §\\Theta§. Ak protipríklad nevychádza, hľadaj dôkaz cez hodnosť súčinu alebo inverziu."), aim = 0)
    }
    val second: (List<Any>) -> Part = if (t.holds) { _ ->
        Part(mm("Na papier: dôkaz pre ľubovoľné §\\mathbf{A},\\mathbf{B}\\in T^{n,n}§."), paperOf(tvrdenieSolution(t), tvrdenieRubric(true),
            mm("Dôkaz pre ľubovoľné matice, každý krok s dôvodom; príklad dvoch konkrétnych matíc tvrdenie nedokáže.")),
            hint = mm(if (t == Tvrdenie.REGULAR_FACTORS) "Regulárna matica má hodnosť §n§ a hodnosť súčinu je najviac hodnosť činiteľa." else "Dokáž obmenu: pre regulárne §\\mathbf{A}§ a §\\mathbf{B}§ napíš inverziu §\\mathbf{A}\\mathbf{B}§."), aim = 1)
    } else { _ ->
        Part(mm("Protipríklad: matice §\\mathbf{A},\\mathbf{B}\\in\\mathbb{R}^{2,2}§, riadok po riadku."), Answer.Vectors(listOf("x_{i1}", "x_{i2}"), null, 2..2, group = 2, entry = "maticu",
            check = ::judgeCounterexample, example = listOf(identity(2).entry(), Mat(List(2) { List(2) { Frac.ZERO } }).entry())),
            hint = mm("Hľadaj §\\mathbf{A}\\mathbf{B}§ singulárnu, pričom aspoň jedna z matíc je regulárna, napríklad §\\mathbf{E}§."), aim = 1)
    }
    return Exercise(
        "la1-k3-tvrdenie", "Pravdivosť tvrdenia o súčine matíc", "Šablóna zo skúšok 19. 1. 2026 (príklad 3E) a 15. 1. 2025 (príklad 3D): ${t.src}",
        text, parts = listOf(first, second),
        postup = TvrdeniePostup,
        solution = { tvrdenieSolution(t) },
        hint = "Regulárna znamená hodnosť §n§ a existenciu inverzie. Skús §\\mathbf{E}§ a §\\Theta§, inak dôkaz cez hodnosť alebo inverziu súčinu.",
    )
}

private fun tvrdenieSolution(t: Tvrdenie): Solution {
    val (what, proof, end) = TvrdeniePostup
    return TvrdeniePostup.solve {
        when (t) {
            Tvrdenie.REGULAR_FACTORS -> {
                what("Predpoklad je §\\mathbf{A}\\mathbf{B}§ regulárna, preto §h(\\mathbf{A}\\mathbf{B})=n§ (Věta 3.35). Záver hovorí o oboch činiteľoch.", "h(\\mathbf{A}\\mathbf{B})=n")
                proof("Hodnosť súčinu nie je väčšia ako hodnosť činiteľa, preto platí reťazec nerovností pre oba činitele (Věta 3.19).", "n=h(\\mathbf{A}\\mathbf{B})\\leq h(\\mathbf{A})\\leq n,\\quad n=h(\\mathbf{A}\\mathbf{B})\\leq h(\\mathbf{B})\\leq n")
                end("Obe matice majú hodnosť §n§, preto sú regulárne (Věta 3.35). Tvrdenie platí.", "h(\\mathbf{A})=h(\\mathbf{B})=n")
            }
            Tvrdenie.BOTH_SINGULAR -> {
                what("Predpoklad je §\\mathbf{A}\\mathbf{B}§ singulárna, záver chce singulárne obe matice. Protipríklad: singulárny súčin, ale jedna matica regulárna.")
                val e = identity(2); val z = Mat(List(2) { List(2) { Frac.ZERO } })
                proof("Vezmem §\\mathbf{A}=\\mathbf{E}§ a §\\mathbf{B}=\\Theta§ v §\\mathbb{R}^{2,2}§, lebo súčin s nulovou maticou je nulový.", "\\mathbf{A}\\mathbf{B}=${e.tex()}${z.tex()}=${z.tex()}")
                end("§\\mathbf{A}\\mathbf{B}=\\Theta§ má hodnosť §0§, je singulárna, ale §\\mathbf{A}=\\mathbf{E}§ je regulárna, lebo §\\mathbf{E}\\mathbf{E}=\\mathbf{E}§. Tvrdenie neplatí.", "h(\\mathbf{A}\\mathbf{B})=0<2,\\quad \\mathbf{A}^{-1}=\\mathbf{E}")
            }
            Tvrdenie.ONE_SINGULAR -> {
                what("Dokážem obmenu, lebo je s tvrdením ekvivalentná: ak sú §\\mathbf{A}§ aj §\\mathbf{B}§ regulárne, je regulárna aj §\\mathbf{A}\\mathbf{B}§.")
                proof("Obe majú inverziu, lebo sú regulárne (Definice 3.23). Súčin inverzií v opačnom poradí je inverzia súčinu, lebo násobenie je asociatívne.",
                    "(\\mathbf{A}\\mathbf{B})(\\mathbf{B}^{-1}\\mathbf{A}^{-1})=\\mathbf{A}(\\mathbf{B}\\mathbf{B}^{-1})\\mathbf{A}^{-1}=\\mathbf{A}\\mathbf{A}^{-1}=\\mathbf{E}",
                    "(\\mathbf{B}^{-1}\\mathbf{A}^{-1})(\\mathbf{A}\\mathbf{B})=\\mathbf{B}^{-1}(\\mathbf{A}^{-1}\\mathbf{A})\\mathbf{B}=\\mathbf{B}^{-1}\\mathbf{B}=\\mathbf{E}")
                end("§\\mathbf{A}\\mathbf{B}§ má inverziu, takže je regulárna. Obmena platí, a preto platí aj tvrdenie.")
            }
        }
    }
}

/* ---- 2. matica s danou vlastnosťou ------------------------------------------------------------------------------ */

internal enum class VlastnostKind { EXAMPLE, LIST, SINGULAR_RANK, DIAG_ZEROS, DET_VALUES, DET_SQUARE }

/**
 * [f] and [rank]: the example of 14. 1. 2026 (Z_5^{3,3}, rank 1) or 11. 1. 2024 (R^{3,3}, rank 2); [regular]: the list of
 * 22. 1. 2024 (regular) or 27. 1. 2025 (singular) in Z_2^{2,2}; [n]: the rank of 19. 12. 2024 (6) or the size of 7. 2. 2024
 * (10), drawn next to it; [c]: the value of det(A²) of 4. 1. 2024 (7), drawn among the non-squares up to 11.
 */
internal class VlastnostCase(val kind: VlastnostKind, val f: Field = Field.R, val rank: Int = 0, val regular: Boolean = true, val n: Int = 0, val c: Int = 0)

internal fun Random.vlastnostCase(kind: VlastnostKind = listOf(VlastnostKind.EXAMPLE, VlastnostKind.EXAMPLE, VlastnostKind.LIST, VlastnostKind.LIST,
    VlastnostKind.SINGULAR_RANK, VlastnostKind.DIAG_ZEROS, VlastnostKind.DET_VALUES, VlastnostKind.DET_SQUARE).random(this)): VlastnostCase = when (kind) {
    VlastnostKind.EXAMPLE -> if (nextBoolean()) VlastnostCase(kind, Field.Zp(5), 1) else VlastnostCase(kind, Field.R, 2)
    VlastnostKind.LIST -> VlastnostCase(kind, Field.Zp(2), regular = nextBoolean())
    VlastnostKind.SINGULAR_RANK -> VlastnostCase(kind, n = pick(5, 7))
    VlastnostKind.DIAG_ZEROS -> VlastnostCase(kind, n = pick(8, 10))
    VlastnostKind.DET_VALUES -> VlastnostCase(kind, Field.Zp(3))
    VlastnostKind.DET_SQUARE -> VlastnostCase(kind, c = listOf(2, 3, 5, 6, 7, 8, 10, 11).random(this))
}

private fun detOf(f: Field, a: Mat) = f.norm(Field.R.detByDefinition(a))

/** A matrix of the given rank with no zero entry, judged by its property. */
internal fun judgeMatrixExample(f: Field, rank: Int, entries: List<List<Vec>>): VectorsResult {
    val a = matOf(entries[0].map { r -> r.map { f.norm(it) } })
    val zero = a.rows.flatten().count { it.isZero }
    val h = f.rankOf(a)
    val ok = zero == 0 && h == rank
    val head = when {
        zero > 0 && h != rank -> "Matica má §$zero§ ${if (zero == 1) "nulový prvok" else if (zero < 5) "nulové prvky" else "nulových prvkov"} a hodnosť §$h§, nie §$rank§."
        zero > 0 -> "Hodnosť §$h§ sedí, ale matica má nulový prvok; zadanie chce všetky prvky nenulové."
        h > rank -> "Hodnosť je §$h§, priveľa: ${if (rank == 1) "riadky musia byť násobky jedného nenulového riadku" else "jeden riadok musí byť kombináciou ostatných dvoch"}."
        h < rank -> "Hodnosť je §$h§, primálo: matica potrebuje §$rank§ LN riadky."
        else -> "Správne: žiadny nulový prvok a hodnosť §$rank§."
    }
    return VectorsResult(ok, mm(head), listOf(null))
}

/** Every regular (or singular) matrix of Z_2^{2,2}, each once. */
internal fun judgeMatrixList(regular: Boolean, entries: List<List<Vec>>): VectorsResult {
    val f = Field.Zp(2)
    val total = if (regular) 6 else 10
    val seen = HashMap<List<Vec>, Int>()
    val each = entries.mapIndexed { i, e ->
        val rows = e.map { r -> r.map { f.norm(it) } }
        val reg = f.rankOf(matOf(rows)) == 2
        val earlier = seen[rows]
        when {
            reg != regular -> if (reg) "Táto matica je regulárna: riadky sú LN, hodnosť §2§." else "Táto matica je singulárna: hodnosť menšia ako §2§."
            earlier != null -> "Táto matica už v zozname je ako ${earlier + 1}. položka."
            else -> { seen[rows] = i; null }
        }
    }
    val bad = each.count { it != null }
    val k = total - seen.size
    val word = if (regular) "regulárnych" else "singulárnych"
    val why = if (regular) "Prvý riadok je ľubovoľný nenulový (§3§ možnosti), druhý mimo jeho obalu (§4-2=2§): §3\\cdot 2=6§."
        else "Všetkých matíc je §2^4=16§ a regulárnych §(4-1)(4-2)=6§, singulárnych teda §16-6=10§."
    val head = when {
        k == 0 && bad == 0 -> "Správne, všetkých §$total§ $word matíc, každá raz. $why"
        k == 0 -> "Všetky máš, ale niektoré položky sú navyše; pri každej je napísané prečo. $why"
        else -> (if (k == 1) "Chýba ešte §1§ matica." else if (k < 5) "Chýbajú ešte §$k§ matice." else "Chýba ešte §$k§ matíc.") + (if (bad > 0) " Niektoré položky nesedia, pri každej je napísané prečo." else "") + " $why"
    }
    return VectorsResult(k == 0 && bad == 0, mm(head), each.map { it?.let(::mm) })
}

/** One regular matrix of Z_3^{2,2} for each nonzero determinant. */
internal fun judgeDetExamples(entries: List<List<Vec>>): VectorsResult {
    val f = Field.Zp(3)
    val seen = HashMap<Frac, Int>()
    val each = entries.mapIndexed { i, e ->
        val a = matOf(e.map { r -> r.map { f.norm(it) } })
        val d = detOf(f, a)
        val earlier = seen[d]
        when {
            d.isZero -> "Determinant je §0§: matica je singulárna (Věta 5.24)."
            earlier != null -> "Determinant §${d.tex(true)}§ už má ${earlier + 1}. matica; treba príklad pre každú hodnotu."
            else -> { seen[d] = i; null }
        }
    }
    val ok = each.all { it == null } && seen.keys == setOf(Frac.ONE, Frac.of(2))
    return VectorsResult(ok, mm(if (ok) "Správne: regulárna matica s determinantom §1§ a s determinantom §2§." else "Takto to nesedí: pri maticiach je napísané prečo."), each.map { it?.let(::mm) })
}

private fun cellLabels(n: Int) = List(n) { "x_{i${it + 1}}" }

fun k3VlastnostExercise(r: Random): Exercise = k3VlastnostExercise(r.vlastnostCase(), r)

internal fun k3VlastnostExercise(c: VlastnostCase, r: Random = Random(0)): Exercise = when (c.kind) {
    VlastnostKind.EXAMPLE -> {
        val zp = c.f as? Field.Zp
        val text = if (zp != null) "Napište nějakou matici \$\\mathbf{A}\\in\\mathbb{Z}_{${zp.p}}^{3,3}$, která neobsahuje ani jeden nulový prvek a má hodnost ${c.rank}."
            else "Napište příklad matice z \$\\mathbb{R}^{3,3}$ s hodností ${c.rank}, která ale neobsahuje ani jeden nulový prvek. Ověřte, že má požadovanou vlastnost."
        val example = exampleMatrix(c.f, c.rank)
        Exercise(
            "la1-k3-vlastnost", "Matica danej hodnosti bez nuly",
            if (zp != null) "Šablóna zo skúšky 14. 1. 2026 (variant Eukleides), príklad 3" else "Šablóna zo skúšky 11. 1. 2024 (variant Stirling), príklad 3",
            text,
            parts = listOf({ _ -> Part("Tvoja matica §\\mathbf{A}§, riadok po riadku:".replace('§', '$'), Answer.Vectors(cellLabels(3), zp?.p, 1..1, group = 3, entry = "maticu",
                check = { en -> judgeMatrixExample(c.f, c.rank, en) }, example = listOf(example.entry())),
                hint = mm(if (c.rank == 1) "Hodnosť §1§: všetky riadky sú násobky jedného riadku. Vezmi riadok bez nuly a jeho nenulové násobky." else "Hodnosť §2§: dva LN riadky bez nuly a tretí ich súčet, ktorý tiež nemá nulu."), aim = 1) }),
            postup = PrikladMaticePostup,
            solution = { exampleSolution(c.f, c.rank, example) },
            hint = "Hodnosť je počet LN riadkov: zvoľ toľko LN riadkov bez nuly a ostatné ako ich kombinácie bez nuly.",
        )
    }
    VlastnostKind.LIST -> {
        val word = if (c.regular) "regulární" else "singulární"
        val all = FiniteSpace(2, 4).all().map { v -> listOf(listOf(v[0].q(), v[1].q()), listOf(v[2].q(), v[3].q())) }
        val right = all.filter { (Field.Zp(2).rankOf(matOf(it)) == 2) == c.regular }
        Exercise(
            "la1-k3-vlastnost", "Všetky ${if (c.regular) "regulárne" else "singulárne"} matice nad §\\mathbb{Z}_2§".replace('§', '$'),
            if (c.regular) "Skúška 22. 1. 2024 (variant Hilbert), príklad 3" else "Skúška 27. 1. 2025 (variant Möbius), príklad 3",
            "Vypište všechny $word matice ze \$\\mathbb{Z}_2^{2,2}$.",
            parts = listOf({ _ -> Part("Všetky ${if (c.regular) "regulárne" else "singulárne"} matice, každú raz, riadok po riadku:", Answer.Vectors(cellLabels(2), 2, 1..18, group = 2, entry = "maticu",
                check = { en -> judgeMatrixList(c.regular, en) }, example = right),
                hint = mm(if (c.regular) "Regulárna má LN riadky: prvý nenulový, druhý nenulový a iný ako prvý (nad §\\mathbb{Z}_2§ sú násobky len §\\theta§ a riadok sám)." else "Singulárna má LZ riadky: nulový riadok alebo dva rovnaké riadky."), aim = 1) }),
            postup = ZoznamMaticPostup,
            solution = { listSolution(c.regular, right) },
            hint = "Matica §2\\times 2§ nad §\\mathbb{Z}_2§ je regulárna práve vtedy, keď sú jej riadky nenulové a rôzne.",
        )
    }
    VlastnostKind.SINGULAR_RANK -> {
        val n = c.n
        Exercise(
            "la1-k3-vlastnost", "Najmenšia singulárna matica danej hodnosti", "Šablóna zo skúšky 19. 12. 2024 (variant Riemann), príklad 4B, nové čísla",
            "Singulární matice \$\\mathbf{A}\\in T^{n,n}$ má hodnost $n. Jaké jsou minimální rozměry matice \$\\mathbf{A}$? Čemu je rovno \$\\det\\mathbf{A}$?",
            parts = listOf(
                { _ -> Part("Najmenšie §n§ (matica §n\\times n§):".replace('§', '$'), Answer.Numbers(listOf("n"), null, listOf((n + 1).q()), "\$n=${n + 1}$, matica \$${n + 1}\\times ${n + 1}$",
                    diagnose = diagnosis(Field.R, listOf((n + 1).q()), listOf(listOf(n.q()) to "Matica §$n\\times $n§ s hodnosťou §$n§ má plnú hodnosť, je regulárna (Věta 3.35). Singulárna musí byť väčšia.")) {
                        "Hodnosť §$n§ chce aspoň §$n§ riadkov; singulárna §n\\times n§ matica má hodnosť menšiu ako §n§, teda §n>$n§."
                    }), hint = mm("Štvorcová matica s hodnosťou rovnou počtu riadkov je regulárna. O koľko musí byť singulárna väčšia?"), aim = 0) },
                { _ -> Part("§\\det\\mathbf{A}=§".replace('§', '$'), Answer.Numbers(listOf("\\det\\mathbf{A}"), null, listOf(Frac.ZERO), "\$\\det\\mathbf{A}=0$",
                    diagnose = { _ -> "Singulárna matica má determinant §0§, lebo regulárna je práve tá s nenulovým (Věta 5.24)." }),
                    hint = mm("Kedy je matica regulárna podľa determinantu?"), aim = 1) },
            ),
            postup = SingularRankPostup,
            solution = {
                val (size, det) = SingularRankPostup
                SingularRankPostup.solve {
                    size("Hodnosť §$n§ znamená §$n§ LN riadkov, preto §n\\geq $n§. Pri §n=$n§ by bola regulárna, lebo hodnosť by bola plná (Věta 3.35). Pri §n=${n + 1}§ taká matica existuje: diagonálna s §$n§ jednotkami a jednou nulou má §$n§ LN riadkov a nulový riadok. Najmenšie je teda §n=${n + 1}§.", "\\mathbf{A}=\\mathrm{diag}(1,\\dots,1,0)\\in T^{${n + 1},${n + 1}},\\ h(\\mathbf{A})=$n<${n + 1}")
                    det("Matica je singulárna, preto má nulový determinant, lebo nenulový majú práve regulárne matice (Věta 5.24).", "\\det\\mathbf{A}=0")
                }
            },
            hint = "Singulárna §n\\times n§ matica má hodnosť menšiu ako §n§; determinant singulárnej matice je §0§.",
        )
    }
    VlastnostKind.DIAG_ZEROS -> {
        val n = c.n; val max = n * n; val min = n * n - n
        Exercise(
            "la1-k3-vlastnost", "Nuly v diagonálnej matici", "Šablóna zo skúšky 7. 2. 2024 (variant Tarski), príklad 3B, nové čísla",
            "Kolik maximálně a minimálně nul může obsahovat diagonální matice z \$\\mathbb{R}^{$n,$n}$?",
            parts = listOf({ _ -> Part("Najviac a najmenej núl:", Answer.Numbers(listOf("\\max", "\\min"), null, listOf(max.q(), min.q()), "\$\\max=$n^2=$max$, \$\\min=$n^2-$n=$min$",
                diagnose = diagnosis(Field.R, listOf(max.q(), min.q()), listOf(
                    listOf(min.q(), min.q()) to "Diagonálna matica smie mať nuly aj na diagonále (Definice 3.20 hovorí len o prvkoch mimo nej), napríklad §\\Theta§. Najviac je §$n^2§.",
                    listOf(max.q(), 0.q()) to "Mimo diagonály musia byť nuly vždy: §i\\neq j\\Rightarrow a_{ij}=0§. Tých je §$n^2-$n§.",
                    listOf((max - 1).q(), min.q()) to "Aj nulová matica je diagonálna: podmienka §i\\neq j\\Rightarrow a_{ij}=0§ je splnená a diagonála smie byť nulová.",
                )) { "Mimo diagonály sú vždy nuly (§$n^2-$n§ prvkov); diagonála môže byť celá nenulová alebo celá nulová." }),
                hint = mm("Definice 3.20: diagonálna je štvorcová matica s §a_{ij}=0§ pre §i\\neq j§. Čo smie byť na diagonále?"), aim = 1) }),
            postup = DiagZerosPostup,
            solution = {
                val (def, count) = DiagZerosPostup
                DiagZerosPostup.solve {
                    def("Diagonálna matica má nuly mimo diagonály, lebo definícia chce §a_{ij}=0§ pre §i\\neq j§; na diagonálu nekladie podmienku (Definice 3.20).", "i\\neq j\\Rightarrow a_{ij}=0")
                    count("Mimo diagonály je §$n^2-$n§ prvkov, vždy nulových. Najviac núl má nulová matica, ktorá je tiež diagonálna; najmenej tá s nenulovou diagonálou, napríklad §\\mathbf{E}§.", "\\max=$n^2=$max,\\quad \\min=$n^2-$n=$min")
                }
            },
            hint = "Mimo diagonály musia byť nuly, na diagonále môže byť čokoľvek.",
        )
    }
    VlastnostKind.DET_VALUES -> {
        val f = Field.Zp(3)
        val ex = listOf(identity(2), Mat(listOf(listOf(Frac.of(2), Frac.ZERO), listOf(Frac.ZERO, Frac.ONE))))
        Exercise(
            "la1-k3-vlastnost", "Determinanty regulárnych matíc nad §\\mathbb{Z}_3§".replace('§', '$'), "Skúška 4. 1. 2024 (variant Abel), príklad 3C, 2 b",
            "Jakých hodnot může nabývat determinant regulární matice ze \$\\mathbb{Z}_3^{2,2}$? Napište pro každou hodnotu příklad takové matice.",
            parts = listOf(
                { _ -> Part("Ktoré hodnoty môže mať determinant regulárnej matice zo §\\mathbb{Z}_3^{2,2}§?".replace('§', '$'), Answer.Pick(listOf("\$0$", "\$1$", "\$2$"), 1..3, { it == setOf(1, 2) }) { picked ->
                    mm(when {
                        0 in picked -> "Nulu nie: matica s nulovým determinantom je singulárna (Věta 5.24)."
                        picked != setOf(1, 2) -> "Chýba hodnota: §\\mathrm{diag}(1,1)§ má determinant §1§ a §\\mathrm{diag}(2,1)§ determinant §2§, obe sú regulárne."
                        else -> "Správne: regulárna je práve matica s nenulovým determinantom (Věta 5.24) a každú nenulovú hodnotu má nejaká diagonálna matica."
                    })
                }, hint = mm("Regulárna matica má nenulový determinant (Věta 5.24). Nadobúda ich všetky?"), aim = 0) },
                { _ -> Part("Príklad matice pre každú hodnotu, riadok po riadku:", Answer.Vectors(cellLabels(2), 3, 2..2, group = 2, entry = "maticu",
                    check = ::judgeDetExamples, example = ex.map { it.entry() }),
                    hint = mm("Diagonálna matica má determinant súčin diagonály: §\\mathrm{diag}(d,1)§ má determinant §d§."), aim = 1) },
            ),
            postup = DetValuesPostup,
            solution = {
                val (which, examples) = DetValuesPostup
                DetValuesPostup.solve {
                    which("Regulárna je práve matica s nenulovým determinantom, lebo to hovorí Věta 5.24; v §\\mathbb{Z}_3§ sú nenulové §1§ a §2§.", "\\det\\mathbf{A}\\in\\{1,2\\}")
                    examples("Diagonálna matica má determinant súčin prvkov diagonály, lebo je trojuholníková (Věta 5.17).", ex.joinToString(",\\quad ") { "\\det${it.tex()}=${detOf(f, it).tex(true)}" })
                }
            },
            hint = "Regulárna znamená nenulový determinant; pre každú nenulovú hodnotu stačí diagonálna matica.",
        )
    }
    VlastnostKind.DET_SQUARE -> {
        val cc = c.c
        Exercise(
            "la1-k3-vlastnost", "Celočíselná matica s daným §\\det(\\mathbf{A}^2)§".replace('§', '$'), "Šablóna zo skúšky 4. 1. 2024 (variant Abel), príklad 3E, bonus 5 b, nové čísla",
            "Rozhodněte, zda existuje matice \$\\mathbf{A}\\in\\mathbb{C}^{n,n}$, která má všechny složky celočíselné a platí pro ni, že \$\\det(\\mathbf{A}^2)=$cc$. Buď takovou matici nalezněte, nebo odůvodněte, proč taková matice neexistuje.",
            parts = listOf({ _ -> Part("Existuje taká matica?", Answer.Choice(listOf("Existuje", "Neexistuje"), 1,
                mm("Neexistuje: §\\det(\\mathbf{A}^2)=(\\det\\mathbf{A})^2§ a §\\det\\mathbf{A}§ je celé číslo, ale §$cc§ nie je druhá mocnina celého čísla."),
                wrong = mapOf(0 to mm("§\\det(\\mathbf{A}^2)=(\\det\\mathbf{A})^2§ (Věta 5.25) a §\\det\\mathbf{A}§ je celé, lebo sčítance definície sú súčiny celých čísel. Druhá mocnina celého čísla §$cc§ nie je."))),
                hint = mm("Determinant súčinu je súčin determinantov. Aké číslo je determinant celočíselnej matice?"), aim = 1) }),
            postup = DetSquarePostup,
            solution = {
                val (prod, integer, end) = DetSquarePostup
                DetSquarePostup.solve {
                    prod("Determinant súčinu je súčin determinantov, preto §\\det(\\mathbf{A}^2)§ je druhá mocnina §\\det\\mathbf{A}§ (Věta 5.25).", "\\det(\\mathbf{A}^2)=\\det\\mathbf{A}\\cdot\\det\\mathbf{A}=(\\det\\mathbf{A})^2")
                    integer("§\\det\\mathbf{A}§ je celé číslo, lebo každý sčítanec definície je znamienko krát súčin celých prvkov matice (Definice 5.12).", "\\det\\mathbf{A}=\\sum_{\\pi\\in S_n}\\sgn(\\pi)\\,a_{1,\\pi(1)}\\cdots a_{n,\\pi(n)}\\in\\mathbb{Z}")
                    end("Druhé mocniny celých čísel sú §0,1,4,9,\\dots§, a §$cc§ medzi nimi nie je. Taká matica preto neexistuje.", "(\\det\\mathbf{A})^2=$cc\\ \\text{nemá celé riešenie}")
                }
            },
            hint = "§\\det(\\mathbf{A}^2)=(\\det\\mathbf{A})^2§ a determinant celočíselnej matice je celé číslo.",
        )
    }
}

/** A matrix of [rank] 1 or 2 without a zero entry, every number computed: rows c·v, or v, w and v + w. */
private fun exampleMatrix(f: Field, rank: Int): Mat {
    val v = f.vec(listOf(1, 2, 3))
    return if (rank == 1) Mat(listOf(v, f.scale(Frac.of(2), v), f.scale(Frac.of(3), v)))
    else { val w = f.vec(listOf(1, 1, 1)); Mat(listOf(v, w, f.plus(v, w))) }
}

val PrikladMaticePostup = postup(
    "Hodnosť cez riadky" to "Hodnosť je počet LN riadkov po GEM: pri hodnosti §r§ zvoľ §r§ LN riadkov.",
    "Riadky bez nuly" to "Ostatné riadky sú kombinácie zvolených; vyber také kombinácie, ktoré nemajú nulu.",
    "Overenie" to "GEM na hotovú maticu a kontrola, že žiadny prvok nie je nulový.",
)

private fun exampleSolution(f: Field, rank: Int, a: Mat): Solution {
    val (rows, fill, check) = PrikladMaticePostup
    val mod = if (f is Field.Zp) " Počítam modulo §${f.p}§." else ""
    return PrikladMaticePostup.solve {
        rows(if (rank == 1) "Hodnosť §1§ má matica, ktorej riadky sú násobky jedného nenulového riadku, lebo ten generuje obal riadkov (Definice 3.1). Zvolím riadok §${a.rows[0].tex()}§." else "Hodnosť §2§ chce dva LN riadky a tretí ich kombináciu, lebo hodnosť je dimenzia obalu riadkov (Definice 3.1). Zvolím §${a.rows[0].tex()}§ a §${a.rows[1].tex()}§.")
        fill(if (rank == 1) "Ďalšie riadky sú jeho násobky §2§ a §3§; žiadny prvok nevyjde nulový.$mod" else "Tretí riadok je súčet prvých dvoch a nemá nulu.", "\\mathbf{A}=${a.tex()}")
        check("GEM dá ${if (rank == 1) "jeden nenulový riadok" else "dva nenulové riadky"}, teda §h(\\mathbf{A})=$rank§, a matica nemá nulový prvok.", listOf(Formula(GemWalk.of(f.echelon(a)))))
    }
}

val ZoznamMaticPostup = postup(
    "Kedy je regulárna" to "Matica §2\\times 2§ je regulárna práve vtedy, keď má LN riadky, teda hodnosť §2§ (Věta 3.35).",
    "Vypíš" to "Nad §\\mathbb{Z}_2§: regulárna má oba riadky nenulové a rôzne; singulárna má nulový riadok alebo dva rovnaké.",
    "Počet" to "Spočítaj ich a over, že máš každú raz.",
)

private fun listSolution(regular: Boolean, right: List<List<Vec>>): Solution {
    val (when_, list, count) = ZoznamMaticPostup
    return ZoznamMaticPostup.solve {
        when_("Regulárna má hodnosť §2§, teda LN riadky (Věta 3.35). Nad §\\mathbb{Z}_2§ má nenulový riadok jediný nenulový násobok, sám seba, preto sú dva riadky LN práve vtedy, keď sú nenulové a rôzne.")
        list(if (regular) "Prvý riadok je jeden z troch nenulových, druhý jeden z dvoch ostatných nenulových." else "Singulárne sú tie s nulovým riadkom alebo s dvoma rovnakými riadkami.",
            right.joinToString(",\\ ") { Mat(it).tex() })
        count(if (regular) "Regulárnych je §3\\cdot 2=6§." else "Všetkých je §2^4=16§, regulárnych §6§, singulárnych teda §10§.", "${right.size}")
    }
}

val SingularRankPostup = postup(
    "Rozmery" to "Singulárna §n\\times n§ matica má hodnosť menšiu ako §n§ (Věta 3.35), a hodnosť §r§ chce aspoň §r§ riadkov.",
    "Determinant" to "Singulárna matica má determinant §0§ (Věta 5.24).",
)

val DiagZerosPostup = postup(
    "Definícia" to "Diagonálna matica: §a_{ij}=0§ pre §i\\neq j§; na diagonálu podmienka nie je (Definice 3.20).",
    "Spočítaj" to "Mimo diagonály je §n^2-n§ prvkov, vždy nulových; diagonála je celá nulová alebo celá nenulová.",
)

val DetValuesPostup = postup(
    "Ktoré hodnoty" to "Regulárna matica má nenulový determinant (Věta 5.24).",
    "Príklady" to "Pre každú nenulovú hodnotu §d§ stačí diagonálna matica s §d§ a §1§ na diagonále.",
)

val DetSquarePostup = postup(
    "Determinant mocniny" to "§\\det(\\mathbf{A}^2)=(\\det\\mathbf{A})^2§, lebo determinant súčinu je súčin determinantov (Věta 5.25).",
    "Celé číslo" to "Determinant celočíselnej matice je celé číslo: súčet súčinov jej prvkov so znamienkami.",
    "Záver" to "Ak číslo nie je druhou mocninou celého čísla, matica neexistuje; ak je, nájdi ju diagonálnu.",
)

/* ---- 3. maticová rovnica po inverzii (14. 1. 2026, Jarník a Kurzweil, 2) ----------------------------------------- */

/**
 * As 14. 1. 2026: A ∈ R^{3,3} with entries −2..3 and det ±1 (both papers: −1 and 1), so its inverse is integral, and
 * the other matrix with entries −1..3 as both papers. Both papers printed X right of the square matrix (Jarník AX + B = Θ,
 * Kurzweil BX − A = Θ) with a 2×3 addend, so the sizes do not fit; here the generator repairs it: XA ± B = Θ with
 * B ∈ R^{2,3}, or AX ± B = Θ with B ∈ R^{3,2}.
 */
internal class RovnicaCase(val a: Mat, val b: Mat, val left: Boolean, val plus: Boolean) {
    val inv get() = Field.R.inverse(a)!!
    /** X = ∓A⁻¹B or ∓BA⁻¹. */
    val x: Mat get() {
        val p = if (left) Field.R.times(inv, b) else Field.R.times(b, inv)
        return if (plus) Mat(p.rows.map { r -> r.map { -it } }) else p
    }
}

internal fun Random.rovnicaCase(): RovnicaCase {
    while (true) {
        val a = Field.R.mat(List(3) { List(3) { pick(-2, 3) } })
        val d = Field.R.detByDefinition(a)
        if (d != Frac.ONE && d != -Frac.ONE) continue
        if (a.rows.flatten().count { it.isZero } > 3) continue
        val left = nextBoolean()
        val b = Field.R.mat(if (left) List(3) { List(2) { pick(-1, 3) } } else List(2) { List(3) { pick(-1, 3) } })
        val c = RovnicaCase(a, b, left, nextBoolean())
        if (c.inv.rows.flatten().any { kotlin.math.abs(it.num) > 9 } || c.x.rows.flatten().any { kotlin.math.abs(it.num) > 20 }) continue
        return c
    }
}

val RovnicaPostup = postup(
    "Inverzia" to "§(\\mathbf{A}\\mid\\mathbf{E})\\sim(\\mathbf{E}\\mid\\mathbf{A}^{-1})§ (Postup 3.37).",
    "Osamostatni §\\mathbf{X}§" to "Člen s §\\mathbf{B}§ prenes na druhú stranu a vynásob §\\mathbf{A}^{-1}§ z tej strany, kde stojí §\\mathbf{A}§.",
    "Vynásob" to "Spočítaj súčin; rozmery musia sedieť: §\\mathbf{X}§ má toľko riadkov a stĺpcov ako §\\mathbf{B}§.",
)

fun k3RovnicaExercise(r: Random): Exercise = k3RovnicaExercise(r.rovnicaCase())

internal fun k3RovnicaExercise(c: RovnicaCase): Exercise {
    val f = Field.R
    val a = c.a; val b = c.b; val inv = c.inv; val x = c.x
    val eq = (if (c.left) "\\mathbf{A}\\mathbf{X}" else "\\mathbf{X}\\mathbf{A}") + (if (c.plus) "+" else "-") + "\\mathbf{B}=\\Theta"
    val bSpace = "\\mathbb{R}^{${b.m},${b.n}}"
    val text = "Máme matici \$\\mathbf{A}=${a.tex()}\\in\\mathbb{R}^{3,3}$. A) Spočítejte inverzní matici k \$\\mathbf{A}$. B) Spočítejte dále, čemu se rovná matice \$\\mathbf{X}$ nad \$\\mathbb{R}$ splňující \$$eq$, kde \$\\mathbf{B}=${b.tex()}\\in $bSpace$."
    val xFormula = (if (c.plus) "-" else "") + (if (c.left) "\\mathbf{A}^{-1}\\mathbf{B}" else "\\mathbf{B}\\mathbf{A}^{-1}")
    val flipped = Mat(x.rows.map { r -> r.map { -it } })
    return Exercise(
        "la1-k3-rovnica", "Maticová rovnica", "Šablóna zo skúšky 14. 1. 2026 (varianty Jarník a Kurzweil), príklad 2, nové čísla",
        text,
        parts = listOf(
            { _ -> Part("§\\mathbf{A}^{-1}§ (po riadkoch):".replace('§', '$'), Answer.Numbers(List(9) { "a'_{${it / 3 + 1}${it % 3 + 1}}" }, null, inv.rows.flatten(), "\$\\mathbf{A}^{-1}=${inv.tex()}$", fractions = true, diagnose = inverseDiagnosis(f, a, inv)),
                hint = mm("Vedľa §\\mathbf{A}§ napíš §\\mathbf{E}§ a uprav GEM, kým vľavo nie je §\\mathbf{E}§; vpravo je §\\mathbf{A}^{-1}§."), aim = 0) },
            { _ -> Part("§\\mathbf{X}=§ (po riadkoch, typ §${x.m}\\times ${x.n}§):".replace('§', '$'), Answer.Numbers(List(x.m * x.n) { "x_{${it / x.n + 1}${it % x.n + 1}}" }, null, x.rows.flatten(), "\$\\mathbf{X}=$xFormula=${x.tex()}$", fractions = true,
                diagnose = diagnosis(f, x.rows.flatten(), listOf(
                    flipped.rows.flatten() to "Znamienko: §\\mathbf{B}§ ${if (c.plus) "sa prenáša s mínusom" else "sa prenáša s plusom"}, §\\mathbf{X}=$xFormula§.",
                )) { "Vynásob §\\mathbf{A}^{-1}§ ${if (c.left) "zľava" else "sprava"}, lebo §\\mathbf{A}§ stojí ${if (c.left) "naľavo" else "napravo"} od §\\mathbf{X}§: §\\mathbf{X}=$xFormula§." }),
                hint = mm("Prenes §\\mathbf{B}§ na pravú stranu a vynásob §\\mathbf{A}^{-1}§ z tej strany, kde stojí §\\mathbf{A}§."), aim = 1) },
        ),
        postup = RovnicaPostup,
        solution = {
            val (inverse, isolate, mult) = RovnicaPostup
            val j = f.jordan(beside(a, identity(3)), 3)
            RovnicaPostup.solve {
                inverse("Vedľa §\\mathbf{A}§ napíšem §\\mathbf{E}§ a upravím, kým vľavo nie je §\\mathbf{E}§; vpravo je potom inverzia (Postup 3.37).", jordanLines(j) + Formula("\\mathbf{A}^{-1}=${inv.tex()}"))
                isolate(if (c.left) "§\\mathbf{A}§ stojí naľavo od §\\mathbf{X}§, preto násobím §\\mathbf{A}^{-1}§ zľava; násobenie matíc nie je komutatívne."
                    else "§\\mathbf{A}§ stojí napravo od §\\mathbf{X}§, preto násobím §\\mathbf{A}^{-1}§ sprava; násobenie matíc nie je komutatívne.",
                    (if (c.left) "\\mathbf{A}\\mathbf{X}=" else "\\mathbf{X}\\mathbf{A}=") + (if (c.plus) "-" else "") + "\\mathbf{B}\\ \\Rightarrow\\ \\mathbf{X}=$xFormula")
                mult("Súčin spočítam po prvkoch: riadok ľavej matice krát stĺpec pravej.", "\\mathbf{X}=$xFormula=${x.tex()}")
            }
        },
        hint = "Najprv §\\mathbf{A}^{-1}§; potom §\\mathbf{X}§ z rovnice vynásobením §\\mathbf{A}^{-1}§ z tej strany, kde stojí §\\mathbf{A}§.",
    )
}

/* ---- 4. matica z obrazov štyroch vektorov (2. 2. 2026, Bolzano, 1B a 1D) ----------------------------------------- */

/**
 * As 2. 2. 2026: three LN vectors x_i with entries −1..2 (the paper's det is −2), sent to λ_i·x_i with one λ_i = 0 and
 * the other two nonzero and distinct (paper: 2, −2, 0), and a fourth vector, a combination of all three with
 * coefficients ±½ or ±1 (paper: ½, ½, −½), sent to its image under the same A. A = Y·X⁻¹ is integral (paper:
 * (2,0,4; 5,−3,7; 1,−1,1)), so it is unique and of rank 2.
 */
internal class ObrazyCase(val xs: List<Vec>, val lambdas: List<Int>, val x4: Vec) {
    val f = Field.R
    /** X with the x_i as columns. */
    val x: Mat get() = Mat(List(3) { i -> List(3) { j -> xs[j][i] } })
    val y: Mat get() = Mat(List(3) { i -> List(3) { j -> xs[j][i] * Frac.of(lambdas[j]) } })
    val a: Mat get() = f.times(y, f.inverse(x)!!)
    val y4: Vec get() = f.mulVec(a, x4)
    val rank get() = lambdas.count { it != 0 }
}

internal fun Random.obrazyCase(): ObrazyCase {
    val half = Frac.of(1) / Frac.of(2)
    while (true) {
        val xs = List(3) { List(3) { Frac.of(pick(-1, 2)) } }
        val xm = Mat(List(3) { i -> List(3) { j -> xs[j][i] } })
        val d = Field.R.detByDefinition(xm)
        if (d.isZero || d.den != 1L || kotlin.math.abs(d.num) > 2) continue
        val nz = listOf(-2, -1, 1, 2, 3).shuffled(this).take(2)
        val lambdas = (nz + 0).shuffled(this)
        val coef = List(3) { listOf(half, -half, Frac.ONE, -Frac.ONE).random(this) }
        val x4 = List(3) { i -> (0 until 3).fold(Frac.ZERO) { s, j -> s + coef[j] * xs[j][i] } }
        if (x4.any { it.den != 1L || kotlin.math.abs(it.num) > 2 } || x4.all { it.isZero }) continue
        val c = ObrazyCase(xs, lambdas, x4)
        if (c.a.rows.flatten().any { it.den != 1L || kotlin.math.abs(it.num) > 9 }) continue
        return c
    }
}

val ObrazyPostup = postup(
    "Rovnica pre A" to "Zapíš obrazy po stĺpcoch: §\\mathbf{A}\\mathbf{X}=\\mathbf{Y}§, kde §\\mathbf{X}§ má v stĺpcoch tri LN vektory a §\\mathbf{Y}§ ich obrazy.",
    "Jednoznačnosť" to "Ak sú tri vektory LN, je §\\mathbf{X}§ regulárna a §\\mathbf{A}=\\mathbf{Y}\\mathbf{X}^{-1}§ je jediná; štvrtý obraz len over.",
    "Výpočet" to "§\\mathbf{X}^{-1}§ cez §(\\mathbf{X}\\mid\\mathbf{E})\\sim(\\mathbf{E}\\mid\\mathbf{X}^{-1})§ (Postup 3.37) a súčin §\\mathbf{Y}\\mathbf{X}^{-1}§.",
    "Hodnosť" to "GEM na §\\mathbf{A}§; nulový obraz nenulového vektora hovorí, že hodnosť je menšia ako §3§.",
)

private fun colTex(v: Vec) = v.tex() + "^T"

fun k3ObrazyExercise(r: Random): Exercise = k3ObrazyExercise(r.obrazyCase())

internal fun k3ObrazyExercise(c: ObrazyCase): Exercise {
    val f = Field.R
    val a = c.a; val x = c.x; val y = c.y
    val conds = (c.xs.indices.map { colTex(c.xs[it]) to colTex(y.rows.indices.map { i -> y[i, it] }) } + (colTex(c.x4) to colTex(c.y4)))
        .joinToString(", ") { (u, v) -> "\$\\mathbf{A}$u=$v$" }.let { val k = it.lastIndexOf(", "); it.substring(0, k) + " a " + it.substring(k + 2) }
    val text = "Mějme matici \$\\mathbf{A}\\in\\mathbb{C}^{3,3}$, která splňuje $conds. Určete matici \$\\mathbf{A}$. Je určena jednoznačně? Jakou má matice \$\\mathbf{A}$ hodnost?"
    return Exercise(
        "la1-k3-obrazy", "Matica z obrazov vektorov", "Šablóna zo skúšky 2. 2. 2026 (variant Bolzano), príklad 1B (6 b) a 1D (2 b), nové čísla",
        text,
        parts = listOf(
            { _ -> Part("§\\mathbf{A}§ (po riadkoch):".replace('§', '$'), Answer.Numbers(List(9) { "a_{${it / 3 + 1}${it % 3 + 1}}" }, null, a.rows.flatten(), "\$\\mathbf{A}=${a.tex()}$", fractions = true,
                diagnose = diagnosis(f, a.rows.flatten(), listOf(
                    f.times(f.inverse(x)!!, y).rows.flatten() to "Poradie: §\\mathbf{A}\\mathbf{X}=\\mathbf{Y}§ dáva §\\mathbf{A}=\\mathbf{Y}\\mathbf{X}^{-1}§, nie §\\mathbf{X}^{-1}\\mathbf{Y}§.",
                    y.transpose().rows.flatten() to "Obrazy patria do stĺpcov, nie do riadkov: §\\mathbf{A}\\mathbf{x}§ je kombinácia stĺpcov §\\mathbf{A}§.",
                )) { "Over: §\\mathbf{A}§ musí poslať každý z vektorov na jeho obraz; stĺpce §\\mathbf{Y}\\mathbf{X}^{-1}§ sú obrazy §\\mathbf{e}_1,\\mathbf{e}_2,\\mathbf{e}_3§." }),
                hint = m("Daj tri LN vektory do stĺpcov §\\mathbf{X}§ a ich obrazy do stĺpcov §\\mathbf{Y}§; potom §\\mathbf{A}=\\mathbf{Y}\\mathbf{X}^{-1}§."), aim = 2) },
            { _ -> Part("Je §\\mathbf{A}§ určená jednoznačne?".replace('§', '$'), Answer.Choice(listOf("Áno", "Nie"), 0,
                m("Áno: prvé tri vektory sú LN, teda §\\mathbf{X}§ je regulárna a §\\mathbf{A}=\\mathbf{Y}\\mathbf{X}^{-1}§ je jediná; štvrtá podmienka s ňou súhlasí."),
                wrong = mapOf(1 to m("Tri LN vektory tvoria bázu §\\mathbb{C}^3§ a obrazy bázy určujú maticu úplne. Štvrtý vektor je ich kombinácia a jeho obraz sedí."))),
                hint = m("Sú tri z vektorov LN? Obrazy bázy určujú maticu."), aim = 1) },
            { _ -> Part("§h(\\mathbf{A})=§".replace('§', '$'), Answer.Numbers(listOf("h(\\mathbf{A})"), null, listOf(Frac.of(c.rank)), "\$h(\\mathbf{A})=${c.rank}$",
                diagnose = diagnosis(f, listOf(Frac.of(c.rank)), listOf(listOf(Frac.of(3)) to "§\\mathbf{A}§ posiela nenulový vektor na §\\theta§, takže nie je regulárna a hodnosť je menšia ako §3§.")) {
                    "GEM na §\\mathbf{A}§ dá §${c.rank}§ nenulové riadky."
                }), hint = m("Posiela §\\mathbf{A}§ nejaký nenulový vektor na §\\theta§?"), aim = 3) },
        ),
        postup = ObrazyPostup,
        solution = {
            val (eq, unique, calc, rank) = ObrazyPostup
            val j = f.jordan(beside(x, identity(3)), 3)
            ObrazyPostup.solve {
                eq("Prvé tri podmienky zapíšem naraz po stĺpcoch, lebo §\\mathbf{A}\\mathbf{X}§ má v stĺpcoch obrazy stĺpcov §\\mathbf{X}§.", "\\mathbf{A}${x.tex()}=${y.tex()}")
                unique("§\\det\\mathbf{X}=${f.detByDefinition(x).tex(true)}\\neq 0§, preto je §\\mathbf{X}§ regulárna (Věta 5.24) a §\\mathbf{A}=\\mathbf{Y}\\mathbf{X}^{-1}§ je jediná. Štvrtý vektor je kombináciou prvých troch a jeho obraz sedí.", "\\mathbf{A}${colTex(c.x4)}=${colTex(c.y4)}")
                calc("Inverziu spočítam GEM, lebo §(\\mathbf{X}\\mid\\mathbf{E})\\sim(\\mathbf{E}\\mid\\mathbf{X}^{-1})§ (Postup 3.37).", jordanLines(j) + Formula("\\mathbf{A}=\\mathbf{Y}\\mathbf{X}^{-1}=${y.tex()}${f.inverse(x)!!.tex()}=${a.tex()}"))
                rank("GEM na §\\mathbf{A}§ nechá §${c.rank}§ nenulové riadky; menej ako §3§, lebo §\\mathbf{A}§ posiela nenulový vektor na §\\theta§.", listOf(Formula(GemWalk.of(f.echelon(a)))))
            }
        },
        hint = "Obrazy troch LN vektorov určujú maticu: §\\mathbf{A}=\\mathbf{Y}\\mathbf{X}^{-1}§.",
    )
}

internal val K3ExamGenerators: Map<String, (Random) -> Exercise> = mapOf(
    "la1-k3-tvrdenie" to ::k3TvrdenieExercise,
    "la1-k3-vlastnost" to ::k3VlastnostExercise,
    "la1-k3-rovnica" to ::k3RovnicaExercise,
    "la1-k3-obrazy" to ::k3ObrazyExercise,
)

internal val K3ExamTemplates = listOf(
    TemplateInfo("la1-k3-tvrdenie", "Pravdivosť tvrdenia o súčine matíc", "Regulárny či singulárny súčin: dôkaz alebo protipríklad; skúška, 4 b"),
    TemplateInfo("la1-k3-vlastnost", "Matica s danou vlastnosťou", "Hodnosť bez nuly, všetky regulárne či singulárne nad §\\mathbb{Z}_2§, nuly diagonálnej matice, hodnoty determinantu; skúška"),
    TemplateInfo("la1-k3-rovnica", "Maticová rovnica", "Inverzia a §\\mathbf{X}§ z §\\mathbf{X}\\mathbf{A}+\\mathbf{B}=\\Theta§ a podobných; skúška"),
    TemplateInfo("la1-k3-obrazy", "Matica z obrazov vektorov", "§\\mathbf{A}§ z obrazov štyroch vektorov, jednoznačnosť a hodnosť; skúška"),
)
