package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p

/**
 * Numbered items of the DML textbook texts refer to that no card holds, quoted (see [RefName]): a definition no lesson
 * teaches, and the items of chapter 6 only the cards ask (data/Cards.kt: the primes, Věta 6.6, Definice 6.5), so a
 * card's "Celé znenie" and every reference to them show the exact text. Czech word for word (chap-06-tc.woo).
 */
val DmlRefNames: List<RefName> = listOf(
    RefName("def", "4.9", "faktoriálu a Fibonacciho postupnosti", "Faktoriál a Fibonacciho postupnosť", listOf(
        i("""Funkce **faktoriál** je definována pro každé nezáporné celé číslo §n§ takto: §n!:=1§, pokud §n=0§, a §n!:=n\cdot(n-1)\cdot\cdots\cdot 3\cdot 2\cdot 1§, pokud §n\geq 1§. Ekvivalentně ji lze definovat (a následně i napočítávat) rekurzivně:"""),
        b("""\begin{aligned}0!&:=1,\\ n!&:=n\cdot(n-1)!\ \text{ pro každé } n\geq 1.\end{aligned}"""),
        i("""**Fibonacciho posloupnost** §(f_0, f_1, f_2, f_3, f_4, \dots)§ (jejíž §n§tý člen §f_n§ se také nazývá §n§té **Fibonacciho číslo**) je definována rekurzivně takto:"""),
        b("""\begin{aligned}f_0&:=0,\\ f_1&:=1,\\ f_n&:=f_{n-1}+f_{n-2}\ \text{ pro každé } n\geq 2.\end{aligned}"""),
    )),
    RefName("def", "6.5", "homogénnej rovnice a partikulárneho riešenia", "Homogénna rovnica a partikulárne riešenie LDR", listOf(
        p("""Uvažujme lineární diofantickou rovnici §ax + by = c§, která má nějaké řešení §(x_0,y_0)§. Obdobně jako v lineární algebře definujeme"""),
        i("""**partikulární řešení**: to je ono §(x_0,y_0)§, nazvat tak můžeme jakékoli řešení,"""),
        i("""**přidružená homogenní rovnice**: to je LDR §ax + by = 0§."""),
    )),
    RefName("def", "6.6", "prvočísla a zloženého čísla", "Prvočísla a zložené čísla", listOf(
        p("""Přirozená čísla §\mathbb{N}§ rozdělujeme podle počtu dělitelů do tří tříd:"""),
        i("""Číslo §1§, které má jediného dělitele, sebe sama."""),
        i("""**Prvočísla**, která mají právě dva dělitele, sebe sama a číslo §1§."""),
        i("""A všechna ostatní čísla, která se nazývají **složená čísla**"""),
    )),
    RefName("veta", "6.6", "o gcd ako najmenšej kladnej kombinácii", "gcd je najmenšia kladná lineárna kombinácia", listOf(
        p("""Buďte §a,b \in \mathbb{Z}\setminus\{0\}§. Pak §\gcd(a,b)§ je nejmenší kladné celé číslo vyjádřitelné jako"""),
        b("""m\cdot a +n\cdot b, \ \text{kde}\ m,n\in\mathbb{Z}"""),
        p("""(tj. §\gcd(a,b)§ je nejen celočíselnou lineární kombinací §a§ a §b§, ale ze všech kladných je ta nejmenší)."""),
    )),
    RefName("veta", "6.9", "o počte prvočísel", "Koľko je prvočísel", listOf(
        p("""Existuje nekonečně mnoho prvočísel."""),
    )),
    RefName("lema", "6.3", "o prvočísle deliacom súčin", "Euklidova lema", listOf(
        p("""Buď §p§ prvočíslo."""),
        i("""Pokud §p|(ab)§, kde §a,b§ jsou přirozená čísla a současně §p \nmid a§, pak nutně §p|b§."""),
        i("""Pokud §p|(a_1\cdot a_2 \cdots a_k)§, kde §a_i\ (i\in\{1, \ldots ,k\})§ jsou přirozená čísla, pak existuje §1 \leq j \leq k§ takové, že §p|a_j§."""),
    )),
    RefName("tvrdenie", "6.2", "o rozklade na súčin prvočísel", "Rozklad na súčin prvočísel", listOf(
        p("""Každé složené číslo můžeme psát ve tvaru součinu prvočísel."""),
    )),
    RefName("veta", "6.10", "o jednoznačnom rozklade na prvočísla", "Základná veta aritmetiky", listOf(
        p("""Každé §n\in\mathbb{N}, n\geq 2§ se dá **jednoznačně** vyjádřit ve tvaru součinu"""),
        b("""n = p_1^{\alpha_1}\cdot p_2^{\alpha_2}\cdots p_k^{\alpha_k} = \prod_{i=1}^k p_i^{\alpha_i},"""),
        p("""kde §k\in\mathbb{N}§, §p_1 < p_2 < \cdots < p_k§ jsou prvočísla a §\alpha_1, \dots, \alpha_k\in\mathbb{N}§."""),
        p("""Tento zápis se nazývá **kanonickým/prvočíselným rozkladem** čísla §n§ nebo také **(prvočíselnou) faktorizací** čísla §n§."""),
    )),
)
