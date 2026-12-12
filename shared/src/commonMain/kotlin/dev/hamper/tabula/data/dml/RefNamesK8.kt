package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p

/**
 * Numbered items of DML chapter 8 the cards ask, quoted word for word (see [RefName]), as far as combinatorics is
 * lectured (KOM1, 9. 12.: the principles, the classical probability space, variations, permutations, combinations, the
 * binomial coefficient and its properties, Pascal's triangle, the estimate of n! and the binomial theorem, combinations
 * and permutations with repetition; of the inclusion–exclusion only two sets). The textbook's {n \choose k} is written
 * \binom{n}{k} and its \ceq as :=; footnotes and the index are left out, but for Tvrzení 8.4's (Σ n_i = n, without which the statement counts wrongly), set in as a sentence. Věta 8.3 is quoted whole, though only its case
 * n = 2 is lectured so far (its card asks only that).
 */
val DmlRefNamesK8: List<RefName> = listOf(
    RefName("dosledok", "8.1", "o kombinatorických princípoch súčinu, súčtu a doplnku", "Kombinatorické princípy násobiaci, sčítací a doplnkový", listOf(
        p("""Nechť §n\in\mathbb{N}§, buďte §A_1, A_2, \dots, A_n§ konečné množiny. Z Tvrzení 5.3 vyplývají následující fakta o mohutnostech jejich sjednocení a součinu:"""),
        i("""**Násobící princip:**"""),
        b("""|A_1 \times A_2 \times \cdots \times A_n| = |A_1| \cdot |A_2| \cdots |A_n|."""),
        i("""**Sčítací princip:** pokud jsou všechny §A_i§ navzájem disjunktní, pak"""),
        b("""\left|\bigcup^n_{i=1} A_i\right| = \sum ^n_{i=1}|A_i|."""),
        i("""**Doplňkový princip:** Platí-li §A_1 \cup A_2 = B§ a současně §A_1 \cap A_2 = \emptyset§, pak"""),
        b("""|A_1| = |B| - |A_2|."""),
    )),
    RefName("def", "8.2", "klasického pravdepodobnostného priestoru", "Klasický pravdepodobnostný priestor", listOf(
        p("""**Klasický pravděpodobnostní prostor** je trojice §(\Omega,\mathcal{F},P)§, kde"""),
        i("""§\Omega§ je neprázdná konečná množina (**elementárních jevů**),"""),
        i("""§\mathcal{F}§ je množina (všech **jevů**), tj. všech podmnožin §\Omega§ (neboli §\mathcal{F}=\mathcal{P}(\Omega)§),"""),
        i("""§P:\mathcal{F}\to\langle 0,1 \rangle§ splňuje pro všechna §A\in\mathcal{F}§ rovnost"""),
        b("""P(A)=\frac{|A|}{|\Omega|}."""),
        p("""Dále označujeme §\Omega§ jako **jev jistý** (platí §P(\Omega)=1§) a §\emptyset§ jako **jev nemožný** (platí §P(\emptyset)=0§) a doplněk jevu §A§ v univerzu §\Omega§, tedy §\overline{A}=\Omega\setminus A§, nazýváme **jev opačný** k jevu §A§ (platí §P(\overline{A})=1-P(A)§)."""),
    )),
    RefName("poznamka", "8.2", "o kombinatorických princípoch inými slovami", "Násobiaci, sčítací a doplnkový princíp inými slovami", listOf(
        p("""Tři základní kombinatorické principy lze chápat ekvivalentně takto:"""),
        i("""**Sčítací:** Jestliže je možné jistý proces rozdělit na §N§ případů, kdy si proces vždy vybere právě jeden z těchto případů, a §i§-tý případ je možno provést §n_i§ způsoby, pak je proces možno provést §\sum_{i=1}^N n_i§ způsoby."""),
        i("""**Násobící:** Jestliže je možno jistý proces rozdělit na §N§ nezávislých fází, kdy si proces v §i§-té fázi vždy vybere jeden z §n_i§ způsobů jejího provedení, pak je proces možno provést §\Pi_{i=1}^N n_i§ způsoby."""),
        i("""**Doplňkový:** Jistý proces lze provést určitým známým počtem způsobů dvou typů. Pokud umíme určit počet způsobů prvního typu, bude počet způsobů druhého typu roven rozdílu celkového počtu způsobů a počtu způsobů prvního typu (jedná se jen jinou formulací sčítacího principu použitého na rozklad §M = M_1 \cup (M\setminus M_1)§)."""),
    )),
    RefName("tvrdenie", "8.1", "o variáciách a permutáciách", "Variácie a permutácie", listOf(
        p("""Mějme množinu §X§ obsahující §n§ prvků a dále §k\in\mathbb{N}_0, k\leq n§."""),
        i("""Počet různých uspořádaných §k§-tic **různých** prvků z množiny §X§ (tzv. **variací**) je roven §\frac{n!}{(n-k)!}§. Počet permutací množiny §X§ je roven počtu variací pro §k=n§, tedy §n!§."""),
        i("""Počet různých uspořádaných §k§-tic prvků z množiny §X§ (**variací s opakováním**) je roven §{n^k}§."""),
    )),
    RefName("tvrdenie", "8.2", "o kombináciách", "Kombinácie", listOf(
        p("""Mějme množinu §X§ obsahující §n§ prvků. Počet různých §k§-prvkových podmnožin (**kombinací**) množiny §X§ je roven"""),
        b("""\frac{n!}{k!(n-k)!}."""),
    )),
    RefName("def", "8.3", "kombinačného čísla", "Kombinačné číslo", listOf(
        p("""Pro celá čísla §n \geq k \geq 0§ definujeme pro počet kombinací §k§ prvků z §n§ tzv. **kombinační číslo** jako"""),
        b("""\binom{n}{k} := \frac{n!}{k!(n-k)!}."""),
    )),
    RefName("pozorovanie", "8.1", "o základných vlastnostiach kombinačných čísel", "Základné vlastnosti kombinačných čísel", listOf(
        p("""Pro §n\in\mathbb{N}_0§ a §0\leq k\leq n§ libovolné celé platí následující vztahy mezi kombinačními čísly:"""),
        i("""§\binom{n}{0} = \binom{n}{n} = 1§."""),
        i("""Pokud §n\geq 1§, pak §\binom{n}{1} = \binom{n}{n-1} = n§."""),
        i("""Pokud §k < n§, pak §\binom{n}{k} = \binom{n}{n-k}§."""),
        i("""§\binom{n}{k} + \binom{n}{k+1} = \binom{n+1}{k+1}§."""),
    )),
    RefName("poznamka", "8.3", "o Pascalovom trojuholníku", "Pascalov trojuholník", listOf(
        p("""Kombinační čísla se často uspořádávají do geometrického schématu nazývaného **Pascalův trojúhelník**. Ten se vyplňuje pomocí vlastností z Pozorování 8.1, bod 1. nám určuje hodnoty kombinačních čísel „na krajích“ nekonečného trojúhelníku, pomocí rekurentního vztahu z bodu 4. pak můžeme odshora dolů vyplňovat hodnoty po řádcích, vždy ze znalosti řádku předchozího."""),
    )),
    RefName("veta", "8.1", "o jednoduchom odhade faktoriálu", "Jednoduchý odhad faktoriálu", listOf(
        p("""Pro každé §n\in\mathbb{N}§ platí pro funkci faktoriál odhad"""),
        b("""\left(\frac{n}{2}\right)^{\frac{n}{2}} \leq n! \leq n^n."""),
    )),
    RefName("veta", "8.2", "o binomickom rozvoji", "Binomická veta", listOf(
        p("""Pro každé §n\in\mathbb{N}§ a §a,b\in\mathbb{R}§ platí rovnost"""),
        b("""(a+b)^n = a^n + \binom{n}{1}a^{n-1}b + \binom{n}{2}a^{n-2}b^2 \softbreak[1]+ \dots + \binom{n}{n-1}ab^{n-1} + b^n \softbreak[1]= \sum_{k=0}^n \binom{n}{k} a^{n-k} b^{k}\,."""),
    )),
    RefName("poznamka", "8.6", "o súčte kombinačných čísel", "Súčet kombinačných čísel", listOf(
        p("""Pro součet kombinačních čísel v celém jednom řádku Pascalova trojúhelníku platí (pro libovolné §n\in\mathbb{N}_0§)"""),
        b("""\binom{n}{0} + \binom{n}{1} + \dots + \binom{n}{n-1} + \binom{n}{n} \softbreak[1]= \sum_{k=0}^n \binom{n}{k} = 2^n."""),
    )),
    RefName("tvrdenie", "8.3", "o kombináciách s opakovaním", "Kombinácie s opakovaním", listOf(
        p("""Mějme množinu §X§ obsahující §n§ prvků. Počet různých **kombinací §k§ prvků s opakováním** z množiny §X§ je roven"""),
        b("""\binom{n+k-1}{n-1} = \binom{n+k-1}{k} \softbreak[1]= \frac{(n+k-1)!}{(n-1)! \cdot k!}."""),
    )),
    RefName("tvrdenie", "8.4", "o permutáciách s opakovaním", "Permutácie s opakovaním", listOf(
        p("""Nechť posloupnost §S§ délky §n§ (prvek kartézského součinu) obsahuje §n_1§ identických prvků typu 1, §n_2§ identických prvků typu 2, ... a §n_k§ identických prvků typu §k§. Předpokládáme tedy §\sum_{i=1}^k n_i = n§. Potom je počet všech možných posloupností §S§ (tzv. **permutací s opakováním**) roven"""),
        b("""\frac{n!}{n_1! \cdot n_2! \cdots n_k!}."""),
    )),
    RefName("veta", "8.3", "o inklúzii a exklúzii", "Princíp inklúzie a exklúzie", listOf(
        p("""Nechť §A_i§ pro §i=1,2, \ldots, n§ jsou konečné množiny, pak pro mohutnost jejich sjednocení platí"""),
        b("""\left|\bigcup^{n}_{i=1}A_i\right| = \sum^{n}_{i=1}|A_i| \softbreak[1]- \sum_{1 \leq i_1 < i_2\leq n} |A_{i_1}\cap A_{i_2}| \softbreak[1]+ \sum_{1 \leq i_1 < i_2 < i_3\leq n} |A_{i_1}\cap A_{i_2}\cap A_{i_3}| \softbreak[1]- \cdots + (-1)^{n-1}\left|\bigcap^{n}_{i=1}A_i\right| \softbreak[1]= \sum^{n}_{k=1}(-1)^{k-1}\sum_{1\leq i_1 < i_2 < \cdots < i_k\leq n} |A_{i_1}\cap A_{i_2}\cap \ldots \cap A_{i_k}|."""),
        p("""Tento vztah nazýváme **principem inkluze a exkluze**, při použití často zapisujeme zkráceně, např. jako IN-EX."""),
    )),
)
