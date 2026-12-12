package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*

/*
 * Kapitola 6 from Definice 6.25 (chap-07.woo, "Podobné matice" and "Diagonalizace matice"): similarity and
 * diagonalisability. Kleprlík lectured similarity and Věta 6.29 on 8. 12., Krásenský the whole part on 11. 12.
 * (data/Courses.kt has what each said and when); the statements are the textbook's, the lecturers' remarks are in the
 * notes. The proofs the papers ask are line by line: the determinant (4 papers), the spectrum, ν_a and ν_g of
 * similar matrices (2 each), LN eigenvectors of different eigenvalues (3), transitivity through H, A² and B², Aᵀ and Bᵀ,
 * A² = E. Left out as rare: the basis from ν_g without diagonalisability (6. 1. 2025, bonus), the eigenvectors of Aᵀ
 * (27. 1. 2025, bonus), similar matrices over Z_7 (4. 1. 2024), a square root of a matrix (31. 1. 2024, bonus).
 */

/* ---- definitions ----------------------------------------------------------------------------------------------- */

internal val k6Poznamka626 = Quote("Skriptá, Poznámka 6.26", listOf(
    p("""Možná si říkáte, jak si mám zapamatovat, kam v Definici 6.25 patří inverze a v jakém pořadí mám psát matice §\mathbf{A}§ a §\mathbf{B}§. Je to jedno, vždy dostaneme přímočaře ekvivalentní výrok."""),
    p("""Existence regulární matice §\mathbf{P}§ splňující vztah §\mathbf{A} = \mathbf{P}^{-1} \cdot \mathbf{B} \cdot \mathbf{P}§ je ekvivalentní existenci regulární matice §\mathbf{Q}§ takové, že"""),
    b("""\mathbf{A} = \mathbf{Q} \cdot \mathbf{B} \cdot \mathbf{Q}^{-1},"""),
    p("""stačí položit §\mathbf{Q}=\mathbf{P}^{-1}§. Tuto rovnost lze také přepsat do tvaru §\mathbf{B} = \mathbf{Q}^{-1} \cdot \mathbf{A} \cdot \mathbf{Q}§ a původní vztah z definice zase odpovídá §\mathbf{B} = \mathbf{P} \cdot \mathbf{A} \cdot \mathbf{P}^{-1}§."""),
))

internal val k6Podobnost = Concept(
    id = "la1-k6-podobnost", name = "Podobnosť matíc", src = "Skriptá, Definice 6.25",
    czech = listOf(
        p("""Matice §\mathbf{A},\mathbf{B}\in \mathbb{C}^{n,n}§ nazveme **podobné**, právě když existuje regulární matice §\mathbf{P}\in \mathbb{C}^{n,n}§ taková, že platí"""),
        b("""\mathbf{A} = \mathbf{P}^{-1} \cdot \mathbf{B} \cdot \mathbf{P}."""),
    ),
    why = listOf(
        w("""§\mathbf{A},\mathbf{B}\in \mathbb{C}^{n,n}§""", """Obe štvorcové, rovnakého rozmeru a nad §\mathbb{C}§. Inak súčin §\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ nemá zmysel."""),
        w("""existuje regulární matice §\mathbf{P}§""", """Regulárna, inak §\mathbf{P}^{-1}§ neexistuje. Bez regulárnosti by vzťah §\mathbf{P}\mathbf{A}=\mathbf{B}\mathbf{P}§ splnila §\mathbf{P}=\Theta§ pre ľubovoľné dve matice."""),
        w("""§\mathbf{A} = \mathbf{P}^{-1} \cdot \mathbf{B} \cdot \mathbf{P}§""", """Kde je inverzia a ktorá matica je v strede, je jedno: §\mathbf{A}=\mathbf{Q}\mathbf{B}\mathbf{Q}^{-1}§ s §\mathbf{Q}=\mathbf{P}^{-1}§ je to isté (Poznámka 6.26), aj §\mathbf{B}=\mathbf{S}\mathbf{A}\mathbf{S}^{-1}§ či §\mathbf{P}\mathbf{B}=\mathbf{A}\mathbf{P}§ s regulárnou §\mathbf{P}§. Krásenský: „když tam kterýkoliv z nich napíšete, tak budeme spokojeni“; Kleprlík: „Nelámte si fakt hlavu tím, kterou matici dáte kam.“ Bez inverzie sa overuje ako §\mathbf{P}\mathbf{A}=\mathbf{B}\mathbf{P}§."""),
    ),
    judge = listOf(
        j("""§\begin{pmatrix}1&0\\0&2\end{pmatrix}§ a §\begin{pmatrix}2&0\\0&1\end{pmatrix}§ z §\mathbb{C}^{2,2}§ sú podobné""", true, """Pre §\mathbf{P}=\begin{pmatrix}0&1\\1&0\end{pmatrix}=\mathbf{P}^{-1}§ je §\mathbf{P}^{-1}\begin{pmatrix}2&0\\0&1\end{pmatrix}\mathbf{P}=\begin{pmatrix}1&0\\0&2\end{pmatrix}§.""", """Sú: matica §\mathbf{P}§, ktorá vymení súradnice, prehodí čísla na diagonále."""),
        j("""§\mathbf{E}§ a §\begin{pmatrix}1&1\\0&1\end{pmatrix}§ z §\mathbb{C}^{2,2}§ sú podobné""", false, """Pre každú regulárnu §\mathbf{P}§ je §\mathbf{P}^{-1}\mathbf{E}\mathbf{P}=\mathbf{E}§, takže §\mathbf{E}§ je podobná len sama sebe.""", """Nie sú: §\mathbf{P}^{-1}\mathbf{E}\mathbf{P}=\mathbf{E}§ pre každú §\mathbf{P}§, iná matica podobná §\mathbf{E}§ nie je."""),
        j("""§\begin{pmatrix}-2&0\\2&1\end{pmatrix}§ a §\begin{pmatrix}3&-1\\4&-2\end{pmatrix}§ z §\mathbb{C}^{2,2}§ sú podobné, lebo obe majú determinant §-2§""", false, """Spektrá sú §\{-2,1\}§ a §\{-1,2\}§, a podobné matice majú rovnaké spektrum (Věta 6.29). Rovnaký determinant je len nutná podmienka (Věta 6.28). Skúška 19. 1. 2026.""", """Nie sú: líšia sa spektrá. Rovnaký determinant podobnosť nezaručí."""),
        j("""Ak §\mathbf{P}\mathbf{A}=\mathbf{B}\mathbf{P}§ pre nejakú maticu §\mathbf{P}\in\mathbb{C}^{n,n}§, sú §\mathbf{A}§ a §\mathbf{B}§ podobné""", false, """S §\mathbf{P}=\Theta§ to platí pre ľubovoľné dve matice. Definícia chce regulárnu §\mathbf{P}§.""", """Nie: §\mathbf{P}§ musí byť regulárna, inak to splní aj nulová matica."""),
        j("""Ak §\mathbf{P}\mathbf{A}=\mathbf{B}\mathbf{P}§ pre regulárnu §\mathbf{P}§ a §\mathbf{x}§ je vlastný vektor §\mathbf{A}§ k §\lambda§, je §\mathbf{P}\mathbf{x}§ vlastný vektor §\mathbf{B}§ k §\lambda§""", true, """§\mathbf{B}(\mathbf{P}\mathbf{x})=\mathbf{P}\mathbf{A}\mathbf{x}=\lambda\mathbf{P}\mathbf{x}§ a §\mathbf{P}\mathbf{x}\neq\theta§, lebo §\mathbf{P}§ je regulárna a §\mathbf{x}\neq\theta§. Skúška 14. 1. 2026, bonus.""", """Je: §\mathbf{B}\mathbf{P}\mathbf{x}=\mathbf{P}\mathbf{A}\mathbf{x}=\lambda\mathbf{P}\mathbf{x}§ a regulárna §\mathbf{P}§ nenulový vektor nevynuluje."""),
    ),
    units = listOf("§\\mathbf{A},\\mathbf{B}\\in\\mathbb{C}^{n,n}§", "Existuje regulárna §\\mathbf{P}\\in\\mathbb{C}^{n,n}§", "§\\mathbf{A}=\\mathbf{P}^{-1}\\mathbf{B}\\mathbf{P}§ (platí aj ekvivalentný tvar, napríklad §\\mathbf{A}=\\mathbf{P}\\mathbf{B}\\mathbf{P}^{-1}§)"),
    trap = Trap(
        "Matice z §\\mathbb{C}^{n,n}§ jsou podobné, když mají stejné spektrum.",
        "To je len nutná podmienka (Věta 6.29): §\\begin{pmatrix}2&1\\\\0&2\\end{pmatrix}§ a §2\\mathbf{E}§ majú obe spektrum §\\{2\\}§ a podobné nie sú. Definícia hovorí o regulárnej §\\mathbf{P}§ s §\\mathbf{A}=\\mathbf{P}^{-1}\\mathbf{B}\\mathbf{P}§.",
        "Definice 6.25, Věta 6.29",
    ),
    ask = "Napište definici podobnosti matic.",
    question = "Sú podobné?",
    short = "podobnosti matíc",
    remarks = listOf(k6Poznamka626),
)

internal val k6Poznamka640 = Quote("Skriptá, Poznámka 6.40", listOf(
    p("""Ze vztahu §\mathbf{D}=\mathbf{P}^{-1}\mathbf{A} \mathbf{P}§ plyne §\mathbf{A}=\mathbf{P}\mathbf{D} \mathbf{P}^{-1}§. Proto"""),
    b("""\mathbf{A}^2=\mathbf{A} \cdot \mathbf{A}=\mathbf{P}\mathbf{D} \mathbf{P}^{-1} \cdot \mathbf{P}\mathbf{D} \mathbf{P}^{-1} =\mathbf{P}\mathbf{D}^2 \mathbf{P}^{-1}."""),
    p("""Indukcí bychom obdobně dostali, že pro každé §k\in \mathbb{N}§ platí"""),
    b("""\mathbf{A}^k =\mathbf{P}\mathbf{D}^k \mathbf{P}^{-1}."""),
    p("""Jak jsme si pomohli? Lehce lze nahlédnout, že mocnina diagonální matice se spočítá lehce"""),
    b("""\mathbf{D}^k=\begin{pmatrix}\lambda_1 & 0 & \dots &0\\0&\lambda_2& \ddots &\vdots\\\vdots&\ddots &\ddots &0\\0&\cdots &0 &\lambda_n\end{pmatrix}^k=\begin{pmatrix}\lambda_1^k & 0 & \dots &0\\0&\lambda_2^k& \ddots &\vdots\\\vdots&\ddots &\ddots &0\\0&\cdots &0 &\lambda_n^k\end{pmatrix}\,."""),
))

internal val k6Poznamka641 = Quote("Skriptá, Poznámka 6.41", listOf(
    p("""Mějme matici §\mathbf{A} \in \mathbb{C}^{n,n}§ s vlastními čísly §\lambda_1,\ldots,\lambda_k§ (kde §k \in \hat{n}§) s násobnostmi §\ell_j = \nu_a(\lambda_j) = \nu_g(\lambda_j)§ pro každé §j\in\hat{k}§. Ke každému vlastnímu číslu §\lambda_j§ přísluší LN soubor vlastních vektorů, ten označme stejně jako dříve §(\mathbf{x}^j_1, \mathbf{x}^j_2,\dots, \mathbf{x}^j_{\ell_j})§."""),
    p("""Označíme-li"""),
    b("""\mathbf{P} :=\begin{pmatrix}\mathbf{x}^1_{1} & \cdots & \mathbf{x}^1_{\ell_1} & \mathbf{x}^2_{1} & \cdots & \mathbf{x}^2_{\ell_2} & \cdots & \mathbf{x}^k_{1} & \cdots & \mathbf{x}^k_{\ell_k}\end{pmatrix}"""),
    p("""a"""),
    b("""\mathbf{D} = \begin{pmatrix}\lambda_1 \mathbf{E}_{\ell_1} & \Theta & \Theta & \cdots & \Theta \\ \Theta & \lambda_2 \mathbf{E}_{\ell_2} & \Theta & \cdots & \Theta \\ \Theta & \Theta & \lambda_3 \mathbf{E}_{\ell_3} & \cdots & \Theta \\ \vdots & \vdots & \vdots & \ddots & \vdots \\ \Theta & \Theta & \Theta & \cdots & \lambda_k \mathbf{E}_{\ell_k}\end{pmatrix}."""),
    p("""Potom lze nahlédnout, že"""),
    b("""\mathbf{P} \mathbf{D}=\mathbf{A}\mathbf{P}."""),
))

internal val k6Diagonalizovatelna = Concept(
    id = "la1-k6-diagonalizovatelna", name = "Diagonalizovateľná matica", src = "Skriptá, Definice 6.33",
    czech = listOf(
        p("""Matici §\mathbf{A} \in \mathbb{C}^{n,n}§ nazveme **diagonalizovatelnou**, jestliže je podobná nějaké diagonální matici."""),
    ),
    why = listOf(
        w("""§\mathbf{A} \in \mathbb{C}^{n,n}§""", """Štvorcová a nad §\mathbb{C}§: §\begin{pmatrix}0&-1\\1&0\end{pmatrix}§ nemá reálne vlastné čísla, a predsa je diagonalizovateľná, lebo má dve rôzne komplexné §i§ a §-i§."""),
        w("""podobná""", """V zmysle Definice 6.25: existuje regulárna §\mathbf{P}§ a diagonálna §\mathbf{D}§ s §\mathbf{A}=\mathbf{P}^{-1}\mathbf{D}\mathbf{P}§. Keď zadanie chce „definujte také všechny užité pojmy“ (7. 2. 2024), patrí do odpovede aj definícia podobnosti."""),
        w("""nějaké diagonální matici""", """Diagonálnu maticu definícia nezadáva. Ukáže sa, že má na diagonále vlastné čísla §\mathbf{A}§, každé toľkokrát, aká je jeho §\nu_a§ (Poznámka 6.41)."""),
    ),
    judge = listOf(
        j("""§\begin{pmatrix}2&1\\0&2\end{pmatrix}\in\mathbb{C}^{2,2}§ je diagonalizovateľná""", false, """§\nu_a(2)=2§, ale §\mathbf{A}-2\mathbf{E}§ má hodnosť §1§, teda §\nu_g(2)=1§ (Věta 6.38).""", """Nie je: pri §\lambda=2§ je §\nu_g=1<2=\nu_a§."""),
        j("""Každá diagonálna matica je diagonalizovateľná""", true, """Je podobná sama sebe, s §\mathbf{P}=\mathbf{E}§ (Věta 6.27, reflexivita).""", """Je: §\mathbf{D}=\mathbf{E}^{-1}\mathbf{D}\mathbf{E}§."""),
        j("""§\begin{pmatrix}1&2\\0&3\end{pmatrix}\in\mathbb{C}^{2,2}§ je diagonalizovateľná""", true, """Má dve rôzne vlastné čísla §1§ a §3§ (Důsledek 6.36).""", """Je: §2\times 2§ s dvoma rôznymi vlastnými číslami."""),
        j("""§\begin{pmatrix}0&-1\\1&0\end{pmatrix}\in\mathbb{C}^{2,2}§ nie je diagonalizovateľná, lebo nemá reálne vlastné čísla""", false, """Nad §\mathbb{C}§ má dve rôzne vlastné čísla §i§ a §-i§, takže diagonalizovateľná je (Důsledek 6.36).""", """Nie: pracuje sa nad §\mathbb{C}§ a tam má dve rôzne vlastné čísla."""),
        j("""Matica s viacnásobným vlastným číslom nie je diagonalizovateľná""", false, """§\mathbf{E}\in\mathbb{C}^{2,2}§ má jediné vlastné číslo §1§ s §\nu_a(1)=2§ a je diagonálna. Rozhoduje §\nu_g=\nu_a§ (Věta 6.38).""", """Nie: napríklad §\mathbf{E}§. Rozhoduje, či §\nu_g=\nu_a§ pri každom vlastnom čísle."""),
    ),
    units = listOf("§\\mathbf{A}\\in\\mathbb{C}^{n,n}§", "Je podobná nejakej diagonálnej matici"),
    trap = Trap(
        "Matice je diagonalizovatelná, právě když má §n§ různých vlastních čísel.",
        "Je to len postačujúca podmienka (Důsledek 6.36): §\\mathbf{E}§ má jediné vlastné číslo a diagonalizovateľná je. Ekvivalentné je §\\nu_g=\\nu_a§ pri každom vlastnom čísle (Věta 6.38), ale ani to nie je definícia.",
        "Definice 6.33, Důsledek 6.36, Věta 6.38",
    ),
    ask = "Napište definici diagonalizovatelné matice.",
    question = "Je diagonalizovateľná?",
    short = "diagonalizovateľnej matice",
    remarks = listOf(k6Poznamka640, k6Poznamka641),
)

internal val K6DiagConcepts = listOf(k6Podobnost, k6Diagonalizovatelna)

/* ---- proofs of theorems ---------------------------------------------------------------------------------------- */

internal val k6pDeterminant = Proof(
    "la1-k6-p-determinant",
    "Podobné matice majú rovnaký determinant",
    "Skriptá, Věta 6.28 a jej dôkaz; skúšky 11. 1. 2024 (Stirling, Heine), 19. 12. 2024 a 19. 1. 2026 („Dokažte, že máme-li dvě podobné matice A a B, potom mají stejný determinant.“)",
    null,
    null,
    m("""Myšlienka: determinant súčinu je súčin determinantov a čísla, na rozdiel od matíc, komutujú. Nech §\mathbf{A},\mathbf{B}\in\mathbb{C}^{n,n}§ sú podobné."""),
    listOf(
        r("Čo dáva podobnosť?", 1,
            c("""§\mathbf{A}=\mathbf{B}§.""", """Podobné matice sa rovnať nemusia, napríklad §\begin{pmatrix}1&0\\0&2\end{pmatrix}§ a §\begin{pmatrix}2&0\\0&1\end{pmatrix}§."""),
            c("""Existuje regulárna §\mathbf{P}\in\mathbb{C}^{n,n}§ s §\mathbf{A}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ (Definice 6.25)."""),
            c("""Každá §\mathbf{P}\in\mathbb{C}^{n,n}§ s §\mathbf{P}\mathbf{A}=\mathbf{B}\mathbf{P}§ je regulárna.""", """Nie: §\mathbf{P}=\Theta§ spĺňa §\mathbf{P}\mathbf{A}=\mathbf{B}\mathbf{P}§ vždy. Definícia hovorí, že nejaká regulárna §\mathbf{P}§ existuje, a determinant §\mathbf{P}^{-1}§ budeš potrebovať.""")),
        r("Ako spočítaš §\\det\\mathbf{A}§?", 2,
            c("""§\mathbf{P}^{-1}\mathbf{B}\mathbf{P}=\mathbf{B}§, lebo §\mathbf{P}^{-1}\mathbf{P}=\mathbf{E}§; teda §\det\mathbf{A}=\det\mathbf{B}§.""", """Matice v súčine prehodiť nemôžeš: §\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ sa vo všeobecnosti nerovná §\mathbf{B}§. Skrátia sa až čísla §\det\mathbf{P}^{-1}§ a §\det\mathbf{P}§."""),
            c("""§\det(\mathbf{P}^{-1}\mathbf{B}\mathbf{P})=\det\mathbf{P}^{-1}+\det\mathbf{B}+\det\mathbf{P}§.""", """Determinant súčinu je súčin determinantov, nie súčet (Věta 5.25)."""),
            c("""§\det\mathbf{A}=\det(\mathbf{P}^{-1}\mathbf{B}\mathbf{P})=\det\mathbf{P}^{-1}\cdot\det\mathbf{B}\cdot\det\mathbf{P}§ (Věta 5.25).""")),
        r("Dokonči.", 0,
            c("""§\det\mathbf{P}^{-1}=(\det\mathbf{P})^{-1}§ (Důsledek 5.27) a čísla komutujú: §(\det\mathbf{P})^{-1}\cdot\det\mathbf{B}\cdot\det\mathbf{P}=\det\mathbf{B}§."""),
            c("""§\det\mathbf{P}^{-1}=-\det\mathbf{P}§, preto sa odčítajú.""", """Inverzia determinant prevráti: §\det\mathbf{P}^{-1}=1/\det\mathbf{P}§ (Důsledek 5.27)."""),
            c("""§\det\mathbf{P}=1§, lebo §\mathbf{P}§ je regulárna.""", """Regulárna znamená §\det\mathbf{P}\neq 0§, nie §=1§. Stačí však nenulovosť: §\det\mathbf{P}§ sa vykráti.""")),
    ),
    m("""§\det\mathbf{A}=\det\mathbf{B}§: podobné matice majú rovnaký determinant."""),
    listOf(
        "Z definície: regulárna §\\mathbf{P}§ s §\\mathbf{A}=\\mathbf{P}^{-1}\\mathbf{B}\\mathbf{P}§",
        "Determinant súčinu je súčin determinantov (Věta 5.25)",
        "§\\det\\mathbf{P}^{-1}=(\\det\\mathbf{P})^{-1}§ (Důsledek 5.27)",
        "Čísla komutujú: §\\det\\mathbf{A}=\\det\\mathbf{B}§",
    ),
    goals = listOf("Definícia", "Determinant súčinu", "Inverzia"),
    minutes = 5,
)

internal val k6pPolynomPodobnych = Proof(
    "la1-k6-p-polynom-podobnych",
    "Podobné matice majú rovnaký charakteristický polynóm, spektrum a algebraické násobnosti",
    "Skriptá, Věta 6.29 (body 1 až 3) a jej dôkaz; skúšky 4. 1. 2024 a 31. 1. 2024 (algebraická násobnosť), 14. 1. 2026 a 26. 1. 2026 (spektrum)",
    null,
    null,
    m("""Myšlienka: §\mathbf{A}-\lambda\mathbf{E}§ je podobná §\mathbf{B}-\lambda\mathbf{E}§ tou istou §\mathbf{P}§, takže majú rovnaký determinant pre každé §\lambda§. Nech §\mathbf{A},\mathbf{B}\in\mathbb{C}^{n,n}§ sú podobné, teda §\mathbf{A}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ pre regulárnu §\mathbf{P}§ (Definice 6.25)."""),
    listOf(
        r("Ako zapíšeš §\\mathbf{A}-\\lambda\\mathbf{E}§ cez §\\mathbf{B}§?", 1,
            c("""§\mathbf{A}-\lambda\mathbf{E}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}-\lambda§.""", """Od matice sa číslo neodčíta, treba §\lambda\mathbf{E}§. A aby sa dalo vytknúť, zapíš §\mathbf{E}=\mathbf{P}^{-1}\mathbf{E}\mathbf{P}§."""),
            c("""§\mathbf{A}-\lambda\mathbf{E}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}-\lambda\mathbf{P}^{-1}\mathbf{E}\mathbf{P}=\mathbf{P}^{-1}(\mathbf{B}-\lambda\mathbf{E})\mathbf{P}§, lebo §\mathbf{P}^{-1}\mathbf{E}\mathbf{P}=\mathbf{E}§."""),
            c("""§\mathbf{A}-\lambda\mathbf{E}=\mathbf{B}-\lambda\mathbf{E}§.""", """Matice §\mathbf{A}§ a §\mathbf{B}§ sa rovnať nemusia, sú len podobné.""")),
        r("Čo z toho pre charakteristické polynómy?", 2,
            c("""§p_\mathbf{A}=p_\mathbf{B}§, lebo §\det\mathbf{A}=\det\mathbf{B}§ (Věta 6.28).""", """Rovnaký determinant dáva len §p_\mathbf{A}(0)=p_\mathbf{B}(0)§. Treba rovnosť pre každé §\lambda§, teda determinanty matíc §\mathbf{A}-\lambda\mathbf{E}§ a §\mathbf{B}-\lambda\mathbf{E}§."""),
            c("""§p_\mathbf{A}(\lambda)=p_\mathbf{B}(\lambda)§ len pre vlastné čísla §\lambda§.""", """Výpočet nikde nepotreboval, aby §\lambda§ bolo vlastné číslo: rovnosť platí pre každé §\lambda\in\mathbb{C}§."""),
            c("""§p_\mathbf{A}(\lambda)=\det\mathbf{P}^{-1}\det(\mathbf{B}-\lambda\mathbf{E})\det\mathbf{P}=\det(\mathbf{B}-\lambda\mathbf{E})=p_\mathbf{B}(\lambda)§ pre každé §\lambda\in\mathbb{C}§ (Věta 5.25, Důsledek 5.27).""")),
        r("Prečo majú rovnaké spektrum a algebraické násobnosti?", 0,
            c("""Rovnaké polynómy majú rovnaké korene s rovnakými násobnosťami; spektrum sú korene §p_\mathbf{A}§ (Věta 6.9) a §\nu_a§ ich násobnosti (Definice 6.10)."""),
            c("""Lebo majú rovnaké vlastné vektory.""", """Mať ich nemusia: ak §\mathbf{A}\mathbf{x}=\lambda\mathbf{x}§, je §\mathbf{B}(\mathbf{P}\mathbf{x})=\lambda\mathbf{P}\mathbf{x}§, takže vlastný vektor §\mathbf{B}§ k §\lambda§ je §\mathbf{P}\mathbf{x}§; §\mathbf{x}§ ním byť nemusí."""),
            c("""Lebo §\nu_a=\nu_g§ a §\nu_g§ sú rovnaké.""", """§\nu_a=\nu_g§ neplatí vždy (pri §\begin{pmatrix}2&1\\0&2\end{pmatrix}§ je §\nu_a(2)=2§, §\nu_g(2)=1§). Tu stačí rovnosť polynómov.""")),
    ),
    m("""§p_\mathbf{A}=p_\mathbf{B}§, preto §\sigma(\mathbf{A})=\sigma(\mathbf{B})§ a každé vlastné číslo má voči obom maticiam rovnakú algebraickú násobnosť."""),
    listOf(
        "Z definície: §\\mathbf{A}=\\mathbf{P}^{-1}\\mathbf{B}\\mathbf{P}§ s regulárnou §\\mathbf{P}§",
        "§\\mathbf{A}-\\lambda\\mathbf{E}=\\mathbf{P}^{-1}(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{P}§ cez §\\mathbf{E}=\\mathbf{P}^{-1}\\mathbf{E}\\mathbf{P}§",
        "Determinant súčinu a inverzie: §p_\\mathbf{A}(\\lambda)=p_\\mathbf{B}(\\lambda)§ pre každé §\\lambda§",
        "Rovnaké korene (spektrum, Věta 6.9) s rovnakými násobnosťami (§\\nu_a§)",
    ),
    goals = listOf("Matica §\\mathbf{A}-\\lambda\\mathbf{E}§", "Rovnaké polynómy", "Spektrum a §\\nu_a§"),
    minutes = 8,
)

internal val k6pNuGPodobnych = Proof(
    "la1-k6-p-nug-podobnych",
    "Podobné matice majú rovnaké geometrické násobnosti",
    "Skriptá, Věta 6.29 (bod 4) a jej dôkaz; skúšky 4. 1. 2024 (Abel) a 15. 1. 2025 (Bolzano)",
    null,
    null,
    m("""Myšlienka: násobenie regulárnou maticou nemení hodnosť, a §\nu_g§ je §n§ mínus hodnosť. Nech §\mathbf{A}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ pre regulárnu §\mathbf{P}\in\mathbb{C}^{n,n}§ a §\lambda§ je vlastné číslo §\mathbf{A}§ aj §\mathbf{B}§."""),
    listOf(
        r("Aký vzťah bez inverzie platí pre §\\mathbf{A}-\\lambda\\mathbf{E}§?", 2,
            c("""§\mathbf{P}(\mathbf{A}-\lambda\mathbf{E})=\mathbf{B}-\lambda\mathbf{E}§.""", """Na pravej strane chýba §\mathbf{P}§: z definície je §\mathbf{P}\mathbf{A}=\mathbf{B}\mathbf{P}§, nie §\mathbf{B}§."""),
            c("""§\mathbf{A}-\lambda\mathbf{E}=\mathbf{B}-\lambda\mathbf{E}§.""", """Matice sa rovnať nemusia, sú len podobné."""),
            c("""§\mathbf{P}\mathbf{A}=\mathbf{B}\mathbf{P}§ (Poznámka 6.26), teda §\mathbf{P}(\mathbf{A}-\lambda\mathbf{E})=\mathbf{P}\mathbf{A}-\lambda\mathbf{P}=\mathbf{B}\mathbf{P}-\lambda\mathbf{P}=(\mathbf{B}-\lambda\mathbf{E})\mathbf{P}§.""")),
        r("Čo z toho pre hodnosti?", 0,
            c("""Násobenie regulárnou maticou nemení hodnosť (Důsledek 3.40), preto §h(\mathbf{A}-\lambda\mathbf{E})=h\big(\mathbf{P}(\mathbf{A}-\lambda\mathbf{E})\big)=h\big((\mathbf{B}-\lambda\mathbf{E})\mathbf{P}\big)=h(\mathbf{B}-\lambda\mathbf{E})§."""),
            c("""Hodnosti sú rovnaké, lebo §\det\mathbf{A}=\det\mathbf{B}§.""", """Z rovnakých determinantov rovnaké hodnosti §\mathbf{A}-\lambda\mathbf{E}§ a §\mathbf{B}-\lambda\mathbf{E}§ neplynú. Obe sú singulárne a determinant §0§ majú pri každej hodnosti menšej ako §n§."""),
            c("""§h(\mathbf{A}-\lambda\mathbf{E})=h(\mathbf{A})-h(\lambda\mathbf{E})§.""", """Hodnosť rozdielu nie je rozdiel hodností. Využi súčin s regulárnou maticou.""")),
        r("Dokonči.", 1,
            c("""Vlastné podpriestory sú rovnaké, preto aj ich dimenzie.""", """Rovnaké byť nemusia: vlastný podpriestor §\mathbf{B}§ sú vektory §\mathbf{P}\mathbf{x}§ pre §\mathbf{x}§ z vlastného podpriestoru §\mathbf{A}§. Rovná sa len dimenzia."""),
            c("""Podľa Frobeniovej vety (Věta 4.2) majú riešenia §(\mathbf{A}-\lambda\mathbf{E})\mathbf{x}=\theta§ aj §(\mathbf{B}-\lambda\mathbf{E})\mathbf{x}=\theta§ dimenziu §n-h§, rovnakú, takže §\nu_g(\lambda)§ je voči obom rovnaká."""),
            c("""§\nu_g=\nu_a§ a §\nu_a§ sú rovnaké.""", """§\nu_g=\nu_a§ neplatí vždy, napríklad pri §\begin{pmatrix}2&1\\0&2\end{pmatrix}§.""")),
    ),
    m("""Geometrická násobnosť §\lambda§ je voči §\mathbf{A}§ aj §\mathbf{B}§ rovnaká."""),
    listOf(
        "§\\mathbf{P}(\\mathbf{A}-\\lambda\\mathbf{E})=(\\mathbf{B}-\\lambda\\mathbf{E})\\mathbf{P}§ z §\\mathbf{P}\\mathbf{A}=\\mathbf{B}\\mathbf{P}§",
        "Násobenie regulárnou maticou nemení hodnosť (Důsledek 3.40)",
        "Frobeniova veta: §\\nu_g(\\lambda)=n-h(\\mathbf{A}-\\lambda\\mathbf{E})=n-h(\\mathbf{B}-\\lambda\\mathbf{E})§",
    ),
    goals = listOf("Vzťah bez inverzie", "Rovnaké hodnosti", "Dimenzie riešení"),
    minutes = 7,
)

/* ---- proofs the papers ask in their own words ------------------------------------------------------------------- */

internal val k6pDvaVektory = Proof(
    "la1-k6-p-dva-vektory",
    "Vlastné vektory k číslam 3 a 4 sú LN",
    "Skúška 17. 1. 2024 (variant Boole), príklad 4 B, 7 bodov; myšlienka dôkazu Lemmatu 6.35",
    wording(listOf(p("""Mějme matici §\mathbf{A} \in \mathbb{C}^{n,n}§, o které víme, že má vlastní číslo 3 s vlastním vektorem §\mathbf{v}§ a vlastní číslo 4 s vlastním vektorem §\mathbf{w}§.""")),
        listOf(p("""Dokažte, že soubor §(\mathbf{v}, \mathbf{w})§ je lineárně nezávislý.""")), core = """(\mathbf{v},\mathbf{w})\text{ je LN}"""),
    null,
    m("""Myšlienka: vynásobením maticou dostanem druhú rovnosť a odčítaním jeden vektor zmizne (dôkaz Lemmatu 6.35). Podľa definície LN ukážem, že len triviálna kombinácia dá §\theta§: nech §\alpha\mathbf{v}+\beta\mathbf{w}=\theta§ pre §\alpha,\beta\in\mathbb{C}§."""),
    listOf(
        r("Čo dostaneš vynásobením rovnosti maticou §\\mathbf{A}§?", 2,
            c("""§\mathbf{A}(\alpha\mathbf{v}+\beta\mathbf{w})=\alpha+\beta§.""", """Matica krát vektor je vektor, nie číslo. Rozdeľ súčin podľa linearity."""),
            c("""§3\alpha\mathbf{v}+3\beta\mathbf{w}=\theta§.""", """§\mathbf{w}§ patrí k číslu §4§: §\mathbf{A}\mathbf{w}=4\mathbf{w}§."""),
            c("""§\alpha\mathbf{A}\mathbf{v}+\beta\mathbf{A}\mathbf{w}=\mathbf{A}\theta=\theta§, teda §3\alpha\mathbf{v}+4\beta\mathbf{w}=\theta§.""")),
        r("Ako sa zbavíš vektora §\\mathbf{v}§?", 0,
            c("""Odčítam trojnásobok pôvodnej rovnosti: §(3\alpha\mathbf{v}+4\beta\mathbf{w})-(3\alpha\mathbf{v}+3\beta\mathbf{w})=\beta\mathbf{w}=\theta§."""),
            c("""Vydelím rovnosť vektorom §\mathbf{v}§.""", """Vektorom sa deliť nedá."""),
            c("""Odčítam pôvodnú rovnosť, tým §\mathbf{v}§ zmizne.""", """Nezmizne: vyjde §2\alpha\mathbf{v}+3\beta\mathbf{w}=\theta§. Vyrovnaj koeficienty pri §\mathbf{v}§: odčítaj trojnásobok.""")),
        r("Dokonči.", 1,
            c("""§\beta\mathbf{w}=\theta§, preto §\mathbf{w}=\theta§.""", """Vlastný vektor nulový byť nemôže (Definice 6.3); nulový musí byť koeficient."""),
            c("""§\mathbf{w}\neq\theta§ (Definice 6.3), preto §\beta=0§. Potom §\alpha\mathbf{v}=\theta§ a z §\mathbf{v}\neq\theta§ aj §\alpha=0§."""),
            c("""§\beta=0§, a tým je súbor LN.""", """Treba aj §\alpha=0§: dosaď §\beta=0§ do §\alpha\mathbf{v}+\beta\mathbf{w}=\theta§.""")),
    ),
    m("""Len triviálna kombinácia dá §\theta§, takže §(\mathbf{v},\mathbf{w})§ je LN."""),
    listOf(
        "Z definície LN: kombinácia §\\alpha\\mathbf{v}+\\beta\\mathbf{w}=\\theta§",
        "Vynásobenie maticou: §3\\alpha\\mathbf{v}+4\\beta\\mathbf{w}=\\theta§",
        "Odčítanie trojnásobku: §\\beta\\mathbf{w}=\\theta§",
        "Vlastné vektory sú nenulové: §\\beta=0§, potom §\\alpha=0§",
    ),
    goals = listOf("Vynásob maticou", "Odčítaj", "Koeficienty sú nulové"),
    minutes = 6,
)

internal val k6pTriVektory = Proof(
    "la1-k6-p-tri-vektory",
    "Báza k číslu 3 a vlastný vektor k číslu 4 sú spolu LN",
    "Skúška 27. 1. 2025 (variant Möbius), príklad 4 C, 7 bodov; podobná úloha o LN troch vlastných vektorov 17. 12. 2025 (Frobenius); myšlienka dôkazu Lemmatu 6.35",
    wording(listOf(p("""Mějme matici §\mathbf{B} \in \mathbb{C}^{n,n}§, o které víme, že báze vlastního podprostoru k vlastnímu číslu 3 je §(\mathbf{x}, \mathbf{y})§ a že má vlastní číslo 4 s vlastním vektorem §\mathbf{w}§.""")),
        listOf(p("""Dokažte, že soubor §(\mathbf{x}, \mathbf{y}, \mathbf{w})§ je lineárně nezávislý.""")), core = """(\mathbf{x},\mathbf{y},\mathbf{w})\text{ je LN}""",
        rest = listOf(p("""*Hint: Můžete využít myšlenku z důkazu Lemmatu o lineární nezávislosti souboru vlastních vektorů k různým vlastním číslům.*"""))),
    null,
    m("""Myšlienka ako v Lemmate 6.35: vynásobením maticou a odčítaním zmizne vlastný podpriestor k §3§. Nech §\alpha\mathbf{x}+\beta\mathbf{y}+\gamma\mathbf{w}=\theta§ pre §\alpha,\beta,\gamma\in\mathbb{C}§."""),
    listOf(
        r("Vynásob rovnosť maticou §\\mathbf{B}§.", 1,
            c("""§3\alpha\mathbf{x}+3\beta\mathbf{y}+3\gamma\mathbf{w}=\theta§.""", """§\mathbf{w}§ patrí k číslu §4§: §\mathbf{B}\mathbf{w}=4\mathbf{w}§."""),
            c("""§3\alpha\mathbf{x}+3\beta\mathbf{y}+4\gamma\mathbf{w}=\theta§, lebo §\mathbf{x},\mathbf{y}§ sú z vlastného podpriestoru k §3§ a §\mathbf{B}\mathbf{w}=4\mathbf{w}§."""),
            c("""§3\alpha\mathbf{x}+4\beta\mathbf{y}+4\gamma\mathbf{w}=\theta§.""", """§\mathbf{y}§ je z vlastného podpriestoru k §3§, nie k §4§.""")),
        r("Ako sa zbavíš §\\mathbf{x}§ a §\\mathbf{y}§?", 2,
            c("""Odčítam pôvodnú rovnosť.""", """Koeficienty pri §\mathbf{x}§, §\mathbf{y}§ sa tým nevyrovnajú. Odčítaj trojnásobok."""),
            c("""§\mathbf{x}§ a §\mathbf{y}§ sú LN, preto §\alpha=\beta=0§ hneď.""", """V rovnosti je aj §\gamma\mathbf{w}§: z LN §(\mathbf{x},\mathbf{y})§ nič neplynie, kým §\mathbf{w}§ nezmizne."""),
            c("""Odčítam trojnásobok pôvodnej rovnosti: §\gamma\mathbf{w}=\theta§, a keďže §\mathbf{w}\neq\theta§, je §\gamma=0§.""")),
        r("Dokonči.", 0,
            c("""Ostane §\alpha\mathbf{x}+\beta\mathbf{y}=\theta§ a §(\mathbf{x},\mathbf{y})§ je báza, teda LN: §\alpha=\beta=0§."""),
            c("""§\alpha=\beta=0§, lebo §\mathbf{x}§ a §\mathbf{y}§ sú vlastné vektory, teda nenulové.""", """Nenulovosť nestačí, dva nenulové vektory môžu byť LZ. Použi, že §(\mathbf{x},\mathbf{y})§ je báza, a tá je LN."""),
            c("""§\alpha=\beta=0§ podľa Lemmatu 6.35.""", """Lemma 6.35 je o vektoroch k rôznym vlastným číslam; §\mathbf{x}§ a §\mathbf{y}§ patria k tomu istému číslu §3§.""")),
    ),
    m("""Len triviálna kombinácia dá §\theta§, takže §(\mathbf{x},\mathbf{y},\mathbf{w})§ je LN."""),
    listOf(
        "Z definície LN: §\\alpha\\mathbf{x}+\\beta\\mathbf{y}+\\gamma\\mathbf{w}=\\theta§",
        "Vynásobenie maticou: §3\\alpha\\mathbf{x}+3\\beta\\mathbf{y}+4\\gamma\\mathbf{w}=\\theta§",
        "Odčítanie trojnásobku: §\\gamma\\mathbf{w}=\\theta§, §\\gamma=0§",
        "§(\\mathbf{x},\\mathbf{y})§ je báza, teda LN: §\\alpha=\\beta=0§",
    ),
    goals = listOf("Vynásob maticou", "Odčítaj", "Báza je LN"),
    minutes = 7,
)

internal val k6pTranzitivita = Proof(
    "la1-k6-p-tranzitivita",
    "Dve matice podobné tej istej H sú podobné",
    "Skúška 19. 1. 2026 (variant Tarski), príklad 4 E, 5 bodov; Věta 6.27 (skriptá dôkaz nechávajú čitateľovi)",
    wording(listOf(p("""Mějme matice §\mathbf{A}§, §\mathbf{B}§ a §\mathbf{H}§ z §\mathbb{C}^{n,n}§.""")),
        listOf(p("""Dokažte přímo z definice, že pokud §\mathbf{A}§ i §\mathbf{B}§ jsou podobné §\mathbf{H}§, pak §\mathbf{A}§ je podobná §\mathbf{B}§.""")), core = """\mathbf{A}\text{ je podobná }\mathbf{B}"""),
    null,
    m("""Myšlienka: z druhej podobnosti vyjadrím §\mathbf{H}§ a dosadím do prvej. Nech §\mathbf{A}§ aj §\mathbf{B}§ sú podobné §\mathbf{H}§."""),
    listOf(
        r("Čo to znamená podľa definície?", 0,
            c("""Existujú regulárne §\mathbf{P},\mathbf{Q}\in\mathbb{C}^{n,n}§ s §\mathbf{A}=\mathbf{P}^{-1}\mathbf{H}\mathbf{P}§ a §\mathbf{B}=\mathbf{Q}^{-1}\mathbf{H}\mathbf{Q}§ (Definice 6.25)."""),
            c("""Existuje regulárna §\mathbf{P}§ s §\mathbf{A}=\mathbf{P}^{-1}\mathbf{H}\mathbf{P}§ a §\mathbf{B}=\mathbf{P}^{-1}\mathbf{H}\mathbf{P}§.""", """Každá podobnosť má svoju maticu. S tou istou §\mathbf{P}§ by vyšlo §\mathbf{A}=\mathbf{B}§."""),
            c("""§\mathbf{A}=\mathbf{H}§ a §\mathbf{B}=\mathbf{H}§.""", """Podobné matice sa rovnať nemusia.""")),
        r("Vyjadri §\\mathbf{H}§ z druhej rovnosti.", 1,
            c("""§\mathbf{H}=\mathbf{Q}^{-1}\mathbf{B}\mathbf{Q}§.""", """Inverzie sa pri prenesení otočia: z §\mathbf{B}=\mathbf{Q}^{-1}\mathbf{H}\mathbf{Q}§ vynásobením §\mathbf{Q}§ zľava a §\mathbf{Q}^{-1}§ sprava je §\mathbf{Q}\mathbf{B}\mathbf{Q}^{-1}=\mathbf{H}§."""),
            c("""§\mathbf{H}=\mathbf{Q}\mathbf{B}\mathbf{Q}^{-1}§ (vynásobením §\mathbf{Q}§ zľava a §\mathbf{Q}^{-1}§ sprava)."""),
            c("""§\mathbf{H}=\mathbf{B}\mathbf{Q}\mathbf{Q}^{-1}=\mathbf{B}§.""", """Matice v súčine vo všeobecnosti nekomutujú, §\mathbf{Q}^{-1}\mathbf{H}\mathbf{Q}§ nemusí byť §\mathbf{H}\mathbf{Q}^{-1}\mathbf{Q}§.""")),
        r("Dosaď a nájdi maticu podobnosti.", 2,
            c("""§\mathbf{A}=\mathbf{P}^{-1}\mathbf{Q}\mathbf{B}\mathbf{Q}^{-1}\mathbf{P}=\mathbf{B}§, lebo §\mathbf{P}^{-1}\mathbf{Q}§ a §\mathbf{Q}^{-1}\mathbf{P}§ sa zrušia.""", """Matice v súčine vo všeobecnosti nekomutujú, §\mathbf{B}§ z prostriedku nevyberieš. Zoskup §\mathbf{P}^{-1}\mathbf{Q}=(\mathbf{Q}^{-1}\mathbf{P})^{-1}§: definícia chce tvar §\mathbf{R}^{-1}\mathbf{B}\mathbf{R}§ s regulárnou §\mathbf{R}§."""),
            c("""§\mathbf{A}=\mathbf{R}^{-1}\mathbf{B}\mathbf{R}§ pre §\mathbf{R}=\mathbf{P}\mathbf{Q}^{-1}§.""", """§(\mathbf{P}\mathbf{Q}^{-1})^{-1}=\mathbf{Q}\mathbf{P}^{-1}§, a §\mathbf{Q}\mathbf{P}^{-1}\mathbf{B}\mathbf{P}\mathbf{Q}^{-1}§ vo všeobecnosti nie je §\mathbf{A}§."""),
            c("""§\mathbf{A}=\mathbf{P}^{-1}\mathbf{Q}\mathbf{B}\mathbf{Q}^{-1}\mathbf{P}=(\mathbf{Q}^{-1}\mathbf{P})^{-1}\mathbf{B}(\mathbf{Q}^{-1}\mathbf{P})§ a §\mathbf{R}=\mathbf{Q}^{-1}\mathbf{P}§ je regulárna ako súčin regulárnych.""")),
    ),
    m("""§\mathbf{A}=\mathbf{R}^{-1}\mathbf{B}\mathbf{R}§ pre regulárnu §\mathbf{R}=\mathbf{Q}^{-1}\mathbf{P}§, teda §\mathbf{A}§ je podobná §\mathbf{B}§."""),
    listOf(
        "Dve podobnosti, každá so svojou regulárnou maticou §\\mathbf{P}§, §\\mathbf{Q}§",
        "§\\mathbf{H}=\\mathbf{Q}\\mathbf{B}\\mathbf{Q}^{-1}§",
        "§\\mathbf{A}=(\\mathbf{Q}^{-1}\\mathbf{P})^{-1}\\mathbf{B}(\\mathbf{Q}^{-1}\\mathbf{P})§",
        "§\\mathbf{Q}^{-1}\\mathbf{P}§ je regulárna (súčin regulárnych)",
    ),
    goals = listOf("Definícia", "Vyjadri H", "Matica podobnosti"),
    minutes = 6,
)

internal val k6pTransponovane = Proof(
    "la1-k6-p-transponovane",
    "Transponované podobných matíc sú podobné",
    "Skúška 11. 1. 2024 (varianty Stirling a Heine), príklad 4 F, 5 bonusových bodov",
    wording(listOf(p("""Mějme §\mathbf{A}, \mathbf{B} \in \mathbb{C}^{3,3}§ podobné matice.""")),
        listOf(p("""Ukažte, že i §\mathbf{A}^T§, §\mathbf{B}^T§ jsou podobné.""")), core = """\mathbf{A}^T\text{ je podobná }\mathbf{B}^T"""),
    null,
    m("""Myšlienka: transponujem rovnosť z definície; transpozícia otočí poradie a inverziu prenesie. Nech §\mathbf{A}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ pre regulárnu §\mathbf{P}§ (Definice 6.25)."""),
    listOf(
        r("Transponuj rovnosť.", 1,
            c("""§\mathbf{A}^T=(\mathbf{P}^{-1})^T\mathbf{B}^T\mathbf{P}^T§.""", """Transpozícia súčinu otočí poradie činiteľov: §(\mathbf{X}\mathbf{Y})^T=\mathbf{Y}^T\mathbf{X}^T§."""),
            c("""§\mathbf{A}^T=(\mathbf{P}^{-1}\mathbf{B}\mathbf{P})^T=\mathbf{P}^T\mathbf{B}^T(\mathbf{P}^{-1})^T§, lebo transpozícia súčinu otočí poradie."""),
            c("""§\mathbf{A}^T=\mathbf{P}^{-1}\mathbf{B}^T\mathbf{P}§.""", """Transponovať treba každý činiteľ a otočiť ich poradie.""")),
        r("Čomu sa rovná §(\\mathbf{P}^{-1})^T§?", 0,
            c("""§(\mathbf{P}^{-1})^T=(\mathbf{P}^T)^{-1}§, lebo §\mathbf{P}^T(\mathbf{P}^{-1})^T=(\mathbf{P}^{-1}\mathbf{P})^T=\mathbf{E}^T=\mathbf{E}§."""),
            c("""§(\mathbf{P}^{-1})^T=\mathbf{P}§.""", """To platí len pre niektoré matice (ortogonálne). Vo všeobecnosti §(\mathbf{P}^{-1})^T=(\mathbf{P}^T)^{-1}§."""),
            c("""§(\mathbf{P}^{-1})^T=-\mathbf{P}^T§.""", """Inverzia nie je zmena znamienka. Over súčinom: §\mathbf{P}^T(\mathbf{P}^{-1})^T=(\mathbf{P}^{-1}\mathbf{P})^T=\mathbf{E}§.""")),
        r("Dokonči.", 2,
            c("""§\mathbf{A}^T=\mathbf{R}^{-1}\mathbf{B}^T\mathbf{R}§ pre §\mathbf{R}=\mathbf{P}^T§.""", """S §\mathbf{R}=\mathbf{P}^T§ je §\mathbf{R}^{-1}\mathbf{B}^T\mathbf{R}=(\mathbf{P}^T)^{-1}\mathbf{B}^T\mathbf{P}^T§, a to vo všeobecnosti nie je §\mathbf{A}^T=\mathbf{P}^T\mathbf{B}^T(\mathbf{P}^T)^{-1}§. Správne je §\mathbf{R}=(\mathbf{P}^T)^{-1}§."""),
            c("""§\mathbf{A}^T=\mathbf{B}^T§, lebo §\mathbf{P}^T§ a §(\mathbf{P}^T)^{-1}§ sa zrušia.""", """Matice v súčine vo všeobecnosti nekomutujú, zrušiť sa nedajú."""),
            c("""S §\mathbf{R}=(\mathbf{P}^T)^{-1}§, regulárnou, lebo §\mathbf{P}^T§ je regulárna, je §\mathbf{A}^T=\mathbf{R}^{-1}\mathbf{B}^T\mathbf{R}§.""")),
    ),
    m("""§\mathbf{A}^T=\mathbf{R}^{-1}\mathbf{B}^T\mathbf{R}§ pre regulárnu §\mathbf{R}=(\mathbf{P}^T)^{-1}§, teda §\mathbf{A}^T§ a §\mathbf{B}^T§ sú podobné."""),
    listOf(
        "Z definície: §\\mathbf{A}=\\mathbf{P}^{-1}\\mathbf{B}\\mathbf{P}§",
        "Transpozícia súčinu otočí poradie",
        "§(\\mathbf{P}^{-1})^T=(\\mathbf{P}^T)^{-1}§",
        "Matica podobnosti §\\mathbf{R}=(\\mathbf{P}^T)^{-1}§ je regulárna",
    ),
    goals = listOf("Transponuj", "Inverzia a transpozícia", "Matica podobnosti"),
    minutes = 6,
)

internal val k6pStvorce = Proof(
    "la1-k6-p-stvorce",
    "Druhé mocniny podobných matíc sú podobné",
    "Skúška 4. 1. 2024 (variant Dirichlet), príklad 4 D, 3 body",
    wording(listOf(p("""Nechť jsou matice §\mathbf{A}§ a §\mathbf{B}§ podobné.""")),
        listOf(p("""Ukažte, že i matice §\mathbf{A}^2§ a §\mathbf{B}^2§ jsou si podobné.""")), core = """\mathbf{A}^2\text{ je podobná }\mathbf{B}^2"""),
    null,
    m("""Nech §\mathbf{A}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ pre regulárnu §\mathbf{P}§ (Definice 6.25)."""),
    listOf(
        r("Spočítaj §\\mathbf{A}^2§.", 2,
            c("""§\mathbf{A}^2=\mathbf{P}^{-2}\mathbf{B}^2\mathbf{P}^2§.""", """Matice v súčine vo všeobecnosti nekomutujú, §\mathbf{P}^{-1}§ a §\mathbf{P}§ nedáš k sebe. Vo vnútri sa ale stretne §\mathbf{P}\mathbf{P}^{-1}=\mathbf{E}§."""),
            c("""§\mathbf{A}^2=\mathbf{P}^{-1}\mathbf{B}^2\mathbf{P}^{-1}§.""", """Na konci súčinu ostane §\mathbf{P}§, nie §\mathbf{P}^{-1}§: §\mathbf{A}^2=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}\cdot\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§."""),
            c("""§\mathbf{A}^2=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}\mathbf{P}^{-1}\mathbf{B}\mathbf{P}=\mathbf{P}^{-1}\mathbf{B}^2\mathbf{P}§, lebo §\mathbf{P}\mathbf{P}^{-1}=\mathbf{E}§.""")),
        r("Dokonči.", 0,
            c("""Tá istá regulárna §\mathbf{P}§ dáva §\mathbf{A}^2=\mathbf{P}^{-1}\mathbf{B}^2\mathbf{P}§, teda §\mathbf{A}^2§ a §\mathbf{B}^2§ sú podobné (Definice 6.25)."""),
            c("""§\mathbf{A}^2=\mathbf{B}^2§.""", """Rovnať sa nemusia, sú len podobné."""),
            c("""Sú podobné, lebo §\det\mathbf{A}^2=\det\mathbf{B}^2§.""", """Rovnaký determinant podobnosť nezaručí (Věta 6.28 platí len jedným smerom).""")),
    ),
    m("""§\mathbf{A}^2=\mathbf{P}^{-1}\mathbf{B}^2\mathbf{P}§ s regulárnou §\mathbf{P}§: §\mathbf{A}^2§ a §\mathbf{B}^2§ sú podobné."""),
    listOf("Z definície: §\\mathbf{A}=\\mathbf{P}^{-1}\\mathbf{B}\\mathbf{P}§", "§\\mathbf{P}\\mathbf{P}^{-1}=\\mathbf{E}§ vo vnútri súčinu", "Tá istá regulárna §\\mathbf{P}§: §\\mathbf{A}^2=\\mathbf{P}^{-1}\\mathbf{B}^2\\mathbf{P}§"),
    goals = listOf("Druhá mocnina", "Definícia"),
    minutes = 3,
)

internal val k6pInvolucia = Proof(
    "la1-k6-p-involucia",
    "Diagonalizovateľná so spektrom v {−1, 1} má A² = E",
    "Skúška 14. 1. 2026 (variant Eukleides), príklad 4 F, 5 bonusových bodov",
    wording(listOf(p("""Uvažujme diagonalizovatelnou matici §\mathbf{A} \in \mathbb{C}^{3,3}§, pro kterou platí §\sigma(\mathbf{A}) \subseteq \{-1, 1\}§.""")),
        listOf(p("""Dokažte, že §\mathbf{A}^2 = \mathbf{E}§.""")), core = """\mathbf{A}^2=\mathbf{E}"""),
    null,
    m("""Myšlienka: §\mathbf{A}=\mathbf{P}\mathbf{D}\mathbf{P}^{-1}§ a §\mathbf{D}^2=\mathbf{E}§. Nech §\mathbf{A}\in\mathbb{C}^{3,3}§ je diagonalizovateľná a §\sigma(\mathbf{A})\subseteq\{-1,1\}§."""),
    listOf(
        r("Čo dáva diagonalizovateľnosť?", 1,
            c("""§\mathbf{A}§ je diagonálna.""", """Diagonalizovateľná znamená podobná diagonálnej (Definice 6.33), nie diagonálna."""),
            c("""Existuje regulárna §\mathbf{P}§ a diagonálna §\mathbf{D}§ s §\mathbf{A}=\mathbf{P}\mathbf{D}\mathbf{P}^{-1}§ (Definice 6.33 a 6.25)."""),
            c("""§\mathbf{A}^2=\mathbf{A}§.""", """Z diagonalizovateľnosti nič také neplynie.""")),
        r("Čo je na diagonále §\\mathbf{D}§?", 0,
            c("""Vlastné čísla §\mathbf{A}§, lebo podobné matice majú rovnaké spektrum (Věta 6.29) a spektrum diagonálnej matice tvoria čísla na jej diagonále; teda len §-1§ a §1§, a §\mathbf{D}^2=\mathbf{E}§."""),
            c("""Ľubovoľné čísla.""", """§\mathbf{D}§ je podobná §\mathbf{A}§, má jej spektrum (Věta 6.29)."""),
            c("""Jednotky, lebo §\mathbf{D}=\mathbf{E}§.""", """Na diagonále môže byť aj §-1§; dôležité je, že §(-1)^2=1^2=1§.""")),
        r("Dokonči.", 2,
            c("""§\mathbf{A}^2=\mathbf{P}\mathbf{D}^2\mathbf{P}§.""", """Na pravom konci ostane §\mathbf{P}^{-1}§: §\mathbf{A}^2=\mathbf{P}\mathbf{D}\mathbf{P}^{-1}\mathbf{P}\mathbf{D}\mathbf{P}^{-1}=\mathbf{P}\mathbf{D}^2\mathbf{P}^{-1}§. Naopak §\mathbf{P}\mathbf{D}^2\mathbf{P}=\mathbf{P}^2§ a to sa §\mathbf{E}§ rovnať nemusí."""),
            c("""§\mathbf{A}^2=\mathbf{E}§, lebo §\mathbf{A}=\mathbf{D}§.""", """§\mathbf{A}§ je len podobná §\mathbf{D}§, rovnať sa jej nemusí: §\mathbf{A}=\mathbf{P}\mathbf{D}\mathbf{P}^{-1}§. Treba §\mathbf{A}^2=\mathbf{P}\mathbf{D}^2\mathbf{P}^{-1}§."""),
            c("""§\mathbf{A}^2=\mathbf{P}\mathbf{D}\mathbf{P}^{-1}\mathbf{P}\mathbf{D}\mathbf{P}^{-1}=\mathbf{P}\mathbf{D}^2\mathbf{P}^{-1}=\mathbf{P}\mathbf{E}\mathbf{P}^{-1}=\mathbf{E}§.""")),
    ),
    m("""§\mathbf{A}^2=\mathbf{E}§."""),
    listOf("§\\mathbf{A}=\\mathbf{P}\\mathbf{D}\\mathbf{P}^{-1}§ z diagonalizovateľnosti", "Na diagonále §\\mathbf{D}§ sú vlastné čísla, §\\pm 1§, preto §\\mathbf{D}^2=\\mathbf{E}§", "§\\mathbf{A}^2=\\mathbf{P}\\mathbf{D}^2\\mathbf{P}^{-1}=\\mathbf{E}§"),
    goals = listOf("Diagonalizácia", "Diagonála D", "Druhá mocnina"),
    minutes = 5,
)

internal val K6DiagProofs = listOf(k6pDeterminant, k6pPolynomPodobnych, k6pNuGPodobnych, k6pDvaVektory, k6pTriVektory, k6pTranzitivita, k6pTransponovane, k6pStvorce, k6pInvolucia)

/* ---- theorems -------------------------------------------------------------------------------------------------- */

internal val k6tEkvivalencia = Theorem(
    "la1-k6-t-ekvivalencia",
    "Podobnosť je ekvivalencia",
    "Skriptá, Věta 6.27",
    wording(
        listOf(p("""Relace podobnosti zavedená v Definici 6.25 je relace ekvivalence, což znamená, že pro libovolné tři matice §\mathbf{A},\mathbf{B},\mathbf{C} \in \mathbb{C}^{n,n}§ platí následující tvrzení:""")),
        listOf(
            i("""**Reflexivita:** §\mathbf{A}§ je podobná §\mathbf{A}§,"""),
            i("""**Symetrie:** pokud §\mathbf{A}§ je podobná §\mathbf{B}§, pak §\mathbf{B}§ je podobná §\mathbf{A}§,"""),
            i("""**Tranzitivita:** pokud §\mathbf{A}§ je podobná §\mathbf{B}§ a §\mathbf{B}§ je podobná §\mathbf{C}§, pak §\mathbf{A}§ je podobná §\mathbf{C}§."""),
        ),
    ),
    "Každá matica je podobná sebe (§\\mathbf{P}=\\mathbf{E}§), podobnosť platí oboma smermi (§\\mathbf{P}^{-1}§ namiesto §\\mathbf{P}§) a reťazí sa (súčin matíc podobnosti).",
    shortProof("""Reflexivita: §\mathbf{A}=\mathbf{E}^{-1}\mathbf{A}\mathbf{E}§ a §\mathbf{E}§ je regulární. Symetrie: z §\mathbf{A}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ vynásobením §\mathbf{P}§ zleva a §\mathbf{P}^{-1}§ zprava je §\mathbf{B}=\mathbf{P}\mathbf{A}\mathbf{P}^{-1}=(\mathbf{P}^{-1})^{-1}\mathbf{A}\mathbf{P}^{-1}§ a §\mathbf{P}^{-1}§ je regulární. Tranzitivita: z §\mathbf{A}=\mathbf{P}^{-1}\mathbf{B}\mathbf{P}§ a §\mathbf{B}=\mathbf{Q}^{-1}\mathbf{C}\mathbf{Q}§ je §\mathbf{A}=\mathbf{P}^{-1}\mathbf{Q}^{-1}\mathbf{C}\mathbf{Q}\mathbf{P}=(\mathbf{Q}\mathbf{P})^{-1}\mathbf{C}(\mathbf{Q}\mathbf{P})§ a §\mathbf{Q}\mathbf{P}§ je regulární jako součin regulárních. Tranzitivitu v tvare zo skúšky 19. 1. 2026 (cez maticu §\mathbf{H}§) dokazuješ v dôkaze „Dve matice podobné tej istej H sú podobné“.""", "Kleprlík, 11. prednáška (1:12:55–1:17:00); skriptá ho nechávajú čitateľovi; Krásenský, 12. prednáška: „klidně to můžeme zkoušet“ (7:58), „důkaz je na půl řádku“ (8:34)"),
    short = "o vlastnostiach relácie podobnosti",
)

internal val k6tDeterminant = Theorem(
    "la1-k6-t-determinant",
    "Podobné matice majú rovnaký determinant",
    "Skriptá, Věta 6.28",
    wording(listOf(p("""Jsou-li matice §\mathbf{A}§ a §\mathbf{B}§ podobné,""")), listOf(p("""potom mají stejný determinant.""")), core = """\det\mathbf{A}=\det\mathbf{B}"""),
    "Determinant sa podobnosťou nemení. Opačne to neplatí: rovnaký determinant podobnosť nezaručí, ale rôzne determinanty ju vylúčia.",
    proved(k6pDeterminant),
    note = "Na skúške „Dokažte, že máme-li dvě podobné matice A a B, potom mají stejný determinant. Pokud použijete nějakou vlastnost podobných matic, dokažte i tu.“ za 4 až 7 b (11. 1. 2024 Stirling a Heine, 19. 12. 2024, 19. 1. 2026).",
    short = "o determinante podobných matíc",
)

internal val k6tPodobne = Theorem(
    "la1-k6-t-podobne",
    "Vlastnosti podobných matíc",
    "Skriptá, Věta 6.29",
    wording(
        listOf(p("""Mějme dvě podobné matice §\mathbf{A},\mathbf{B}\in \mathbb{C}^{n,n}§. Potom platí následující tvrzení.""")),
        listOf(
            i("""Charakteristické polynomy obou matic jsou shodné, tj. §p_\mathbf{A} = p_\mathbf{B}§."""),
            i("""Spektra obou matic jsou stejná, tj. §\sigma(\mathbf{A}) = \sigma(\mathbf{B})§."""),
            i("""Je-li §\lambda§ vlastní číslo matice §\mathbf{A}§, potom algebraická násobnost vůči §\mathbf{A}§ i §\mathbf{B}§ je stejná."""),
            i("""Je-li §\lambda§ vlastní číslo matice §\mathbf{A}§, potom geometrická násobnost vůči §\mathbf{A}§ i §\mathbf{B}§ je stejná."""),
        ),
        core = """\begin{aligned}&p_\mathbf{A}=p_\mathbf{B},\ \sigma(\mathbf{A})=\sigma(\mathbf{B}),\\&\nu_a,\ \nu_g\text{ rovnaké}\end{aligned}""",
    ),
    "Podobné matice majú rovnaký charakteristický polynóm, a preto aj spektrum a §\\nu_a§; rovnaké majú aj §\\nu_g§. Keď sa niečo z toho líši, podobné nie sú. Vlastné vektory rovnaké mať nemusia.",
    proved(k6pPolynomPodobnych, k6pNuGPodobnych),
    note = "Na skúške dôkaz rovnakého spektra (14. 1. a 26. 1. 2026, 7 b), algebraickej (4. 1. a 31. 1. 2024) a geometrickej násobnosti (4. 1. 2024, 15. 1. 2025), s pokynom dokázať aj každú použitú vlastnosť podobných matíc. 7. 2. 2024: „Napište alespoň 4 různé vlastnosti, které mají podobné matice nutně stejné“ (determinant, hodnosť, charakteristický polynóm, spektrum, §\\nu_a§, §\\nu_g§, diagonalizovateľnosť); 31. 1. 2024: „vlastnost, kterou nemusí mít podobné matice stejnou“ (napríklad vlastné vektory či samotné prvky matice). Krásenský (11. 12.) o bode 1: „tenhle důkaz po vás rozhodně v písemce můžeme chtít“; kto dokazuje rovnaké spektrum, dokáže najprv bod 1.",
    short = "o vlastnostiach podobných matíc",
)

internal val k6tCastocna = Theorem(
    "la1-k6-t-castocna",
    "Čiastočná diagonalizácia",
    "Skriptá, Tvrzení 6.32",
    wording(
        listOf(p("""Mějme matici §\mathbf{A}\in \mathbb{C}^{n,n}§ a §k\in \hat n§.""")),
        listOf(
            p("""Existuje-li lineárně nezávislý soubor §(\mathbf{x}_1, \dots, \mathbf{x}_n)§ a vlastní čísla (ne nutně různá) §\lambda_1, \dots, \lambda_k§ této matice taková, že pro každé §i\in \hat k§ je §\mathbf{x}_i§ vlastní vektor k vlastnímu číslu §\lambda_i§, potom existuje matice §\mathbf{B}§, která má v prvních §k§ sloupcích nuly kromě prvků na diagonále, kde má postupně §\lambda_1, \lambda_2, \dots \lambda_k§, která je podobná §\mathbf{A}§. Neboli §\mathbf{A}§ je podobná nějaké matici ve tvaru"""),
            b("""\mathbf{B}=\begin{pmatrix}\lambda_1& 0 & \cdots& 0&*&\cdots&*\\0 & \lambda_2 & \cdots& 0&*&\cdots&*\\\vdots & \ddots& \ddots &\vdots&\vdots&\ddots&\vdots\\0 &\cdots& \cdots &\lambda_k&*&\cdots&*\\\vdots & \ddots &\ddots &\vdots&\vdots&\ddots&\vdots\\0 & \cdots& \cdots& 0&*&\cdots&*\end{pmatrix}\,."""),
        ),
    ),
    "Ak poznáš §k§ vlastných vektorov a doplníš ich na bázu, matica s touto bázou v stĺpcoch prevedie §\\mathbf{A}§ na podobnú, ktorá má v prvých §k§ stĺpcoch len vlastné čísla na diagonále.",
    shortProof("""Položme §\mathbf{P}=(\mathbf{x}_1\ \mathbf{x}_2\ \cdots\ \mathbf{x}_n)§. Jelikož matice §\mathbf{P}§ obsahuje ve svých sloupcích LN soubor, je regulární. Ukážeme, že §\mathbf{B}:=\mathbf{P}^{-1}\mathbf{A}\mathbf{P}§ je v požadovaném tvaru. Z vlastnosti maticového násobení obdržíme §\mathbf{A}\mathbf{P}=(\lambda_1\mathbf{x}_1\ \cdots\ \lambda_k\mathbf{x}_k\ \mathbf{A}\mathbf{x}_{k+1}\ \cdots\ \mathbf{A}\mathbf{x}_n)§. Jelikož je §\mathbf{P}^{-1}\mathbf{P}=\mathbf{E}§, pro §i§-tý sloupec platí §\mathbf{P}^{-1}\mathbf{x}_i=\mathbf{e}_i§. Tedy §\mathbf{P}^{-1}\mathbf{A}\mathbf{P}=(\lambda_1\mathbf{e}_1\ \cdots\ \lambda_k\mathbf{e}_k\ \mathbf{P}^{-1}\mathbf{A}\mathbf{x}_{k+1}\ \cdots\ \mathbf{P}^{-1}\mathbf{A}\mathbf{x}_n)§, což je matice v požadovaném tvaru.""", "Skriptá, dôkaz Tvrzení 6.32 (zhrnutý)"),
    note = "Na skúške 7. 2. 2024 (Tarski), príklad 4 C za 9 b: formulácia a dôkaz tvrdenia o čiastočnej diagonalizácii. Krásenský ho 11. 12. dokázal, formuláciu ale „po vás asi nebudeme úplně chtít“. Skriptá aj prednáška ním dokazujú Větu 6.11 (§\\nu_g\\leq\\nu_a§) a to, že báza z vlastných vektorov dá diagonalizovateľnosť.",
    short = "o čiastočnej diagonalizácii",
)

internal val k6tLnVektory = Theorem(
    "la1-k6-t-ln-vektory",
    "Vlastné vektory k rôznym vlastným číslam sú LN",
    "Skriptá, Lemma 6.35",
    wording(
        listOf(p("""Nechť §\mathbf{A} \in \mathbb{C}^{n,n}§ a §\lambda_{1},\dots,\lambda_{k}§ jsou navzájem různá vlastní čísla matice §\mathbf{A}§, a nechť pro každé §i\in\hat{k}§ označuje §\mathbf{x}_{i}§ vlastní vektor §\mathbf{A}§ příslušející vlastnímu číslu §\lambda_{i}§.""")),
        listOf(p("""Potom je soubor §(\mathbf{x}_1, \ldots, \mathbf{x}_k)§ LN.""")),
    ),
    "Vlastné vektory rôznych vlastných čísel sú vždy LN. Na skúške sa jeho myšlienka využíva pri vlastných číslach 3 a 4.",
    shortProof("""Indukcí podle délky souboru. Soubor §(\mathbf{x}_1)§ je LN, protože vlastní vektor je nenulový. Je-li §(\mathbf{x}_1,\ldots,\mathbf{x}_{j-1})§ LN a §\alpha_1\mathbf{x}_1+\dots+\alpha_j\mathbf{x}_j=\theta§, přenásobením maticí §\mathbf{A}§ dostaneme §\alpha_1\lambda_1\mathbf{x}_1+\dots+\alpha_j\lambda_j\mathbf{x}_j=\theta§ a přenásobením původní rovnosti číslem §\lambda_j§ rovnost §\alpha_1\lambda_j\mathbf{x}_1+\dots+\alpha_j\lambda_j\mathbf{x}_j=\theta§. Odečtením §\alpha_1(\lambda_1-\lambda_j)\mathbf{x}_1+\dots+\alpha_{j-1}(\lambda_{j-1}-\lambda_j)\mathbf{x}_{j-1}=\theta§, a z indukčního předpokladu a §\lambda_\ell\neq\lambda_j§ plyne §\alpha_\ell=0§ pro §\ell\in\widehat{j-1}§. Pak §\alpha_j\mathbf{x}_j=\theta§ a z §\mathbf{x}_j\neq\theta§ i §\alpha_j=0§.""", "Skriptá, dôkaz Lemmatu 6.35 (zhrnutý)"),
    note = "Na skúške v konkrétnom tvare: §(\\mathbf{v},\\mathbf{w})§ k číslam 3 a 4 (17. 1. 2024, 7 b), báza §(\\mathbf{x},\\mathbf{y})§ k číslu 3 a §\\mathbf{w}§ k číslu 4 (27. 1. 2025, 7 b, s hintom na toto lemma; podobná úloha 17. 12. 2025). Oba sú dôkazy riadok po riadku. Krásenský lemma 11. 12. len vyslovil; jeho všeobecný dôkaz „není to to, z čeho bychom nějak zkoušeli“.",
    short = "o LN vlastných vektorov",
)

internal val k6tRozneCisla = Theorem(
    "la1-k6-t-rozne-cisla",
    "n rôznych vlastných čísel zaručí diagonalizovateľnosť",
    "Skriptá, Důsledek 6.36",
    wording(
        listOf(),
        listOf(
            p("""Má-li matice §\mathbf{A}\in \mathbb{C}^{n,n}§ §n§ různých vlastních čísel §\lambda_1,\dots,\lambda_n\in \mathbb{C}§, potom §\mathbf{A}§ je podobná diagonální matici §\mathbf{D}§ s vlastními čísly na diagonále"""),
            b("""\mathbf{D}=\begin{pmatrix}\lambda_1 & 0 & \dots &0\\0&\lambda_2& \ddots &\vdots\\\vdots&\ddots &\ddots &0\\0&\cdots &0 &\lambda_n\end{pmatrix}\,."""),
        ),
    ),
    "Keď má matica §n§ rôznych vlastných čísel, je diagonalizovateľná bez ďalšieho počítania. Opačne to neplatí: aj §\\mathbf{E}§ je diagonalizovateľná.",
    shortProof("""Najdeme-li ke každému vlastnímu číslu §\lambda_i§ vlastní vektor §\mathbf{x}_i§, bude díky Lemmatu 6.35 soubor §(\mathbf{x}_1,\dots, \mathbf{x}_n)§ LN. Z Tvrzení 6.32 potom přímo plyne, že matice §\mathbf{A}§ je podobná matici §\mathbf{D}§.""", "Skriptá, dôkaz Důsledku 6.36"),
    note = "Krásenský (11. 12.) to dokázal cez násobnosti: §n§ rôznych koreňov má každý §\\nu_a=1§, preto aj §\\nu_g=1§ (Důsledek 6.39).",
    short = "o diagonalizovateľnosti matice s n vlastnými číslami",
)

internal val k6tDiagonalizovatelnost = Theorem(
    "la1-k6-t-diagonalizovatelnost",
    "Kedy je matica diagonalizovateľná",
    "Skriptá, Věta 6.37",
    wording(
        listOf(p("""Mějme matici §\mathbf{A}\in \mathbb{C}^{n,n}§. Potom následující tvrzení jsou ekvivalentní.""")),
        listOf(
            i("""§\mathbf{A}§ je diagonalizovatelná."""),
            i("""Součet geometrických násobností je §n§. Neboli §\sum_{\lambda\in \sigma(\mathbf{A})}\nu_g(\lambda)=n§."""),
            i("""Existuje báze §\mathbb{C}^n§ obsahující pouze vlastní vektory matice §\mathbf{A}§."""),
        ),
    ),
    "Diagonalizovateľná je práve vtedy, keď sa z vlastných vektorov dá zostaviť báza §\\mathbb{C}^n§, teda keď §\\nu_g§ dajú spolu §n§.",
    shortProof("""1 ⇒ 2 plyne z bodu 4. Pozorování 6.34. 2 ⇒ 3: báze vlastních podprostorů jednotlivých vlastních čísel dají dohromady soubor o §n§ prvcích; je LN: v lineární kombinaci rovné §\theta§ sečteme členy z každého vlastního podprostoru do §\mathbf{u}_i§; nenulové §\mathbf{u}_i§ by byly vlastní vektory k různým vlastním číslům s nulovým součtem, což Lemma 6.35 vylučuje, takže všechna §\mathbf{u}_i=\theta§ a z lineární nezávislosti bází jsou všechny koeficienty nulové. 3 ⇒ 1 plyne přímo z Tvrzení 6.32.""", "Skriptá, dôkaz Věty 6.37 (zhrnutý)"),
    note = "Na skúške 6. 1. 2025 (bonus): „Dokažte, že existuje báze §\\mathbb{C}^4§ složená z vlastních vektorů matice §\\mathbf{A}§“ pri §\\sigma(\\mathbf{A})=\\{2,4\\}§, §\\nu_g(2)=1§, §\\nu_g(4)=3§, priamo, bez diagonalizovateľnosti (idea 2 ⇒ 3).",
    short = "o diagonalizovateľnosti",
)

internal val k6tDiagonalizovatelnostC = Theorem(
    "la1-k6-t-diagonalizovatelnost-c",
    "Diagonalizovateľnosť komplexných matíc",
    "Skriptá, Věta 6.38",
    wording(
        listOf(),
        listOf(
            p("""Matice §\mathbf{A}\in\mathbb{C}^{n,n}§ je diagonalizovatelná, právě když každé z vlastních čísel §\lambda§ matice §\mathbf{A}§ má stejnou algebraickou a geometrickou násobnost, tj."""),
            b("""\big(\forall \lambda\in\sigma(\mathbf{A})\big)\big(\nu_{a}(\lambda) = \nu_{g}(\lambda)\big)."""),
        ),
        core = """\mathbf{A}\text{ diagonalizovateľná}\Leftrightarrow(\forall\lambda\in\sigma(\mathbf{A}))(\nu_a(\lambda)=\nu_g(\lambda))""",
    ),
    "Toto je test zo skúšky: pri každom vlastnom čísle porovnaj §\\nu_g§ s §\\nu_a§. Stačí jedno, kde §\\nu_g<\\nu_a§, a matica diagonalizovateľná nie je.",
    shortProof("""Pokud je matice diagonalizovatelná, tak z Pozorování 6.34 už víme, že pro každé vlastní číslo jsou geometrické a algebraické násobnosti stejné. Naopak předpokládejme, že pro každé vlastní číslo jsou geometrické a algebraické násobnosti stejné. Potom z Věty 6.22 víme, že součet algebraických násobností vlastních čísel je §n§. Díky předpokladu je tedy také i součet geometrických násobností roven §n§. Dle předchozí věty je proto matice diagonalizovatelná.""", "Skriptá, dôkaz Věty 6.38"),
    note = "Príklad 1 skúšky „Dále rozhodněte, zda je tato matice diagonalizovatelná“ (4. 1. 2024 až 26. 1. 2026): jedno platné odôvodnenie je porovnanie §\\nu_g§ a §\\nu_a§. Krásenský (11. 12.) ho pridal k Větě 6.37 ako bod 2' a nazval ho najpraktickejším kritériom; že je ekvivalentný so súčtom §\\nu_g§ rovným §n§ (cez §\\sum\\nu_a=n§ a §\\nu_g\\leq\\nu_a§), „chceme, abyste chápali“.",
    short = "o diagonalizovateľnosti komplexných matíc",
)

internal val k6tJednoduche = Theorem(
    "la1-k6-t-jednoduche",
    "Jednoduché korene zaručia diagonalizovateľnosť",
    "Skriptá, Důsledek 6.39",
    wording(
        listOf(p("""Nechť §\mathbf{A} \in \mathbb{C}^{n,n}§ a""")),
        listOf(b("""\big(\forall \lambda\in\sigma(\mathbf{A})\big)\big(\nu_{a}(\lambda)=1\big),"""), p("""potom je §\mathbf{A}§ diagonalizovatelná.""")),
    ),
    "Keď sú všetky korene charakteristického polynómu jednoduché, matica je diagonalizovateľná: §1\\leq\\nu_g\\leq\\nu_a=1§.",
    shortProof("""Geometrická násobnost vlastního čísla §\lambda§ splňuje §1 \leq \nu_g(\lambda) \leq \nu_a(\lambda)§ (Věta 6.11). Proto v uvažovaném případě platí §\nu_g(\lambda) = \nu_a(\lambda) = 1§. Tedy algebraická a geometrická násobnost se shoduje a §\mathbf{A}§ je diagonalizovatelná podle předchozí věty.""", "Skriptá, dôkaz Důsledku 6.39"),
    short = "o diagonalizovateľnosti matice s jednoduchými koreňmi",
)

internal val K6DiagTheorems = listOf(k6tEkvivalencia, k6tDeterminant, k6tPodobne, k6tCastocna, k6tLnVektory, k6tRozneCisla, k6tDiagonalizovatelnost, k6tDiagonalizovatelnostC, k6tJednoduche)
