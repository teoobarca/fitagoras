package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p

/**
 * Numbered items of DML chapter 4 the cards ask that the app has no card for, quoted word for word (see [RefName]),
 * Czech from chap-04-dukazy-indukce.woo without its footnotes. Definice 4.8, Věta 4.1 and 4.2 are cards of the topic
 * (Induction.kt), Definice 4.9 is quoted in RefNames.kt. What the engine cannot draw is written with what it draws:
 * \longrightarrow and \longleftrightarrow as \rightarrow and \leftrightarrow, a label under or over a brace (\underbrace,
 * \overbrace) as \underset or \overset (in Poznámka 4.10 over the IK's quantifier, so the formula can break), and the
 * red of the other indexing in Poznámka 4.10 left out.
 */
val DmlRefNamesK4: List<RefName> = listOf(
    RefName("def", "4.1", "prirodzených a celých čísel", "Prirodzené a celé čísla", listOf(
        p("""V předmětu BI-DML.21 nepovažujeme nulu za přirozené číslo a používáme obvyklé značení pro množinu **přirozených čísel**, přirozených čísel s **přidanou nulou** a **celých čísel**:"""),
        b("""\begin{aligned}\mathbb{N} \, = & \, \{1, 2, 3, \dots\}, \\ \mathbb{N}_0 = & \, \{0, 1, 2, 3, \dots\}, \\ \mathbb{Z} \, = & \, \{0, 1, -1, 2, -2, 3, -3, \dots\}.\end{aligned}"""),
        p("""Fakt, že číslo §n§ je přirozené, přirozené nebo nula, resp. celé, budeme značit standardně"""),
        b("""n \in \mathbb{N}, \quad n \in \mathbb{N}_0, \quad n \in \mathbb{Z}."""),
    )),
    RefName("def", "4.2", "sumy a produktu", "Suma a produkt", listOf(
        p("""Uvažujme výraz §a(k)§ závisející na §k\in\mathbb{Z}§, který chceme sečíst (resp. vynásobit) pro všechna §k§ jdoucí od dolní meze §d\in\mathbb{Z}§ po horní mez §h\in\mathbb{Z}§ (předpokládáme §d \leq h§). Toto budeme zkráceně zapisovat následovně:"""),
        i("""Hromadný součet pomocí **sumy**"""),
        b("""\sum_{k=d}^h a(k) = a(d) + a(d+1) + a(d+2) + \dots + a(h)"""),
        i("""Hromadný součin pomocí **produktu**"""),
        b("""\prod_{k=d}^h a(k) = a(d) \cdot a(d+1) \cdot a(d+2) \cdot \dots \cdot a(h)"""),
        i("""V případě, kdy §d>h§, definujeme tzv. prázdný součet, resp. prázdný součin jako"""),
        b("""\sum_{k=d}^h a(k) = 0 \,\quad \prod_{k=d}^h a(k) = 1"""),
    )),
    RefName("def", "4.3", "obmedzených kvantifikátorov", "Obmedzené kvantifikátory a skrátené značenie", listOf(
        p("""Uvažujme formuli s kvantifikovanou proměnnou §x§, jejíž hodnota nebo rozsah jsou v ní upřesněny (omezeny) predikátem §p(x)§, jehož význam může být například:"""),
        b("""x \in \mathbb{N}, x \in \mathbb{Z}, x > 0, x \leq 42, x < y."""),
        p("""Každou formuli typu §(\forall x)(p(x) \Rightarrow F)§ nebo §(\exists x)(p(x) \wedge F)§ můžeme zjednodušeně zapsat pomocí **omezených kvantifikátorů** podle následujícího vzoru:"""),
        i("""§(\forall x)(x \in \mathbb{Z} \Rightarrow F)§ §\rightarrow (\forall x\in \mathbb{Z})F§,"""),
        i("""§(\exists x)(x>0 \wedge F)§ §\rightarrow (\exists x>0)F§."""),
    )),
    RefName("poznamka", "4.2", "o negácii obmedzených kvantifikátorov", "Negácia obmedzených kvantifikátorov", listOf(
        p("""Je důležité podotknout, že zavedením omezených kvantifikátorů opustíme „čistou“ predikátovou logiku a pracujeme s jakousi její další nástavbou (cíl je jasný – stručnější a pohodlnější vyjadřování, bez újmy na přesnosti), nezpůsobíme tak ale žádné problémy."""),
        p("""Například negaci formulí s omezenými kvantifikátory lze provádět naprosto přirozeně. Připomeňme si Aristotelův čtverec a Poznámku 3.8 vysvětlující, které Aristotelovské soudy jsou sobě navzájem negacemi. Uvažujme universum celých čísel a formule §F§ a §\neg F§, které chceme tvrdit o všech nebo o některých kladných §x§. Pak platí následující vzájemné negace:"""),
        b("""\begin{aligned}(\forall x)(x > 0 \Rightarrow F) & \stackrel{(\neg)}{\leftrightarrow} \softbreak[1](\exists x)(x > 0 \wedge \neg F), \\ (\exists x)(x > 0 \wedge F) & \stackrel{(\neg)}{\leftrightarrow} \softbreak[1](\forall x)(x > 0 \Rightarrow \neg F).\end{aligned}"""),
        p("""S použitím omezených kvantifikátorů pak přirozeně dostáváme:"""),
        b("""\begin{aligned}(\forall x > 0)F & \stackrel{(\neg)}{\leftrightarrow} (\exists x > 0)\neg F, \\ (\exists x > 0)F & \stackrel{(\neg)}{\leftrightarrow} (\forall x > 0)\neg F.\end{aligned}"""),
    )),
    RefName("def", "4.4", "priameho dôkazu", "Priamy dôkaz", listOf(
        p("""**Přímý důkaz** implikace §A \Rightarrow B§ je důkaz, který sestává z konečného počtu kroků (korektních úsudků), kterým dostaneme řetězec důsledků vedoucí k §B§. Tedy pokud existuje konečná posloupnost formulí §A_1, A_2, \dots, A_n§ taková, že platí současně"""),
        b("""(A \Rightarrow A_1) \softbreak[1]\wedge (A_1 \Rightarrow A_2) \softbreak[1]\wedge (A_2 \Rightarrow A_3) \softbreak[1]\wedge \dots \wedge (A_n \Rightarrow B),"""),
        p("""pak platí §A \Rightarrow B§."""),
    )),
    RefName("def", "4.5", "nepriameho dôkazu", "Nepriamy dôkaz", listOf(
        p("""**Nepřímý důkaz** implikace §A \Rightarrow B§ je důkaz, který využívá zákon kontrapozice. Tedy, že pokud je pravdivá obměněná implikace §\neg B \Rightarrow \neg A§, pak je pravdivá i §A \Rightarrow B§."""),
    )),
    RefName("def", "4.6", "dôkazu sporom", "Dôkaz sporom", listOf(
        p("""**Důkaz sporem** implikace §A \Rightarrow B§ je důkaz, který vychází z pravdivosti ekvivalence"""),
        b("""\begin{aligned}\big((A \wedge \neg B) \Rightarrow \bot\big) \Leftrightarrow & \neg(A \wedge \neg B) \\ \Leftrightarrow & (A \Rightarrow B).\end{aligned}"""),
        p("""Předpokládáme při něm tedy, že platí předpoklad implikace §A§ a současně platí negace závěru §\neg B§. Dojdeme-li ke kontradikci (k onomu **sporu**), původní implikace §A\Rightarrow B§ je pravdivá."""),
    )),
    RefName("def", "4.7", "dôkazu rozborom prípadov", "Dôkaz rozborom prípadov", listOf(
        p("""**Důkaz rozborem případů** je důkaz, který lze aplikovat v případě, že předpoklad §A§ implikuje disjunkci několika alternativ. Vyplývá-li z každé z nich §B§, tvrzení platí. Idea pro tři alternativy tedy je:"""),
        b("""\Big(\big(A \Rightarrow (D \vee E \vee F)\big) \softbreak[1]\wedge (D \Rightarrow B) \softbreak[1]\wedge (E \Rightarrow B) \softbreak[1]\wedge (F \Rightarrow B) \Big) \softbreak[1]\Rightarrow (A \Rightarrow B)."""),
    )),
    RefName("poznamka", "4.9", "o slabej indukcii formulou", "Slabá indukcia formulou, indexácia", listOf(
        p("""Princip matematické indukce se typicky používá pro §n_0 = 0§ nebo §n_0 = 1§, není to ale vůbec nutné."""),
        p("""Prostředky predikátové logiky (kde §V(n)§ je predikátem pro §n§ a universum je §\mathbb{Z}§) pak lze slabou indukci zapsat následující pravdivou formulí:"""),
        b("""\big( \underset{\text{ZK}}{V(n_0)} \softbreak[1]\wedge \underset{\text{IK}}{(\forall n\geq n_0)(V(n)\Rightarrow V(n+1))} \big) \softbreak[1]\Rightarrow (\forall n\geq n_0)V(n)"""),
    )),
    RefName("poznamka", "4.10", "o silnej indukcii formulou", "Silná indukcia formulou, indexácia", listOf(
        p("""Prostředky predikátové logiky (kde §V(n)§ je predikátem pro §n§ a universum je §\mathbb{Z}§) a s využitím množinové notace (podrobněji v další Kapitole 5) lze silnou indukci zapsat následující pravdivou formulí:"""),
        b("""\Big( \overset{\text{ZK}}{(\forall k\in\{n_0,..,n_0+m\})V(k)} \softbreak[1]\wedge \overset{\text{IK}}{(\forall n\geq n_0+m)}\softbreak[1]\big((\forall \ell\in\{n_0,..,n\})V(\ell) \softbreak[1]\Rightarrow V(n+1)\big) \Big) \softbreak[1]\Rightarrow (\forall n\geq n_0)V(n)"""),
        p("""Upozorňujeme, že při dokazování indukcí můžete často zvolit i jinou indexaci, než tu z definice (v ZK ověření §V(n_0)§ až §V(n_0+m)§, IK ve tvaru §(V(n_0)\wedge\ldots\wedge V(n)) \Rightarrow V(n+1)§ pro každé §n \geq n_0+m§). To není nutně na škodu, například s ohledem na složitost aritmetických výrazů v dané úloze se někdy může hodit formulovat indukční krok takto:"""),
        p("""Pro každé §n \in \mathbb{Z}, n \geq n_0 + m + 1§ je pravdivá implikace:"""),
        p("""„Jestliže platí §V(k)§ pro všechna §k \in\{n_0, n_0 + 1, \ldots, n-1\}§, pak platí i §V(n)§.“"""),
    )),
    RefName("def", "4.10", "induktívne definovanej množiny", "Induktívne definovaná množina", listOf(
        p("""**Induktivní definice** množiny §M§ spočívá ve formulaci následujících dvou typů pravidel:"""),
        i("""**Základní pravidla** explicitně definují, které prvky jsou v množině §M§."""),
        i("""**Induktivní pravidla** určují, jak lze pomocí prvků, které již v množině jsou (tzv. **předpoklady pravidla**), vytvářet další prvky z §M§ (tzv. **závěr pravidla**)."""),
        p("""Množina §M§ se pak skládá ze všech prvků, které lze obdržet konečným počtem použití pravidel 1. a 2."""),
    )),
    RefName("veta", "4.3", "o štrukturálnej indukcii", "Princíp štrukturálnej indukcie", listOf(
        p("""Uvažujme množinu §M§ definovanou induktivně pomocí nějakých základních pravidel a induktivních pravidel. Uvažujme vlastnost §V(m)§, která má smysl pro všechny prvky §m§ z množiny §M§. Pro důkaz indukcí předpokládejme, že následující předpoklady jsou splněny:"""),
        i("""**Základní krok (ZK)**: §V§ je splněna pro všechny prvky, které jsou do §M§ dodány základními pravidly."""),
        i("""**Indukční krok (IK)**: Pro ==každé== induktivní pravidlo platí: „Jestliže je §V§ splněna pro prvky z jeho předpokladů, pak je splněna i pro prvek z jeho závěru.“"""),
        p("""Potom dle **strukturální indukce** platí §V(m)§ pro všechny prvky množiny §M§."""),
    )),
)
