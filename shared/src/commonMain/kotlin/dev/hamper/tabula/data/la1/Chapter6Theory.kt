package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*

/*
 * Kapitola 6 "Vlastní čísla a vlastní vektory" (chap-07.woo), Definice 6.3 to Věta 6.22. Klouda (2. 12.) and
 * Krásenský (4. 12.) lectured it, Kleprlík again on 8. 12.; Krásenský proved Věta 6.11 on 11. 12. Similarity and
 * diagonalisability (Definice 6.25 on) are in Chapter6DiagTheory.kt. Numbering: one counter per chapter
 * (kurz/la1/cisla.tsv). \mA of the source is written \mathbf{A}, \CC is \mathbb{C}, \vx is \mathbf{x}.
 */

/* ---- definitions ----------------------------------------------------------------------------------------------- */

internal val k6Varovanie64 = Quote("Skriptá, Varování 6.4",
    listOf(
        p("""Na tomto místě ihned zmiňme častou studentskou chybku. V definici se požaduje nenulovost vlastního vektoru §\mathbf{x}§. Pokud na nenulovost zapomenete, tak se to může zdát jako malé opomenutí a v písemce pak nula bodů zamrzí. Opak je ovšem pravdou. Kdyby v definici požadavek §\mathbf{x} \neq \theta§ nebyl, tak se celý pojem vlastního čísla stává triviálním a bude zhola k ničemu."""),
        p("""Proč? Protože pro libovolné číslo §\lambda§ a libovolnou matici §\mathbf{A}§ triviálně platí §\mathbf{A} \theta = \lambda \theta§. Tj. spektrum libovolné matice by obsahovalo všechna možná čísla. Jinak řečeno, libovolné číslo by bylo vlastním číslem libovolné matice, vždy by platilo §\sigma(\mathbf{A}) = \mathbb{C}§. To by byl jistě zcela neužitečný pojem. Nenulovost vlastního vektoru je naprosto zásadní. Proto nula bodů."""),
    ))

internal val k6VlastneCislo = Concept(
    id = "la1-k6-vlastne-cislo", name = "Vlastné číslo, vlastný vektor a spektrum", src = "Skriptá, Definice 6.3",
    czech = listOf(
        p("""Číslo §\lambda\in \mathbb{C}§ nazýváme **vlastním číslem matice** §\mathbf{A} \in \mathbb{C}^{n,n}§, právě když existuje nenulový vektor §\mathbf{x} \in \mathbb{C}^n§ splňující"""),
        b("""\mathbf{A} \cdot \mathbf{x} = \lambda \mathbf{x}."""),
        p("""Takovýto vektor §\mathbf{x}§ pak nazýváme **vlastním vektorem matice** §\mathbf{A}§ **příslušejícím vlastnímu číslu** §\lambda§."""),
        p("""**Spektrem matice** §\mathbf{A}§ (ozn. §\sigma(\mathbf{A})§) je množina všech vlastních čísel matice §\mathbf{A}§."""),
    ),
    why = listOf(
        w("""§\lambda\in \mathbb{C}§ … §\mathbf{A} \in \mathbb{C}^{n,n}§""", """Vlastné čísla sú nad §\mathbb{C}§, nie nad všeobecným telesom ani §\mathbb{R}§. Krásenský: „abyste tam opravdu napsali ty komplexní čísla a ne obecné těleso nebo reálná čísla“. Aj reálna matica môže mať len komplexné vlastné čísla."""),
        w("""nenulový vektor §\mathbf{x} \in \mathbb{C}^n§""", """Bez nenulovosti by vlastným číslom bolo každé §\lambda§, lebo §\mathbf{A}\theta=\lambda\theta§ platí vždy (Varování 6.4). Klouda: „S tímhle bojujeme zase v písemkách.“"""),
        w("""existuje""", """Stačí jeden taký vektor. Nenulový musí byť vektor, nie číslo: §0§ vlastným číslom byť môže."""),
        w("""§\mathbf{A} \cdot \mathbf{x} = \lambda \mathbf{x}§""", """Násobenie maticou urobí s vektorom §\mathbf{x}§ to isté ako násobenie číslom §\lambda§."""),
        w("""§\sigma(\mathbf{A})§""", """Množina všetkých vlastných čísel. Sú to korene polynómu stupňa §n§ (Věta 6.9, Tvrzení 6.8), preto ich je najviac §n§."""),
    ),
    judge = listOf(
        j("""§\mathbf{x}=(1,1)§ je vlastný vektor matice §\begin{pmatrix}2&1\\1&2\end{pmatrix}\in\mathbb{C}^{2,2}§ príslušný vlastnému číslu §3§""", true, """§\begin{pmatrix}2&1\\1&2\end{pmatrix}\begin{pmatrix}1\\1\end{pmatrix}=\begin{pmatrix}3\\3\end{pmatrix}=3\begin{pmatrix}1\\1\end{pmatrix}§ a §\mathbf{x}\neq\theta§.""", """Je: súčin dá §(3,3)=3\mathbf{x}§ a vektor je nenulový."""),
        j("""§(1,1)§ je vlastný vektor matice §\begin{pmatrix}1&2\\1&0\end{pmatrix}\in\mathbb{C}^{2,2}§""", false, """Súčin je §(3,1)§, a to nie je §\lambda(1,1)§ pre žiadne §\lambda\in\mathbb{C}§ (otázka za Definicí 6.3).""", """Nie je: §(3,1)§ nie je násobkom §(1,1)§, žiadne §\lambda§ rovnosť nesplní."""),
        j("""§\theta§ je vlastný vektor každej matice §\mathbf{A}\in\mathbb{C}^{n,n}§ príslušný každému §\lambda\in\mathbb{C}§""", false, """Rovnosť §\mathbf{A}\theta=\lambda\theta§ platí, ale definícia chce nenulový vektor (Varování 6.4).""", """Nie: vlastný vektor je podľa definície nenulový."""),
        j("""§0§ je vlastné číslo matice §\begin{pmatrix}1&1\\1&1\end{pmatrix}\in\mathbb{C}^{2,2}§""", true, """Pre nenulový §\mathbf{x}=(1,-1)§ je §\mathbf{A}\mathbf{x}=(0,0)=0\cdot\mathbf{x}§.""", """Je: nenulový musí byť vektor, číslo §0§ môže byť vlastné. Tu §\mathbf{A}(1,-1)=\theta=0\cdot(1,-1)§."""),
        j("""§\sigma(\mathbf{A})=\emptyset§ pre §\mathbf{A}=\begin{pmatrix}0&-1\\1&0\end{pmatrix}\in\mathbb{C}^{2,2}§""", false, """§p_\mathbf{A}(\lambda)=\lambda^2+1§ má v §\mathbb{C}§ korene §i§ a §-i§, takže §\sigma(\mathbf{A})=\{i,-i\}§. Každá matica z §\mathbb{C}^{n,n}§ má vlastné číslo (Věta 6.22).""", """Nie: reálne vlastné číslo táto matica nemá, ale nad §\mathbb{C}§ má §\sigma(\mathbf{A})=\{i,-i\}§."""),
    ),
    units = listOf(
        "§\\lambda\\in\\mathbb{C}§, §\\mathbf{A}\\in\\mathbb{C}^{n,n}§",
        "Existuje nenulový §\\mathbf{x}\\in\\mathbb{C}^n§",
        "§\\mathbf{A}\\mathbf{x}=\\lambda\\mathbf{x}§",
        "Vlastný vektor: taký §\\mathbf{x}§, príslušný §\\lambda§",
        "§\\sigma(\\mathbf{A})§: množina všetkých vlastných čísel",
    ),
    trap = Trap(
        "Vlastní číslo je kořen rovnice §\\det(\\mathbf{A}-\\lambda\\mathbf{E})=0§.",
        "To je Věta 6.9, ekvivalentná vlastnosť. Definícia hovorí o nenulovom vektore §\\mathbf{x}§ s §\\mathbf{A}\\mathbf{x}=\\lambda\\mathbf{x}§.",
        "Definice 6.3, Věta 6.9",
    ),
    ask = "Napište definici vlastního čísla, vlastního vektoru a spektra matice.",
    question = "Sedí to s definíciou vlastného čísla?",
    short = "vlastného čísla",
    extra = listOf("Skriptá k neformálnemu „matice natahuje vektor ve směru §\\mathbf{x}§“: „Tedy prosíme, nepište to v žádném případě jako definici!“"),
    remarks = listOf(k6Varovanie64),
)

internal val k6Podpriestor = Concept(
    id = "la1-k6-podpriestor", name = "Vlastný podpriestor", src = "Skriptá, Definice 6.6",
    czech = listOf(
        p("""Je-li §\lambda \in \mathbb{C}§ vlastní číslo matice §\mathbf{A} \in \mathbb{C}^{n,n}§, pak podprostor všech řešení homogenní soustavy s maticí §\mathbf{A} - \lambda \mathbf{E}§ nazýváme **vlastním podprostorem matice** §\mathbf{A}§ **příslušejícím vlastnímu číslu** §\lambda§."""),
    ),
    why = listOf(
        w("""Je-li §\lambda \in \mathbb{C}§ vlastní číslo""", """Pojem je len pre vlastné číslo. Pre iné §\lambda§ je §\mathbf{A}-\lambda\mathbf{E}§ regulárna a sústava má len riešenie §\theta§."""),
        w("""homogenní soustavy s maticí §\mathbf{A} - \lambda \mathbf{E}§""", """§\mathbf{A}\mathbf{x}=\lambda\mathbf{x}§ je to isté ako §(\mathbf{A}-\lambda\mathbf{E})\mathbf{x}=\theta§. Jednotkovú maticu treba, od matice sa číslo odčítať nedá."""),
        w("""podprostor všech řešení""", """Všetky vlastné vektory príslušné §\lambda§ a k nim §\theta§. Samotné vlastné vektory podpriestor netvoria, chýba im nulový vektor."""),
    ),
    judge = listOf(
        j("""Vlastný podpriestor matice §\begin{pmatrix}2&1\\1&2\end{pmatrix}\in\mathbb{C}^{2,2}§ príslušný vlastnému číslu §3§ je §\langle(1,1)\rangle§""", true, """Sústava s maticou §\begin{pmatrix}-1&1\\1&-1\end{pmatrix}§ má riešenia práve §t(1,1)§, §t\in\mathbb{C}§.""", """Je: riešenia §(\mathbf{A}-3\mathbf{E})\mathbf{x}=\theta§ sú presne násobky §(1,1)§."""),
        j("""Vlastný podpriestor matice §\mathbf{A}\in\mathbb{C}^{n,n}§ príslušný jej vlastnému číslu §\lambda§ obsahuje nulový vektor""", true, """Je to množina všetkých riešení homogénnej sústavy, a §\theta§ ju rieši vždy.""", """Obsahuje: §(\mathbf{A}-\lambda\mathbf{E})\theta=\theta§. Vlastný vektor §\theta§ nie je, ale do podpriestoru patrí."""),
        j("""Vlastný podpriestor matice §\mathbf{A}\in\mathbb{C}^{n,n}§ príslušný jej vlastnému číslu §\lambda§ je množina všetkých vlastných vektorov príslušných §\lambda§""", false, """Chýba nulový vektor: podpriestor sú všetky riešenia sústavy, teda vlastné vektory a §\theta§.""", """Nie: vlastné vektory sú nenulové, a podpriestor bez §\theta§ by podpriestorom nebol."""),
        j("""Matica §\begin{pmatrix}2&1\\1&2\end{pmatrix}\in\mathbb{C}^{2,2}§ má vlastný podpriestor príslušný číslu §2§, a to §\{\theta\}§""", false, """§\det(\mathbf{A}-2\mathbf{E})=\det\begin{pmatrix}0&1\\1&0\end{pmatrix}=-1\neq 0§, takže §2§ nie je vlastné číslo a vlastný podpriestor k nemu definovaný nie je.""", """Nie: §2§ vlastné číslo nie je, a definícia hovorí len o vlastnom čísle."""),
    ),
    units = listOf("§\\lambda\\in\\mathbb{C}§ je vlastné číslo §\\mathbf{A}\\in\\mathbb{C}^{n,n}§", "Homogénna sústava s maticou §\\mathbf{A}-\\lambda\\mathbf{E}§", "Podpriestor všetkých jej riešení"),
    ask = "Napište definici vlastního podprostoru příslušejícího vlastnímu číslu.",
    question = "Sedí to s definíciou vlastného podpriestoru?",
    short = "vlastného podpriestoru",
    extra = listOf("Skriptá pod čiarou: „Pozor, neplést s vlastním podprostorem z Definice 2.9.“"),
)

internal val k6Polynom = Concept(
    id = "la1-k6-polynom", name = "Charakteristický polynóm", src = "Skriptá, Definice 6.7",
    czech = listOf(
        p("""**Charakteristický polynom matice** §\mathbf{A} \in \mathbb{C}^{n,n}§ (ozn. §p_\mathbf{A}§) je zobrazení definované předpisem"""),
        b("""p_\mathbf{A}(z) := \det(\mathbf{A} - z \mathbf{E}), \quad z \in \mathbb{C}."""),
    ),
    why = listOf(
        w("""zobrazení""", """Je to funkcia §z\mapsto\det(\mathbf{A}-z\mathbf{E})§, nie rovnica. Klouda: „To není polinom. To je rovnice s polinomem.“"""),
        w("""§p_\mathbf{A}(z)§ … §z \in \mathbb{C}§""", """Premenná a jej obor patria do definície. Klouda: „Tady píšete proměnu, tady byste jí měl psát taky.“"""),
        w("""§\det(\mathbf{A} - z \mathbf{E})§""", """Od diagonály sa odčíta premenná §z§, nie konkrétne vlastné číslo; vlastné čísla sú až jej korene (Věta 6.9)."""),
    ),
    judge = listOf(
        j("""§p_\mathbf{A}(z)=z^2-5z+6§ pre §\mathbf{A}=\begin{pmatrix}2&0\\0&3\end{pmatrix}\in\mathbb{C}^{2,2}§""", true, """§\det\begin{pmatrix}2-z&0\\0&3-z\end{pmatrix}=(2-z)(3-z)=z^2-5z+6§.""", """Platí: §(2-z)(3-z)=z^2-5z+6§."""),
        j("""§p_\mathbf{A}(z)=\det(\mathbf{A}-z\mathbf{E})=0§ je charakteristický polynóm matice §\mathbf{A}\in\mathbb{C}^{n,n}§""", false, """S „§=0§“ je to rovnica, ktorej korene sú vlastné čísla, nie polynóm. Klouda: „To není polinom. To je rovnice s polinomem.“""", """Nie: polynóm je zobrazenie §z\mapsto\det(\mathbf{A}-z\mathbf{E})§, rovnica §p_\mathbf{A}(z)=0§ je niečo iné."""),
        j("""Pre §\mathbf{A}\in\mathbb{C}^{n,n}§ je §p_\mathbf{A}(z)=\det(\mathbf{A}-z)§""", false, """Od matice sa číslo odčítať nedá; odčíta sa §z\mathbf{E}§, teda §z§ len na diagonále.""", """Nie: chýba jednotková matica, §\mathbf{A}-z§ nemá zmysel."""),
        j("""Charakteristický polynóm matice z §\mathbb{C}^{3,3}§ má stupeň §3§""", true, """Podľa Tvrzení 6.8 má §p_\mathbf{A}§ stupeň §n§, pri §z^n§ s koeficientom §(-1)^n§.""", """Platí: stupeň je rozmer matice, §n=3§ (Tvrzení 6.8)."""),
        j("""Pre §\mathbf{A}\in\mathbb{C}^{n,n}§ je §p_\mathbf{A}(0)=\det\mathbf{A}§""", true, """Dosadením §z=0§: §\det(\mathbf{A}-0\cdot\mathbf{E})=\det\mathbf{A}§.""", """Platí: §p_\mathbf{A}(0)=\det(\mathbf{A}-0\cdot\mathbf{E})=\det\mathbf{A}§."""),
    ),
    units = listOf("§\\mathbf{A}\\in\\mathbb{C}^{n,n}§", "Zobrazenie §p_\\mathbf{A}§", "§p_\\mathbf{A}(z)=\\det(\\mathbf{A}-z\\mathbf{E})§", "§z\\in\\mathbb{C}§"),
    trap = Trap(
        "Charakteristický polynom je §\\det(\\mathbf{A}-\\lambda\\mathbf{E})=0§.",
        "To je rovnica, jej korene sú vlastné čísla (Věta 6.9). Polynóm je zobrazenie §z\\mapsto\\det(\\mathbf{A}-z\\mathbf{E})§. Klouda: „To není polinom. To je rovnice s polinomem.“",
        "Definice 6.7; Klouda, 10. prednáška (1:28:26)",
    ),
    ask = "Napište definici charakteristického polynomu.",
    question = "Je to charakteristický polynóm?",
    short = "charakteristického polynómu",
)

internal val k6Nasobnost = Concept(
    id = "la1-k6-nasobnost", name = "Algebraická a geometrická násobnosť", src = "Skriptá, Definice 6.10",
    czech = listOf(
        p("""Nechť §\lambda \in \mathbb{C}§ je vlastní číslo matice §\mathbf{A} \in \mathbb{C}^{n,n}§. Potom"""),
        i("""**algebraickou násobností vlastního čísla** §\lambda§, ozn. §\nu_a(\lambda)§, nazýváme jeho násobnost jakožto kořene charakteristického polynomu §p_\mathbf{A}§,"""),
        i("""**geometrickou násobností vlastního čísla** §\lambda§, ozn. §\nu_g(\lambda)§, nazýváme dimenzi vlastního podprostoru příslušejícího vlastnímu číslu §\lambda§, tj. dimenze všech řešení homogenní soustavy §(\mathbf{A} - \lambda \mathbf{E})\cdot\mathbf{x} = \theta§."""),
    ),
    why = listOf(
        w("""§\lambda \in \mathbb{C}§ je vlastní číslo""", """Násobnosti sú len pre vlastné číslo; číslo mimo spektra nemá ani jednu."""),
        w("""jeho násobnost jakožto kořene""", """Exponent činiteľa §(z-\lambda)§ v rozklade §p_\mathbf{A}§ na koreňové činitele (Věta 6.20). Pri §-(z-2)(z-3)^2§ je §\nu_a(3)=2§."""),
        w("""dimenzi vlastního podprostoru""", """Koľko LN vlastných vektorov k §\lambda§ sa dá nájsť. Podľa Frobeniovej vety §\nu_g(\lambda)=n-h(\mathbf{A}-\lambda\mathbf{E})§."""),
    ),
    judge = listOf(
        j("""Pre §\mathbf{A}\in\mathbb{C}^{3,3}§ s §p_\mathbf{A}(z)=-(z-2)(z-3)^2§ je §\nu_a(3)=2§""", true, """Činiteľ §(z-3)§ je v rozklade v druhej mocnine.""", """Platí: exponent pri §(z-3)§ je §2§."""),
        j("""Pre §\mathbf{A}\in\mathbb{C}^{3,3}§ s §p_\mathbf{A}(z)=-(z-2)(z-3)^2§ je §-2§ vlastné číslo s §\nu_a(-2)=1§""", false, """Koreň činiteľa §(z-2)§ je §2§, nie §-2§: §p_\mathbf{A}(-2)=-(-4)(-5)^2\neq 0§. Krásenský: „Tady je napsáno minus 2, ale příslušným kořenem je dvojka.“""", """Nie: §-2§ koreňom nie je. Vlastné číslo je §2§ s §\nu_a(2)=1§."""),
        j("""Pre §\mathbf{A}=\begin{pmatrix}2&1\\0&2\end{pmatrix}\in\mathbb{C}^{2,2}§ je §\nu_a(2)=2§ a §\nu_g(2)=1§""", true, """§p_\mathbf{A}(z)=(2-z)^2§ a §\mathbf{A}-2\mathbf{E}=\begin{pmatrix}0&1\\0&0\end{pmatrix}§ má hodnosť §1§, takže §\nu_g(2)=2-1=1§.""", """Platí: koreň je dvojnásobný, ale riešenia §(\mathbf{A}-2\mathbf{E})\mathbf{x}=\theta§ tvoria len priestor dimenzie §1§."""),
        j("""Nejaké vlastné číslo §\lambda§ nejakej matice §\mathbf{A}\in\mathbb{C}^{n,n}§ má §\nu_g(\lambda)=0§""", false, """K vlastnému číslu existuje nenulový vlastný vektor, preto má vlastný podpriestor dimenziu aspoň §1§ (Věta 6.11).""", """Nie: §1\leq\nu_g(\lambda)§ pre každé vlastné číslo."""),
        j("""Pre každú maticu §\mathbf{A}\in\mathbb{C}^{n,n}§ a každé §\lambda\in\sigma(\mathbf{A})§ platí §\nu_a(\lambda)\leq\nu_g(\lambda)§""", false, """Je to naopak, §\nu_g(\lambda)\leq\nu_a(\lambda)§ (Věta 6.11); pre §\begin{pmatrix}2&1\\0&2\end{pmatrix}§ je §\nu_a(2)=2>1=\nu_g(2)§.""", """Nie: geometrická je menšia alebo rovná algebraickej, nie opačne."""),
    ),
    units = listOf(
        "§\\lambda\\in\\mathbb{C}§ je vlastné číslo §\\mathbf{A}\\in\\mathbb{C}^{n,n}§",
        "§\\nu_a(\\lambda)§: násobnosť §\\lambda§ ako koreňa §p_\\mathbf{A}§",
        "§\\nu_g(\\lambda)§: dimenzia vlastného podpriestoru príslušného §\\lambda§",
    ),
    ask = "Napište definici algebraické a geometrické násobnosti vlastního čísla.",
    question = "Sedí to s násobnosťami?",
    short = "násobností vlastného čísla",
)

internal val K6Concepts = listOf(k6VlastneCislo, k6Podpriestor, k6Polynom, k6Nasobnost)

/* ---- the proof of Věta 6.9 ------------------------------------------------------------------------------------- */

internal val k6pSpektrum = Proof(
    "la1-k6-p-spektrum",
    "Vlastné čísla sú korene charakteristického polynómu",
    "Skriptá, úvod podkapitoly Charakteristický polynom (dôkaz Věty 6.9); Krásenský, 11. prednáška (0:41:37–0:51:34); Klouda, 10. prednáška (1:28:39); skúšky 17. 1. 2024 až 2. 2. 2026 („Dokažte tvrzení z předchozího bodu.“)",
    null,
    null,
    m("""Myšlienka: reťazec ekvivalencií od definície k determinantu, „ve které se zbavíme toho §\mathbf{x}§“ (Krásenský). Nech §\mathbf{A}\in\mathbb{C}^{n,n}§ a §\lambda\in\mathbb{C}§."""),
    listOf(
        r("Čo znamená §\\lambda\\in\\sigma(\\mathbf{A})§?", 1,
            c("""Existuje §\mathbf{x}\in\mathbb{C}^n§ s §\mathbf{A}\mathbf{x}=\lambda\mathbf{x}§.""", """Bez nenulovosti to platí pre každé §\lambda§: stačí §\mathbf{x}=\theta§ (Varování 6.4)."""),
            c("""Existuje nenulový §\mathbf{x}\in\mathbb{C}^n§, pre ktorý §\mathbf{A}\mathbf{x}=\lambda\mathbf{x}§ (Definice 6.3)."""),
            c("""§\det(\mathbf{A}-\lambda\mathbf{E})=0§.""", """To je cieľ dôkazu, nie definícia. Začni z Definície 6.3."""),
            given = "Dokážem reťazec ekvivalencií. §\\lambda\\in\\sigma(\\mathbf{A})§ ⇔"),
        r("Ako z rovnosti urobíš homogénnu sústavu?", 2,
            c("""⇔ existuje nenulový §\mathbf{x}§ s §(\mathbf{A}-\lambda)\mathbf{x}=\theta§.""", """Od matice sa číslo odčítať nedá. Krásenský: „X je totéž jako EX a teď už to vytknutí můžu udělat.“"""),
            c("""⇔ §\mathbf{A}=\lambda\mathbf{E}§.""", """Vektorom sa deliť nedá. Rovnosť pre jeden vektor §\mathbf{x}§ neznamená rovnosť matíc."""),
            c("""⇔ existuje nenulový §\mathbf{x}§ s §(\mathbf{A}-\lambda\mathbf{E})\mathbf{x}=\theta§, lebo §\lambda\mathbf{x}=\lambda\mathbf{E}\mathbf{x}§.""")),
        r("Kedy má homogénna sústava s maticou §\\mathbf{A}-\\lambda\\mathbf{E}§ nenulové riešenie?", 0,
            c("""⇔ §h(\mathbf{A}-\lambda\mathbf{E})<n§: riešenia tvoria podpriestor dimenzie §n-h(\mathbf{A}-\lambda\mathbf{E})§ (Frobeniova veta), teda ⇔ §\mathbf{A}-\lambda\mathbf{E}§ nie je regulárna."""),
            c("""Vždy, lebo homogénna sústava má vždy riešenie.""", """Vždy má riešenie §\theta§. Nenulové len vtedy, keď je hodnosť menšia ako §n§."""),
            c("""⇔ §h(\mathbf{A}-\lambda\mathbf{E})=n§.""", """Pri hodnosti §n§ je matica regulárna a sústava má len riešenie §\theta§.""")),
        r("Ako to povieš determinantom?", 1,
            c("""⇔ §\det(\mathbf{A}-\lambda\mathbf{E})\neq 0§.""", """Nenulový determinant má regulárna matica, a tá má len triviálne riešenie (Věta 5.24)."""),
            c("""⇔ §\det(\mathbf{A}-\lambda\mathbf{E})=0§ (Věta 5.24), a to je §p_\mathbf{A}(\lambda)=0§ (Definice 6.7)."""),
            c("""⇔ §\det\mathbf{A}=\lambda§.""", """Determinant §\mathbf{A}§ s vlastnými číslami takto nesúvisí; rozhoduje determinant matice §\mathbf{A}-\lambda\mathbf{E}§.""")),
    ),
    m("""Všetky kroky sú ekvivalencie, preto §\lambda\in\sigma(\mathbf{A})§ práve vtedy, keď §p_\mathbf{A}(\lambda)=0§, teda §\sigma(\mathbf{A})=p_\mathbf{A}^{-1}[\{0\}]§."""),
    listOf(
        "Začiatok z definície: existuje nenulový §\\mathbf{x}§ s §\\mathbf{A}\\mathbf{x}=\\lambda\\mathbf{x}§",
        "Prepis na §(\\mathbf{A}-\\lambda\\mathbf{E})\\mathbf{x}=\\theta§ s jednotkovou maticou",
        "Nenulové riešenie práve pri §h(\\mathbf{A}-\\lambda\\mathbf{E})<n§, teda pri singulárnej matici",
        "Singulárna práve pri §\\det(\\mathbf{A}-\\lambda\\mathbf{E})=0§, a to je §p_\\mathbf{A}(\\lambda)=0§",
    ),
    goals = listOf("Definícia", "Homogénna sústava", "Nenulové riešenie", "Determinant"),
    minutes = 8,
)

internal val K6Proofs = listOf(k6pSpektrum)

/* ---- theorems -------------------------------------------------------------------------------------------------- */

internal val k6tStupen = Theorem(
    "la1-k6-t-stupen",
    "Charakteristický polynóm má stupeň n",
    "Skriptá, Tvrzení 6.8",
    wording(
        listOf(),
        listOf(p("""Máme-li §\mathbf{A}\in \mathbb{C}^{n,n}§, potom výše definované zobrazení §p_\mathbf{A}§ je polynom stupně §n§.""")),
    ),
    "§\\det(\\mathbf{A}-z\\mathbf{E})§ je súčet súčinov polynómov stupňa §0§ alebo §1§. Najvyššiu mocninu dá len súčin diagonály §(a_{11}-z)\\cdots(a_{nn}-z)§, s koeficientom §(-1)^n§ pri §z^n§.",
    shortProof("""Podle definice determinantu je každý člen sumy součinem §n§ složek matice §\mathbf{A}-z\mathbf{E}§ vynásobeným §\pm 1§, a každá složka je polynom stupně §0§ nebo §1§; součet takových součinů je polynom. Člen s největší mocninou §z§ odpovídá jen identické permutaci a je roven §\prod_{j=1}^n (a_{j,j}-z)§; ostatním permutacím odpovídají polynomy stupně nejvýše §n-2§. Proto je člen s největší mocninou §(-1)^n z^n§ a §p_\mathbf{A}§ má stupeň §n§.""", "Skriptá, dôkaz Tvrzení 6.8 (zhrnutý); Krásenský, 11. prednáška (0:54:18–1:00:44)"),
    note = "Krásenský: koeficient pri §z^n§ je §(-1)^n§, pri §3\\times 3§ teda §-\\lambda^3§. Na skúške 15. 1. 2025: „Matice §\\mathbf{A}§ má charakteristický polynom §-\\lambda^5+2\\lambda-4§. Jaké jsou rozměry matice §\\mathbf{A}§? Čemu je roven §\\det\\mathbf{A}§?“",
    short = "o stupni charakteristického polynómu",
)

internal val k6tSpektrum = Theorem(
    "la1-k6-t-spektrum",
    "Vlastné čísla sú korene charakteristického polynómu",
    "Skriptá, Věta 6.9",
    wording(
        listOf(),
        listOf(
            p("""Číslo §\lambda \in \mathbb{C}§ je vlastním číslem matice §\mathbf{A} \in \mathbb{C}^{n,n}§, ==právě když== je kořenem charakteristického polynomu §p_\mathbf{A}§ matice §\mathbf{A}§, tj. právě když §p_\mathbf{A}(\lambda) = 0§."""),
            p("""Neboli: Pro matici §\mathbf{A} \in \mathbb{C}^{n,n}§ platí"""),
            b("""\sigma(\mathbf{A})=p_\mathbf{A}^{-1}\big[\{0\}\big]."""),
        ),
        core = """\lambda\in\sigma(\mathbf{A})\ \Leftrightarrow\ p_\mathbf{A}(\lambda)=0""",
    ),
    "Vlastné čísla sa nehľadajú cez vektory, ale ako korene §\\det(\\mathbf{A}-\\lambda\\mathbf{E})§. Je to ekvivalentná vlastnosť, nie definícia vlastného čísla.",
    proved(k6pSpektrum),
    note = "Na skúške „Formulujte korektně tvrzení o vztahu spektra a charakteristického polynomu“ za 3 až 4 b a „Dokažte tvrzení z předchozího bodu“ za 6 až 7 b (22. 1. 2024, 17. 1. 2024, 6. 1. 2025, 15. 1. 2025, 26. 1. 2026, 2. 2. 2026). Krásenský: „I pokud chcete ze zkoušky E, tak tohle byste prostě měli zvládnout.“",
    short = "o vzťahu spektra a charakteristického polynómu",
)

internal val k6tNasobnosti = Theorem(
    "la1-k6-t-nasobnosti",
    "Vzťah geometrickej a algebraickej násobnosti",
    "Skriptá, Věta 6.11",
    wording(
        listOf(p("""Nechť §\mathbf{A}\in \mathbb{C}^{n,n}§, §\lambda \in\sigma(\mathbf{A})§. Potom""")),
        listOf(b("""1 \leq \nu_{g}(\lambda) \leq \nu_{a}(\lambda)\leq n.""")),
    ),
    "Geometrická násobnosť je aspoň §1§ a nikdy nie je väčšia ako algebraická. Jednoduchý koreň (§\\nu_a=1§) má preto aj §\\nu_g=1§.",
    shortProof("""Krajní nerovnosti: k §\lambda\in\sigma(\mathbf{A})§ existuje vlastní vektor, tedy §\nu_g(\lambda)\geq 1§, a §p_\mathbf{A}§ má stupeň §n§, tedy §\nu_a(\lambda)\leq n§. Prostřední: nechť §\nu_g(\lambda)=k§ a §(\mathbf{x}_1,\ldots,\mathbf{x}_k)§ je LN soubor vlastních vektorů příslušejících §\lambda§; doplníme ho na bázi §\mathbb{C}^n§. Podle Tvrzení 6.32 je §\mathbf{A}§ podobná matici §\mathbf{B}§, která má v prvních §k§ sloupcích §\lambda§ na diagonále a jinde nuly. Podobné matice mají stejný charakteristický polynom (Věta 6.29), a §k§-krát rozvoj podle prvního sloupce (Věta 5.34) dá §p_\mathbf{A}(z)=p_\mathbf{B}(z)=(\lambda-z)^k\det(\mathbf{B}_2-z\mathbf{E}_{n-k})§, kde §\mathbf{B}_2§ je pravý dolní blok §\mathbf{B}§. Tedy §\lambda§ je alespoň §k§-násobný kořen §p_\mathbf{A}§ a §\nu_a(\lambda)\geq k=\nu_g(\lambda)§.""", "Skriptá, dôkaz Věty 6.11 v časti o podobnosti (zhrnutý); Krásenský, 12. prednáška (56:06–1:11:29), rozvoj determinantu „po vás ani nechceme, abyste ji uměli formulovat“ (1:02:56)"),
    note = "Na skúške „Formulujte korektně tvrzení o vztahu geometrické a algebraické násobnosti vlastního čísla včetně toho, jakých hodnot mohou nabývat“ za 4 b (15. 1. 2025, 17. 12. 2025). Krásenský: „často se vám tady tohle dostane v písemce“: keď je §\\lambda§ jednoduchý koreň, §\\nu_g(\\lambda)=1§ bez počítania.",
    short = "o vzťahu násobností",
)

internal val k6tZakladna = Theorem(
    "la1-k6-t-zakladna",
    "Základná veta algebry",
    "Skriptá, Věta 6.19",
    wording(
        listOf(),
        listOf(
            p("""Pro každý komplexní polynom §p: \mathbb{C} \to \mathbb{C}§ stupně §n\in\mathbb{N}§ existují komplexní čísla §\lambda_1, \ldots, \lambda_n\in \mathbb{C}§ a §a\in \mathbb{C}§ tak, že"""),
            b("""p(z)=a(z-\lambda_1)(z-\lambda_2)\cdots(z-\lambda_n)."""),
        ),
    ),
    "Komplexný polynóm stupňa §n§ sa rozloží na §n§ koreňových činiteľov; niektoré korene sa môžu opakovať. Nad §\\mathbb{R}§ to neplatí: §z^2+1§ reálny koreň nemá.",
    noProof("""Dôkaz potrebuje komplexnú analýzu. Klouda: „kterou si dokazovat nebudem“; Krásenský: „tady ta základní věta algebry my nebudeme dokazovat ze dvou důvodů“.""", "Klouda, 10. prednáška (1:30:07); Krásenský, 11. prednáška (1:26:20)"),
    short = "základnú vetu algebry",
)

internal val k6tExistencia = Theorem(
    "la1-k6-t-existencia",
    "Existencia vlastného čísla",
    "Skriptá, Věta 6.22",
    wording(
        listOf(p("""Mějme matici §\mathbf{A}\in \mathbb{C}^{n,n}§, potom""")),
        listOf(
            p("""existuje nějaké vlastní číslo této matice, tzn."""),
            b("""\sigma(\mathbf{A})\neq \emptyset."""),
            p("""Navíc součet algebraických násobností vlastních čísel je §n§, tj."""),
            b("""\sum_{\lambda \in \sigma(\mathbf{A})} \nu_a(\lambda)=n."""),
        ),
    ),
    "Každá komplexná matica má vlastné číslo, a algebraické násobnosti dajú spolu rozmer matice. Preto sa vlastné čísla budujú nad §\\mathbb{C}§.",
    shortProof("""Vlastní čísla jsou právě kořeny charakteristického polynomu (Věta 6.9), a ten jako komplexní polynom musí mít alespoň jeden kořen (Věta 6.19); tedy nějaké vlastní číslo nutně existuje. Jelikož charakteristický polynom má stupeň §n§ (Tvrzení 6.8), z Věty 6.20 víme, že součet násobností kořenů je právě §n§; násobnost vlastního čísla jakožto kořenu §p_\mathbf{A}§ je právě §\nu_a(\lambda)§ (Definice 6.10). Proto i součet algebraických násobností je §n§.""", "Skriptá, dôkaz Věty 6.22 (zhrnutý); Krásenský, 11. prednáška (1:25:50–1:29:33)"),
    note = "Na skúške „Bez spočítání charakteristického polynomu zdůvodněte, čemu jsou rovny algebraické násobnosti“ (15. 1. 2025): keď súčet §\\nu_g§ dá §n§, dá ho aj súčet §\\nu_a§, a lebo §\\nu_g\\leq\\nu_a§ (Věta 6.11), sú si rovné.",
    short = "o existencii vlastného čísla",
)

internal val K6Theorems = listOf(k6tStupen, k6tSpektrum, k6tNasobnosti, k6tZakladna, k6tExistencia)
