package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p

/**
 * Numbered items of DML chapter 7 the cards ask that the app has no card for, quoted word for word (see [RefName]),
 * as far as the relations are lectured (REL1, up to Pozorování 7.6). The textbook's tables of the properties
 * (Definice 7.10, Pozorování 7.5 and 7.6) are one item a row, the property, then its formula and set relation; the
 * small pictures of Definice 7.5 and Pozorování 7.6 are drawn as arrows, a loop as an arrow from a vertex to itself; the overbrace of
 * the n-th power is an underset (the engine has no overbrace).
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
)
