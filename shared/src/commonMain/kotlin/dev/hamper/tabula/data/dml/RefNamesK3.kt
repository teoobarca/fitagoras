package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p

/**
 * Numbered items of DML chapter 3 the cards ask that the app has no card for, quoted word for word (see [RefName]),
 * Czech from the textbook's chapter on predicate logic without its footnotes. Its own macros as the typesetter draws
 * them: logická ekvivalence (|=|) as `\mathrel{|\!=\!|}`, logický důsledek (|=) as `\models`, its negation as
 * `\mathrel{⊭}`, the universe as `\mathcal{U}`, `\dotsc` as `\dots`; the two sides of a law in a list grouped in braces,
 * so a narrow line breaks only at the relation, never between a quantifier and its formula; the chains of Poznámka 3.8 one
 * step a row, each row starting with its |=|, and its \longleftrightarrow as \leftrightarrow; the two formulas closing
 * Věta 3.5 that the textbook sets on one line apart by \qquad on a line each; a nested list as items in a row; the table of
 * Aristotle's square (Poznámka 3.7) as one item a cell, its row and column first.
 */
val DmlRefNamesK3: List<RefName> = listOf(
    RefName("def", "3.1", "kvantifikátorov", "Kvantifikátory", listOf(
        p("""V predikátové logice zavádíme následující nové symboly, tzv. kvantifikátory:"""),
        i("""**Obecný kvantifikátor** §\forall§. Je-li §F§ formule, pak zápis §(\forall x)F§ chápeme jako „pro všechna §x§ platí §F§“, „všichni §x§ splňují §F§“, „každé §x§ splňuje §F§“. Za kvantifikátorem může následovat i negace formule, zápis §(\forall x)\neg F§ lze číst např. jako „pro žádné §x§ neplatí §F§“."""),
        i("""**Existenční kvantifikátor** §\exists§. Je-li §F§ formule, pak zápis §(\exists x)F§ chápeme jako „existuje §x§ takové, že platí §F§“, „pro některé §x§ platí §F§“, „některé §x§ splňuje §F§“. Za kvantifikátorem může následovat i negace formule, zápis §(\exists x)\neg F§ lze číst např. jako „pro některé §x§ neplatí §F§“."""),
    )),
    RefName("def", "3.2", "jazyka predikátovej logiky", "Jazyk predikátovej logiky", listOf(
        p("""**Jazyk predikátové logiky** obsahuje symboly dvojího druhu."""),
        p("""1. Logické symboly:"""),
        i("""symboly pro logické spojky (§\neg, \wedge, \vee, \Rightarrow, \Leftrightarrow§),"""),
        i("""symboly pro **proměnné** (§k, \ell, m, n, x, y, z, \dots§),"""),
        i("""symboly pro kvantifikátory (za kterými vždy následuje proměnná),"""),
        i("""**obecný** §(\forall)§ – (velký, univerzální) ve významu „pro všechny“, „všichni“,"""),
        i("""**existenční** §(\exists)§ – (malý) ve významu „některé“, „existuje“,"""),
        i("""**pomocné symboly** – závorky, čárky, atd."""),
        p("""2. Mimologické symboly:"""),
        i("""symboly pro **konstanty** (§K, S, 1, 0, \dots§),"""),
        i("""symboly pro **predikáty** (§p, q, r, \dots§),"""),
        i("""symboly pro **funkce** (§f, g, \dots§)."""),
        p("""U predikátů a funkcí navíc určujeme četnost, neboli **aritu**, ta určuje kolik prvků má predikát či funkce „na vstupu“, jinými slovy, kolik má tzv. argumentů."""),
        p("""Například:"""),
        i("""§z(x)§: „§x§ zpívá“ je unární predikát, §r(x,y)§ – „§x§ má rád §y§“ je binární predikát a §t(a,b,c)§ – „úsečky o délkách §a,b,c§ mohou tvořit strany trojúhelníku“ je ternární predikát."""),
        i("""§f(x)=x^2§ je unární funkce a §g(x,y)=x\cdot y§ je binární funkce."""),
    )),
    RefName("poznamka", "3.2", "o kvantifikátoroch intuitívne", "Kvantifikátory intuitívne", listOf(
        p("""Nově zavedené kvantifikátory §(\forall)§ a §(\exists)§ můžeme chápat v jistém smyslu jako zobecnění konjunkce, resp. disjunkce (na všechny uvažované prvky)."""),
        p("""Budeme-li pracovat s proměnnou §x§, která může nabývat pouze hodnot §a, b, c§, a s vlastností (predikátem) §v§, pak platit pro všechny prvky znamená platit pro §a§ a současně platit pro §b§ i §c§. Tedy"""),
        b("""(\forall x) v(x) \mathrel{|\!=\!|} v(a) \wedge v(b) \wedge v(c)."""),
        p("""Obdobně platnost pro alespoň jeden prvek vede na použití spojky nebo,"""),
        b("""(\exists x) v(x) \mathrel{|\!=\!|} v(a) \vee v(b) \vee v(c)."""),
    )),
    RefName("def", "3.3", "termov", "Termy", listOf(
        p("""Řetězec symbolů v jazyce predikátové logiky nazýváme **term**, jestliže vznikne použitím následujících pravidel v konečně mnoha krocích:"""),
        i("""Každá proměnná a konstanta je term."""),
        i("""Jsou-li §t_1, ... , t_n§ termy a §f§ je §n§-ární funkční symbol, potom §f(t_1, ... , t_n)§ je term."""),
    )),
    RefName("def", "3.4", "formuly predikátovej logiky", "Formula predikátovej logiky", listOf(
        p("""**Formule predikátové logiky** (krátce **predikátová formule** nebo jen **formule**) je každá posloupnost symbolů z jazyka predikátové logiky, která vznikne aplikací následujících pravidel v konečně mnoha krocích:"""),
        i("""Je-li §p§ §n§-ární predikátový symbol a §t_1, \dots, t_n§ jsou termy, pak §p(t_1, ... , t_n)§ je formule. Takto vzniklou formuli nazýváme **atomická formule**."""),
        i("""Jsou-li §E§, §F§ formule, pak §\neg E§, §(E \wedge F)§, §(E \vee F)§, §(E \Rightarrow F)§, §(E \Leftrightarrow F)§ jsou formule."""),
        i("""Je-li §x§ proměnná a §F§ formule, pak §(\forall x) F§ i §(\exists x)F§ jsou formule."""),
    )),
    RefName("poznamka", "3.3", "o podformulách a formačnom strome", "Podformula a formačný strom v predikátovej logike", listOf(
        p("""Z výrokové logiky známe pojem **podformule**. Naprosto přirozeně můžeme podformule zavést i v predikátové logice – jako takové podřetězce predikátové formule, které jsou samy o sobě korektně zkonstruovanou predikátovou formulí."""),
        p("""Strukturu predikátové formule (tak, jak byla dle Definice 3.4 sestavena) pak lze také znázornit **formačním stromem**. Ve svých koncových uzlech dole má atomické formule, do vyšších pater se postupně dostáváme užitím pravidel 2. a 3. z Definice 3.4."""),
    )),
    RefName("def", "3.5", "voľných a viazaných premenných", "Voľné a viazané premenné, otvorená a uzavretá formula", listOf(
        p("""Buď §A§ predikátová formule a §x§ proměnná. Řekneme, že"""),
        i("""§x§ má **vázaný výskyt** ve formuli §A§ právě když existuje podformule §A§ ve tvaru §(\forall x)B§ nebo §(\exists x)B§, kde §x§ je obsažena v §B§,"""),
        i("""§x§ je **vázaná ve formuli** §A§ právě když má v §A§ pouze vázaný výskyt,"""),
        i("""§A§ je **uzavřená formule** právě když všechny proměnné v ní mají pouze vázaný výskyt,"""),
        i("""§x§ má **volný výskyt** ve formuli §A§ právě když je obsažena v §A§ a není přitom vázána žádným kvantifikátorem,"""),
        i("""§x§ je **volná ve formuli** §A§ právě když má v §A§ pouze volný výskyt,"""),
        i("""§A§ je **otevřená formule** právě když všechny proměnné v ní mají pouze volný výskyt."""),
    )),
    RefName("def", "3.6", "interpretácie a kontextu", "Interpretácia a kontext", listOf(
        p("""Nechť §L§ je jazyk predikátové logiky. **Interpretace jazyka** §L§ je každá volba ==neprázdné== množiny §\mathcal{U}§ (to nazveme **universum**) a následující přiřazení konkrétních významů prvkům jazyka §L§:"""),
        i("""Každému symbolu pro konstantu konkrétní prvek universa §\mathcal{U}§."""),
        i("""Každému §n§-árnímu funkčnímu symbolu **zobrazení** (funkce), které každé §n§-tici prvků §\mathcal{U}§ přiřadí nějaký prvek §\mathcal{U}§."""),
        i("""Každému §n§-árnímu predikátovému symbolu **relaci** na §\mathcal{U}§ – ta obsahuje všechny §n§-tice prvků §\mathcal{U}§, které splňují konkrétní vztah či vlastnost."""),
        p("""Provedeme-li v konkrétní formuli nahrazení podle bodů výše, pak mluvíme o **formuli v interpretaci**."""),
        p("""Mějme zvolenou interpretaci a v ní formuli §F§. Pak každé přiřazení konkrétních prvků §\mathcal{U}§ i všem proměnným v jazyce §L§ nazveme **kontextem**."""),
        p("""Nahradíme-li všechny volné výskyty proměnných v §F§ dle daného kontextu, mluvíme o **formuli v interpretaci a kontextu**."""),
    )),
    RefName("poznamka", "3.5", "o pravdivosti predikátových formúl", "Pravdivosť predikátových formúl", listOf(
        p("""Pro libovolnou predikátovou formuli platí, že zvolíme-li interpretaci i kontext, výsledné tvrzení nutně **buď platí, nebo platí jeho negace**. U uzavřených formulí na kontextu nezáleží, pro rozhodnutí o (ne)pravdivosti stačí zvolit interpretaci."""),
        p("""Snadno nahlédneme, že pokud atomické formuli zvolíme interpretaci i kontext, dostaneme prvotní formuli výrokové logiky, která je buď pravdivá, nebo nepravdivá (nezávisle na čemkoli dalším). Při skládání predikátových formulí pomocí logických spojek tak můžeme pravdivost vyhodnocovat stejně jako ve výrokové logice, s jedinou novinkou, a to je uvozování kvantifikátory §(\forall)§ a §(\exists)§."""),
        p("""Proto budeme rozlišovat tři úrovně pravdivosti:"""),
        i("""Formule je pravdivá v interpretaci a v kontextu."""),
        i("""Formule je pravdivá v interpretaci."""),
        i("""Formule je pravdivá (tautologie)."""),
    )),
    RefName("def", "3.7", "pravdivosti v interpretácii a kontexte", "Pravdivosť v interpretácii a kontexte", listOf(
        p("""K jazyku predikátové logiky §L§ uvažujme interpretaci a kontext. **Pravdivost predikátových formulí v interpretaci a kontextu** vyhodnocujeme podle následujících pravidel:"""),
        i("""Atomická formule §p(t_1,\dots,t_n)§ je pravdivá v interpretaci a kontextu, pokud §n§-tice termů (po dosazení za konstanty, proměnné a funkce) splňuje vztah určený §p§."""),
        i("""Jsou-li §E,F§ predikátové formule v dané interpretaci a kontextu, pak pravdivost formulí §(\neg E)§, §(E\wedge F)§, §(E\vee F)§, §(E\Rightarrow F)§ a §(E\Leftrightarrow F)§ (v interpretaci a kontextu) vyhodnocujeme podle pravidel výrokové logiky."""),
        i("""Je-li §F§ predikátová formule v dané interpretaci a kontextu, pak formule"""),
        i("""§(\exists x)F§ je pravdivá v interpretaci a kontextu, pokud existuje prvek univerza §m§ takový, že po nahrazení §x=m§ ve všech volných výskytech §x§ v §F§ bude výsledná formule pravdivá v dané interpretaci a kontextu."""),
        i("""§(\forall x)F§ je pravdivá v interpretaci a kontextu, pokud pro každý prvek univerza §m§ platí, že po nahrazení §x=m§ ve všech volných výskytech §x§ v §F§ bude výsledná formule pravdivá v dané interpretaci a kontextu."""),
    )),
    RefName("def", "3.8", "pravdivosti v interpretácii", "Pravdivosť v interpretácii", listOf(
        p("""Predikátová formule je **pravdivá v interpretaci**, je-li v této interpretaci pravdivá v libovolném kontextu."""),
    )),
    RefName("def", "3.9", "tautológie, splniteľnosti a kontradikcie v predikátovej logike", "Tautológia, splniteľnosť a kontradikcia v predikátovej logike", listOf(
        p("""Buď §F§ predikátová formule. Řekneme, že je"""),
        i("""**tautologie**, právě když je pravdivá v ==libovolné== interpretaci."""),
        i("""**splnitelná**, právě když ==existuje== interpretace a kontext, ve kterých je pravdivá."""),
        i("""**kontradikce**, právě když není splnitelná, tedy když není pravdivá v žádné interpretaci a žádném kontextu."""),
    )),
    RefName("veta", "3.1", "o pravdivosti predikátovej formuly vzniknutej z výrokovej", "Pravdivosť predikátovej formuly vzniknutej z výrokovej", listOf(
        p("""Buď §F§ formule výrokové logiky. Nahradíme-li všechny prvotní formule v ní libovolnými formulemi predikátové logiky (tak, že výskyty stejné prvotní formule jsou nahrazeny vždy stejnou formulí PL) a nově vzniklou predikátovou formuli označíme §F'§, pak platí:"""),
        i("""Je-li §F§ tautologie VL, pak §F'§ je tautologie PL."""),
        i("""Je-li §F§ kontradikce VL, pak §F'§ je kontradikce PL."""),
    )),
    RefName("def", "3.10", "logickej ekvivalencie a dôsledku v predikátovej logike", "Logická ekvivalencia a dôsledok v predikátovej logike", listOf(
        p("""Buďte §E§ a §F§ predikátové formule. Řekneme, že"""),
        i("""§E§ a §F§ jsou **logicky ekvivalentní**, právě když pro každou interpretaci a kontext platí, že §E§ je v nich pravdivá, právě když je v nich pravdivá §F§. Píšeme"""),
        b("""E \mathrel{|\!=\!|} F."""),
        i("""§F§ je **logickým důsledkem** §E§, právě když pro každou interpretaci a kontext platí, že pokud je v nich pravdivá §E§, pak je v nich pravdivá i §F§. Píšeme"""),
        b("""E \models F."""),
    )),
    RefName("poznamka", "3.6", "o premenovaní viazaných premenných", "Premenovanie viazaných premenných", listOf(
        p("""U vázaných proměnných nezáleží na jejich pojmenování, přejmenujeme-li současně proměnnou u kvantifikátoru a všechny její výskyty v navazující podformuli, a to tak, že nepoužijeme symbol pro jinou proměnnou s výskytem v této podformuli. Například „§x§ je liché.“ lze formalizovat ekvivalentně jako:"""),
        b("""(\exists k) (x=k+k+1) \ \mathrel{|\!=\!|} \ (\exists \ell) (x=\ell+\ell+1)."""),
        p("""(Pravdivost tohoto tvrzení záleží pouze na kontextu pro §x§.)"""),
    )),
    RefName("tvrdenie", "3.1", "o vzťahoch logického dôsledku a ekvivalencie v PL", "Základné vzťahy medzi logickým dôsledkom a ekvivalenciou v PL", listOf(
        p("""Pro libovolné formule predikátové logiky §E§, §F§ a §G§ platí:"""),
        i("""§E \models E§."""),
        i("""Pokud §E \models F§ a §F \models G§, pak také §E \models G§."""),
        i("""§E \mathrel{|\!=\!|} F§ právě tehdy, když §E \models F§ a současně §F \models E§."""),
        i("""§E \mathrel{|\!=\!|} E§."""),
        i("""Pokud §E \mathrel{|\!=\!|} F§, pak také §F \mathrel{|\!=\!|} E§."""),
        i("""Pokud §E \mathrel{|\!=\!|} F§ a §F \mathrel{|\!=\!|} G§, pak také §E \mathrel{|\!=\!|} G§."""),
    )),
    RefName("tvrdenie", "3.2", "o náhrade podformuly v PL", "Náhrada podformuly logicky ekvivalentnou formulou v PL", listOf(
        p("""Nechť §F§ je predikátová formule a §G§ nějaká její podformule. Dále nechť nějaká formule §G'§ splňuje §G \mathrel{|\!=\!|} G'§. Označíme-li jako §F'§ formuli, která vznikne z §F§ nahrazením §G§ za §G'§, pak platí:"""),
        b("""F \mathrel{|\!=\!|} F'."""),
    )),
    RefName("veta", "3.2", "o ekvivalencii a dôsledku v PL odvodených z VL", "Logická ekvivalencia a dôsledok v PL odvodené z VL", listOf(
        p("""Buď §E§ a §F§ formule výrokové logiky. Nahradíme-li všechny prvotní formule v nich libovolnými formulemi predikátové logiky (tak, že výskyty stejné prvotní formule jsou nahrazeny vždy stejnou formulí PL) a nově vzniklé predikátové formule označíme §E'§ a §F'§, pak platí:"""),
        i("""Jestliže §E \models F§, pak i §E' \models F'§."""),
        i("""Jestliže §E \mathrel{|\!=\!|} F§, pak i §E' \mathrel{|\!=\!|} F'§."""),
    )),
    RefName("dosledok", "3.1", "o dedení logických zákonov z výrokovej logiky", "Predikátová logika dedí logické zákony po výrokovej", listOf(
        p("""Užitečnost Věty 3.2 nelze dostatečně zdůraznit. Doslova nám říká, že predikátová logika svým způsobem „dědí“ logické zákony po logice výrokové."""),
        p("""Vzpomeňte na všechny logické ekvivalence a důsledky z Podkapitoly 2.6! Jmenovitě jde o Věty 2.3, 2.4, 2.5, 2.6, 2.7, 2.8, 2.2 a 2.15."""),
        p("""Tedy, při práci s podformulemi tvořenými pouze logickými spojkami §\neg§, §\wedge§, §\vee§, §\Rightarrow§ a §\Leftrightarrow§ pracujeme tak, jak jsme zvyklí z výrokové logiky. Měli bychom ale zbystřit, kdykoli „potkáme“ kvantifikátor! Pravidla pro práci s nimi si ještě musíme vyložit."""),
    )),
    RefName("veta", "3.3", "o výmene kvantifikátorov", "Výmena kvantifikátorov", listOf(
        p("""Nechť §F§ je predikátová formule a §x§ volná proměnná v §F§. Pak platí:"""),
        i("""§(\forall x)F(x) \ \models \ F(x) \ \models \ (\exists x)F(x)§."""),
        i("""Dále buď §C§ konstanta a pomocí §F(C)§ označme formuli §F§, ve které za všechny výskyty proměnné §x§ dosadíme §C§. Pak také platí §(\forall x)F(x) \ \models \ F(C) \ \models \ (\exists x)F(x)§."""),
    )),
    RefName("veta", "3.4", "o negácii kvantifikátorov", "Negácia kvantifikátorov", listOf(
        p("""Nechť §F§ je formule predikátové logiky. Potom platí následující logické ekvivalence:"""),
        i("""§\neg (\exists x) F \ \mathrel{|\!=\!|} \ (\forall x) \neg F§"""),
        i("""§\neg (\forall x) F \ \mathrel{|\!=\!|} \ (\exists x)\neg F§"""),
    )),
    RefName("poznamka", "3.7", "o Aristotelovom štvorci", "Aristotelov štvorec", listOf(
        p("""Aristotelés rozlišoval čtyři různé druhy soudů, obecné / částečné a kladné / záporné, z nich sestavil tzv. logický čtverec (označoval je A, E, I, O)."""),
        p("""Z našeho pohledu se jedná o čtyři základní příčinné vztahy mezi dvěma unárními predikáty (vlastnostmi), tj. zda prvky (některé či všechny) splňující jeden predikát splňují či nesplňují predikát druhý."""),
        p("""Ilustrujme to na příkladu predikátů §k§: „být kočkou“ a §s§: „být šelmou“ (na universu např. všech živočichů)."""),
        i("""Obecné, kladné, **A**: §(\forall x) (k(x) \Rightarrow s(x))§, Všechny kočky jsou šelmy."""),
        i("""Obecné, záporné, **E**: §(\forall x) (k(x) \Rightarrow \neg s(x))§, Žádné kočky nejsou šelmy."""),
        i("""Částečné, kladné, **I**: §(\exists x) (k(x) \wedge s(x))§, Některé kočky jsou šelmy."""),
        i("""Částečné, záporné, **O**: §(\exists x) (k(x) \wedge \neg s(x))§, Některé kočky nejsou šelmy."""),
    )),
    RefName("poznamka", "3.8", "o vzťahoch súdov v Aristotelovom štvorci", "Aristotelov štvorec, vzťahy medzi súdmi", listOf(
        p("""Soudy, které v Aristotelově logickém čtverci (Poznámka 3.7) sousedí diagonálně, jsou sobě navzájem negací. Skutečně,"""),
        b("""\begin{aligned}& \neg (\forall x) (k(x) \Rightarrow s(x)) \\ & \mathrel{|\!=\!|} (\exists x) \neg (k(x) \Rightarrow s(x)) \\ & \mathrel{|\!=\!|} (\exists x) (k(x) \wedge \neg s(x)) \\ & \text{ a obdobně } \\ & \neg (\exists x) (k(x) \wedge s(x)) \\ & \mathrel{|\!=\!|} (\forall x) \neg (k(x) \wedge s(x)) \\ & \mathrel{|\!=\!|} (\forall x) (\neg k(x) \vee \neg s(x)) \\ & \mathrel{|\!=\!|} (\forall x) (k(x) \Rightarrow \neg s(x)).\end{aligned}"""),
        p("""Tedy"""),
        p("""„Není pravda, že všechny kočky jsou šelmy.“ §\mathrel{|\!=\!|}§ „Nějaká kočka není šelma.“"""),
        p("""„Není pravda, že některá kočka je šelma.“ §\mathrel{|\!=\!|}§ „Žádná kočka není šelma.“"""),
        p("""Na závěr si povšimněme, jak i toto vzájemné negování zachovává párování kvantifikátorů se spojkami (viz Varování 3.3):"""),
        b("""(\forall x)(\cdots \Rightarrow \cdots) \stackrel{(\neg)}{\leftrightarrow} (\exists x)(\cdots \wedge \cdots)"""),
    )),
    RefName("veta", "3.5", "o distribúcii kvantifikátorov s konjunkciou a disjunkciou", "Distribúcia kvantifikátorov s konjunkciou a disjunkciou", listOf(
        p("""Nechť §E, F§ jsou predikátové formule a §x§ volná proměnná v §E§ i v §F§. Pak platí:"""),
        i("""§{(\forall x)(E \wedge F)} \ \mathrel{|\!=\!|} \ {(\forall x)E \wedge (\forall x)F}§"""),
        i("""§{(\exists x)(E \vee F)} \ \mathrel{|\!=\!|} \ {(\exists x)E \vee (\exists x)F}§"""),
        i("""§{(\forall x)E \vee (\forall x)F} \ \models \ {(\forall x)(E \vee F)}§"""),
        i("""§{(\exists x)(E \wedge F)} \ \models \ {(\exists x)E \wedge (\exists x)F}§"""),
        p("""V bodech 3. a 4. platí logické důsledky ==pouze jednostranně==, tedy:"""),
        b("""(\forall x)(E \vee F) \ \softbreak[1]\mathrel{⊭} \ (\forall x)E \vee (\forall x)F,"""),
        b("""(\exists x)E \wedge (\exists x)F \ \softbreak[1]\mathrel{⊭} \ (\exists x)(E \wedge F)."""),
    )),
    RefName("veta", "3.6", "o výmene dvoch kvantifikátorov", "Výmena dvoch kvantifikátorov", listOf(
        p("""Nechť §F§ je predikátová formule a §x, y§ volné proměnné v §F§. Platí následující logické důsledky a ekvivalence:"""),
        i("""§(\forall x)(\forall y)F \mathrel{|\!=\!|} (\forall y)(\forall x)F§"""),
        i("""§(\exists x)(\exists y)F \mathrel{|\!=\!|} (\exists y)(\exists x)F§"""),
        i("""§{(\exists x)(\forall y)F} \models {(\forall y)(\exists x)F}§, ==ale ne naopak==, tedy §{(\forall y)(\exists x)F} \mathrel{⊭} {(\exists x)(\forall y)F}§"""),
    )),
    RefName("veta", "3.7", "o ekvivalencii a dôsledku v PL cez tautológiu a kontradikciu", "Logická ekvivalencia a dôsledok v PL pomocou tautológie a kontradikcie", listOf(
        p("""Pro libovolné formule predikátové logiky §E§ a §F§ platí:"""),
        i("""§E \mathrel{|\!=\!|} F§ právě tehdy, když §E \Leftrightarrow F§ je tautologie."""),
        i("""§E \models F§ právě tehdy, když §E \Rightarrow F§ je tautologie."""),
        i("""§E \models F§ právě tehdy, když §E \wedge \neg F§ je kontradikce."""),
    )),
    RefName("veta", "3.8", "o distribúcii kvantifikátorov s implikáciou", "Distribúcia kvantifikátorov s implikáciou", listOf(
        p("""Nechť §E, F§ jsou predikátové formule a §x§ volná proměnná v §E§ i v §F§. Pak platí:"""),
        i("""§{(\forall x)(E \Rightarrow F)} \ \models \ {(\forall x)E \Rightarrow (\forall x)F}§"""),
        i("""§{(\exists x)E \Rightarrow (\exists x)F} \ \models \ {(\exists x)(E \Rightarrow F)}§"""),
        p("""V obou bodech platí logické důsledky pouze jednostranně, tedy:"""),
        b("""(\forall x)E \Rightarrow (\forall x)F \ \mathrel{⊭} \ (\forall x)(E \Rightarrow F), \qquad\softbreak (\exists x)(E \Rightarrow F) \ \mathrel{⊭} \ (\exists x)E \Rightarrow (\exists x)F."""),
    )),
)
