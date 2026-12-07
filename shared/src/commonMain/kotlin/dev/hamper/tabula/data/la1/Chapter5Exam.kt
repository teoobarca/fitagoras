package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*

/*
 * The determinant proofs the exam asked outside the theorems of kapitola 5: a doubled first row from the definition
 * (4. 1. 2024, Abel 3D) and why the matrices of positive determinant form a group (6. 1. 2025 Dirichlet 3E,
 * 17. 12. 2025 Frobenius 3F).
 */

internal val k5pDvojnasobok = Proof(
    "la1-k5-p-dvojnasobok",
    "Dvojnásobný prvý riadok a determinant",
    "Skúška 4. 1. 2024 (variant Abel), príklad 3D, 6 b",
    wording(
        listOf(p("""Mějme matice §\mathbf{A}, \mathbf{B} \in \mathbb{R}^{n,n}§ takové, že první řádek matice §\mathbf{B}§ je roven dvojnásobku prvního řádku matice §\mathbf{A}§ a kromě prvního řádku jsou odpovídající prvky obou matic stejné.""")),
        listOf(p("""V jakém vztahu jsou determinanty daných matic? Své tvrzení dokažte pomocí definice determinantu.""")),
        core = """\det\mathbf{B}=2\det\mathbf{A}""",
    ),
    null,
    m("""Myšlienka: v každom sčítanci definície je z prvého riadku práve jeden prvok. Tvrdím §\det\mathbf{B}=2\det\mathbf{A}§. Podľa zadania §b_{1,j}=2a_{1,j}§ a §b_{i,j}=a_{i,j}§ pre §i\geq 2§."""),
    listOf(
        r("Rozpíš §\\det\\mathbf{B}§.", 0,
            c("""§\det\mathbf{B}=\sum_{\pi\in S_n}\sgn(\pi)\,b_{1,\pi(1)}b_{2,\pi(2)}\cdots b_{n,\pi(n)}§, lebo tak je determinant definovaný (Definice 5.12)."""),
            c("""Rozvoj §\det\mathbf{B}§ podľa prvého riadku.""", """Rozvoj podľa riadku je iná veta. Zadanie chce dôkaz z definície determinantu, teda zo sumy cez permutácie."""),
            c("""§\det\mathbf{B}=b_{1,1}b_{2,2}\cdots b_{n,n}§""", """To je len sčítanec identickej permutácie. Definícia sčíta cez všetky §\pi\in S_n§ so znamienkami.""")),
        r("Dosaď prvky §\\mathbf{B}§ do sčítanca permutácie §\\pi§.", 2,
            c("""§\sgn(\pi)\,2a_{1,\pi(1)}\,2a_{2,\pi(2)}\cdots 2a_{n,\pi(n)}§""", """Dvojnásobný je len prvý riadok. Ostatné prvky §\mathbf{B}§ sú rovnaké ako v §\mathbf{A}§."""),
            c("""Sčítanec obsahuje dva prvky prvého riadku, preto vyjde §4a_{1,\pi(1)}\cdots§.""", """Riadok §k§ dáva prvok zo stĺpca §\pi(k)§: z každého riadku je v súčine práve jeden prvok, aj z prvého."""),
            c("""Z prvého riadku je v sčítanci práve jeden prvok §b_{1,\pi(1)}=2a_{1,\pi(1)}§, ostatné sa nezmenia, preto sčítanec je §2\sgn(\pi)\,a_{1,\pi(1)}a_{2,\pi(2)}\cdots a_{n,\pi(n)}§.""")),
        r("Sčítaj.", 1,
            c("""§\det\mathbf{B}=\det\mathbf{A}+2§""", """Dvojka nie je pričítaná, ale je činiteľom v každom sčítanci."""),
            c("""Každý sčítanec má činiteľ §2§, preto ho vytknem pred sumu (distributivita): §\det\mathbf{B}=2\sum_{\pi\in S_n}\sgn(\pi)\,a_{1,\pi(1)}\cdots a_{n,\pi(n)}=2\det\mathbf{A}§."""),
            c("""§\det\mathbf{B}=2^n\det\mathbf{A}§""", """§2^n§ by vyšlo, keby sa zdvojnásobila celá matica. Tu je v každom sčítanci len jeden zdvojnásobený prvok.""")),
    ),
    m("""§\det\mathbf{B}=2\det\mathbf{A}§."""),
    listOf("Tvrdenie §\\det\\mathbf{B}=2\\det\\mathbf{A}§", "Definícia determinantu pre §\\mathbf{B}§", "Z prvého riadku práve jeden prvok v každom sčítanci", "Vytknutie §2§ a záver"),
    goals = listOf("""Definícia""", """Sčítanec""", """Vytknutie"""),
    minutes = 6,
)

internal val k5pGrupa = Proof(
    "la1-k5-p-grupa",
    "Matice s kladným determinantom tvoria grupu",
    "Skúšky 6. 1. 2025 (variant Dirichlet), príklad 3E, 4 b, a 17. 12. 2025 (variant Frobenius), príklad 3F, 6 b; obe bonus",
    wording(
        listOf(),
        listOf(p("""Zdůvodněte, proč množina §M_n = \{\mathbf{A} \in \mathbb{R}^{n,n} \mid \det \mathbf{A} > 0\}§ spolu s operací §\cdot§ (maticové násobení) je grupou.""")),
        core = """(M_n,\cdot)\text{ je grupa}""",
    ),
    null,
    m("""Myšlienka: overím body definície grupy (Definice 1.2) a determinanty počítam vetami o determinante súčinu a inverzie. Nech §\mathbf{A},\mathbf{B}\in M_n§."""),
    listOf(
        r("Je §\\cdot§ operácia na §M_n§, teda §\\mathbf{A}\\mathbf{B}\\in M_n§?", 2,
            c("""Áno, lebo §\det(\mathbf{A}\mathbf{B})=\det\mathbf{A}+\det\mathbf{B}>0§.""", """Determinant súčinu je súčin determinantov (Věta 5.25), nie súčet."""),
            c("""Áno, lebo §\mathbf{A}\mathbf{B}=\mathbf{B}\mathbf{A}§.""", """Komutativita neplatí a nie je potrebná. Treba, aby súčin ležal v §M_n§."""),
            c("""Áno: §\mathbf{A}\mathbf{B}\in\mathbb{R}^{n,n}§ a §\det(\mathbf{A}\mathbf{B})=\det\mathbf{A}\cdot\det\mathbf{B}>0§, lebo determinant súčinu je súčin determinantov (Věta 5.25).""")),
        r("Asociativita.", 0,
            c("""Násobenie matíc je asociatívne pre všetky matice z §\mathbb{R}^{n,n}§, teda aj pre matice z §M_n§."""),
            c("""Treba ju overiť zvlášť, lebo §M_n§ je menšia množina.""", """Rovnosť §\mathbf{A}(\mathbf{B}\mathbf{C})=(\mathbf{A}\mathbf{B})\mathbf{C}§ platí pre všetky štvorcové matice, teda aj pre prvky podmnožiny."""),
            c("""Asociativita plynie z §\det(\mathbf{A}\mathbf{B})=\det\mathbf{A}\det\mathbf{B}§.""", """Rovnosť determinantov nedáva rovnosť matíc. Asociativita je vlastnosť maticového násobenia.""")),
        r("Neutrálny prvok.", 1,
            c("""Nulová matica §\Theta§.""", """§\Theta\mathbf{A}=\Theta\neq\mathbf{A}§ a §\det\Theta=0§, takže v §M_n§ ani nie je."""),
            c("""§\mathbf{E}\in M_n§, lebo §\det\mathbf{E}=1>0§ (Věta 5.17: súčin diagonály), a §\mathbf{A}\mathbf{E}=\mathbf{E}\mathbf{A}=\mathbf{A}§."""),
            c("""§\mathbf{E}§, bez ďalšieho overenia.""", """Neutrálny prvok musí ležať v §M_n§: treba aj §\det\mathbf{E}=1>0§.""")),
        r("Inverzný prvok k §\\mathbf{A}§.", 0,
            c("""§\det\mathbf{A}>0§, teda §\det\mathbf{A}\neq 0§, preto je §\mathbf{A}§ regulárna (Věta 5.24) a §\mathbf{A}^{-1}§ existuje. Navyše §\det\mathbf{A}^{-1}=\frac{1}{\det\mathbf{A}}>0§, preto §\mathbf{A}^{-1}\in M_n§ (Důsledek 5.27)."""),
            c("""§\mathbf{A}^{-1}§ existuje, lebo §\det\mathbf{A}\neq 0§; tým je to hotové.""", """Inverzný prvok musí ležať v §M_n§: treba ešte §\det\mathbf{A}^{-1}=\frac{1}{\det\mathbf{A}}>0§."""),
            c("""Inverzný prvok je §-\mathbf{A}§.""", """§\mathbf{A}\cdot(-\mathbf{A})=-\mathbf{A}^2§, a to je §\mathbf{E}§ len pre niektoré §\mathbf{A}§ (napríklad otočenie o pravý uhol). Inverzný prvok je vždy §\mathbf{A}^{-1}§; treba ukázať, že leží v §M_n§.""")),
    ),
    m("""Všetky body definície platia, §(M_n,\cdot)§ je grupa (Definice 1.2)."""),
    listOf("Uzavretosť: §\\det(\\mathbf{A}\\mathbf{B})=\\det\\mathbf{A}\\det\\mathbf{B}>0§ (Věta 5.25)", "Asociativita maticového násobenia", "Neutrálny prvok §\\mathbf{E}§ s §\\det\\mathbf{E}=1>0§", "Inverzia existuje (Věta 5.24) a leží v §M_n§ (Důsledek 5.27)"),
    goals = listOf("""Operácia na §M_n§""", """Asociativita""", """Neutrálny prvok""", """Inverzné prvky"""),
    minutes = 6,
    warn = m("""Komutatívna nie je: pre §n\geq 2§ existujú §\mathbf{A},\mathbf{B}\in M_n§ s §\mathbf{A}\mathbf{B}\neq\mathbf{B}\mathbf{A}§. Grupou nie je ani §\{\mathbf{A}\mid\det\mathbf{A}<0\}§: súčin dvoch takých má kladný determinant."""),
)

internal val K5ExamProofs = listOf(k5pDvojnasobok, k5pGrupa)
