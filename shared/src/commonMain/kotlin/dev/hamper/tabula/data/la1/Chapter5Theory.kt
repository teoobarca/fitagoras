package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*

/*
 * Kapitola 5 "Determinant matice" (chap-06.woo), as the lectures took it by 2. 12. 2026: permutations and their sign,
 * the definition of the determinant, its behaviour under GEM, regularity, product, inverse and transpose, and the expansion
 * along a row or a column (Věta 5.34, lectured 1. and 2. 12. as a tool, its wording not required). The adjugate and
 * Cramer's rule are in the textbook's appendix and were lectured nowhere (data/Courses.kt, LecturesCheckedAt).
 * Numbering: one counter per chapter (kurz/la1/cisla.tsv). \mA of the source is written \mathbf{A}, \N is \mathbb{N}.
 */

/* ---- definitions ----------------------------------------------------------------------------------------------- */

internal val k5Permutacia = Concept(
    id = "la1-k5-permutacia", name = "Permutácia", src = "Skriptá, Definice 5.1",
    czech = listOf(
        p("""Buď §n\in\mathbb{N}§. Každé zobrazení §\pi: \hat{n} \rightarrow \hat{n}§, které je bijekcí, nazýváme **permutací množiny** §\hat{n}§. Množinu všech permutací množiny §\hat{n}§ značíme symbolem §S_{n}§."""),
    ),
    why = listOf(
        w("""§\hat{n}§""", """Skratka kurzu pre §\{1,2,\dots,n\}§ (text pred Definíciou 5.1). Permutujeme len čísla od §1§ po §n§."""),
        w("""zobrazení §\pi: \hat{n} \rightarrow \hat{n}§, které je bijekcí""", """Každé číslo sa zobrazí na jedno číslo z §\hat{n}§ a každé je obrazom práve jedného. Klouda: „každý z těch čísel je tam právě jednou“."""),
        w("""§S_{n}§""", """Množina všetkých permutácií §\hat{n}§. Má §n!§ prvkov, pri §n=5§ už §120§."""),
    ),
    judge = listOf(
        j("""§\pi=(3,2,1)\in S_3§, teda §\pi(1)=3§, §\pi(2)=2§, §\pi(3)=1§""", true, """Bijekcia §\hat{3}\to\hat{3}§: každé z čísel §1,2,3§ je obrazom práve raz (Příklad 5.2).""", """Je to permutácia: každé číslo z §\hat{3}§ sa v zápise objaví práve raz, takže zobrazenie je bijekcia."""),
        j("""§(2,2,1)§ ako permutácia množiny §\hat{3}§""", false, """Číslo §2§ je obrazom dvoch čísel a §3§ žiadneho: zobrazenie nie je prosté ani na.""", """Nie je to permutácia: bijekcia nesmie zobraziť dve čísla na to isté, a tu §\pi(1)=\pi(2)=2§."""),
        j("""§(1,2,4)§ ako permutácia množiny §\hat{3}§""", false, """§4\notin\hat{3}§: zobrazenie nejde z §\hat{3}§ do §\hat{3}§.""", """Nie je: hodnoty musia byť z §\hat{3}=\{1,2,3\}§, a §4§ tam nie je."""),
        j("""Identita §e=(1,2,\dots,n)\in S_n§""", true, """Identické zobrazenie je bijekcia, každé číslo ostane na mieste.""", """Je to permutácia, aj keď nič neprehodí: identické zobrazenie §\hat{n}\to\hat{n}§ je bijekcia."""),
        j("""§\pi=(3,1,5,2,4)\in S_5§ je vektor z §\mathbb{R}^5§""", false, """Je to zobrazenie, zápis §n§-ticou je len skrátený zápis jeho hodnôt. Slajdy: „Permutace není prvek §T^n§!“""", """Nie: zápis vyzerá ako vektor, ale permutácia je zobrazenie. Sčítať ani násobiť skalárom ho nemá zmysel, skladá sa."""),
    ),
    units = listOf("§n\\in\\mathbb{N}§", "Zobrazenie §\\pi:\\hat{n}\\to\\hat{n}§", "Je bijekcia", "§S_n§: množina všetkých permutácií §\\hat{n}§"),
    ask = "Definujte permutaci množiny §\\hat{n}§ a množinu §S_n§.",
    question = "Je to permutácia?",
    short = "permutácie",
)

internal val k5Varovanie57 = Quote("Skriptá, Varování 5.7",
    listOf(p("""Pozor! Je důležité rozlišovat mezi pojmy inverze permutace (inverzní zobrazení k permutaci) a inverze **v** permutaci (jisté konstatování o dané permutaci).""")))

internal val k5Znamienko = Concept(
    id = "la1-k5-znamienko", name = "Inverzia v permutácii a znamienko", src = "Skriptá, Definice 5.6",
    czech = listOf(
        p("""Nechť §\pi\in S_{n}§. Každou dvojici §(\pi(i), \pi(j))§ takovou, že §i,j\in\hat{n}§ a"""),
        b("""i < j \quad\text{a}\quad \pi(i) > \pi(j)"""),
        p("""nazýváme **inverzí v permutaci** §\pi§. Číslo §(-1)^{I_{\pi}}§, kde §I_{\pi}§ je počet inverzí v §\pi§, nazýváme **znaménko (signum)** permutace §\pi§, značíme §\sgn \pi§."""),
    ),
    why = listOf(
        w("""§i < j§ a §\pi(i) > \pi(j)§""", """V zápise §\pi=(\pi(1),\dots,\pi(n))§ stojí väčšie číslo pred menším. Kleprlík: „dvojka předběhla jedničku“."""),
        w("""dvojici §(\pi(i), \pi(j))§""", """Inverzia je dvojica hodnôt v zápise, nie inverzné zobrazenie §\pi^{-1}§ (Varování 5.7)."""),
        w("""§(-1)^{I_{\pi}}§""", """Párny počet inverzií dá §1§, nepárny §-1§. Znamienko je vždy jedno z týchto dvoch čísel."""),
    ),
    judge = listOf(
        j("""§(5,2)§ je inverzia v §\pi=(3,1,5,2,4)\in S_5§""", true, """§5§ stojí pred §2§ a §5>2§.""", """Je: väčšie číslo §5§ stojí v zápise pred menším §2§."""),
        j("""§(1,2)§ je inverzia v §\pi=(3,1,5,2,4)\in S_5§""", false, """§1§ stojí pred §2§ a §1<2§: poradie je správne.""", """Nie je: menšie číslo stojí pred väčším, ako v identite."""),
        j("""§\sgn(3,1,5,2,4)=1§ pre §(3,1,5,2,4)\in S_5§""", true, """Inverzie sú §(3,1),(3,2),(5,2),(5,4)§, ich počet §4§ je párny (Příklad 5.8).""", """Platí: štyri inverzie, §(-1)^4=1§."""),
        j("""§\sgn(2,1,3)=1§ pre §(2,1,3)\in S_3§""", false, """Jediná inverzia §(2,1)§, preto §\sgn=(-1)^1=-1§.""", """Nie: inverzia je jedna, nepárny počet dá §-1§."""),
        j("""§\sgn e=1§ pre identitu §e=(1,2,\dots,n)\in S_n§""", true, """Identita nemá žiadnu inverziu, §(-1)^0=1§ (Příklad 5.9).""", """Platí: v identite je všetko zoradené, inverzií je §0§."""),
    ),
    units = listOf("§\\pi\\in S_n§", "Inverzia: dvojica §(\\pi(i),\\pi(j))§ s §i<j§ a §\\pi(i)>\\pi(j)§", "§I_\\pi§ je počet inverzií v §\\pi§", "§\\sgn\\pi=(-1)^{I_\\pi}§"),
    ask = "Definujte inverzi v permutaci a znaménko permutace.",
    question = "Sedí to s definíciou inverzie a znamienka?",
    short = "znamienka permutácie",
    remarks = listOf(k5Varovanie57),
)

internal val k5Varovanie515 = Quote("Skriptá, Varování 5.15",
    listOf(
        p("""Hned na tomto místě zdůrazněme, že analog křížového, ani Sarrusova, pravidla **neplatí** pro matice větších rozměrů. Jako příklad vezměme matici"""),
        b("""\mathbf{A} = \begin{pmatrix} 0 & 1 & 0 & 0 \\ 1 & 0 & 0 & 0 \\ 0 & 0 & 1 & 0 \\ 0 & 0 & 0 & 1 \end{pmatrix}\softbreak[1]\in \mathbb{R}^{4,4}."""),
        p("""Jediná permutace §\pi \in S_4§, která nám dá nenulový sčítanec v definiční sumě je §\pi = (2, 1, 3, 4)§. Tato permutace má znaménko rovné §-1§, a proto §\det \mathbf{A} = -1\cdot 1^4 = -1§. Kdybychom ovšem brali pouze „křížové“ součiny prvků, dostali bychom §\det \mathbf{A} = 0§."""),
        p("""To by nemělo být překvapivé. Křížem na způsob Sarrusova pravidla vyčerpáme v tomto případě pouze §4+4=8§ permutací. Množina §S_4§ má ale §4! = 24§ prvků!"""),
    ))

internal val k5Determinant = Concept(
    id = "la1-k5-determinant", name = "Determinant", src = "Skriptá, Definice 5.12",
    czech = listOf(
        p("""Buď §\mathbf{A}§ matice z §T^{n,n}§. **Determinant** matice §\mathbf{A}§ je prvek z §T§ definovaný vztahem"""),
        b("""\det \mathbf{A} \softbreak[1]= \sum_{\pi\in S_n} \sgn(\pi)\,\softbreak[2]a_{1,\pi(1)}a_{2,\pi(2)}\cdots a_{n,\pi(n)}."""),
    ),
    why = listOf(
        w("""§\mathbf{A}§ matice z §T^{n,n}§""", """Determinant má len štvorcová matica. Krásenský: od determinantu „úplně o všech maticích se předpokládá, že jsou čtvercové“."""),
        w("""prvek z §T§""", """Determinant je číslo z telesa a počíta sa v ňom: nad §\mathbb{Z}_7§ modulo §7§."""),
        w("""§\sum_{\pi\in S_n}§""", """Jeden sčítanec za každú permutáciu, spolu §n!§ sčítancov."""),
        w("""§a_{1,\pi(1)}a_{2,\pi(2)}\cdots a_{n,\pi(n)}§""", """Z riadku §k§ sa berie prvok zo stĺpca §\pi(k)§. Lebo §\pi§ je bijekcia, je v súčine z každého riadku aj z každého stĺpca práve jeden prvok."""),
        w("""§\sgn(\pi)§""", """Rozhodne, či sčítanec ide do súčtu s plusom, alebo s mínusom (Definice 5.6)."""),
    ),
    judge = listOf(
        j("""§a_{13}a_{22}a_{31}§ je pre §\mathbf{A}\in T^{3,3}§ súčin zo sčítanca §\det\mathbf{A}§""", true, """Patrí permutácii §(3,2,1)§: z každého riadku aj stĺpca jeden prvok. Má tri inverzie, ide s mínusom.""", """Je: riadky §1,2,3§ a stĺpce §3,2,1§, každý práve raz, to je permutácia §(3,2,1)§."""),
        j("""§a_{11}a_{21}a_{33}§ je pre §\mathbf{A}\in T^{3,3}§ súčin zo sčítanca §\det\mathbf{A}§""", false, """Dva prvky z prvého stĺpca: žiadna permutácia nezobrazí §1§ aj §2§ na §1§.""", """Nie je: stĺpcové indexy §1,1,3§ sa opakujú, a sčítanec má z každého stĺpca práve jeden prvok."""),
        j("""Pre §\mathbf{A}\in T^{4,4}§ má súčet v definícii §\det\mathbf{A}§ §24§ sčítancov""", true, """Sčítanec za každú permutáciu z §S_4§, a tých je §4!=24§.""", """Platí: §|S_4|=4!=24§. Šesť ich má matica §3\times 3§."""),
        j("""§\det\mathbf{A}§ pre §\mathbf{A}\in\mathbb{R}^{2,3}§""", false, """Definícia je pre §\mathbf{A}\in T^{n,n}§; obdĺžniková matica determinant nemá.""", """Nie je definovaný: matica nie je štvorcová, permutácia by musela ísť z §\hat{2}§ do §\hat{3}§."""),
        j("""Determinant matice z §\mathbb{Z}_5^{3,3}§ je prvok §\mathbb{Z}_5§""", true, """Determinant je prvok telesa §T§ a súčty aj súčiny sa počítajú v ňom.""", """Platí: všetky operácie sú v §\mathbb{Z}_5§, výsledok je z §\{0,1,2,3,4\}§."""),
    ),
    units = listOf("§\\mathbf{A}\\in T^{n,n}§", "Prvok z §T§", "Súčet cez všetky §\\pi\\in S_n§", "Sčítanec §\\sgn(\\pi)\\,a_{1,\\pi(1)}a_{2,\\pi(2)}\\cdots a_{n,\\pi(n)}§"),
    extra = listOf("Keď zadanie chce „vysvětlete všechny pojmy v definici použité“: permutácia a §S_n§ (Definice 5.1), inverzia v permutácii a znamienko (Definice 5.6). Krásenský: „to ve skutečnosti je asi pět definic“."),
    trap = Trap("Determinant je součin prvků na diagonále.", "Platí pre hornú trojuholníkovú maticu (Věta 5.17, bod 2), všeobecne nie. Definícia je súčet §n!§ sčítancov cez celé §S_n§.", "Definice 5.12"),
    ask = "Definujte determinant matice.",
    question = "Sedí to s definíciou determinantu?",
    short = "determinantu",
    remarks = listOf(k5Varovanie515),
)

internal val K5Concepts = listOf(k5Permutacia, k5Znamienko, k5Determinant)

/* ---- proofs ---------------------------------------------------------------------------------------------------- */

internal val k5pRegularita = Proof(
    "la1-k5-p-regularita",
    "Regulárna práve vtedy, keď má nenulový determinant",
    "Skriptá, Věta 5.24 a jej dôkaz; Krásenský, 10. prednáška; skúšky 4. 1. 2024 až 14. 1. 2026 („Čemu se rovná determinant singulární matice? Dokažte své tvrzení.“)",
    null,
    null,
    m("""Myšlienka: kroky GEM nemenia, či je determinant nulový. Regulárnu maticu GEM dovedie na §\mathbf{E}§, singulárnu na maticu s nulovým riadkom. Nech §\mathbf{A}\in T^{n,n}§."""),
    listOf(
        r("Kam dovedie GEM regulárnu §\\mathbf{A}§?", 1,
            c("""§\mathbf{A}\sim\mathbf{E}§, preto §\det\mathbf{A}=\det\mathbf{E}§.""", """GEM determinant mení: (G1) znamienko, (G2) násobí číslom. Rovnosť determinantov z §\mathbf{A}\sim\mathbf{E}§ neplynie."""),
            c("""§h(\mathbf{A})=n§, preto sa dá GEM previesť na jednotkovú maticu: §\mathbf{A}\sim\mathbf{E}§ (Věta 3.35)."""),
            c("""§\det\mathbf{A}\neq 0§ podľa definície regulárnej matice.""", """Definícia regulárnej matice hovorí o inverznej matici (Definice 3.23), nie o determinante. Klouda: „To není definice, to je prostě ekvivalentní vlastnost.“"""),
            given = "(⇒): nech §\\mathbf{A}§ je regulárna."),
        r("Čo z toho pre §\\det\\mathbf{A}§?", 2,
            c("""§\det\mathbf{A}=1§""", """GEM môže zmeniť hodnotu aj znamienko. Z §\det\mathbf{E}=1§ plynie len, že §\det\mathbf{A}§ nie je nula."""),
            c("""§\det\mathbf{A}\neq 0§, lebo §\mathbf{A}§ nemá nulový riadok.""", """Matica bez nulového riadku môže mať nulový determinant, napríklad s dvoma rovnakými riadkami (Věta 5.19, bod 1)."""),
            c("""§\det\mathbf{E}=1\neq 0§ a kroky GEM nenulovosť zachovávajú (Důsledek 5.21, bod 3), preto §\det\mathbf{A}\neq 0§.""")),
        r("(⇐) Obmenou: nech §\\mathbf{A}§ nie je regulárna. Čo urobí GEM?", 0,
            c("""§h(\mathbf{A})<n§, preto ju GEM prevedie na maticu §\mathbf{B}§ s nulovým posledným riadkom."""),
            c("""GEM ju prevedie na §\mathbf{E}§.""", """Na jednotkovú maticu sa dá upraviť len regulárna matica (Věta 3.35)."""),
            c("""§\mathbf{A}§ má nulový riadok.""", """Nemusí: §\begin{pmatrix}1&1\\1&1\end{pmatrix}\in T^{2,2}§ ho nemá a regulárna nie je. Nulový riadok vznikne až po odčítaní prvého riadku od druhého."""),
            given = "(⇐): dokážem obmenu, teda ak §\\mathbf{A}§ nie je regulárna, tak §\\det\\mathbf{A}=0§."),
        r("Dokonči.", 1,
            c("""§\det\mathbf{A}=\det\mathbf{B}=0§, lebo GEM determinant nemení.""", """GEM determinant mení. Nulu však zachová, lebo ho mení len o nenulový násobok (Důsledek 5.21, bod 3)."""),
            c("""§\det\mathbf{B}=0§ pre nulový riadok (Věta 5.17, bod 1) a GEM nenulovosť zachováva (Důsledek 5.21, bod 3), preto §\det\mathbf{A}=0§."""),
            c("""§\det\mathbf{A}=0§, ale len nad §\mathbb{R}§.""", """Dôkaz nepoužil nič o konkrétnom telese, platí nad každým §T§.""")),
    ),
    m("""Matica §\mathbf{A}\in T^{n,n}§ je regulárna práve vtedy, keď §\det\mathbf{A}\neq 0§."""),
    listOf("Oba smery: regulárna §\\Rightarrow§ nenulový, nie regulárna §\\Rightarrow§ nulový", "Regulárna: §h(\\mathbf{A})=n§, §\\mathbf{A}\\sim\\mathbf{E}§, §\\det\\mathbf{E}=1§", "GEM zachováva nenulovosť determinantu (Důsledek 5.21, bod 3)", "Nie regulárna: GEM dá nulový riadok, jeho determinant je §0§ (Věta 5.17, bod 1)"),
    goals = listOf("""Regulárna: §\mathbf{A}\sim\mathbf{E}§""", """§\det\mathbf{A}\neq 0§""", """Nie regulárna: nulový riadok""", """§\det\mathbf{A}=0§"""),
    minutes = 8,
)

internal val k5pInverzia = Proof(
    "la1-k5-p-inverzia",
    "Determinant inverznej matice",
    "Skriptá, Důsledek 5.27 a jeho dôkaz; skúšky 6. 1. 2025 a 14. 1. 2026 („Tvrzení korektně formulujte a dokažte.“)",
    null,
    null,
    m("""Myšlienka: §\mathbf{A}\mathbf{A}^{-1}=\mathbf{E}§ a determinant súčinu je súčin determinantov. Nech §\mathbf{A}\in T^{n,n}§ je regulárna."""),
    listOf(
        r("Z čoho vyjdeš?", 2,
            c("""Z §\det\mathbf{A}^{-1}=\frac{1}{\det\mathbf{A}}§.""", """To je tvrdenie, ktoré dokazuješ. Začať ním je kruh."""),
            c("""Z §\mathbf{A}^{-1}=\frac{1}{\mathbf{A}}§.""", """Maticou sa nedelí. Inverzná matica je matica s §\mathbf{A}\mathbf{A}^{-1}=\mathbf{A}^{-1}\mathbf{A}=\mathbf{E}§ (Definice 3.23)."""),
            c("""Z §\mathbf{A}\mathbf{A}^{-1}=\mathbf{E}§, čo platí pre regulárnu §\mathbf{A}§ (Definice 3.23).""")),
        r("Prejdi k determinantom.", 0,
            c("""§1=\det\mathbf{E}=\det(\mathbf{A}\mathbf{A}^{-1})=\det\mathbf{A}\cdot\det\mathbf{A}^{-1}§ (Věta 5.17 a Věta 5.25)."""),
            c("""§\det(\mathbf{A}\mathbf{A}^{-1})=\det\mathbf{A}+\det\mathbf{A}^{-1}§""", """Determinant súčinu je súčin determinantov (Věta 5.25), nie súčet."""),
            c("""§\det\mathbf{E}=n§""", """§\mathbf{E}§ je horná trojuholníková s jednotkami na diagonále, §\det\mathbf{E}=1\cdot 1\cdots 1=1§ (Věta 5.17, bod 2).""")),
        r("Dokonči.", 1,
            c("""Vydelím §\det\mathbf{A}§, deliť smiem vždy.""", """Nulou deliť nesmieš. Nenulovosť §\det\mathbf{A}§ treba zdôvodniť."""),
            c("""§\mathbf{A}§ je regulárna, preto §\det\mathbf{A}\neq 0§ (Věta 5.24). Vydelením §\det\mathbf{A}^{-1}=(\det\mathbf{A})^{-1}§."""),
            c("""Preto §\det\mathbf{A}^{-1}=-\det\mathbf{A}§.""", """Z §\det\mathbf{A}\cdot\det\mathbf{A}^{-1}=1§ plynie inverzný prvok k násobeniu, §(\det\mathbf{A})^{-1}§, nie opačný.""")),
    ),
    m("""Pre regulárnu §\mathbf{A}\in T^{n,n}§ je §\det\mathbf{A}^{-1}=(\det\mathbf{A})^{-1}§."""),
    listOf("Predpoklad: §\\mathbf{A}§ regulárna, preto §\\mathbf{A}\\mathbf{A}^{-1}=\\mathbf{E}§", "§\\det\\mathbf{E}=1§", "Determinant súčinu je súčin determinantov (Věta 5.25)", "§\\det\\mathbf{A}\\neq 0§ (Věta 5.24), preto smiem deliť"),
    goals = listOf("""§\mathbf{A}\mathbf{A}^{-1}=\mathbf{E}§""", """Determinant súčinu""", """Vydelenie §\det\mathbf{A}\neq 0§"""),
    minutes = 5,
)

internal val K5Proofs = listOf(k5pRegularita, k5pInverzia)

/* ---- theorems -------------------------------------------------------------------------------------------------- */

private const val PermsNotRequired = """Skriptá ju dokazujú v dodatku ku kapitole. Na prednáške ju všetci traja vyslovili bez dôkazu; Krásenský: „nebudeme po vás rozhodně chtít“, Klouda: „já vám to jen tak jako řeknu“."""

internal val k5tSlozenie = Theorem(
    "la1-k5-t-slozenie",
    "Znamienko zloženia permutácií",
    "Skriptá, Věta 5.47",
    wording(
        listOf(p("""Nechť §\pi,\sigma\in S_{n}§,""")),
        listOf(p("""potom platí:"""), b("""\sgn (\pi \circ \sigma) = \sgn \pi \cdot \sgn \sigma.""")),
        core = """\sgn(\pi\circ\sigma)=\sgn\pi\cdot\sgn\sigma""",
        rest = listOf(p("""Speciálně, složíme-li nějakou permutaci §\pi§ s transpozicí §\tau§, změní se znaménko:"""), b("""\sgn  (\pi \circ \tau) \softbreak[1]= \sgn  (\tau \circ \pi) \softbreak[1]= - \sgn  \pi.""")),
    ),
    "Znamienko zloženia je súčin znamienok. Prehodenie dvoch čísel (transpozícia) znamienko otočí.",
    noProof(PermsNotRequired, "Krásenský, 10. prednáška (46:14); Klouda, 9. prednáška (44:19)"),
    short = "o znamienku zloženia permutácií",
)

internal val k5tInverznaPermutacia = Theorem(
    "la1-k5-t-inverzna-permutacia",
    "Znamienko inverznej permutácie",
    "Skriptá, Důsledek 5.49",
    wording(
        listOf(),
        listOf(p("""Znaménka permutace a její inverze jsou stejná. Tj. pro libovolné §\pi \in S_n§ platí"""), b("""\sgn \pi = \sgn \pi^{-1}.""")),
    ),
    "Permutácia a jej inverzná permutácia majú rovnaký počet inverzií do párnosti, teda rovnaké znamienko.",
    shortProof("""Protože §\pi \circ \pi^{-1} = e§, pak nutně dle Věty 5.47 platí §\sgn(\pi) \cdot \sgn(\pi^{-1}) = \sgn e = 1§. Znaménko libovolné permutace je ovšem rovno §+1§ nebo §-1§, a proto odtud plyne §\sgn \pi = \sgn \pi^{-1}§.""", "Skriptá, dôkaz Důsledku 5.49"),
    note = "Krásenský (10. prednáška, 46:36): „a to byste zase jako měli umět dokázat“.",
    short = "o znamienku inverznej permutácie",
)

internal val k5tJednoduche = Theorem(
    "la1-k5-t-jednoduche",
    "Determinant jednoduchých matíc",
    "Skriptá, Věta 5.17",
    wording(
        listOf(p("""Mějme matici §\mathbf{A} \in T^{n,n}§.""")),
        listOf(
            i("""Je-li některý ze sloupců nebo řádků matice §\mathbf{A}§ nulový, pak je determinant matice §\mathbf{A}§ roven §0§."""),
            i("""Je-li matice §\mathbf{A}§ horní trojúhelníková (tj. §a_{ij} = 0§ kdykoliv §i > j§), pak"""),
            b("""\det \mathbf{A} = \prod_{i=1}^n a_{ii}."""),
        ),
    ),
    "Nulový riadok alebo stĺpec dá nulu v každom sčítanci. Pri hornej trojuholníkovej matici je nenulový nanajvýš sčítanec identity, súčin diagonály.",
    shortProof("""1. Za uvedeného předpokladu je v každém sčítanci alespoň jeden prvek, který je nulový. Suma je proto součtem §n!§ nul, což je nula. 2. Je jasné, že uvedený součin se v sumě vždy vyskytuje (odpovídá identické permutaci, která má kladné znaménko). Pro každou neidentickou permutaci §\pi§ ovšem existuje §k \in \hat n§ takové, že §k > \pi(k)§. Proto v každém sčítanci, který neodpovídá identické permutaci, je alespoň jeden prvek matice pod diagonálou, který je ale roven nule. Tedy i celý tento sčítanec musí být nulový.""", "Skriptá, dôkaz Věty 5.17"),
    note = "Každá štvorcová matica v HST je horná trojuholníková, opačne nie: Krásenský ukázal hornú trojuholníkovú maticu s nulou na diagonále, ktorá v HST nie je. Na determinant to nevadí, aj jej determinant je súčin diagonály.",
    short = "o determinante jednoduchých matíc",
)

internal val k5Poznamka520 = Quote("Skriptá, Poznámka 5.20",
    listOf(p("""Ještě, než se pustíme do důkazu této věty, čtenáři prozradíme, že analogie právě formulovaného tvrzení (i následujících tvrzení) platí také i pro sloupce. Tento fakt poplyne přímo z tvrzení a z Věty 5.28, kterou dokážeme zanedlouho.""")))

internal val k5tZakladne = Theorem(
    "la1-k5-t-zakladne",
    "Základné vlastnosti determinantu",
    "Skriptá, Věta 5.19",
    wording(
        listOf(p("""Nechť §\mathbf{A}\in T^{n,n}§.""")),
        listOf(
            i("""Obsahuje-li matice dva stejné řádky, pak je její determinant nulový."""),
            i("""Buď §\mathbf{B}§ matice, která vznikne z matice §\mathbf{A}§ vynásobením §i§-tého řádku číslem §\alpha \in T§, potom §\det \mathbf{B} = \alpha \det \mathbf{A}§."""),
            i("""Buďte §\mathbf{B}§ a §\mathbf{C}§ matice, které mají shodné prvky s maticí §\mathbf{A}§ až na §i§-tý řádek, pro který platí §\mathbf{A}_{i:} = \mathbf{B}_{i:} + \mathbf{C}_{i:}§, potom §\det \mathbf{B} + \det \mathbf{C} = \det \mathbf{A}§."""),
        ),
    ),
    "Dva rovnaké riadky dajú nulu, násobok riadku sa vytkne pred determinant a riadok rozdelený na súčet rozdelí determinant na súčet.",
    shortProof("""1. Nechť matice §\mathbf{A}§ má stejný §i§-tý a §j§-tý řádek, §i < j§. Uvažujme nějakou permutaci §\pi \in S_n§ a její sčítanec. Definujme permutaci §\sigma=\pi \circ \tau_{ij}§. Jelikož je §i§-tý a §j§-tý řádek stejný, má sčítanec permutace §\sigma§ tytéž prvky matice jako sčítanec §\pi§, a podle Lemmatu 5.11 je §\sgn(\sigma)=-\sgn(\pi)§. Tedy dvojici permutací §\pi§ a §\pi\circ \tau_{ij}§ vždy odpovídají dva sčítance, které se líší pouze ve znaménku. Množina všech permutací se rozloží právě na takové dvojice. Sčítance se tedy dohromady sečtou na nulu, a proto je determinant nulový. 2. V každém sčítanci §\det\mathbf{B}§ je právě jeden prvek §i§-tého řádku, a ten je vynásoben §\alpha§; vytknutím §\alpha§ před sumu dostaneme §\det \mathbf{B} = \alpha \det \mathbf{A}§. 3. V každém sčítanci §\det\mathbf{A}§ je §a_{i,\pi(i)}=b_{i,\pi(i)}+c_{i,\pi(i)}§; roznásobením se suma rozdělí na dvě, a to jsou §\det \mathbf{B}§ a §\det \mathbf{C}§.""", "Skriptá, dôkaz Věty 5.19 (zhrnutý); Klouda, 9. prednáška (1:04:05–1:19:05)"),
    note = "Klouda aj Krásenský dôkaz na prednáške ukázali, chcú však hlavne myšlienku: „Nechceme po vás detaily, ale ta myšlenka je vlastně podle mě pěkná“ (Krásenský). Bod 3 sa priamo nepoužíva, je to „užitečné lemma“ pre Důsledek 5.21.",
    short = "o základných vlastnostiach determinantu",
    remarks = listOf(k5Poznamka520),
)

internal val k5tGem = Theorem(
    "la1-k5-t-gem",
    "Determinant a GEM",
    "Skriptá, Důsledek 5.21",
    wording(
        listOf(p("""Nechť §\mathbf{A}\in T^{n,n}§. Následující tvrzení jsou pravdivá.""")),
        listOf(
            i("""Buď §i\neq j\in \hat n§ a §\alpha \in T§ a mějme matici §\mathbf{B}§, která má všechny řádky stejné jako §\mathbf{A}§ s výjimkou §i§-tého řádku, kde platí §\mathbf{B}_{i:} = \mathbf{A}_{i:}+\alpha\mathbf{A}_{j:}§, potom §\det \mathbf{B} = \det \mathbf{A}§. Speciálně, přičteme-li k nějakému řádku matice jiný řádek té samé matice, pak se determinant matice nezmění."""),
            i("""Buď §\mathbf{B}§ matice, která vznikne z matice §\mathbf{A}§ prohozením §i§-tého a §j§-tého sloupce (nebo řádku), §i \neq j§, potom §\det \mathbf{B} = -\det \mathbf{A}§."""),
            i("""Kroky GEM mohou měnit hodnotu i znaménko determinantu, ale ==zachovávají nenulovost==: Platí-li §\mathbf{A} \sim \mathbf{B}§, pak §\det \mathbf{A} \neq 0§, právě když §\det \mathbf{B} \neq 0§."""),
        ),
    ),
    "(G3) determinant nemení, (G1) mu otočí znamienko, (G2) ho vynásobí nenulovým číslom. Preto nula ostane nulou a nenulový nenulovým.",
    shortProof("""1. Podle 3. bodu Věty 5.19 platí §\det \mathbf{B} = \det \mathbf{A} + \det \mathbf{A}'§, kde §\mathbf{A}'§ je matice shodná s maticí §\mathbf{A}§ až na §i§-tý řádek, který je §\alpha§ násobkem §j§-tého řádku. Podle 2. bodu Věty 5.19 pak ovšem platí §\det \mathbf{A}' = \alpha \det \mathbf{A}''§, kde matice §\mathbf{A}''§ je opět shodná s maticí §\mathbf{A}§ až na §i§-tý řádek, který je roven §j§-tému řádku matice §\mathbf{A}§. Podle 1. bodu Věty 5.19 je §\det \mathbf{A}''§ nulový jelikož má dva řádky stejné. Celkem tedy máme §\det \mathbf{B} = \det \mathbf{A} + \alpha \det \mathbf{A}'' = \det \mathbf{A}§. 2. S využitím předchozího bodu obdržíme pro řádky §\mathbf{x}§ a §\mathbf{y}§ řetězec §|\mathbf{x};\mathbf{y}|=|\mathbf{x};\mathbf{y}+\mathbf{x}|=|-\mathbf{y};\mathbf{y}+\mathbf{x}|=|-\mathbf{y};\mathbf{x}|=-|\mathbf{y};\mathbf{x}|§. 3. Z předchozích bodů víme, že (G1) změní znaménko, ale to nenulovost nezmění, (G3) neovlivní determinant vůbec. Z 2. bodu Věty 5.19 víme, že (G2) změní determinant tak, že jej vynásobí nějakým nenulovým číslem, tedy opět nezmění nenulovost.""", "Skriptá, dôkaz Důsledku 5.21"),
    short = "o vzťahu determinantu a GEM",
)

internal val k5tPostup = Theorem(
    "la1-k5-t-postup",
    "Výpočet determinantu",
    "Skriptá, Postup 5.29",
    wording(
        listOf(),
        listOf(
            p("""Matici §\mathbf{A}\in T^{n,n}§ převedeme řádkovými úpravami GEM na matici §\mathbf{B}\in T^{n,n}§ v horním trojúhelníkovém tvaru, tj. §\mathbf{B}_{ij}=0§ pro §i > j§. Použijeme-li během eliminace 1. nebo 2. úpravu GEM, je třeba si poznamenat, jak se změnil determinant. 3. úprava GEM determinant nemění. Pro determinant matice §\mathbf{B}§ v horním trojúhelníkovém tvaru platí"""),
            b("""\det \mathbf{B}=\prod_{i=1}^{n} b_{ii}."""),
        ),
    ),
    "GEM do hornej trojuholníkovej matice; pri každom prehodení riadkov zmeň znamienko, pri vynásobení riadku číslom §\\alpha§ vynásob determinant §\\alpha^{-1}§, aby rovnosť platila; nakoniec vynásob diagonálu.",
    shortProof("""Kroky GEM menia determinant len o zaznamenané činitele: (G1) o §-1§, (G2) o nenulové §\alpha§, (G3) vôbec (Věta 5.19, bod 2, a Důsledek 5.21). Determinant hornej trojuholníkovej matice je súčin jej diagonály (Věta 5.17, bod 2).""", "Skriptá, text pred Postupom 5.29 (v skriptách odkaz na Větu 5.19, správne je Věta 5.17, bod 2)"),
    note = "Stĺpcové úpravy sú povolené (Věta 5.28). Krásenský: „akorát tam prosím možná napište, tohle byla sloupcová úprava … A nemíchejte v jednom kroku sloupcový i řádkový úpravy.“",
    short = "výpočtu determinantu",
)

internal val k5tRegularita = Theorem(
    "la1-k5-t-regularita",
    "Determinant a regularita",
    "Skriptá, Věta 5.24",
    wording(
        listOf(),
        listOf(p("""Matice §\mathbf{A} \in T^{n,n}§ je regulární, ==právě když== má nenulový determinant.""")),
        core = """\mathbf{A}\ \text{regulární}\ \Leftrightarrow\ \det\mathbf{A}\neq 0""",
        parts = listOf(
            part("(⇒)", """\mathbf{A}\ \text{regulární}\Rightarrow\det\mathbf{A}\neq 0""", from = 0),
            part("(⇐)", """\mathbf{A}\ \text{není regulární}\Rightarrow\det\mathbf{A}=0""", from = 2),
        ),
    ),
    "Nenulový determinant je to isté ako regularita. Je to ekvivalentná vlastnosť, nie definícia regulárnej matice.",
    proved(k5pRegularita),
    note = "Na skúške „Čemu se rovná determinant singulární matice? Dokažte své tvrzení.“ za 6 až 7 b (4. 1. 2024, 11. 1. 2024, 14. 1. 2026). Krásenský: „tohle je zase něco, co se jednou za čas v té písemce může objevit“. Klouda: keď píšete definíciu regulárnej matice cez determinant, „to není definice, to je prostě ekvivalentní vlastnost“; definícia je cez inverznú maticu (Definice 3.23).",
    short = "o determinante regulárnej matice",
)

internal val k5tLemaSucin = Theorem(
    "la1-k5-t-lema-sucin",
    "Determinant súčinu s maticou kroku GEM",
    "Skriptá, Lemma 5.26",
    wording(
        listOf(),
        listOf(p("""Pro každou matici §\mathbf{B} \in T^{n,n}§ a libovolnou matici §\mathbf{P}§ reprezentující elementární krok GEM platí"""), b("""\det(\mathbf{P} \mathbf{B}) = \det\mathbf{P} \cdot \det\mathbf{B}.""")),
    ),
    "Matica kroku (G1) má determinant §-1§, (G2) číslo §\\alpha§, (G3) §1§: presne o toľko krok zmení determinant.",
    shortProof("""Stačí si uvědomit, že v předchozí podkapitole jsme toto tvrzení už prakticky odvodili. Jen si musíme rozmyslet, jak je to s determinantem matice §\mathbf{P}§. §\mathbf{P}§ představuje prohození §i§-tého a §j§-tého řádku, §i \neq j§. Podle 2. bodu Důsledku 5.21 platí §\det(\mathbf{P} \mathbf{B}) = - \det \mathbf{B}§. Matice §\mathbf{P}§ se od jednotkové matice §\mathbf{E}§ liší pouze prohozením §i§-tého a §j§-tého sloupce, a proto v definici bude nenulový pouze člen odpovídající takovéto transpozici, a tedy §\det \mathbf{P} = -1§. §\mathbf{P}§ představuje vynásobení §i§-tého řádku nenulovým číslem §\alpha§. Podle 2. bodu Věty 5.19 platí §\det(\mathbf{P} \mathbf{B}) = \alpha \det \mathbf{B}§. Matice §\mathbf{P}§ se od jednotkové matice §\mathbf{E}§ liší pouze hodnotou §\mathbf{P}_{ii} = \alpha§, a proto §\det\mathbf{P} = \alpha§. §\mathbf{P}§ představuje přičtení §\alpha§ násobku §i§-tého řádku k §j§-tému řádku, §i \neq j§. Podle 1. bodu Důsledku 5.21 platí §\det(\mathbf{P} \mathbf{B}) = \det \mathbf{B}§. Matice §\mathbf{P}§ se od jednotkové matice §\mathbf{E}§ liší pouze hodnotou §\mathbf{P}_{ji} = \alpha§ a jedná se proto o matici v horním nebo dolním trojúhelníkovém tvaru, pro kterou platí §\det \mathbf{P} = 1§.""", "Skriptá, dôkaz Lemmatu 5.26"),
    short = "o determinante súčinu so špeciálnou maticou",
)

internal val k5tSucin = Theorem(
    "la1-k5-t-sucin",
    "Determinant súčinu",
    "Skriptá, Věta 5.25",
    wording(
        listOf(),
        listOf(p("""Pro matice §\mathbf{A}§ a §\mathbf{B}§ z §T^{n,n}§ platí"""), b("""\det (\mathbf{A}\mathbf{B}) = \det \mathbf{A} \cdot \det \mathbf{B}.""")),
    ),
    "Determinant súčinu je súčin determinantov. Pre súčet matíc nič také neplatí.",
    shortProof("""Nejprve předpokládejme, že matice §\mathbf{A}§ není regulární, tedy §h(\mathbf{A})< n§. Podle Věty 5.24 pak platí §\det \mathbf{A} = 0§. Potom z Věty 3.19 plyne, že i §h(\mathbf{A}\mathbf{B})\leq h(\mathbf{A}) < n§, a tedy součin matic není regulární. Opět dle Věty 5.24 je §\det(\mathbf{A}\mathbf{B}) = 0§. Nyní uvažme regulární matici §\mathbf{A}§. Z 3. bodu Věty 3.35 víme, že §\mathbf{A} \sim \mathbf{E}§. Tedy i §\mathbf{E} \sim \mathbf{A}§ a podle Tvrzení 3.32 (a jeho důkazu) proto existuje regulární matice §\mathbf{P}§ splňující §\mathbf{A} = \mathbf{P} \mathbf{E} = \mathbf{P}_k \cdots \mathbf{P}_1§, kde §\mathbf{P}_1,\ldots,\mathbf{P}_k§ jsou matice reprezentující elementární kroky GEM aplikované na matici §\mathbf{E}§. Použijeme-li několikrát Lemma 5.26, dostáváme rovnost §\det (\mathbf{A} \mathbf{B}) = \det \mathbf{P}_k \cdots \det \mathbf{P}_1 \cdot \det \mathbf{B}§. Uvedené Lemma nám ale také říká §\det \mathbf{A} = \det \mathbf{P}_k \cdots \det \mathbf{P}_1§ a tudíž opravdu §\det(\mathbf{A} \mathbf{B}) = \det\mathbf{A} \det\mathbf{B}§.""", "Skriptá, dôkaz Věty 5.25"),
    note = "Klouda ukázal myšlienku dôkazu („Detaily ve skriptech“), Krásenský ju nechal bez dôkazu. Krásenský varuje: determinant súčtu matíc vzorec nemá a §\\det(\\alpha\\mathbf{A})§ nie je §\\alpha\\det\\mathbf{A}§.",
    short = "o determinante súčinu matíc",
)

internal val k5tInverzia = Theorem(
    "la1-k5-t-inverzia",
    "Determinant inverznej matice",
    "Skriptá, Důsledek 5.27",
    wording(
        listOf(),
        listOf(p("""Pro regulární matici §\mathbf{A}§ platí"""), b("""\det \mathbf{A}^{-1} = (\det \mathbf{A})^{-1}\,.""")),
        core = """\det\mathbf{A}^{-1}=(\det\mathbf{A})^{-1}""",
    ),
    "Determinant inverznej matice je prevrátená hodnota determinantu, v §\\mathbb{Z}_p§ inverzný prvok.",
    proved(k5pInverzia),
    note = "Na skúške „Mějme regulární matici §\\mathbf{A}\\in\\mathbb{R}^{n,n}§. V jakém vztahu jsou determinanty matic §\\mathbf{A}§ a §\\mathbf{A}^{-1}§? Tvrzení korektně formulujte a dokažte.“ za 4 až 6 b (6. 1. 2025, 14. 1. 2026). Krásenský: „to byste z toho měli být schopni odvodit“.",
    short = "o determinante inverznej matice",
)

internal val k5tTranspozicia = Theorem(
    "la1-k5-t-transpozicia",
    "Determinant transponovanej matice",
    "Skriptá, Věta 5.28",
    wording(
        listOf(),
        listOf(p("""Pro matici §\mathbf{A} \in T^{n,n}§ platí"""), b("""\det \mathbf{A} = \det \mathbf{A}^T.""")),
    ),
    "Transpozícia determinant nemení, preto všetko o riadkoch platí aj o stĺpcoch (Poznámka 5.20).",
    noProof("""Skriptá ju dokazujú rozkladom regulárnej matice na matice krokov GEM. Klouda dôkaz nerobil: „nebudu ho dělat, nemusíte ho nějak studovat“; Krásenský ju uviedol bez dôkazu.""", "Klouda, 9. prednáška (1:37:40); Krásenský, 10. prednáška (1:13:28)"),
    short = "o determinante transpozície",
)

internal val k5Poznamka532 = Quote("Skriptá, Poznámka 5.32",
    listOf(p("""Mějme matici §\mathbf{A}\in T^{n,n}§, kde §n\geq 2§, a §k,\ell\in\hat{n}§. Symbolem §\mathbf{A}(k,\ell)\in T^{n-1,n-1}§ označujeme matici, která vznikne z §\mathbf{A}§ vynecháním §k§-tého řádku a §\ell§-tého sloupce.""")))

internal val k5Poznamka535 = Quote("Skriptá, Poznámka 5.35",
    listOf(p("""Jelikož §\det \mathbf{A} = \det \mathbf{A}^T§, platí i obdobná věta o rozvoji podle §k§-tého řádku.""")))

internal val k5Poznamka536 = Quote("Skriptá, Poznámka 5.36",
    listOf(
        p("""Výpočet se použitím věty o rozvoji nemusí ve srovnání s výpočtem z definice vůbec zjednodušit: složitost zůstává §O(n!)§."""),
        p("""Věta o rozvoji výpočet zjednodušuje zejména v případech, kdy je v jednom řádku či sloupci hodně nul, případně v případech, kdy lze v matici více nul snadno vytvořit pomocí úprav GEM."""),
    ))

internal val k5tRozvoj = Theorem(
    "la1-k5-t-rozvoj",
    "Rozvoj determinantu podľa stĺpca",
    "Skriptá, Věta 5.34",
    wording(
        listOf(p("""Mějme matici §\mathbf{A}\in T^{n,n}§, kde §n\geq 2§, a §k\in\hat{n}§. Potom platí:""")),
        listOf(b("""\det \mathbf{A} = \sum_{i=1}^{n}(-1)^{i+k}a_{ik}\det \mathbf{A}(i,k).""")),
    ),
    "Determinant §n\\times n§ je súčet cez prvky jedného stĺpca, podľa Poznámky 5.35 aj riadku: prvok krát znamienko §(-1)^{i+k}§ krát determinant matice bez jeho riadku a stĺpca. Oplatí sa pri riadku či stĺpci s nulami, nulové prvky dajú nulový sčítanec.",
    noProof("""Skriptá ju dokazujú cez Větu 5.19 a prehodenia riadkov a stĺpcov. Na prednáškach je to nástroj na výpočet, dôkaz ani znenie na skúške nechcú. Kleprlík: „Dokonce tady jsme zatím nechtěli ani formulaci tenhle z té věty.“ Krásenský: „A u ní my po vás nebudeme chtít ani to, abyste ji uměli formulovat, na tož dokázat.“""", "Kleprlík, 10. prednáška (1:22:18); Krásenský, 10. prednáška (1:35:44)"),
    note = "Kleprlík (1. 12.) a Klouda (2. 12.) ju prebrali na matici §4\\times 4§ s nulami; Krásenský (4. 12.): charakteristický polynóm sa „většinou“ počíta „pomocí rozvoje podle nějakého řádku nebo sloupce“. Na skúške ju nikto nechce sformulovať, ale ušetrí čas pri determinante §\\det(\\mathbf{A}-\\lambda\\mathbf{E})§.",
    short = "o rozvoji determinantu",
    remarks = listOf(k5Poznamka532, k5Poznamka535, k5Poznamka536),
)

internal val K5Theorems = listOf(k5tSlozenie, k5tInverznaPermutacia, k5tJednoduche, k5tZakladne, k5tGem, k5tPostup, k5tRegularita, k5tLemaSucin, k5tSucin, k5tInverzia, k5tTranspozicia, k5tRozvoj)
