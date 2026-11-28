package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName
import dev.hamper.tabula.data.dsl.b
import dev.hamper.tabula.data.dsl.i
import dev.hamper.tabula.data.dsl.p

/** Numbered items of DML chapter 5 the cards ask that the app has no card for, quoted word for word (see [RefName]). */
val DmlRefNamesK5: List<RefName> = listOf(
    RefName("veta", "5.6", "o spočetnom nekonečne ako najmenšom", "Spočetné nekonečno je najmenšie nekonečno", listOf(
        p("""§\mathbb{N}§ je ve smyslu mohutnosti „nejmenší“ nekonečná množina, tedy pro každou nekonečnou množinu §A§ platí §|\mathbb{N}|\leq|A|§."""),
    )),
    RefName("tvrdenie", "5.3", "o mohutnosti zjednotenia a súčinu konečných množín", "Mohutnosť zjednotenia a súčinu konečných množín", listOf(
        p("""Nechť §n\in\mathbb{N}§, buďte §A_1, A_2, \dots, A_n§ konečné množiny. Potom platí:"""),
        i("""§\bigcup^n_{i=1} A_i§ je konečná množina a"""),
        b("""\left|\bigcup^n_{i=1} A_i\right| \leq \sum^n_{i=1}|A_i|."""),
        p("""Přitom rovnost platí právě tehdy, jsou-li všechny §A_i§ navzájem disjunktní."""),
        i("""§A_1 \times \cdots \times A_n§ je konečná množina a"""),
        b("""|A_1 \times A_2 \times \cdots \times A_n|\softbreak[1] = |A_1| \cdot |A_2| \cdots |A_n|."""),
    )),
)
