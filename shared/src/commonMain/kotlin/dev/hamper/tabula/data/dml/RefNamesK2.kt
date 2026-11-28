package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p
import dev.hamper.tabula.data.m

/**
 * Numbered items of DML chapter 2 the cards ask that the app has no card for, quoted word for word (see [RefName]),
 * from the textbook's chapter on propositional logic. Its own macros as the typesetter draws them: logická ekvivalence
 * (|=|) as `\mathrel{|\!=\!|}`, logický důsledek (|=) as `\models`, NAND and NOR as `\mathrel{↑}` and `\mathrel{↓}`; a
 * truth table as an array with one divider between the prvotní formule and the results (the textbook's ||), its first
 * row the head (the seven columns of Definice 2.11 as two tables); a row of a table of laws as its label and one display
 * formula, its cells apart by commas with a soft break between them.
 */
val DmlRefNamesK2: List<RefName> = listOf(
    RefName("def", "2.1", "prvotného výroku a formuly", "Prvotný výrok a formula", listOf(
        p("""**Prvotní výrok** je jednoduchá oznamovací věta, u které má smysl se ptát, zda je či není pravdivá. Prvotní výroky označujeme velkými tiskacími písmeny §A, B, C, \ldots§, kterým říkáme **prvotní formule**. Můžeme používat i indexaci, např. §A_1, A_2, A_3, \ldots§."""),
    )),
    RefName("def", "2.2", "pravdivostného ohodnotenia", "Pravdivostné ohodnotenie", listOf(
        p("""**Pravdivostní ohodnocení** (nebo stručněji pouze **ohodnocení**) množiny prvotních formulí je přiřazení §v§, které každé prvotní formuli přiřadí §0§ nebo §1§."""),
        p("""Je-li §v(A) = 1§, řekneme, že §A§ je **pravdivý při ohodnocení** §v§."""),
        p("""Je-li §v(A) = 0§, řekneme, že §A§ je **nepravdivý při ohodnocení** §v§."""),
    )),
    RefName("def", "2.3", "negácie", "Negácia", listOf(
        p("""**Negace** §\neg A§ výroku §A§ je pravdivá pro všechna ohodnocení, při kterých je §A§ nepravdivý. Pro ostatní ohodnocení je nepravdivá."""),
        b("""\begin{array}{c|c} A & \neg A \\ 1 & 0 \\ 0 & 1 \end{array}"""),
    )),
    RefName("def", "2.4", "konjunkcie", "Konjunkcia", listOf(
        p("""**Konjunkce** §A \wedge B§ výroků §A§ a §B§ je pravdivá pro všechna ohodnocení, při kterých jsou §A§ i §B§ současně pravdivé. Pro ostatní ohodnocení je nepravdivá."""),
        b("""\begin{array}{cc|c} A & B & A \wedge B \\ 1 & 1 & 1 \\ 1 & 0 & 0 \\ 0 & 1 & 0 \\ 0 & 0 & 0 \end{array}"""),
    )),
    RefName("def", "2.5", "disjunkcie", "Disjunkcia", listOf(
        p("""**Disjunkce** §A \vee B§ výroků §A§ a §B§ je pravdivá pro všechna ohodnocení, při kterých je alespoň jeden z výroků §A§ a §B§ pravdivý. Pro ostatní ohodnocení je nepravdivá."""),
        b("""\begin{array}{cc|c} A & B & A \vee B \\ 1 & 1 & 1 \\ 1 & 0 & 1 \\ 0 & 1 & 1 \\ 0 & 0 & 0 \end{array}"""),
    )),
    RefName("def", "2.6", "implikácie", "Implikácia", listOf(
        p("""**Implikace** §A \Rightarrow B§ mezi výroky §A§ a §B§ je nepravdivá pro všechna ohodnocení, při kterých je **předpoklad** §A§ pravdivý a **závěr** §B§ nepravdivý. Pro ostatní ohodnocení je pravdivá."""),
        b("""\begin{array}{cc|c} A & B & A \Rightarrow B \\ 1 & 1 & 1 \\ 1 & 0 & 0 \\ 0 & 1 & 1 \\ 0 & 0 & 1 \end{array}"""),
    )),
    RefName("def", "2.7", "ekvivalencie (logickej spojky)", "Ekvivalencia (logická spojka)", listOf(
        p("""**Ekvivalence** §A \Leftrightarrow B§ mezi výroky §A§ a §B§ je pravdivá pro všechna ohodnocení, při kterých mají výroky §A§ a §B§ stejnou pravdivostní hodnotu. Pro ostatní ohodnocení je nepravdivá."""),
        b("""\begin{array}{cc|c} A & B & A \Leftrightarrow B \\ 1 & 1 & 1 \\ 1 & 0 & 0 \\ 0 & 1 & 0 \\ 0 & 0 & 1 \end{array}"""),
    )),
    RefName("def", "2.8", "jazyka výrokovej logiky", "Jazyk výrokovej logiky", listOf(
        p("""**Jazyk výrokové logiky** obsahuje"""),
        i("""symboly pro prvotní formule §A,B,\ldots§,"""),
        i("""logické spojky §\neg§, §\wedge§, §\vee§, §\Rightarrow§, §\Leftrightarrow§,"""),
        i("""závorky §(\,,\,)§."""),
    )),
    RefName("def", "2.9", "formuly výrokovej logiky", "Formula výrokovej logiky", listOf(
        p("""**Formule výrokové logiky** (nebo krátce **výroková formule**) je každá posloupnost symbolů z jazyka výrokové logiky, která vznikne aplikací následujících pravidel:"""),
        i("""Každá prvotní formule je výroková formule."""),
        i("""Jsou-li §E§ a §F§ výrokové formule, pak jsou i §\neg E§, §(E \wedge F)§, §(E \vee F)§, §(E \Rightarrow F)§ a §(E \Leftrightarrow F)§ výrokové formule."""),
        i("""Každý řetězec symbolů sestavený podle pravidel 1. a 2. v konečně mnoha krocích je formule výrokové logiky."""),
    )),
    RefName("def", "2.10", "podformuly", "Podformula", listOf(
        p("""**Podformule** formule §F§ je taková její část, která je sama formulí. Přitom uvažujeme formule i s vnějšími závorkami (bez zjednodušování dle Poznámky 2.5)."""),
    )),
    RefName("def", "2.11", "pravdivostnej hodnoty výrokovej formuly", "Pravdivostné ohodnotenie výrokovej formuly", listOf(
        p("""Nechť §F§ je formule výrokové logiky a §v§ je pravdivostní ohodnocení prvotních formulí, které se v §F§ vyskytují. **Pravdivostní hodnotu §v(F)§ výrokové formule** určíme postupným vyhodnocováním pravdivosti všech podformulí §F§ od prvotních až po výslednou formuli."""),
        p("""Využíváme pravdivostní tabulku pro logické spojky:"""),
        b("""\begin{array}{cc|ccc} A & B & \neg A & A \wedge B & A \vee B \\ 1 & 1 & 0 & 1 & 1 \\ 1 & 0 & 0 & 0 & 1 \\ 0 & 1 & 1 & 0 & 1 \\ 0 & 0 & 1 & 0 & 0 \end{array}"""),
        b("""\begin{array}{cc|cc} A & B & A \Rightarrow B & A \Leftrightarrow B \\ 1 & 1 & 1 & 1 \\ 1 & 0 & 0 & 0 \\ 0 & 1 & 1 & 0 \\ 0 & 0 & 1 & 1 \end{array}"""),
        i("""Řekneme, že formule §F§ je **pravdivá při ohodnocení** §v§, právě když §v(F) = 1§."""),
        i("""Řekneme, že formule §F§ je **nepravdivá při ohodnocení** §v§, právě když §v(F) = 0§."""),
    )),
    RefName("def", "2.12", "tautológie, splniteľnosti a kontradikcie", "Tautológia, splniteľnosť a kontradikcia", listOf(
        p("""Buď §F§ výroková formule. Řekneme, že je"""),
        i("""**tautologie**, právě když pro ==každé== ohodnocení §v§ platí §v(F) = 1§,"""),
        i("""**splnitelná**, ==existuje-li== ohodnocení §v§ takové, že §v(F) = 1§,"""),
        i("""**kontradikce**, právě když pro každé ohodnocení §v§ platí §v(F) = 0§."""),
    )),
    RefName("tvrdenie", "2.1", "o tautológiách, splniteľných formulách a kontradikciách", "Základné vzťahy medzi tautológiou a kontradikciou", listOf(
        p("""Mezi tautologiemi, splnitelnými formulemi a kontradikcemi (a jejich negacemi) platí následující vztahy:"""),
        i("""Negace tautologie je kontradikce."""),
        i("""Negace kontradikce je tautologie."""),
        i("""Každá tautologie je splnitelná."""),
        i("""Žádná splnitelná formule (tedy ani žádná tautologie) není kontradikce."""),
        i("""Žádná kontradikce není splnitelná (a už vůbec ne tautologie)."""),
    )),
    RefName("def", "2.13", "nutnej a postačujúcej podmienky", "Nutná a postačujúca podmienka", listOf(
        p("""Buďte §E§ a §F§ výroky, pro které dále platí, že"""),
        i("""§E \Rightarrow F§ je pravdivá formule. Pak §E§ je **postačující podmínka** pro §F§. Na druhou stranu, §F§ je **nutná podmínka** pro §E§."""),
        i("""§E \Leftrightarrow F§ je pravdivá formule. Pak §E§ je **nutná a postačující podmínka** pro §F§. Stejně tak §F§ je nutná a postačující podmínka pro §E§."""),
    )),
    RefName("def", "2.14", "symbolov pre tautológiu a kontradikciu", m("""Symboly §\top§ a §\bot§"""), listOf(
        p("""Do jazyka výrokové logiky zavedeme dva nové symboly:"""),
        i("""Symbolem §\top§ budeme označovat formuli, která má pro všechna ohodnocení pravdivostní hodnotu §1§. §\top§ je **tautologie**."""),
        i("""Symbolem §\bot§ budeme označovat formuli, která má pro všechna ohodnocení pravdivostní hodnotu §0§. §\bot§ je **kontradikce**."""),
    )),
    RefName("def", "2.15", "logickej ekvivalencie a dôsledku", "Logická ekvivalencia a logický dôsledok", listOf(
        p("""Buďte §E§ a §F§ výrokové formule. Řekneme, že"""),
        i("""§E§ a §F§ jsou **logicky ekvivalentní**, právě když pro každé ohodnocení §v§ je §v(E) = v(F)§. Píšeme"""),
        b("""E \mathrel{|\!=\!|} F."""),
        i("""§F§ je **logickým důsledkem** §E§, právě když pro každé ohodnocení §v§, pro které §v(E) = 1§, je i §v(F) = 1§. Píšeme"""),
        b("""E \models F."""),
    )),
    RefName("dosledok", "2.1", "o dôsledkoch kontradikcie a tautológie", "Kontradikcia, tautológia a logický dôsledok", listOf(
        p("""Každá výroková formule §F§ je logickým důsledkem kontradikce a má za logický důsledek tautologii. Tedy pro každou formuli §F§ platí"""),
        b("""\bot \models F \models \top."""),
    )),
    RefName("tvrdenie", "2.2", "o vzťahoch logického dôsledku a ekvivalencie", "Základné vzťahy medzi logickým dôsledkom a ekvivalenciou", listOf(
        p("""Pro libovolné formule výrokové logiky §E§, §F§ a §G§ platí:"""),
        i("""§E \models E§."""),
        i("""Pokud §E \models F§ a §F \models G§, pak také §E \models G§."""),
        i("""§E \mathrel{|\!=\!|} F§ právě tehdy, když §E \models F§ a současně §F \models E§."""),
        i("""§E \mathrel{|\!=\!|} E§."""),
        i("""Pokud §E \mathrel{|\!=\!|} F§, pak také §F \mathrel{|\!=\!|} E§."""),
        i("""Pokud §E \mathrel{|\!=\!|} F§ a §F \mathrel{|\!=\!|} G§, pak také §E \mathrel{|\!=\!|} G§."""),
    )),
    RefName("tvrdenie", "2.3", "o náhrade podformuly", "Náhrada podformuly logicky ekvivalentnou formulou", listOf(
        p("""Nechť §F§ je výroková formule a §G§ nějaká její podformule. Dále nechť nějaká formule §G'§ splňuje §G \mathrel{|\!=\!|} G'§. Označíme-li jako §F'§ formuli, která vznikne z §F§ nahrazením §G§ za §G'§, pak platí:"""),
        b("""F \mathrel{|\!=\!|} F'."""),
    )),
    RefName("veta", "2.1", "o ekvivalencii a dôsledku cez tautológiu a kontradikciu", "Logická ekvivalencia a dôsledok pomocou tautológie a kontradikcie", listOf(
        p("""Pro libovolné formule výrokové logiky §E§ a §F§ platí:"""),
        i("""§E \mathrel{|\!=\!|} F§ právě tehdy, když §E \Leftrightarrow F§ je tautologie (tedy když §E§ a §F§ jsou pro sebe navzájem nutné a postačující podmínky)."""),
        i("""§E \models F§ právě tehdy, když §E \Rightarrow F§ je tautologie (tedy když §E§ je postačující podmínka pro §F§ a §F§ je nutná podmínka pro §E§)."""),
        i("""§E \models F§ právě tehdy, když §E \wedge \neg F§ je kontradikce."""),
    )),
    RefName("poznamka", "2.10", "o zápise tautológie a kontradikcie", "Symbolický zápis tautológie a kontradikcie", listOf(
        p("""Buď §F§ výroková formule. Pak zápis"""),
        i("""§F \mathrel{|\!=\!|} \top§ znamená, že §F§ je tautologie."""),
        i("""§F \mathrel{|\!=\!|} \bot§ znamená, že §F§ je kontradikce."""),
    )),
    RefName("veta", "2.2", "o základných logických dôsledkoch", "Základné logické dôsledky", listOf(
        p("""Buďte §A, B§ libovolné výrokové formule. Vždy platí následující logické důsledky."""),
        p("""Základní logické důsledky"""),
        b("""\bot \models A,\quad\softbreak A \models \top"""),
        b("""A\wedge B \models A,\quad\softbreak A \models A \vee B"""),
        b("""A\wedge B \models A\Rightarrow B"""),
        b("""\neg A \models A \Rightarrow B,\quad\softbreak B \models A \Rightarrow B"""),
        b("""A\Leftrightarrow B \models A\Rightarrow B"""),
    )),
    RefName("veta", "2.3", "o základných princípoch logiky", "Základné princípy", listOf(
        p("""Buď §A§ libovolná výroková formule. Vždy platí následující logické ekvivalence."""),
        p("""Základní principy logiky"""),
        i("""Zákon vyloučení sporu:"""),
        b("""A \wedge \neg A \mathrel{|\!=\!|} \bot"""),
        i("""Zákon vyloučeného třetího:"""),
        b("""A \vee \neg A \mathrel{|\!=\!|} \top"""),
        i("""Zákon dvojí negace:"""),
        b("""\neg \neg A \Leftrightarrow A \mathrel{|\!=\!|} \top"""),
    )),
    RefName("veta", "2.4", "o vlastnostiach tautológie a kontradikcie", m("""Vlastnosti §\top§ a §\bot§"""), listOf(
        p("""Buď §A§ libovolná výroková formule. Vždy platí následující logické ekvivalence."""),
        p("""Vlastnosti §\top, \bot§"""),
        i("""Zákony identity:"""),
        b("""A \wedge \top \mathrel{|\!=\!|} A,\quad\softbreak A \vee \bot \mathrel{|\!=\!|} A"""),
        i("""Zákony anihilace:"""),
        b("""A \wedge \bot \mathrel{|\!=\!|} \bot,\quad\softbreak A \vee \top \mathrel{|\!=\!|} \top"""),
    )),
    RefName("veta", "2.5", "o algebraických vlastnostiach spojok", "Algebraické vlastnosti spojok", listOf(
        p("""Buď §A, B, C§ libovolné výrokové formule. Vždy platí následující logické ekvivalence."""),
        p("""Algebraické vlastnosti §\wedge§, §\vee§, §\neg§"""),
        i("""Zákony idempotence:"""),
        b("""A \wedge A \mathrel{|\!=\!|} A,\quad\softbreak A \vee A \mathrel{|\!=\!|} A"""),
        i("""Komutativní zákony:"""),
        b("""A \wedge B \mathrel{|\!=\!|} B \wedge A,\quad\softbreak A \vee B \mathrel{|\!=\!|} B \vee A"""),
        i("""Asociativní zákony:"""),
        b("""(A\wedge B)\wedge C\softbreak[1]\mathrel{|\!=\!|} A\wedge(B\wedge C),\quad\softbreak (A\vee B)\vee C\softbreak[1]\mathrel{|\!=\!|} A\vee(B\vee C)"""),
        i("""Distributivní zákony:"""),
        b("""A\wedge(B\vee C)\softbreak[1]\mathrel{|\!=\!|} (A\wedge B)\vee(A\wedge C),\quad\softbreak A\vee(B\wedge C)\softbreak[1]\mathrel{|\!=\!|} (A\vee B)\wedge(A\vee C)"""),
        i("""Zákony absorpce"""),
        b("""A \wedge (A \vee B) \mathrel{|\!=\!|} A,\quad\softbreak A \vee (A \wedge B) \mathrel{|\!=\!|} A"""),
        i("""De Morganovy zákony:"""),
        b("""\neg(A \wedge B) \mathrel{|\!=\!|} \neg A \vee \neg B,\quad\softbreak \neg(A \vee B) \mathrel{|\!=\!|} \neg A \wedge \neg B"""),
    )),
    RefName("veta", "2.6", "o významoch implikácie", "Významy implikácie", listOf(
        p("""Buď §A, B§ libovolné výrokové formule. Vždy platí následující logické ekvivalence."""),
        p("""Logické ekvivalenty k §\Rightarrow§"""),
        i("""Zákon kontrapozice:"""),
        b("""A\Rightarrow B\mathrel{|\!=\!|}\neg B\Rightarrow\neg A"""),
        i("""Převedení na disjunkci:"""),
        b("""A \Rightarrow B \mathrel{|\!=\!|} \neg A \vee B"""),
        i("""Převedení na konjunkci:"""),
        b("""\neg(A\Rightarrow B)\mathrel{|\!=\!|} A\wedge\neg B"""),
    )),
    RefName("def", "2.16", "obmenenej implikácie", "Obmenená implikácia, obmena", listOf(
        p("""Nahrazení formule §E\Rightarrow F§ logicky ekvivalentní (jak plyne ze Zákonu kontrapozice, viz Větu 2.6) formulí §\neg F \Rightarrow \neg E§ také nazýváme **obměna implikace §E\Rightarrow F§**. Formuli §\neg F \Rightarrow \neg E§ nazýváme **obměněnou implikací** k §E \Rightarrow F§."""),
    )),
    RefName("veta", "2.7", "o významoch ekvivalencie", "Významy ekvivalencie", listOf(
        p("""Buď §A, B§ libovolné výrokové formule. Vždy platí následující logické ekvivalence."""),
        p("""Logické ekvivalenty k §\Leftrightarrow§"""),
        b("""A\Leftrightarrow B\softbreak[1]\mathrel{|\!=\!|} (A\Rightarrow B)\wedge(B\Rightarrow A),\quad\softbreak A\Leftrightarrow B\softbreak[1]\mathrel{|\!=\!|} (A\wedge B)\vee(\neg A\wedge\neg B)"""),
        b("""A\Leftrightarrow B\softbreak[1]\mathrel{|\!=\!|} (A\Rightarrow B)\wedge(\neg A\Rightarrow\neg B),\quad\softbreak A\Leftrightarrow B\softbreak[1]\mathrel{|\!=\!|} (A\vee\neg B)\wedge(\neg A\vee B)"""),
        b("""A\Leftrightarrow B\mathrel{|\!=\!|} \neg A \Leftrightarrow \neg B"""),
    )),
    RefName("veta", "2.8", "o algebraických vlastnostiach ekvivalencie", "Algebraické vlastnosti ekvivalencie", listOf(
        p("""Buď §A, B, C§ libovolné výrokové formule. Vždy platí následující logické ekvivalence."""),
        p("""Další vlastnosti §\Leftrightarrow§"""),
        i("""Komutativní zákon:"""),
        b("""A \Leftrightarrow B \mathrel{|\!=\!|} B \Leftrightarrow A"""),
        i("""Asociativní zákon:"""),
        b("""(A\Leftrightarrow B)\Leftrightarrow C\softbreak[1]\mathrel{|\!=\!|} A\Leftrightarrow(B\Leftrightarrow C)"""),
        i("""Negace ekvivalence:"""),
        b("""\neg(A\Leftrightarrow B) \mathrel{|\!=\!|} \neg A \Leftrightarrow B,\quad\softbreak \neg(A\Leftrightarrow B) \mathrel{|\!=\!|} A \Leftrightarrow \neg B"""),
        i("""Vztahy s §\top§ a §\bot§"""),
        b("""A \Leftrightarrow A \mathrel{|\!=\!|} \top,\quad\softbreak A\Leftrightarrow\neg A \mathrel{|\!=\!|}\bot,\quad\softbreak A\Leftrightarrow\top\mathrel{|\!=\!|} A,\quad\softbreak A\Leftrightarrow\bot\mathrel{|\!=\!|}\neg A"""),
    )),
    RefName("def", "2.17", "univerzálneho systému spojok", "Univerzálny systém logických spojok", listOf(
        p("""Množina logických spojek tvoří **universální systém**, právě když ke ==každé== formuli existuje logicky ekvivalentní formule, která obsahuje ==pouze== tyto spojky."""),
    )),
    RefName("veta", "2.9", "o dvojprvkových univerzálnych systémoch", "Dvojprvkové univerzálne systémy", listOf(
        p("""Následující množiny spojek tvoří universální systémy:"""),
        i("""§\{ \neg, \vee \}§"""),
        i("""§\{ \neg, \wedge \}§"""),
        i("""§\{ \neg, \Rightarrow \}§"""),
    )),
    RefName("def", "2.18", "spojok NAND a NOR", "Spojky NAND a NOR", listOf(
        p("""Buď §A,B§ výrokové formule. Definujeme spojky:"""),
        i("""**Shefferův symbol** neboli NAND, který značíme §\mathrel{↑}§. Definujeme jej vztahem"""),
        b("""A \mathrel{↑} B \mathrel{|\!=\!|} \neg(A \wedge B)."""),
        i("""**Peirceovu šipku** neboli NOR, kterou značíme §\mathrel{↓}§. Definujeme ji vztahem"""),
        b("""A \mathrel{↓} B \mathrel{|\!=\!|} \neg(A \vee B)."""),
    )),
    RefName("veta", "2.10", "o jednoprvkových univerzálnych systémoch", "Jednoprvkové univerzálne systémy", listOf(
        p("""Shefferův symbol §\mathrel{↑}§ i Peirceova šipka §\mathrel{↓}§ tvoří universální systém spojek (jednoprvkový)."""),
    )),
    RefName("def", "2.19", "literálu", "Literál", listOf(
        p("""Výroková formule je **literál**, je-li prvotní formulí nebo negací prvotní formule."""),
    )),
    RefName("def", "2.20", "disjunktívneho normálneho tvaru", "Disjunktívny normálny tvar", listOf(
        p("""Výroková formule je"""),
        i("""**implikant**, je-li literálem nebo konjunkcí několika literálů."""),
        i("""v **disjunktivním normálním tvaru** (DNT), je-li implikantem nebo disjunkcí několika implikantů."""),
    )),
    RefName("def", "2.21", "konjunktívneho normálneho tvaru", "Konjunktívny normálny tvar", listOf(
        p("""Výroková formule je"""),
        i("""**klausule**, je-li literálem nebo disjunkcí několika literálů."""),
        i("""v **konjunktivním normálním tvaru** (KNT), je-li klausulí nebo konjunkcí několika klausulí."""),
    )),
    RefName("veta", "2.11", "o existencii DNT a KNT", "Každú formulu možno previesť do DNT aj KNT", listOf(
        p("""Ke každé výrokové formuli existuje formule logicky ekvivalentní, která je v DNT, a formule logicky ekvivalentní, která je v KNT."""),
    )),
    RefName("poznamka", "2.17", "o nejednoznačnosti DNT a KNT", "DNT ani KNT nie sú určené jednoznačne", listOf(
        p("""Zdůrazněme, že k obecné výrokové formuli §F§ může existovat více než jeden DNT a více než jeden KNT, nejedná se o jednoznačně určené tvary!"""),
        p("""Pro jednoduchost se podívejme například na zákony absorpce. K formuli §A§ (k níž přidáme další prvotní formuli §B§) dostáváme dva různé KNT,"""),
        b("""A \wedge (A \vee B) \mathrel{|\!=\!|} A"""),
        p("""a také dva různé DNT,"""),
        b("""A \vee (A \wedge B) \mathrel{|\!=\!|} A."""),
    )),
    RefName("def", "2.22", "úplného DNT a KNT", "Úplný DNT a KNT", listOf(
        p("""Výroková formule je"""),
        i("""**minterm** formule §F§, pokud je to takový její implikant, který obsahuje všechny prvotní formule vyskytující se v §F§, každou právě jednou."""),
        i("""v **úplném disjunktivním normálním tvaru** (ÚDNT), je-li mintermem nebo disjunkcí různých (logicky neekvivalentních) mintermů."""),
        i("""**maxterm** formule §F§, pokud je to taková její klausule, která obsahuje všechny prvotní formule vyskytující se v §F§, každou právě jednou."""),
        i("""v **úplném konjunktivním normálním tvaru** (ÚKNT), je-li maxtermem nebo konjunkcí různých (logicky neekvivalentních) maxtermů."""),
    )),
    RefName("poznamka", "2.18", "o ÚDNT kontradikcie a ÚKNT tautológie", "ÚDNT kontradikcie a ÚKNT tautológie", listOf(
        p("""Z Definice 2.22 plyne, že není možné sestrojit úplný DNT kontradikce. Jelikož ÚDNT je disjunkcí mintermů, každý minterm by musel nutně obsahovat §A \wedge \neg A§ pro nějakou prvotní formuli §A§, pak ji ale obsahuje dvakrát! Z obdobných důvodů nelze sestrojit ÚKNT tautologie."""),
        p("""Abychom se vyhnuli problémům, definici úplných tvarů doplníme. Symbol §\bot§ budeme považovat za **ÚDNT kontradikce** (s prázdnou množinou mintermů) a symbol §\top§ za **ÚKNT tautologie** (s prázdnou množinou maxtermů)."""),
    )),
    RefName("veta", "2.12", "o existencii ÚDNT a ÚKNT", "Každú formulu možno previesť do ÚDNT aj ÚKNT", listOf(
        p("""Ke každé výrokové formuli existuje formule logicky ekvivalentní, která je v úplném DNT, a formule logicky ekvivalentní, která je v úplném KNT."""),
    )),
    RefName("pozorovanie", "2.1", "o ÚDNT a pravdivostnej tabuľke", "ÚDNT a pravdivostná tabuľka", listOf(
        p("""Uvažujme výrokovou formuli §A§ v úplném DNT. Pak platí:"""),
        i("""Každý minterm formule v úplném DNT „odpovídá“ jednomu řádku v tabulce, je pravdivý právě pro jedno ohodnocení prvotních formulí."""),
        i("""Dva různé mintermy jsou pravdivé pro různá ohodnocení."""),
        i("""Formule je pravdivá, pokud jeden z mintermů je pravdivý."""),
        i("""Počet ohodnocení, pro která je formule pravdivá, je roven počtu mintermů."""),
    )),
    RefName("pozorovanie", "2.2", "o ÚKNT a pravdivostnej tabuľke", "ÚKNT a pravdivostná tabuľka", listOf(
        p("""Uvažujme výrokovou formuli §A§ v úplném KNT. Pak platí:"""),
        i("""Každý maxterm formule v úplném KNT „odpovídá“ jednomu řádku v tabulce, je nepravdivý právě pro jedno ohodnocení prvotních formulí."""),
        i("""Dva různé maxtermy jsou nepravdivé pro různá ohodnocení."""),
        i("""Formule je nepravdivá, pokud jeden z maxtermů je nepravdivý."""),
        i("""Počet ohodnocení, pro která je formule nepravdivá, je roven počtu maxtermů."""),
    )),
    RefName("dosledok", "2.2", "o úplných normálnych tvaroch a tabuľke", "Úplné normálne tvary a pravdivostná tabuľka", listOf(
        p("""Buď §A§ libovolná výroková formule, která obsahuje §n§ prvotních formulí §P_1, P_2, \dots, P_n§."""),
        p("""Přímo z Věty 2.12 a z pozorování 2.1 a 2.2 pak vyplývá následující:"""),
        p("""Úplný DNT i úplný KNT formule §A§ obsahující všechny prvotní formule §P_1, P_2, \dots, P_n§ vždy existují a navíc jsou určeny jednoznačně, a to až na pořadí mintermů (maxtermů) a na pořadí literálů v nich."""),
        p("""Dále označme jako §A_k§ a §A_d§ úplný KNT a úplný DNT formule §A§. Pak platí:"""),
        i("""Počet ohodnocení prvotních formulí, pro která je formule §A§ pravdivá, je roven počtu mintermů §A_d§."""),
        i("""Počet ohodnocení prvotních formulí, pro která je formule §A§ nepravdivá, je roven počtu maxtermů §A_k§."""),
        i("""Součet počtu mintermů §A_d§ a počtu maxtermů §A_k§ je §2^n§."""),
    )),
    RefName("veta", "2.13", "o ekvivalencii podľa úplných tvarov", "Logická ekvivalencia podľa úplných normálnych tvarov", listOf(
        p("""Mějme výrokové formule §A§ a §B§ obsahující stejné prvotní formule, označme jejich úplné DNT jako §A_d§ a §B_d§ a jejich úplné KNT jako §A_k§ a §B_k§. Pak platí:"""),
        i("""§A \mathrel{|\!=\!|} B§ právě tehdy, když §A_d§ a §B_d§ obsahují stejné mintermy."""),
        i("""§A \mathrel{|\!=\!|} B§ právě tehdy, když §A_k§ a §B_k§ obsahují stejné maxtermy."""),
    )),
    RefName("veta", "2.14", "o dôsledku podľa úplných tvarov", "Logický dôsledok podľa úplných normálnych tvarov", listOf(
        p("""Mějme výrokové formule §A§ a §B§ obsahující stejné prvotní formule, označme jejich úplné DNT jako §A_d§ a §B_d§ a jejich úplné KNT jako §A_k§ a §B_k§. Pak platí:"""),
        i("""§A \models B§ právě tehdy, když všechny mintermy §A_d§ jsou obsaženy i v §B_d§."""),
        i("""§A \models B§ právě tehdy, když všechny maxtermy §B_k§ jsou obsaženy i v §A_k§."""),
    )),
    RefName("veta", "2.15", "o klasických logických dôsledkoch", "Klasické logické dôsledky", listOf(
        p("""Buďte §A, B, C, D§ libovolné výrokové formule. Vždy platí následující logické důsledky."""),
        p("""Klasické logické důsledky"""),
        i("""Modus ponens:"""),
        b("""(A \Rightarrow B) \wedge A \softbreak[1]\models B"""),
        i("""Modus tollens:"""),
        b("""(A \vee B) \wedge \neg A \softbreak[1]\models B"""),
        i("""Reduction ad absurdum:"""),
        b("""(A \Rightarrow B) \wedge \neg B \softbreak[1]\models \neg A"""),
        i("""Hypotetický sylogismus:"""),
        b("""(A \Rightarrow B) \wedge (B \Rightarrow C) \softbreak[1]\models A \Rightarrow C"""),
        i("""Konstruktivní dilema:"""),
        b("""(A \Rightarrow B) \wedge (C \Rightarrow D) \wedge (A \vee C) \softbreak[1]\models B \vee D"""),
        i("""Destruktivní dilema:"""),
        b("""(A\Rightarrow B)\wedge(C\Rightarrow D)\wedge(\neg B\vee\neg D) \softbreak[1]\models \neg A \vee \neg C"""),
    )),
    RefName("veta", "2.16", "o jediných jednoprvkových univerzálnych systémoch", "Jediné jednoprvkové univerzálne systémy", listOf(
        p("""Shefferův symbol §\mathrel{↑}§ i Peirceova šipka §\mathrel{↓}§ jsou jediné dvě logické spojky, které samotné tvoří jednoprvkové USS."""),
    )),
)
