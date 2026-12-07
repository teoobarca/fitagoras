package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.RemarkTitle
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p
import dev.hamper.tabula.data.m

/**
 * Numbered items of the LA1 textbook texts refer to that no card holds (see [RefName]), and the items only the cards ask
 * (data/Cards.kt: chapter 1, Věta 4.7, Lemma 4.13 and the remarks a card needs), so a card's "Celé znenie" and every
 * reference to them show the exact text. Czech word for word from the textbook.
 */
val La1RefNames: List<RefName> = listOf(
    RefName("veta", "1.1", "o jednej rovnici jednej neznámej v reálnych číslach", m("""O jedné rovnici jedné neznámé v §\mathbb{R}§"""), listOf(
        p("""Nechť §a, b \in \mathbb{R}§ a §a \neq 0§. Potom §x = a^{-1}b§ je jediné reálné číslo splňující rovnici §ax = b§."""),
    )),
    RefName("def", "1.2", "grupy", "Grupa", listOf(
        p("""Nechť §M§ je neprázdná množina a §\circ: M \times M \to M§ binární operace. Platí-li"""),
        i("""**asociativní zákon**:"""),
        b("""(\forall a,b,c \in M) \big(a \circ (b \circ c) = (a \circ b) \circ c \big),"""),
        i("""existence **neutrálního prvku**: existuje §e \in M§ tak, že"""),
        b("""(\forall a \in M) \big( a \circ e = e \circ a = a \big),"""),
        i("""existence **inverzních prvků**:"""),
        b("""(\forall a \in M)(\exists a^{-1}\in M) \big(a \circ a^{-1} = a^{-1} \circ a = e\big),"""),
        p("""říkáme, že uspořádaná dvojice §G = (M, \circ)§ je **grupa**."""),
        p("""Platí-li navíc pro §\circ§"""),
        i("""**komutativní zákon**:"""),
        b("""(\forall a,b \in M) \big(a \circ b = b \circ a\big),"""),
        p("""mluvíme o **abelovské grupě**."""),
    )),
    RefName("veta", "1.4", "o jednej rovnici jednej neznámej v grupe", "O jedné rovnici jedné neznámé v grupě", listOf(
        p("""Nechť §(M, \circ)§ je grupa a §a, b \in M§. Potom §x = a^{-1}\circ b§ je jediný prvek §M§ splňující rovnici §a \circ x = b§."""),
    )),
    RefName("lema", "1.7", "o asociativite operácií modulo", "O asociativitě operací modulo", listOf(
        p("""Sčítání a násobení celých čísel modulo §n§ jsou asociativní a zároveň komutativní binární operace."""),
        p("""Navíc platí pro ně tzv. distributivní zákon: Pro libovolná čísla §a,b,c\in \mathbb{Z}§ a §n\in \mathbb{N}§ platí"""),
        b("""a\cdot_n (b +_n c) = a\cdot_n b +_n a\cdot_n c \quad\text{a}\quad\softbreak (a+_n b) \cdot_n c= a\cdot_n c +_n b\cdot_n c."""),
    )),
    RefName("veta", "1.9", "o sčítaní modulo n a grupe", m("""O sčítání modulo §n§ a grupě"""), listOf(
        p("""Množina §\mathbb{Z}_n=\{0,1,\dots,n-1\}§ spolu s operací §+_n§ je grupa."""),
    )),
    RefName("lema", "1.10", "o existencii inverzných prvkov modulo n", m("""O existenci inverzí v §\mathbb{Z}_n§"""), listOf(
        p("""Nechť §n \geq 2§ je přirozené číslo. Pro §m \in \mathbb{Z}_n \setminus \{0\}§ má rovnice"""),
        b("""m \cdot_n x = 1"""),
        p("""řešení §x \in \mathbb{Z}_n§, právě když jsou §m§ a §n§ nesoudělná."""),
        p("""Speciálně, pokud je §n§ prvočíslo, tak řešení existuje pro každé §m\in \mathbb{Z}_n\setminus \{0\}§."""),
    )),
    RefName("veta", "1.11", "o násobení modulo p a grupe", m("""O násobení modulo §p§ a grupě"""), listOf(
        p("""Je-li §p§ prvočíslo, potom množina §\mathbb{Z}_p\setminus \{0\}§ spolu s operací §\cdot_p§ je grupa."""),
    )),
    RefName("def", "1.12", "telesa", "Těleso", listOf(
        p("""Nechť §M§ je neprázdná množina a §+: M \times M \to M§, §\cdot : M \times M \to M§ dvě binární operace. Platí-li, že"""),
        i("""§(M, +)§ je abelovská grupa (neutrální prvek značíme §0§ a nazýváme **nulovým prvkem**),"""),
        i("""§\big(M\setminus \{0\}, \cdot\big)§ je abelovská grupa (neutrální prvek značíme §1§ a nazýváme **jednotkový prvek**),"""),
        i("""platí levý a pravý **distributivní zákon**, tj."""),
        b("""(\forall a,b,c \in M) \Big( a(b + c) = ab + ac \wedge (b+c)a = ba + ca\Big),"""),
        p("""nazýváme uspořádanou trojici §T = (M, +, \cdot)§ **tělesem**."""),
    )),
    RefName("poznamka", "1.15", "o najdôležitejších telesách", "O nejdůležitějších tělesech v BI-LA1", listOf(
        p("""Po celý zbytek tohoto materiálu budeme symbolem §T§ označovat (nějaké libovolné) těleso."""),
        p("""Teorie vyložená v následujícím textu platí pro všechna tělesa, pokud není řečeno jinak. Nicméně vybízíme čtenáře, aby si z praktických důvodů představoval hlavně tělesa §T=\mathbb{Q}, \mathbb{R}, \mathbb{C}§ nebo §\mathbb{Z}_p§."""),
    )),
    RefName("def", "1.17", "sústavy lineárnych rovníc", "Soustava lineárních rovnic (SLR)", listOf(
        p("""Nechť §m§ a §n§ jsou přirozená čísla a pro všechna §i \in \{1, \dots, m\}§ a všechna §j \in \{1, \ldots, n\}§ platí, že §a_{ij} \in T§ a §b_i \in T§. Systém rovnic"""),
        b("""\begin{matrix}a_{11}x_1 & + & a_{12}x_2 & + & \cdots & + & a_{1n}x_n & = & b_1\\a_{21}x_1 & + & a_{22}x_2 & + & \cdots & + & a_{2n}x_n & = & b_2\\\vdots & & \vdots & & \ddots & & \vdots & \vdots & \vdots\\a_{m1}x_1 & + & a_{m2}x_2 & + & \cdots & + & a_{mn}x_n & = & b_m\end{matrix}"""),
        p("""nazýváme **soustavou §m§ lineárních rovnic o §n§ neznámých** §x_1, \ldots, x_n \in T§. Číslu §a_{ij}§ říkáme **§j§-tý koeficient §i§-té rovnice**."""),
        p("""Množinu všech uspořádaných §n§-tic §(x_1, x_2, \ldots, x_n) \in T^n§, pro které po dosazení do (1.41) je splněno všech §m§ rovnic, nazýváme **množinou řešení soustavy** a značíme ji §S§."""),
        p("""Platí-li §b_1 = b_2 = \cdots = b_m = 0§, říkáme, že soustava (1.41) je **homogenní**. Není-li soustava homogenní, je **nehomogenní**."""),
    )),
    RefName("pozorovanie", "1.18", "o sústavách lineárnych rovníc", "Poprvé o soustavách lineárních rovnic", listOf(
        p("""Následující pozorování se týkají soustavy rovnic (1.41), z Definice 1.17 je přebráno i značení."""),
        i("""Číslo §a_{ij}§ je číslo, kterým se násobí proměnná §x_j§ v §i§-té rovnici."""),
        i("""Množina řešení soustavy je rovna průniku množin řešení jednotlivých rovnic."""),
        i("""Homogenní soustava má vždy alespoň jedno řešení §(0,0, \ldots, 0) \in T^n§."""),
        i("""§(0,0, \ldots, 0) \in T^n§ není nikdy řešení nehomogenní soustavy rovnic."""),
        i("""Je-li §(x_1, x_2, \ldots, x_n) \in T^n§ řešení homogenní soustavy, pak pro libovolné §\alpha \in T§ je §(\alpha x_1, \alpha x_2, \ldots, \alpha x_n) \in T^n§ také řešení této soustavy. Neboli:"""),
        b("""(\forall \alpha \in T)\big(\forall (x_1, x_2, \ldots, x_n) \in T^n\big)\softbreak \Big((x_1, x_2, \ldots, x_n) \in S \Rightarrow (\alpha x_1, \alpha x_2, \ldots, \alpha x_n) \in S\Big),"""),
        p("""kde §S§ zde značí množinu řešení dané homogenní soustavy."""),
        i("""Pro §T=\mathbb{Q}§, §\mathbb{R}§ nebo §\mathbb{C}§ má-li homogenní soustava i jiné řešení než §(0,0, \ldots, 0) \in T^n§, pak má nekonečně řešení."""),
    )),
    RefName("veta", "1.19", "o základných operáciách so SLR", "O základních operacích se SLR", listOf(
        p("""Převedeme-li jednu soustavu lineárních rovnic na jinou pomocí jedné z úprav (U1), (U2) nebo (U3), mají obě soustavy stejnou množinu řešení."""),
    )),
    RefName("def", "1.20", "matice", "Matice", listOf(
        p("""Nechť §m, n \in \mathbb{N}§. Uspořádaný soubor §mn§ čísel z §T§ zapsaný do tabulky o §m§ řádcích a §n§ sloupcích nazýváme **matice** typu (nebo také rozměru) §m \times n§. Matice obvykle značíme takto:"""),
        b("""\mathbf{A} = \begin{pmatrix}a_{11} & a_{12} & \cdots & a_{1n}\\a_{21} & a_{22} & \cdots & a_{2n}\\\vdots & \vdots & \ddots & \vdots\\a_{m1} & a_{m2} & \cdots & a_{mn}\end{pmatrix},"""),
        p("""kde §a_{11}, \dots a_{mn}§ náleží §T§."""),
        p("""Množinu všech matic typu §m \times n§ značíme §T^{m,n}§."""),
    )),
    RefName("poznamka", "1.21", "o terminológii pri maticiach", "O terminologii u matic", listOf(
        p("""Máme-li §\mathbf{A}§ matici z předchozí definice, prvky §a_{11}, \dots a_{mn}§ nazýváme prvky matice."""),
        p("""Pro §i\in \{1,\ldots,m\}§, §j\in \{1,\ldots,n\}§ prvek §a_{ij}§ nazýváme **§ij§-tým prvkem** (matice §\mathbf{A}§). Pro tyto prvky můžeme použít také značení §(\mathbf{A})_{ij}§."""),
        p("""Prvnímu číslu v dolním indexu ve výrazu §a_{ij}§ říkáme **řádkový** index a druhému číslu **sloupcový** index."""),
    )),
    RefName("def", "1.25", "riadku a stĺpca matice", "Řádek/sloupec matice", listOf(
        p("""Mějme §m,n\in \mathbb{N}§ a matici §\mathbf{A}\in T^{m,n}§ a §j\in \{1,\ldots,n\}§. Symbolem §\mathbf{A}_{:j}§ značíme **§j§-tý sloupec** matice §\mathbf{A}§, tj."""),
        b("""\mathbf{A}_{:j} = \begin{pmatrix}a_{1j}\\a_{2j}\\\vdots\\a_{mj}\end{pmatrix} \in T^{m, 1}."""),
        p("""Podobně pro §i\in \{1,\ldots,m\}§ symbolem §\mathbf{A}_{i:}§ značíme **§i§-tý řádek** matice §\mathbf{A}§, tj."""),
        b("""\mathbf{A}_{i:} = \begin{pmatrix}a_{i1} & a_{i2} & \cdots & a_{in}\end{pmatrix} \in T^{1, n}."""),
    )),
    RefName("def", "1.26", "násobku matice a súčtu matíc", "Násobek matice a sčítání matic", listOf(
        p("""Buďte §m,n \in \mathbb{N}§, §\alpha \in T§ a §\mathbf{A}, \mathbf{B} \in T^{m,n}§. **Součin čísla §\alpha\in T§ a matice §\mathbf{A}§** definujeme takto:"""),
        b("""\alpha \mathbf{A} := \begin{pmatrix}\alpha a_{11} & \alpha a_{12} & \cdots & \alpha a_{1n}\\\alpha a_{21} & \alpha a_{22} & \cdots & \alpha a_{2n}\\\vdots & \vdots & \ddots & \vdots\\\alpha a_{m1} & \alpha a_{m2} & \cdots & \alpha a_{mn}\end{pmatrix}."""),
        p("""**Součet matic §\mathbf{A}§ a §\mathbf{B}§** definujeme jako"""),
        b("""\mathbf{A} + \mathbf{B} := \begin{pmatrix}a_{11} + b_{11} & a_{12} + b_{12} & \cdots & a_{1n} + b_{1n}\\a_{21} + b_{21} & a_{22} + b_{22} & \cdots & a_{2n} + b_{2n}\\\vdots & \vdots & \ddots & \vdots\\a_{m1} + b_{m1} & a_{m2} + b_{m2} & \cdots & a_{mn} + b_{mn}\end{pmatrix}."""),
        p("""Matici §\mathbf{A} + (-1)\mathbf{B}§ nazýváme **rozdíl matice §\mathbf{A}§ a §\mathbf{B}§** a značíme §\mathbf{A} - \mathbf{B}§, matici §(-1)\mathbf{A}§ značíme jako §-\mathbf{A}§."""),
    )),
    RefName("poznamka", "1.28", "o základných vlastnostiach násobku a súčtu matíc", "O zakladních vlastnostech násobku/součtu matic", listOf(
        p("""Buďte §m,n \in \mathbb{N}§, §\alpha, \beta \in T§ a mějme matice §\mathbf{A}, \mathbf{B}, \mathbf{C} \in T^{m,n}§."""),
        i("""Matice §\alpha \mathbf{A}§ i §\mathbf{A} + \mathbf{B}§ jsou opět prvky §T^{m,n}§ neboli násobení číslem ani sčítání matic nemění počet řádků ani počet sloupců."""),
        i("""Jelikož je sčítání matic definováno po složkách a sčítání je komutativní, resp. asociativní, je i sčítání matic komutativní, resp. asociativní. Platí tedy §\mathbf{A} + \mathbf{B} = \mathbf{B} + \mathbf{A}§ a §(\mathbf{A}+\mathbf{B})+\mathbf{C}=\mathbf{A}+(\mathbf{B}+\mathbf{C})§."""),
        i("""Jelikož je sčítání matic a násobení matice číslem definováno po složkách, plyne z toho, že sčítání a násobení splňuje distributivní zákon zleva i zprava, to, že je distributivní i operace násobení matic číslem vůči maticovému sčítání zleva i zprava. Přesněji, platí rovnost §\alpha (\mathbf{A} + \mathbf{B}) = \alpha \mathbf{A} + \alpha \mathbf{B}§ a §(\alpha+\beta) \mathbf{A} = \alpha \mathbf{A} + \beta \mathbf{A}§."""),
        i("""Díky tomu, že §1§ je neutrální vůči násobení, nezmění při násobení matici. Jelikož §0§krát cokoliv je §0§, násobením matice nulou vznikne matice obsahující pouze nuly. Neboli platí rovnost §1 \mathbf{A} = \mathbf{A}§ a"""),
        b("""0 \mathbf{A} = \begin{pmatrix}0 & 0 & \cdots & 0\\\vdots & \vdots & \ddots & \vdots\\0 & 0 & \cdots & 0\end{pmatrix}."""),
        i("""Pro všechna přirozená čísla §k§ platí §k\mathbf{A} = \mathbf{A} + \mathbf{A} + \cdots + \mathbf{A}§ (§k§-krát)."""),
    )),
    RefName("def", "1.29", "transpozície matice", "Transpozice matice", listOf(
        p("""Buďte §m,n \in \mathbb{N}§ a §\mathbf{A} \in T^{m,n}§. **Transpozicí matice** §\mathbf{A}§ nazýváme matici z §T^{n,m}§, jejíž prvek v §j§-tém řádku a §i§-tém sloupci je roven §a_{ij}§. Tuto matici značíme §\mathbf{A}^T§."""),
        p("""Tj. §\forall j \in \{1,\dots, n\}§, §\forall i \in \{1,\dots, m\}§ pro prvky transponované matice platí"""),
        b("""(\mathbf{A}^T)_{ji} = a_{ij}."""),
    )),
    RefName("def", "1.31", "súčinu matíc", "Součin matic", listOf(
        p("""Buďte §m,n,p \in \mathbb{N}§, §\mathbf{A} \in T^{m,n}§ a §\mathbf{B} \in T^{n,p}§. **Součinem matic §\mathbf{A}§ a §\mathbf{B}§** je matice §\mathbf{A}\cdot \mathbf{B} \in T^{m,p}§ (či zkráceně §\mathbf{A} \mathbf{B}§), pro kterou platí: pro všechny §i\in \{1,\ldots,m\}§ a §j\in \{1,\ldots,p\}§ je"""),
        b("""(\mathbf{A}\cdot \mathbf{B})_{ij} = \sum_{k = 1}^n a_{ik}b_{kj}."""),
    )),
    RefName("veta", "1.35", "o asociativite maticového násobenia", "O asociativitě maticového násobení", listOf(
        p("""Nechť §m,n,s,t \in \mathbb{N}§. Pro libovolné matice §\mathbf{A} \in T^{m,n}§, §\mathbf{B} \in T^{n,s}§ a §\mathbf{C} \in T^{s,t}§ platí"""),
        b("""\mathbf{A}(\mathbf{B}\mathbf{C})=(\mathbf{A}\mathbf{B})\mathbf{C}."""),
    )),
    RefName("veta", "1.36", "o vlastnostiach maticového násobenia", "O vlastnostech maticového násobení", listOf(
        p("""V následujících mají matice §\mathbf{A}§, §\mathbf{B}§ a §\mathbf{C}§ prvky ze stejného tělesa, rozměry matic jsou vždy takové, aby obsažené výrazy měly smysl, a §\alpha \in T§."""),
        p("""Platí:"""),
        i("""§\mathbf{A}(\mathbf{B}+\mathbf{C})=\mathbf{A}\mathbf{B}+\mathbf{A}\mathbf{C},§ (levý distributivní zákon)"""),
        i("""§(\mathbf{A}+\mathbf{B})\mathbf{C}=\mathbf{A}\mathbf{C}+\mathbf{B}\mathbf{C},§ (pravý distributivní zákon)"""),
        i("""§\alpha(\mathbf{A}\mathbf{B})=(\alpha\mathbf{A})\mathbf{B}=\mathbf{A}(\alpha\mathbf{B})§,"""),
        i("""§(\mathbf{A}\mathbf{B})^{T}=\mathbf{B}^{T}\mathbf{A}^{T}§."""),
    )),
    RefName("def", "1.37", "vektorov a nulovej matice", "Vektory a nulová matice", listOf(
        p("""Nechť §m, n \in \mathbb{N}§. Prvky §T^{m,1}§ budeme nazývat §m§prvkové **vektory** a namísto §T^{m,1}§ budeme často psát pouze §T^{m}§."""),
        p("""Vektor z §T^m§, jehož všechny prvky jsou nuly, budeme nazývat **nulový vektor** a značit §\theta§."""),
        p("""Matici z §T^{m,n}§, jejíž všechny prvky jsou nuly, budeme nazývat **nulovou maticí** a značit §\Theta§."""),
    )),
    RefName("poznamka", "1.38", "o stotožnení vektorov so stĺpcami", m("""O ztotožňění §T^n§ a §T^{n,1}§"""), listOf(
        p("""Z předchozí definice plyne, že množinu §T^m§ chápeme jako množinu §m§-prvkových vektorů psaných „do sloupce“. Neboli ztotožňujeme"""),
        b("""(x_1, x_2, \dots, x_m)= \begin{pmatrix}x_1\\x_2\\\vdots\\x_m\end{pmatrix}"""),
        p("""Této konvence se budeme držet kvůli její užitečnosti při maticovém zápisu SLR, ke které se blížíme mílovými kroky."""),
    )),
    RefName("def", "1.39", "maticového zápisu SLR", "Maticový zápis SLR", listOf(
        p("""Nechť §m,n \in \mathbb{N}§, §\mathbf{A} \in T^{m,n}§, §\mathbf{b} \in T^m§. Rovnici"""),
        b("""\mathbf{A} \mathbf{x} = \mathbf{b}"""),
        p("""nazýváme soustavou §m§ lineárních rovnic pro §n§ neznámých §x_1, x_2, \ldots, x_n§. Vektor"""),
        b("""\mathbf{x} = \begin{pmatrix}x_1\\x_2\\\vdots\\x_n\end{pmatrix}"""),
        p("""nazýváme **vektorem neznámých** a vektor"""),
        b("""\mathbf{b} = \begin{pmatrix}b_1\\b_2\\\vdots\\b_m\end{pmatrix}"""),
        p("""vektorem **pravých stran**."""),
        p("""Matici §\mathbf{A}§ nazýváme **maticí soustavy** a matici"""),
        b("""(\mathbf{A} \mid \mathbf{b}) = \begin{pmatrix|4}a_{11} & a_{12} & \cdots & a_{1n} & b_1\\a_{21} & a_{22} & \cdots & a_{2n} & b_2\\\vdots & \vdots & \ddots & \vdots & \vdots\\a_{m1} & a_{m2} & \cdots & a_{mn} & b_m\end{pmatrix}"""),
        p("""**rozšířenou maticí soustavy**. Je-li §\mathbf{b} = \theta \in T^{m}§, mluvíme o **homogenní soustavě**."""),
        p("""Soustavu §\mathbf{A}\mathbf{x} = \theta§ nazýváme **přidruženou homogenní soustavou lineárních rovnic** k soustavě §\mathbf{A} \mathbf{x} = \mathbf{b}§."""),
        p("""**Množinu všech řešení soustavy** §\mathbf{A} \mathbf{x} = \mathbf{b}§ značíme §S§ a **množinu řešení přidružené homogenní soustavy** §S_0§."""),
    )),
    RefName("veta", "1.40", "o vlastnostiach SLR", "O vlastnostech SLR", listOf(
        p("""Mějme §m,n\in \mathbb{N}§, §\mathbf{A}\in T^{m,n}§ a §\mathbf{b} \in T^m§. Uvažujme soustavu rovnic §\mathbf{A} \mathbf{x} = \mathbf{b}§. Platí následující:"""),
        i("""Mějme §\theta \in T^n§, potom §\theta \in S_0§."""),
        i("""Je-li §\mathbf{x} \in S_0§ a §\alpha \in T§, je také §\alpha\mathbf{x} \in S_0§."""),
        i("""Je-li §\mathbf{x}, \mathbf{y} \in S_0§, je také §\mathbf{x} + \mathbf{y} \in S_0§."""),
        i("""Je-li §\mathbf{x}, \mathbf{y} \in S§, je §\mathbf{x} - \mathbf{y} \in S_0§."""),
        i("""Buď §\mathbf{x} \in S§, potom pro každý vektor §\mathbf{y} \in S§ existuje nějaký vektor §\mathbf{z} \in S_0§ tak, že §\mathbf{y} = \mathbf{x} + \mathbf{z}§."""),
        i("""Buď §\mathbf{x} \in S§, potom pro každý vektor §\mathbf{z} \in S_0§ platí, že §\mathbf{x} + \mathbf{z} \in S§."""),
    )),
    RefName("dosledok", "1.41", "o počte riešení sústavy nad reálnymi číslami", m("""O počtu řešení soustavy nad §\mathbb{R}§"""), listOf(
        p("""Uvažujme soustavu rovnic §\mathbf{A} \mathbf{x} = \mathbf{b}§ nad tělesem §T=\mathbb{Q}§, §\mathbb{R}§, respektive §\mathbb{C}§. Má-li tato soustava alespoň dvě řešení, pak jich má nekonečně mnoho."""),
    )),
    RefName("def", "1.42", "súčtu vektora a množiny", "Součet vektoru a množiny", listOf(
        p("""Buďte §m\in \mathbb{N}§, §\mathbf{a}\in T^m§ a §B\subseteq T^m§. **Součet vektoru §\mathbf{a}§ a množiny §B§** definujeme následovně:"""),
        b("""\mathbf{a} + B := \{\mathbf{a} + \mathbf{b} \mid \mathbf{b} \in B\}."""),
    )),
    RefName("veta", "1.44", "o štruktúre riešení SLR", "O struktuře řešení SLR", listOf(
        p("""Nechť §\tilde{\mathbf{x}}§ je nějaké řešení soustavy §\mathbf{A} \mathbf{x} = \mathbf{b}§, potom pro tuto soustavu platí, že"""),
        b("""S = \tilde{\mathbf{x}} + S_0."""),
    )),
    RefName("pozorovanie", "1.45", "o SLR s hornou trojuholníkovou maticou", "O SLR s horní trojúhelníkovou maticí", listOf(
        p("""Nechť pro matici soustavy §\mathbf{A} \mathbf{x} = \mathbf{b}§ platí následující:"""),
        i("""§\mathbf{A} \in T^{n,n}§ (tzv. je čtvercová),"""),
        i("""§a_{ii} \neq 0§ pro všechny §i \in \{1,2, \ldots, n\}§ (tzv. diagonální prvky jsou nenulové),"""),
        i("""je-li §i > j§ je §a_{ij} = 0§ (tj. prvky pod diagonálou jsou nulové),"""),
        p("""potom má soustava právě jedno řešení."""),
    )),
    RefName("def", "1.46", "obskurného značenia", "Obskurní notace", listOf(
        p("""Pro přehlednější zápis si zavedeme následující značení: Je-li §n\in \mathbb{N}§, potom definujeme"""),
        b("""\hat{n}=\{1,2,\dots,n\}."""),
    )),
    RefName("def", "1.47", "horného stupňovitého tvaru", "Horní stupňovitý tvar", listOf(
        p("""O matici §\mathbf{D} \in T^{m,n}§ řekneme, že je v **horním stupňovitém tvaru** (HST), jestliže jsou buď všechny řádky nulové, tj."""),
        b("""\mathbf{D}=\Theta,"""),
        p("""nebo jsou splněny obě následující podmínky"""),
        i("""Případné nulové řádky jsou pouze v dolní části matice: existuje §k \in \hat{m}§ tak, že řádky §1§ až §k§ matice §\mathbf{D}§ jsou nenulové a ostatní řádky jsou nulové, tj."""),
        b("""(\exists k\in \hat m)(\forall i\in \hat m)\softbreak\Big(\left((i\leq k)\Rightarrow (\mathbf{D}_{i:}\neq \theta^T)\right) \wedge \left((i> k)\Rightarrow (\mathbf{D}_{i:}= \theta^T)\right)\Big)."""),
        i("""V nenulových řádcích je vždy první nenulový prvek až za prvním nenulovým prvkem v předchozím řádku: Máme-li §k§ z předchozího bodu a označíme-li pro každé §i \in \hat{k}§ index nejlevějšího nenulového prvku v §i§-tém řádku jako §j_i§, tj."""),
        b("""j_i = \min\{ \ell \in \hat{n} \mid d_{i\ell} \neq 0 \},"""),
        p("""potom platí"""),
        b("""j_1 < j_2 < \cdots < j_k."""),
        p("""Je-li matice v horním stupňovitém tvaru, potom sloupcům, ve kterých se vyskytuje první nenulový prvek řádku, tj. sloupcům s indexy §j_1, j_2, \ldots, j_k§, říkáme **hlavní sloupce**, ostatním říkáme **vedlejší sloupce**."""),
        p("""O soustavě §\mathbf{A}\mathbf{x} = \mathbf{b}§ řekneme, že je v horním stupňovitém tvaru, pokud rozšířená matice této soustavy §(\mathbf{A} \mid \mathbf{b})§ je v horním stupňovitém tvaru."""),
    )),
    RefName("def", "1.54", "operácií GEM", "Operace GEM", listOf(
        p("""Uvažujme §m,n\in \mathbb{N}§. Pro matici §\mathbf{A} \in T^{m,n}§ definujeme tyto **operace Gaussovy eliminace (GEM)**:"""),
        i("""(G1) Prohození dvou řádků."""),
        i("""(G2) Vynásobení jednoho řádku matice nenulovým číslem, přesněji nahrazení řádku"""),
        b("""\begin{pmatrix}a_{k1} & a_{k2} & \cdots & a_{kn}\end{pmatrix}"""),
        p("""řádkem"""),
        b("""\begin{pmatrix}\alpha a_{k1} & \alpha a_{k2} & \cdots & \alpha a_{kn}\end{pmatrix},"""),
        p("""pro nějaké §1 \leq k \leq m§ a §\alpha \in T\setminus\{0\}§."""),
        i("""(G3) Přičtení libovolného násobku jednoho řádku k jinému, přesněji nahrazení řádku"""),
        b("""\begin{pmatrix}a_{k1} & a_{k2} & \cdots & a_{kn}\end{pmatrix}"""),
        p("""řádkem"""),
        b("""\begin{pmatrix}(a_{k1} + \alpha a_{\ell 1}) & (a_{k2} + \alpha a_{\ell 2}) & \cdots & (a_{kn} + \alpha a_{\ell n})\end{pmatrix},"""),
        p("""pro nějaká různá čísla §k, \ell \in \{1, 2, \ldots, m\}§ a §\alpha \in T§."""),
    )),
    RefName("veta", "1.55", "o vplyve GEM na riešenie SLR", "O vlivu GEM na řešení SLR", listOf(
        p("""Převedeme-li rozšířenou matici jedné soustavy na rozšířenou matici jiné pomocí jedné z úprav (G1), (G2) nebo (G3), mají obě soustavy stejnou množinu řešení."""),
    )),
    RefName("poznamka", "2.36", "o lineárnom obale v známych priestoroch", "O lineárním obalu ve známých prostorech", listOf(
        p("""Lineární obaly souborů vektorů v prostorech §\mathbb{R}^2§ a §\mathbb{R}^3§ vypadají následovně:"""),
        i("""Lineární obal nulového vektoru (počátku) je množina pouze s počátkem."""),
        i("""Lineární obal nenulového vektoru z §\mathbb{R}^2§ (nebo z §\mathbb{R}^3§) je množina všech vektorů ležících ve společné přímce procházející počátkem."""),
        i("""Lineární obal LN souboru dvou vektorů z §\mathbb{R}^2§ je celé §\mathbb{R}^2§."""),
        i("""Lineární obal LN souboru dvou vektorů z §\mathbb{R}^3§ je množina všech vektorů ležících ve společné rovině obsahující počátek."""),
        i("""Lineární obal LN souboru tří vektorů z §\mathbb{R}^3§ je celé §\mathbb{R}^3§."""),
    )),
    RefName("postup", "2.69", "na nájdenie súradníc vektora v báze", "Nalezení souřadnic vektoru v bázi", listOf(
        p("""Pro zadaný vektor §\mathbf{v}\in P\ssub T^n§, kde §P§ má bázi §\mathcal{B}=(\mathbf{x}_1,\dots,\mathbf{x}_d)§, nalezněte souřadnice §\mathbf{v}§ vůči bázi §\mathcal{B}§."""),
        i("""Hledáme §d§-tici koeficientů §\alpha_1,\dots,\alpha_d\in T§ takovou, že příslušná lineární kombinace prvků báze je rovna vektoru §\mathbf{v}§."""),
        i("""Koeficienty §\alpha_1,\dots,\alpha_d\in T§ považujme za neznámé v rovnici §\alpha_1\mathbf{x}_1+\dots+\alpha_d\mathbf{x}_d=\mathbf{v}§."""),
        i("""Z definice vektorových operací rovnici výše převedeme na soustavu lineárních rovnic. Pravá strana soustavy bude určena vektorem §\mathbf{v}§."""),
        i("""Soustavu převedeme pomocí GEM do horního stupňovitého tvaru. Jelikož §\mathcal{B}=(\mathbf{x}_1,\dots,\mathbf{x}_d)§ je báze, musí existovat právě jedno řešení §(\alpha_1,\dots,\alpha_d)§ této soustavy, a to jsou hledané souřadnice vektoru §\mathbf{v}§ v bázi §\mathcal{B}§."""),
    )),
    RefName("poznamka", "3.2", "o potrebe transpozície v hodnosti", "O potřebě transpozice v hodnosti", listOf(
        p("""Ve vzorečku pro hodnost matice v Definici 3.1 se objevují transpozice (např. §(\mathbf{A}_{1:})^T§). Proč?"""),
        p("""Řádky matice nejsou vektory z §T^n§. Např. v následujícím Příkladu 3.3 je první řádek §\mathbf{A}_{1:}=\begin{pmatrix}1&3&1\end{pmatrix}§. Ten nepatří do žádného vektorového prostoru §T^n§, tedy se pak v našem kontextu nemá smysl bavit o lineárním obalu, natož o dimenzi."""),
        p("""Díky transpozici a ztotožnění z poznámky již vektory z §T^n§ získáme. Například v předchozím příkladu je"""),
        b("""\begin{pmatrix}1&3&1\end{pmatrix}^T=\begin{pmatrix}1\\3\\1\end{pmatrix}=(1,3,1)\in\mathbb{R}^3\,."""),
    )),
    RefName("poznamka", "3.14", "o možnosti používať stĺpcové úpravy", "O možnosti používat sloupcové úpravy", listOf(
        p("""Pokud počítáme hodnost matice, tak díky Větě 3.12 a tomu, že GEM neovlivňuje hodnost, můžeme při výpočtu hodnosti provádět i sloupcové úpravy analogické ke (G1),(G2) a (G3) a hodnost se nezmění."""),
        p("""Posloupnost kroků – **transpozice §\mathbf{A}§, operace GEM na §\mathbf{A}^T§, transponování výsledné matice zpátky** – přesně odpovídá sloupcovým úpravám."""),
    )),
    RefName("veta", "4.7", "o riešení homogénnej sústavy so špeciálnou maticou", "O řešení homogenní SLR se speciální maticí", listOf(
        p("""Nechť §\mathbf{A}\in T^{m,n}§ a"""),
        b("""\mathbf{A} \sim \begin{pmatrix}\mathbf{E}_{k} & \mathbf{B} \\ \Theta & \Theta\end{pmatrix},"""),
        p("""kde §\mathbf{E}_{k}\in T^{k,k}§ je jednotková matice, §\mathbf{B}\in T^{k,n-k}§ a symboly §\Theta§ značí nulové matice příslušných rozměrů. Potom soubor řádků matice"""),
        b("""(-\mathbf{B}^{T}\;\, \mathbf{E}_{n-k})\in T^{n-k,n},"""),
        p("""kde §\mathbf{E}_{n-k}\in T^{n-k,n-k}§ je jednotková matice, je bází řešení soustavy §\mathbf{A}\mathbf{x}=\theta§."""),
    )),
    RefName("poznamka", "4.8", "o výmene poradia stĺpcov v sústave", "O výměně pořadí sloupců v SLR", listOf(
        p("""Při řešení soustavy §\mathbf{A}\mathbf{x}=\theta§ či §\mathbf{A}\mathbf{x}=\mathbf{b}§, můžeme prohodit pořadí sloupců v matici §\mathbf{A}§. V řešení vzniklé soustavy je ale pak nutno prohodit zpět odpovídající proměnné."""),
    )),
    RefName("lema", "4.13", "o pripočítaní vektora z podpriestoru", "O přičtení vektoru z podprostoru", listOf(
        p("""Posuneme-li vektory podprostoru o vektor v tomtéž podprostoru, získáme ten samý podprostor. Přesněji:"""),
        p("""Je-li §P\ssub T^n§ a §\mathbf{x} \in P§, potom §\mathbf{x}+P=P§."""),
    )),
    RefName("poznamka", "4.22", "o koeficientoch rovnice, ktoré riešia špeciálnu sústavu", "O koeficientech rovnice řešících speciální soustavu", listOf(
        p("""Mějme jednu homogenní rovnici:"""),
        b("""\alpha_1\beta_1+\alpha_2\beta_2+\dots+\alpha_n\beta_n=0."""),
        p("""Tu si můžeme interpretovat jako, že §\mathbf{b}=(\beta_1,\dots,\beta_n)§ řeší soustavu"""),
        b("""\alpha_1x_1+\alpha_2x_2+\dots+\alpha_nx_n=0,"""),
        p("""ale také jako, že §\mathbf{a}=(\alpha_1,\dots,\alpha_n)§ řeší soustavu"""),
        b("""\beta_1x_1+\beta_2x_2+\dots+\beta_nx_n=x_1\beta_1+x_2\beta_2+\dots+x_n\beta_n=0."""),
        p("""Tedy máme-li nějaký vektor §\mathbf{x}=(x_1,\dots,x_n)§ z řešení soustavy"""), b("""\begin{pmatrix|3}\alpha_1&\cdots&\alpha_n&0\end{pmatrix}"""), p("""Tak potom vektor §\mathbf{a}=(\alpha_1,\dots,\alpha_n)§ obsahující koeficienty této lineární rovnice řeší soustavu"""), b("""\begin{pmatrix|3}x_1&\cdots&x_n&0\end{pmatrix}=\begin{pmatrix|1}\mathbf{x}^T&0\end{pmatrix}."""),
    )),    RefName("lema", "5.11", "o znamienku zloženia permutácie a transpozície", "O znaménku složení permutace a transpozice", listOf(
        p("""Je-li §i,j\in \hat n§ a §\tau_{ij}, \pi \in S_n§, potom"""),
        b("""\sgn \pi\circ \tau_{ij}=-\sgn \pi."""),
    )),
    RefName("def", "5.5", "transpozície čísel", "Transpozícia čísel", listOf(
        p("""Nechť §n\in\mathbb{N}§ a §i,j\in\hat{n}§, §i\neq j§. Permutaci §\tau_{ij}\in S_{n}§, kde"""),
        i("""§\tau_{ij}(j)=i§,"""),
        i("""§\tau_{ij}(i)=j§,"""),
        i("""§\tau_{ij}(k)=k§, pro §k\in \hat{n}\setminus\{ i,j\}§,"""),
        p("""nazýváme **transpozicí** čísel §i§ a §j§."""),
        p("""Ve zjednodušeném zápisu pro §i < j§ dostaneme:"""),
        b("""\tau_{ij}=(1,2,\dots, i-1,j,i+1,\dots, j-1, i, j+1, \dots , n)."""),
    )),
    RefName("veta", "6.20", "o rozklade komplexného polynómu", "O rozkladu komplexního polynomu", listOf(
        p("""Pro každý komplexní polynom §p: \mathbb{C} \to \mathbb{C}§ stupně §n\in\mathbb{N}§ existuje §k\leq n§ vzájemně různých komplexních čísel §\lambda_1, \ldots, \lambda_k \in \mathbb{C}§ a §k§ přirozených čísel §\ell_1, \ldots, \ell_k \in \mathbb{N}§ splňujících"""),
        b("""p(z) = \alpha_n \prod_{j = 1}^k (z - \lambda_j)^{\ell_j},"""),
        p("""kde §\alpha_n§ je koeficient u mocniny §\lambda^n§ v polynomu §p§ a §\ell_1+\ell_2+\cdots+\ell_k = n§."""),
        p("""Čísla §\lambda_1, \ldots, \lambda_k§ jsou právě všechny kořeny polynomu §p§."""),
    )),
    RefName("pozorovanie", "6.34", "o vlastnostiach diagonalizovateľnej matice", "O vlastnostech diagonalizovatelné matice", listOf(
        p("""V Příkladu 6.17 jsme studovali jednoduchý příklad diagonální matice. Povšimněte si, že pro tuto matici platí:"""),
        i("""Spektrum této matice obsahuje právě prvky z diagonály."""),
        i("""Geometrická a algebraická násobnost odpovídala počtu výskytů příslušného vlastního čísla na diagonále."""),
        i("""Pro každé vlastní číslo je algebraická a geometrická násobnost stejná."""),
        i("""Součet geometrických násobností jednotlivých vlastních čísel je roven §n§."""),
        p("""Rozmyslete si, že tyto vztahy platí pro libovolnou diagonální matici. Tedy díky Větě 6.29 musí vlastnosti 3. a 4. platit i pro libovolnou diagonalizovatelnou matici."""),
    )),
)

/**
 * The remarks (Poznámka) LA1 quotes whole, by number: the short Slovak name a reference gets in a source label and the
 * textbook's title (kurz/la1/cisla.tsv). A quoted remark a text refers to and missing here fails RefNamesTest.
 */
val La1RemarkTitles: Map<String, RemarkTitle> = mapOf(
    "2.4" to RemarkTitle("o vlastnostiach vektorového priestoru", m("O vlastnostech vektorového prostoru §T^n§")),
    "2.10" to RemarkTitle("o užitočnosti obmeny implikácie", "O užitečnosti obměny implikace"),
    "2.20" to RemarkTitle("o kolízii značenia súboru a vektora", "O kolizi značení souboru a vektoru"),
    "2.67" to RemarkTitle("o počte prvkov podpriestoru", "O počtu prvků podprostoru"),
    "3.9" to RemarkTitle("o aplikáciách hodnosti matice", "O aplikacích hodnosti matice"),
    "3.10" to RemarkTitle("o viacerých spôsoboch výpočtu", "O více možných způsobech výpočtu"),
    "3.29" to RemarkTitle("o matici úpravy (G1)", "O vlastnosti matice reprezentující (G1)"),
    "3.30" to RemarkTitle("o matici úpravy (G2)", "O vlastnosti matice reprezentující (G2)"),
    "3.31" to RemarkTitle("o matici úpravy (G3)", "O vlastnosti matice reprezentující (G3)"),
    "3.36" to RemarkTitle("o ďalších podmienkach regularity", "O dalších ekvivalentních podmínkách pro regularitu"),
    "4.3" to RemarkTitle("o popise množiny riešení homogénnej sústavy", m("O terminologii a reformulaci popisu §S_0§")),
    "4.17" to RemarkTitle("o názvoch pri varietách", "O terminologii u variet"),
    "4.19" to RemarkTitle("o názvoch špeciálnych variet", "O názvech některých speciálních variet"),
    "4.31" to RemarkTitle("o (ne)parametrickom vyjadrení variety", "O (ne)parametrickém vyjádření variety"),
    "5.20" to RemarkTitle("o analógii pre stĺpce", "O analogii tvrzení o determinantu pro sloupce"),
    "5.32" to RemarkTitle("o značení podmatice", "Značení speciální podmatice"),
    "5.35" to RemarkTitle("o rozvoji podľa riadku", "O rozvoji podle řádku"),
    "5.36" to RemarkTitle("o rozumnom rozvoji", "Dělejte rozvoj determinantu chytře"),
    "6.26" to RemarkTitle("o ekvivalentnom vyjadrení podobnosti", "O ekvivalentním vyjádření definice podobnosti"),
    "6.40" to RemarkTitle("o mocnine diagonalizovateľnej matice", "Mocnina diagonalizovatelné matice"),
    "6.41" to RemarkTitle("o maticiach diagonalizácie", "O maticích zaručujících diagonalizaci"),
)
