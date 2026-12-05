package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p

/**
 * Numbered items of DML chapter 7 the cards ask that the app has no card for, quoted word for word (see [RefName]),
 * as far as the relations are lectured (REL1 to REL3: up to Pozorování 7.6, then equivalences, partitions and orders). The
 * textbook's tables of the properties (Definice 7.10, Pozorování 7.5 and 7.6) are one item a row, the property, then its
 * formula and set relation; the small pictures of Definice 7.5 and Pozorování 7.6 are drawn as arrows, a loop as an arrow
 * from a vertex to itself; the overbrace of the n-th power is an underset (the engine has no overbrace); the path of
 * Poznámka 7.15 from a up to b is a column. Of a few items only the statement is quoted: Poznámka 7.11 without the sentence
 * that cites chapter 6, Poznámka 7.16 from why ¬(x ≺ a) is not a ⪯ x on (without its opening question), Poznámka 7.17 its gcd half,
 * Důsledek 7.2 its list, Pozorování 7.9 its first two points of each order (the third points to Poznámka 7.19).
 */
val DmlRefNamesK7: List<RefName> = listOf(
    RefName("def", "7.1", "binárnej relácie", "Binárna relácia", listOf(
        p("""Nechť §X, Y§ jsou libovolné neprázdné množiny a §R \subseteq X \times Y§ je libovolná. Trojice §(R,X,Y)§ se nazývá **binární relace** z §X§ do §Y§. Množinu §X§ nazýváme **levým oborem** a množinu §Y§ **pravým oborem** relace §(R,X,Y)§."""),
        i("""Prvek §a§ **je v relaci** §R§ s prvkem §b§ §\stackrel{\text{def}}{\Leftrightarrow} (a, b) \in R§, značíme §aRb§."""),
        i("""Prvek §a§ **není v relaci** §R§ s prvkem §b§ §\stackrel{\text{def}}{\Leftrightarrow} (a, b) \notin R§, značíme §\neg(aRb)§."""),
        i("""Binární relace **na množině** §X§ je trojice §(R,X,X)§."""),
        i("""Je-li levý a pravý obor binární relace §(R,X,Y)§ jasný z kontextu, značíme ji jednoduše §R§."""),
        i("""Nehrozí-li nedorozumění, vynecháváme přívlastek binární a mluvíme jen o **relaci**. Binární relace je speciální případ tzv. §n§-ární relace z následující definice (pro §n=2§)."""),
    )),
    RefName("def", "7.2", "n-árnej relácie", "n-árna relácia", listOf(
        p("""Nechť §X_1, X_2, \ldots, X_n§ pro §n \in\mathbb{N}§ jsou neprázdné množiny a §R \subseteq X_1 \times X_2 \times \cdots \times X_n§. Potom se §(n+1)§tice §(R,X_1, X_2, \ldots, X_n)§ nazývá **§n§-ární relace**. Je-li §R \subseteq X^n§, pak §(R,X,X,\ldots,X)§ nazýváme **§n§-ární relací na** §X§."""),
    )),
    RefName("def", "7.3", "definičného oboru a oboru hodnôt relácie", "Definičný obor a obor hodnôt relácie", listOf(
        p("""Pro binární relaci §R \subseteq X\times Y§ definujeme"""),
        i("""**definiční obor** relace:"""),
        b("""D_R := \{a \in X \ |\softbreak[2] (\exists b\in Y) (aRb) \} \softbreak[1]\subseteq X,"""),
        i("""**obor hodnot** relace:"""),
        b("""H_R := \{b \in Y \ |\softbreak[2] (\exists a\in X) (aRb) \} \softbreak[1]\subseteq Y."""),
    )),
    RefName("def", "7.4", "matice relácie", "Matica relácie", listOf(
        p("""Buď §R\subseteq X\times Y§, kde §X=\{x_1,x_2,\dots,x_m\}§ a §Y=\{y_1,y_2,\dots,y_n\}§. Pak definujeme **(booleovskou) matici relace §R§** jako matici rozměru §m\times n§ splňující"""),
        b("""(M_R)_{i,j}=\left\{\begin{array}{ll} 1 & \text{ pokud }x_i R y_j,\\ 0 & \text{ pokud }\neg(x_i R y_j). \end{array}\right."""),
    )),
    RefName("def", "7.5", "diagramu relácie", "Diagram relácie", listOf(
        p("""Buď §R\subseteq X\times Y§ definovaná na různých neprázdných konečných množinách §X\neq Y§. **Diagram relace §R\subseteq X\times Y§** definujeme jako orientovaný bipartitní graf §(X, Y, R)§. Jeho vrcholy jsou tedy všechny prvky množin §X§ a §Y§ (případné společné prvky jsou v grafu dvakrát) a z vrcholu §x\in X§ do §y\in Y§ vede šipka právě tehdy, pokud §xRy§."""),
        p("""Buď §R\subseteq X\times X§ relace na neprázdné konečné množině §X§. **Diagram relace §R\subseteq X\times X§** definujeme jako orientovaný graf §(X, R)§. Jeho vrcholy jsou tedy všechny prvky množiny §X§ a z vrcholu §a\in X§ do §b\in X§ vede šipka právě tehdy, pokud §aRb§."""),
        p("""Poznamenejme, že vyskytují-li se pro nějaké prvky §a,b\in X, a\neq b§ v relaci obě dvojice §(a,b),(b,a)§, dáváme přednost minimalistickému znázornění §a\leftrightarrow b§ namísto druhého možného §a\rightarrow b§, §b\rightarrow a§."""),
    )),
    RefName("poznamka", "7.4", "o zjednotení, prieniku a porovnaní relácií", "Zjednotenie, prienik a porovnanie relácií", listOf(
        p("""Na relace (se stejnými levými a stejnými pravými obory) můžeme aplikovat operace **sjednocení** i **průniku**. Není to nic neobvyklého, přece jen relace je množinou. Pro libovolné relace §(R,X,Y)§ a §(S,X,Y)§ tedy jsou definovány"""),
        b("""R \cup S = \{ (x,y) \in X \times Y \ |\softbreak[2] xRy \vee xSy \},"""),
        b("""R \cap S = \{ (x,y) \in X \times Y \ |\softbreak[2] xRy \wedge xSy \}."""),
        p("""Obdobně pro relace §R_1, R_2, \dots, R_n \subseteq X \times Y§ platí"""),
        b("""\bigcup_{i=1}^n R_i = \{ (x,y) \in X \times Y \ |\softbreak[2] (\exists i \in \{1,\dots,n\})(x (R_i) y) \},"""),
        b("""\bigcap_{i=1}^n R_i = \{ (x,y) \in X \times Y \ |\softbreak[2] (\forall i \in \{1,\dots,n\})(x (R_i) y) \}."""),
        p("""Stejným způsobem můžeme definovat i průnik a sjednocení spočetně mnoha množin (relací) §R_1, R_2, R_3, \ldots§, značeno §\bigcap_{i=1}^{\infty} R_i§ a §\bigcup_{i=1}^{\infty} R_i§. Jediný rozdíl by byl u kvantifikace indexu §i§, nahradili bychom ji za §(\exists i\in\mathbb{N})§, resp. §(\forall i\in\mathbb{N})§."""),
        p("""Libovolné relace §(R,X,Y)§ a §(S,X,Y)§ také zřejmě můžeme porovnávat ve smyslu množinové inkluze (jakožto podmnožiny §X \times Y§):"""),
        i("""§R=S§ platí právě tehdy, když §(\forall x \in X)(\forall y \in Y)(xRy \Leftrightarrow xSy)§"""),
        i("""§R \subseteq S§ platí právě tehdy, když §(\forall x \in X)(\forall y \in Y)(xRy \Rightarrow xSy)§"""),
    )),
    RefName("def", "7.6", "inverznej relácie", "Inverzná relácia", listOf(
        p("""Buď §(R,X,Y)§ binární relace. Potom **inverzní relací** k §R§ (případně **inverzí relace** §R§) rozumíme binární relaci §(R^{-1},Y,X)§, kde"""),
        b("""R^{-1} := \{(y,x)\in Y\times X \ |\softbreak[2] (x,y)\in R\}."""),
    )),
    RefName("def", "7.7", "zloženia relácií", "Zloženie relácií", listOf(
        p("""Pro binární relace §(R,Y,Z)§ a §(S,X,Y)§ definujeme jejich **složení (složenou relaci)** §((R \circ S),X,Z)§:"""),
        b("""x (R\circ S) z\ \softbreak[1]\stackrel{\text{def}}{\Leftrightarrow}\ (\exists y\in Y) (xSy\ \softbreak[1]\wedge\ yRz)."""),
        p("""Nehrozí-li nedorozumění, operátor §\circ§ můžeme při zápisu složení relací vynechat."""),
    )),
    RefName("pozorovanie", "7.1", "o asociativite zloženia relácií", "Asociativita zloženia relácií", listOf(
        p("""Buďte §(R,Z,V),(S,Y,Z)§ a §(T,X,Y)§ binární relace. Pro jejich složení platí:"""),
        b("""(R\circ S)\circ T\ =\ R\circ (S\circ T)"""),
    )),
    RefName("veta", "7.1", "o inverzii a zložení s prienikom a zjednotením relácií", "Inverzia a zloženie s prienikom a zjednotením relácií", listOf(
        p("""Nechť §R, S, T§ jsou libovolné relace na množině §X§. Pro jejich průniky, sjednocení, inverze a složení platí:"""),
        i("""§(R \cup S)\circ T = (R\circ T) \cup (S\circ T)§"""),
        i("""§(R \cap S)\circ T \subseteq (R\circ T) \cap (S\circ T)§"""),
        i("""§(R \cup S)^{-1} = R^{-1} \cup S^{-1}§"""),
        i("""§(R \cap S)^{-1} = R^{-1} \cap S^{-1}§"""),
        i("""§(R \circ S)^{-1} = S^{-1}\circ R^{-1}§"""),
        i("""§R \subseteq S \Rightarrow (R\circ T) \subseteq (S\circ T)§"""),
    )),
    RefName("tvrdenie", "7.1", "o zložení relácií a násobení matíc", "Zloženie relácií a násobenie matíc", listOf(
        p("""Buďte §X,Y,Z§ konečné neprázdné množiny. Dále nechť §(R,Y,Z)§ a §(S,X,Y)§ jsou binární relace s booleovskými maticemi §M_R§, resp. §M_S§. Pro matici složené relace §R\circ S§ platí"""),
        b("""(M_{R\circ S})_{i,j}=\left\{\begin{array}{ll} 1&\text{ pokud }\\ &\quad (M_S \cdot M_R)_{i,j}\geq 1,\\ 0&\text{ pokud }\\ &\quad (M_S \cdot M_R)_{i,j}=0. \end{array}\right."""),
    )),
    RefName("def", "7.8", "prázdnej, diagonálnej a úplnej relácie", "Prázdna, diagonálna a úplná relácia", listOf(
        p("""Buď §X§ neprázdná množina. Na ní definujeme následující speciální relace:"""),
        i("""**prázdná relace**: §O_X = \emptyset§"""),
        i("""**identická/diagonální relace (diagonála)**: §\Delta_X = \{(x,x)\ |\ x\in X\}§"""),
        i("""**úplná relace**: §X\times X§"""),
    )),
    RefName("pozorovanie", "7.2", "o zložení so špeciálnymi reláciami", "Zloženie so špeciálnymi reláciami", listOf(
        p("""Identická, resp. prázdná relace hraje na množině relací roli jednotkového, resp. nulového prvku vůči operaci skládání, neboť pro libovolnou relaci §R \subseteq X \times X§ platí"""),
        b("""\begin{aligned}\Delta_X \circ R = R &= R \circ \Delta_X,\\ O_X \circ R = O_X &= R \circ O_X.\end{aligned}"""),
    )),
    RefName("def", "7.9", "mocniny a uzáverov relácie", "Mocnina a uzávery relácie", listOf(
        p("""Buď §R \subseteq X \times X§. Pro každé §n\in\mathbb{Z}§ definujeme"""),
        b("""R^n = \left\{\begin{array}{l} \Delta_X \\ \quad \text{pro}\ n=0 \\ \underset{n\text{krát}}{R \circ R \circ \cdots \circ R} \\ \quad \text{pro}\ n>0 \\ (R^{-n})^{-1} \\ = (R^{-1})^{-n} \\ \quad \text{pro}\ n<0 \end{array}\right."""),
        p("""Dále definujeme"""),
        i("""**tranzitivní uzávěr** §R^+§:"""),
        b("""R^+ := \bigcup_{i=1}^\infty R^i \softbreak[1]= R \cup R^2 \cup R^3 \cup \cdots\,,"""),
        i("""**reflexivně-tranzitivní uzávěr** §R^*§:"""),
        b("""R^* := \bigcup_{i=0}^\infty R^i \softbreak[1]= \Delta_X \cup R \softbreak[1]\cup R^2 \cup R^3 \cup \cdots\,."""),
    )),
    RefName("poznamka", "7.7", "o uzáveroch intuitívne", "Uzávery intuitívne", listOf(
        p("""Mějme binární relaci §R \subseteq X\times X§. Platí"""),
        b("""x(R^+)y \softbreak[1]\Leftrightarrow x \Big( \bigcup_{i=1}^\infty R^i \Big) y \softbreak[1]\Leftrightarrow (\exists i \in\mathbb{N}) \big( x(R^i)y \big)."""),
        p("""To můžeme slovně interpretovat následovně:"""),
        i("""§xRy§ můžeme číst jako „§x§ je od §y§ vzdálen na jeden krok v §R§.“. V diagramu relace mezi nimi existuje **hrana** (šipka)."""),
        i("""§x(R^+)y§ můžeme číst jako „§x§ je od §y§ vzdálen na libovolný počet kroků v §R§.“. V diagramu relace mezi nimi existuje **cesta** (posloupnost šipek) délky alespoň §1§."""),
        i("""§x(R^*)y§ můžeme číst jako „§x§ je od §y§ vzdálen na libovolný počet kroků v §R§ nebo jsou to tytéž prvky.“. V diagramu relace mezi nimi existuje **cesta** (posloupnost šipek), připouštíme i cestu délky §0§."""),
    )),
    RefName("def", "7.10", "vlastností relácií na množine", "Vlastnosti binárnych relácií na množine", listOf(
        p("""Buď §R \subseteq X \times X§ binární relace. Řekneme, že §R§ splňuje některou z následujících vlastností, právě když platí příslušná formule nebo ekvivalentní množinový vztah:"""),
        i("""**(RE)** reflexivita: §(\forall x\in X) \Big(xRx\Big)§, §\Delta_X \subseteq R§"""),
        i("""**(SY)** symetrie: §(\forall x,y\in X) \Big(xRy \Rightarrow yRx\Big)§, §R^{-1} =R§"""),
        i("""**(TR)** tranzitivita: §(\forall x,y,z\in X) \Big( (xRy \wedge yRz) \Rightarrow xRz \Big)§, §R^2 \subseteq R§"""),
        i("""**(AN)** antisymetrie: §(\forall x,y\in X) \Big( (xRy\wedge yRx) \Rightarrow x=y \Big)§, §(R\ \cap R^{-1}) \subseteq \Delta_X§"""),
        i("""**(AS)** asymetrie: §(\forall x,y\in X) \Big( xRy\Rightarrow \neg(yRx) \Big)§, §R\ \cap R^{-1} = O_X§"""),
        i("""**(IR)** ireflexivita: §(\forall x\in X) \Big( \neg(xRx) \Big)§, §R\ \cap \Delta_X = O_X§"""),
    )),
    RefName("pozorovanie", "7.3", "o vlastnostiach inverznej relácie", "Vlastnosti inverznej relácie", listOf(
        p("""Má-li relace §R§ na množině §X§ některé z vlastností (RE) až (IR), pak tytéž vlastnosti má také inverzní relace §R^{-1}§."""),
    )),
    RefName("pozorovanie", "7.4", "o úprave relácie pre (RE) až (IR)", "Ako upraviť reláciu pre (RE) až (IR)", listOf(
        p("""Pro splnění vlastností (RE), (SY) a (TR) musíme relaci §R\subseteq X\times X§ vhodně doplnit, pro (AN), (AS) a (IR) z ní musíme naopak některé dvojice odebrat. Minimální úpravy zajišťující splnění některých vlastností jsou následující:"""),
        i("""§R \cup \Delta_X§ je nejmenší reflexivní relace obsahující relaci §R§,"""),
        i("""§R \cup R^{-1}§ je nejmenší symetrická relace obsahující relaci §R§,"""),
        i("""§R^+§ je nejmenší tranzitivní relace obsahující relaci §R§,"""),
        i("""§R\setminus\Delta_X§ je největší ireflexivní relace obsažená v relaci §R§."""),
    )),
    RefName("pozorovanie", "7.5", "o vlastnostiach relácie podľa booleovskej matice", "Vlastnosti relácie podľa booleovskej matice", listOf(
        p("""Uvažujme relaci §R \subseteq X \times X§, kde §|X|=n§ má prvky oindexované §1§ až §n§. §R§ splňuje některou z následujících vlastností právě tehdy, když platí příslušná formule pro její booleovskou matici §M_R§:"""),
        i("""**(RE)** reflexivita: §(\forall i\in\{1,2,\dots,n\})§ §\Big( (M_R)_{i,i}=1 \Big)§"""),
        i("""**(SY)** symetrie: §(M_R)^T=M_R§, neboli §(\forall i,j\in\{1,2,\dots,n\})§ §\Big( (M_R)_{i,j}=(M_R)_{j,i} \Big)§"""),
        i("""**(TR)** tranzitivita: §(\forall i,j\in\{1,2,\dots,n\})§ §\Big( (M_{R^2})_{i,j}=1 \Rightarrow (M_R)_{i,j}=1 \Big)§"""),
        i("""**(AN)** antisymetrie: §(\forall i,j\in\{1,2,\dots,n\})§ §\Big( (i\neq j) \Rightarrow \neg\big((M_R)_{i,j}=1\wedge (M_R)_{j,i}=1\big) \Big)§"""),
        i("""**(AS)** asymetrie: §(\forall i,j\in\{1,2,\dots,n\})§ §\neg\Big((M_R)_{i,j}=1\wedge (M_R)_{j,i}=1\Big)§"""),
        i("""**(IR)** ireflexivita: §(\forall i\in\{1,2,\dots,n\})§ §\Big( (M_R)_{i,i}=0 \Big)§"""),
    )),
    RefName("pozorovanie", "7.6", "o vlastnostiach relácie podľa diagramu", "Vlastnosti relácie podľa diagramu", listOf(
        p("""Uvažujme relaci §R \subseteq X \times X§, kde §|X|=n§. §R§ splňuje některou z následujících vlastností právě tehdy, když její diagram splňuje následující požadavky:"""),
        i("""**(RE)** reflexivita: každý vrchol §a\in X§ má smyčku"""),
        i("""**(SY)** symetrie: za každou hranu je v diagramu i hrana k ní opačná: §a\rightarrow b\ \Rightarrow\ a\leftrightarrow b§"""),
        i("""**(TR)** tranzitivita: za každou cestu délky §2§ existuje i hrana spojující její krajní vrcholy: §a\rightarrow b\rightarrow c\ \Rightarrow\ a\rightarrow c§"""),
        i("""**(AN)** antisymetrie: v diagramu se NEvyskytují hrany typu §a\leftrightarrow b§, pro §a\neq b§ (smyčky jsou možné)"""),
        i("""**(AS)** asymetrie: v diagramu se NEvyskytují hrany typu §a\leftrightarrow b§, §a\rightarrow a§"""),
        i("""**(IR)** ireflexivita: v diagramu se NEvyskytují smyčky"""),
    )),
    RefName("def", "7.11", "ekvivalencie", "Ekvivalencia", listOf(
        p("""Binární relaci §R§ na množině §X§ nazýváme **ekvivalencí na §X§** (případně **relací ekvivalence** nebo jen **ekvivalencí**), pokud je současně reflexivní, symetrická a tranzitivní."""),
        p("""Tedy, ekvivalencí na §X§ je každá množina §R§ splňující"""),
        b("""(\Delta_X\subseteq R \subseteq X\times X) \softbreak[1]\wedge (R^{-1}=R) \softbreak[1]\wedge (R^2 \subseteq R)."""),
    )),
    RefName("def", "7.12", "triedy prvku v ekvivalencii", "Trieda prvku v ekvivalencii", listOf(
        p("""Nechť §R§ je ekvivalence na množině §X§. Pro každé §a\in X§ definujeme **třídu prvku §a§ v ekvivalenci** §R§ jako podmnožinu"""),
        b("""[a]_R := \{x\in X \ |\softbreak[2] xRa\}."""),
    )),
    RefName("veta", "7.3", "o triedach prvkov v ekvivalencii", "Vlastnosti tried prvkov v ekvivalencii", listOf(
        p("""Buďte §R§ ekvivalence na množině §X§. Pro libovolné §a\in X§ platí §a \in [a]_R§."""),
        p("""Dále pro třídy libovolných prvků §a,b\in X§ platí:"""),
        i("""pokud §aRb§, pak §[a]_R = [b]_R§,"""),
        i("""pokud §\neg(aRb)§, pak §[a]_R \cap [b]_R = \emptyset§."""),
        p("""Třídy prvků tedy mohou být buď totožné, nebo disjunktní, jiná možnost nemůže nastat."""),
    )),
    RefName("def", "7.13", "rozkladu množiny", "Rozklad množiny", listOf(
        p("""Buď §X \neq \emptyset§. **Rozkladem množiny** §X§ rozumíme jakoukoli množinu §\mathcal{X}§ neprázdných podmnožin množiny §X§, která splňuje současně"""),
        i("""podmínku pokrytí §(\forall z \in X)(\exists M \in \mathcal{X})(z \in M)§,"""),
        i("""podmínku disjunkce §(\forall M,N \in \mathcal{X}) (M \neq N \Rightarrow M \cap N =\emptyset)§."""),
        p("""Prvky §M \in \mathcal{X}§ tohoto systému nazýváme **třídami rozkladu** množiny §X§."""),
    )),
    RefName("veta", "7.4", "o ekvivalenciách a rozkladoch", "Ekvivalencie a rozklady sa navzájom určujú", listOf(
        p("""Buď §X§ neprázdná množina. Platí:"""),
        i("""Pro každou ekvivalenci §R§ na §X§ je §\{ [a]_R \ |\ a\in X\}§ rozkladem množiny §X§."""),
        i("""Pro každou dvojici různých ekvivalencí §R§, §S§ platí, že §\{ [a]_R \ |\ a\in X\}§ a §\{ [a]_S \ |\ a\in X\}§ jsou různé rozklady množiny §X§."""),
        i("""Pro každý rozklad §\mathcal{X}§ množiny §X§ existuje ekvivalence §R§ na §X§ taková, že §\mathcal{X} = \{ [a]_R \ |\ a\in X\}§."""),
        p("""Z bodů výše vyplývá, že mezi ekvivalencemi a rozklady existuje vzájemně jednoznačná souvislost (tj. různé rozklady definují různé ekvivalence a naopak)."""),
    )),
    RefName("def", "7.14", "faktorovej množiny", "Faktorová množina", listOf(
        p("""Buď §X§ neprázdná množina a §R§ ekvivalence na §X§."""),
        i("""Rozklad množiny §X§ na třídy prvků v §R§ nazýváme **faktorová množina množiny §X§ (podle ekvivalence §R§)**, nebo také **faktormnožina**. Pro zdůraznění vztahu s ekvivalencí budeme namísto §\mathcal{X}§ používat značení:"""),
        b("""X/R := \{ [a]_R \ |\softbreak[2] a\in X\}."""),
        i("""Třídy §[a]_R§ můžeme také nazývat **třídami ekvivalence**, případně **třídami rozkladu**, a jelikož pro každý prvek §x\in [a]_R§ platí §[x]_R=[a]_R§, každý prvek dané třídy můžeme nazvat jejím **reprezentantem**."""),
        i("""Pokud nehrozí nedorozumění, třídu §[a]_R§ můžeme značit také §\overline{a}§ (určenou ovšem svým libovolným prvkem)."""),
    )),
    RefName("pozorovanie", "7.8", "o kongruencii ako ekvivalencii", "Kongruencia je ekvivalencia", listOf(
        p("""Relace kongruence §\ \equiv (\bmod m)§ je relace ekvivalence na množině celých čísel §\mathbb{Z}§."""),
    )),
    RefName("poznamka", "7.11", "o faktorovej množine ℤ podľa kongruencie", "Faktorová množina ℤ podľa kongruencie modulo", listOf(
        p("""Uvažujme relaci kongruence modulo §m§ na §\mathbb{Z}§. Každému §a\in\mathbb{Z}§ přísluší v kongruenci třída §[a]_m§ definovaná jako"""),
        b("""[a]_m = \{ x \in \mathbb{Z} \ |\softbreak[2] x \equiv a (\bmod{m}) \}"""),
        p("""(jejíž značení dle definice, §[a]_{\equiv (\bmod m)}§, budeme zkracovat na §[a]_m§). Její faktorová množina je pak dle definice rovna"""),
        b("""\mathbb{Z}_{/ {\equiv (\bmod m)}} = \{ [a]_{m} \ |\softbreak[2] a\in\mathbb{Z}\}."""),
        p("""Faktormnožina dle kongruence je tedy pouze §m§-prvková a jako reprezentanty tříd obvykle volíme právě všechny zbytky po dělení modulem §m§:"""),
        b("""\mathbb{Z}_{/ {\equiv (\bmod m)}} = \{ [0]_{m}, [1]_{m}, \softbreak[1][2]_{m}, \dots, [m-1]_{m} \}."""),
    )),
    RefName("def", "7.16", "čiastočného usporiadania", "Čiastočné usporiadanie", listOf(
        p("""Binární relaci §R§ na množině §X§ nazýváme **částečným uspořádáním na §X§** (případně jen **uspořádáním**), pokud je současně reflexivní, antisymetrická a tranzitivní. Tedy, částečným uspořádáním na §X§ je každá množina §R§ splňující"""),
        b("""(\Delta_X \subseteq R \subseteq X\times X) \softbreak[1]\wedge (R \cap R^{-1} \subseteq \Delta_X) \softbreak[1]\wedge (R^2 \subseteq R)."""),
        p("""Dvojici §(X,R)§ pak nazýváme **částečně uspořádanou množinou**. Pro zdůraznění faktu, že §R§ je částečné uspořádání, jej můžeme značit §R=\preceq§ a částečně uspořádanou množinu pak §(X,\preceq)§."""),
    )),
    RefName("def", "7.17", "ostrého usporiadania", "Odvodené ostré usporiadanie", listOf(
        p("""Nechť §\preceq§ je částečné uspořádání na množině §X§. Binární relaci §\prec§ na §X§ definovanou vztahem"""),
        b("""x \prec y \stackrel{\text{def}}{\Leftrightarrow} (x \preceq y \wedge x \neq y)"""),
        p("""nazýváme **ostrým uspořádáním** odvozeným od částečného uspořádání §\preceq§. Ekvivalentně lze §\prec§ odvozené od §R=\preceq§ definovat množinově jako"""),
        b("""\prec\ := (\preceq \setminus \Delta_X) = (R \setminus \Delta_X)."""),
    )),
    RefName("tvrdenie", "7.2", "o vlastnostiach ostrého usporiadania", "Vlastnosti ostrého usporiadania", listOf(
        p("""Nechť §(X,\preceq)§ je částečně uspořádaná množina a §\prec§ je odvozené ostré uspořádání. Potom platí:"""),
        i("""§(\forall a,b \in X)(a\prec b \Rightarrow a\preceq b)§,"""),
        b("""(\forall a,b,c \in X) \Big( \big( (a\prec b \wedge b\preceq c) \softbreak[1]\vee (a\preceq b \wedge b\prec c) \big) \softbreak[1]\Rightarrow a\prec c\Big),"""),
        i("""§\prec§ je ireflexivní, antisymetrická (tedy asymetrická) a tranzitivní relace."""),
    )),
    RefName("tvrdenie", "7.3", "o návrate od ostrého k čiastočnému usporiadaniu", "Od ostrého späť k čiastočnému usporiadaniu", listOf(
        p("""Nechť §R§ je libovolná binární relace na množině §X§, která je asymetrická a tranzitivní. Definujeme-li na §X§ relaci §S := R\ \cup \Delta_X§, pak je §(X,S)§ částečně uspořádaná množina. Navíc, relace ostrého uspořádání §S\setminus\Delta_X§ odvozená z §S§ je právě relace §R§."""),
    )),
    RefName("def", "7.18", "redukcie relácie a relácie pokrytia", "Redukcia relácie a relácia pokrytia", listOf(
        p("""Nechť §R§ je libovolná binární relace na množině §X§. **Redukcí** relace §R§ nazýváme relaci §R_r§ definovanou vztahem"""),
        b("""R_r = R \setminus R^2."""),
        p("""Je-li §R=\prec§ ostrým uspořádáním na §X§, pak jeho redukci §\prec_r§ nazýváme **relací pokrytí** nebo též **bezprostředního předcházení**."""),
    )),
    RefName("veta", "7.5", "o usporiadaní a jeho relácii pokrytia", "Usporiadanie a jeho relácia pokrytia", listOf(
        p("""Nechť §(X,R)=(X,\preceq)§ je libovolná konečná částečně uspořádaná množina. Označme z §\preceq§ odvozené ostré uspořádání §\prec=R\setminus\Delta_X§ a relaci pokrytí §\prec_r=(R\setminus\Delta_X)\setminus(R\setminus\Delta_X)^2§. Uspořádání §\preceq§ je pomocí §\prec§ i §\prec_r§ jednoznačně určeno:"""),
        i("""částečné uspořádání §\preceq§ je rovno §\prec\cup\Delta_X§,"""),
        i("""ostré uspořádání §\prec§ je rovno tranzitivnímu uzávěru své redukce,"""),
        i("""výchozí částečné uspořádání §\preceq§ je rovno reflexivně-tranzitivnímu uzávěru své relace pokrytí."""),
        p("""Schematicky:"""),
        b("""\text{částečné usp.}\, (\preceq)\ \underset{(\cdot)\cup\Delta_X}{\overset{(\cdot)\setminus\Delta_X}{\rightleftarrows}}\ \softbreak[1]\text{ostré usp.}\, (\prec)\ \underset{(\cdot)^+}{\overset{(\cdot)_r}{\rightleftarrows}}\ \softbreak[1]\text{relace pokrytí}\, (\prec_r)"""),
    )),
    RefName("tvrdenie", "7.4", "o deliteľnosti ako usporiadaní", "Deliteľnosť je usporiadanie na ℕ", listOf(
        p("""Relace dělitelnosti §|§ je (částečné) uspořádání na §\mathbb{N}_0§ a §\mathbb{N}§ (ne však na §\mathbb{Z}§), jelikož:"""),
        i("""(RE): §(\forall n \in \mathbb{Z})(n|n)§,"""),
        i("""(TR): §(\forall a,b,c \in \mathbb{Z}) \Big( (a|b \wedge b|c) \Rightarrow a|c \Big)§,"""),
        i("""(AN): §(\forall a,b \in \mathbb{N}_0) \Big( (a|b \wedge b|a) \Rightarrow a=b \Big)§ (nemusí platit pro §a,b \in \mathbb{Z}§)."""),
    )),
    RefName("def", "7.19", "Hasseho diagramu", "Hasseho diagram", listOf(
        p("""Nechť §R=\preceq§ je částečné uspořádání na konečné množině §X\neq\emptyset§. **Hasseovým diagramem** uspořádání §R§ nazveme neorientovaný graf, který vznikne z diagramu odvozené relace bezprostředního předcházení §\prec_r§ tak, že každou orientovanou hranu nahradíme neorientovanou hranou vedoucí „zdola nahoru“,"""),
        b("""a\rightarrow b \quad \rightsquigarrow \quad \underset{a}{\overset{b}{\mid}}"""),
        p("""Přitom prvky, do kterých v původním diagramu žádná hrana nevede (nejsou v §H_{\prec}§), budou v dolní části diagramu, prvky, ze kterých žádná hrana nevede (nejsou v §D_{\prec}§), budou v horní části."""),
    )),
    RefName("poznamka", "7.15", "o čítaní Hasseho diagramu", "Ako čítať Hasseho diagram", listOf(
        p("""Jak na obou druzích diagramu poznáme, které prvky s kterými jsou v relaci §\preceq§?"""),
        i("""§a \preceq b§ právě tehdy, když v diagramu relace §(X,\preceq)§ existuje hrana §a\rightarrow b§."""),
        i("""§a \preceq b§ právě tehdy, když v Hasseově diagramu relace §(X,\preceq)§ jsou §a§ a §b§ stejný vrchol nebo existuje **cesta odspoda nahoru**"""),
        b("""\begin{array}{c} b \\ \mid \\ \vdots \\ \mid \\ a \end{array}"""),
    )),
    RefName("def", "7.20", "minima, maxima a ďalších význačných prvkov", "Minimá, maximá a ďalšie význačné prvky", listOf(
        p("""Nechť §(A,\preceq)§ je částečně uspořádaná množina a §\prec§ je odvozené ostré uspořádání. Nechť §M\subseteq A§ je neprázdná podmnožina množiny §A§."""),
        i("""prvek §a \in M§ je **nejmenší prvek** množiny §M§, jestliže §(\forall x \in M) (a \preceq x)§"""),
        i("""prvek §a \in M§ je **minimální prvek** množiny §M§ (značíme §a\in\min(M)§), jestliže §(\forall x \in M) \neg(x \prec a)§"""),
        i("""prvek §b \in M§ je **největší prvek** množiny §M§, jestliže §(\forall x \in M) (x \preceq b)§"""),
        i("""prvek §b \in M§ je **maximální prvek** množiny §M§ (značíme §b\in\max(M)§), jestliže §(\forall x \in M) \neg(b \prec x)§"""),
    )),
    RefName("poznamka", "7.16", "o minime, maxime a Hasseho diagrame", "Minimum, maximum a Hasseho diagram", listOf(
        p("""Výrok §\neg(x \prec a)§ totiž není ekvivalentní k §(a \preceq x)§. Částečné uspořádání nevyžaduje, aby každé dva prvky byly v nějakém pořadí spolu v relaci, fakt §\neg(x \prec a)§ tedy může znamenat i §\neg(x \preceq a) \wedge \neg (a \preceq x)§."""),
        p("""Máme-li však k dispozici Hasseův diagram, všechny extremální prvky lze určit rovnou. Jak snadno nahlédneme, prvek je"""),
        i("""nejmenší v §X§, je-li spojen cestou odspoda nahoru s každým dalším prvkem, vždy jako ten „menší“,"""),
        i("""minimální v §X§, nevede-li z něj žádná cesta směrem dolů,"""),
        i("""největší v §X§, je-li spojen cestou odspoda nahoru s každým dalším prvkem, vždy jako ten „větší“,"""),
        i("""maximální v §X§, nevede-li z něj žádná cesta směrem nahoru."""),
    )),
    RefName("tvrdenie", "7.5", "o vlastnostiach extremálnych prvkov", "Vlastnosti extremálnych prvkov", listOf(
        p("""Nechť §(A,\preceq)§ je částečně uspořádaná množina, §M\subseteq A§ nějaká její neprázdná podmnožina."""),
        i("""Jestliže existuje nejmenší prvek §M§, pak je jediný."""),
        i("""Jestliže §m_1 \in \min(M), m_2 \in \min(M)§ a §m_1 \preceq m_2§, pak §m_1 = m_2§."""),
        i("""Jestliže je §m§ nejmenší prvek §M§, pak §m \in \min(M)§ a jiné minimum už množina §M§ nemá."""),
        i("""Jestliže existuje největší prvek §M§, pak je jediný."""),
        i("""Jestliže §m_1 \in \max(M), m_2 \in \max(M)§ a §m_1 \preceq m_2§, pak §m_1 = m_2§."""),
        i("""Jestliže je §m§ největší prvek §M§, pak §m \in \max(M)§ a jiné maximum už množina §M§ nemá."""),
    )),
    RefName("poznamka", "7.17", "o gcd ako najväčšom prvku podľa deliteľnosti", "gcd ako extremálny prvok podľa deliteľnosti", listOf(
        p("""V Kapitole 6 jsme si nejmenší společný násobek a největší společný dělitel definovali trochu neobvykle, tj. ne jako nejmenší/největší dle §\leq§. Skutečně jsou nejmenší, resp. největší, jen podle jiného uspořádání, podle dělitelnosti!"""),
        i("""Největší společný dělitel §n=\gcd(a,b)§ definovaný vlastností"""),
        b("""\Big( n|a \wedge n|b \softbreak[1]\wedge (\forall d\in\mathbb{N}_0) \big( ( d|a \wedge d|b ) \Rightarrow d|n \big) \Big)"""),
        p("""je největším prvkem množiny společných dělitelů §a,b§ v uspořádání §|§. To je neprázdná podmnožina §\mathbb{N}_0§, jelikož §1§ vždy patří mezi společné dělitele, a má tak smysl hledat její největší prvek."""),
    )),
    RefName("dosledok", "7.2", "o extremálnych prvkoch v ℕ a ℕ₀", "Extremálne prvky v ℕ a ℕ₀ podľa ≤ a |", listOf(
        p("""Jaké jsou extremální prvky v množinách §\mathbb{N}, \mathbb{N}_0§ částečně uspořádaných pomocí klasického §\leq§ a dělitelnosti?"""),
        i("""§(\mathbb{N},\leq)§: nejmenším (a tedy jediným minimálním) prvkem je §1§, největší ani maximální neexistují,"""),
        i("""§(\mathbb{N}_0,\leq)§: nejmenším (a tedy jediným minimálním) prvkem je §0§, největší ani maximální neexistují,"""),
        i("""§(\mathbb{N},|)§: nejmenším (a tedy jediným minimálním) prvkem je §1§, největší ani maximální neexistují,"""),
        i("""§(\mathbb{N}_0,|)§: nejmenším (a tedy jediným minimálním) prvkem je §1§, největším (a tedy i jediným maximálním) je §0§,"""),
        i("""§(\mathbb{N}\setminus\{1\},|)§: minimální prvky jsou všechna prvočísla, nejmenší, největší ani maximální neexistují."""),
    )),
    RefName("def", "7.21", "porovnateľnosti a úplného usporiadania", "Porovnateľnosť, úplné usporiadanie", listOf(
        p("""Nechť §(A,\preceq)§ je částečně uspořádaná množina."""),
        i("""Řekneme, že §a,b\in A§ jsou **porovnatelné**, jestliže §a \preceq b§ nebo §b \preceq a§."""),
        i("""Řekneme, že §a,b\in A§ jsou **neporovnatelné**, jestliže ani §a \preceq b§, ani §b \preceq a§ neplatí."""),
        i("""Řekneme, že §\preceq§ je **úplné uspořádání** (též **lineární uspořádání**), jestliže jsou každé dva prvky z §A§ porovnatelné. Dvojici §(A,\preceq)§ pak nazýváme **úplně/lineárně uspořádanou množinou**."""),
    )),
    RefName("def", "7.22", "usporiadania karteziánskeho súčinu", "Usporiadanie karteziánskeho súčinu", listOf(
        p("""Nechť §(A_1, \preceq_1), (A_2, \preceq_2),\ldots, (A_m, \preceq_m)§ jsou částečně uspořádané množiny. Na množině §A = A_1 \times A_2 \times \ldots \times A_m§ definujeme binární relace"""),
        i("""**direktní součin** §\preceq_D§:"""),
        b("""(a_1, \ldots, a_m) \preceq_D (b_1, \ldots, b_m) \ \softbreak[1]\stackrel{\text{def}}{\Leftrightarrow} \ ( \forall i \in \{1,\ldots, m\} ) ( a_i \preceq_i b_i )."""),
        i("""**lexikografické uspořádání** §\preceq_L§:"""),
        b("""\begin{aligned}&(a_1, \ldots, a_m) \preceq_L (b_1, \ldots, b_m) \ \stackrel{\text{def}}{\Leftrightarrow}\\ &\Big( ( \forall i \in \{1,..,m\} ) ( a_i = b_i ) \vee{}\\ &( \exists k \in \{1,..,m\} ) \big( (\forall i < k) ( a_i = b_i ) \wedge ( a_k \prec_k b_k ) \big) \Big).\end{aligned}"""),
    )),
    RefName("pozorovanie", "7.9", "o vlastnostiach odvodených usporiadaní", "Vlastnosti odvodených usporiadaní", listOf(
        p("""Direktní součin"""),
        i("""je vždy částečné uspořádání,"""),
        i("""lze použít k částečnému uspořádání §n§-té mocniny §A^n§ uspořádané množiny §(A,\preceq)§,"""),
        p("""Lexikografické uspořádání"""),
        i("""je vždy částečné uspořádání,"""),
        i("""je-li odvozené od úplných uspořádání, je také úplné,"""),
    )),
)
