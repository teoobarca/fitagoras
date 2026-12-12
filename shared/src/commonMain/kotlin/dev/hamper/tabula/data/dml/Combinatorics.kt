package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import dev.hamper.tabula.la.Frac
import kotlin.random.Random

/*
 * BI-DML, Kombinatorika (kapitola 8), as far as it is lectured (KOM1, parallel 2 on 9. 12.: the principles, variations,
 * permutations, combinations, with repetition, classical probability, inclusion and exclusion for two sets). Only
 * practice: no lessons; the cards (files/cards/dml-8.json) hold the definitions. Owned by one author: everything of this
 * topic lives in this file, every id starts with "dml-kom-". Registered in data/Dml.kt (DmlTopics). Rules:
 * docs/CONTENT.md.
 *
 * Every answer is one number typed on the keypad, as the exam's rozstřel asks it in MARAST ("zapište jednoduše číslem,
 * bez jakýchkoli početních operací"). Each task class lists its whole parameter range in `all` and the generator draws
 * from that list, so CombinatoricsTest counts every instance the app can show by brute force.
 *
 * Shapes as the sources draw them. Types from the rozstřel and the semester MARAST quiz "Kombinatorika" (the rozstřel
 * reuses its questions word for word), regular terms only; the retake of 1. 2. 2022 (points among four students) is
 * left out:
 *  - dml-kom-vyber: 13 subjects in three groups, choose 4 with at most 1 hard and exactly 3 for many credits (rozstřel
 *    11. 1. 2023 #3 and 29. 1. 2026 #7, 140); a council of 3 carnivores and 5 herbivores, 4 seats, carnivores not in
 *    the majority (quiz Q11, 65); two animals of different kinds from 3 dogs, 4 cats, 2 guinea pigs (quiz Q8, 26).
 *  - dml-kom-zvierata: 4 animals from 6 dogs, 5 cats, 4 guinea pigs, the same kind alike (rozstřel 29. 1. 2026 #2,
 *    15); 8 balls from 4 of each of 4 colours, each colour at least once (quiz Q9, 31).
 *  - dml-kom-retazce: 4-letter strings over A, B, C, D with exactly one A and one B (rozstřel 11. 1. 2022 Q2, 48);
 *    a yes/no questionnaire of 10 questions, 6 of them yes (quiz Q7, 210); binary strings of length 1 to 10 with as
 *    many 0s as 1s (quiz Q12 and 15. 1. 2023 #3, 350); at least two 1s (quiz Q14); m zeros, no two adjacent (Q15).
 *  - dml-kom-poradie: two staircases between each two of 5 floors (rozstřel 4. 1. 2022 Q4, 32); gold, silver and
 *    bronze among n competitors (quiz Q13); two mixed couples from 5 men and 3 women (quiz Q6, 60).
 *  - dml-kom-cifry: five-digit numbers of the digits 1 to 5, the chance of at least one 5 (quiz Q4, 0.672 = 2101/3125;
 *    the quiz wants it rounded to three places, the app asks the exact fraction).
 * Exercises (labelled so: no exam asked them since the oral part replaced the written one in 2023/24):
 *  - dml-kom-rovnica: x1 + … + xm = n over N0 with lower bounds (Příklad 8.5; lecture 9. 12., 23 balls).
 *  - dml-kom-slovo: permutations with repetition of a word or a row of beads (Příklad 8.7, Tvrzení 8.4; the lecture's
 *    13 cakes; BREKEKE of the sample exam 2021/22).
 *  - dml-kom-doplnok: fewer than k ones, two adjacent ones through the complement (Příklad 8.8, lecture 9. 12.), and
 *    numbers up to N divisible by a or b through Věta 8.3 for two sets (Cvičení 8.22).
 */
val DmlCombinatorics = Topic(
    id = "dml-kom",
    generators = mapOf(
        "dml-kom-vyber" to ::komVyberExercise,
        "dml-kom-zvierata" to ::komZvierataExercise,
        "dml-kom-retazce" to ::komRetazceExercise,
        "dml-kom-poradie" to ::komPoradieExercise,
        "dml-kom-cifry" to ::komCifryExercise,
        "dml-kom-rovnica" to ::komRovnicaExercise,
        "dml-kom-slovo" to ::komSlovoExercise,
        "dml-kom-doplnok" to ::komDoplnokExercise,
    ),
    templates = listOf(
        TemplateInfo("dml-kom-vyber", "Výber zo skupín s podmienkou", "Predmety, rada, dve zvieratá; rozstřel 2023 a 2026, kvíz zo semestra"),
        TemplateInfo("dml-kom-zvierata", "Výber, kde sú kusy jedného druhu rovnaké", "Zvieratá, guličky; rozstřel 29. 1. 2026, kvíz zo semestra"),
        TemplateInfo("dml-kom-retazce", "Koľko je reťazcov", "Písmená A a B, dotazník, vyvážené a nesusedné; rozstřel 11. 1. 2022, kvíz zo semestra"),
        TemplateInfo("dml-kom-poradie", "Záleží na poradí", "Schody, medaily, zmiešané páry; rozstřel 4. 1. 2022, kvíz zo semestra"),
        TemplateInfo("dml-kom-cifry", "Pravdepodobnosť: cifra aspoň raz", "Klasická pravdepodobnosť a doplnok; kvíz zo semestra"),
        TemplateInfo("dml-kom-rovnica", m("Riešenia §x_1+\\dots+x_m=n§"), "Cvičenie: dolné hranice ako v Příklade 8.5"),
        TemplateInfo("dml-kom-slovo", "Preusporiadanie písmen", "Cvičenie: permutácie s opakovaním, Tvrzení 8.4"),
        TemplateInfo("dml-kom-doplnok", "Doplnok a dve množiny", "Cvičenie: Příklad 8.8, Věta 8.3 pre dve množiny"),
    ),
)

private fun mm(s: String) = m(s)

/* ---- counting ------------------------------------------------------------------------------------------------------ */

/** n choose k; 0 outside 0 ≤ k ≤ n. */
internal fun komBinom(n: Int, k: Int): Long {
    if (n < 0 || k < 0 || k > n) return 0
    var r = 1L
    for (i in 0 until k) r = r * (n - i) / (i + 1)
    return r
}

internal fun komPow(b: Int, e: Int): Long { var r = 1L; repeat(e) { r *= b }; return r }
internal fun komFact(n: Int): Long = (1..n).fold(1L) { a, i -> a * i }

private fun bt(n: Int, k: Int) = "\\binom{$n}{$k}"

/** A Slovak count with its noun: 1 pes, 2 psy, 5 psov. */
private fun sk(n: Int, one: String, few: String, many: String) = "§$n§ " + when (n) { 1 -> one; 2, 3, 4 -> few; else -> many }

/**
 * One typed count; [known] wrong values with what they miss, [fallback] for any other. A value two mistakes give alike
 * names both (fewer than four 1s of eight: 163 is "at most four" as well as "at least four").
 */
private fun count(answer: Long, shown: String, known: List<Pair<Long, String>>, fallback: String) =
    Answer.Numbers(listOf("\\#"), null, listOf(Frac.of(answer)), mm(shown), diagnose = { g ->
        val v = g.firstOrNull()?.takeIf { it.isInt }?.num
        val why = known.filter { it.first == v && it.first != answer }.map { it.second }.distinct()
        mm(when (why.size) { 0 -> fallback; 1 -> why[0]; else -> "K tomuto číslu vedú dve chyby. " + why.joinToString(" Alebo: ") })
    })

/* ---- 1. A choice from groups under a condition ----------------------------------------------------------------------- */

val KomVyberPostup = postup(
    "Rozdeľ na prípady" to "Podľa podmienky rozdeľ výbery na prípady, ktoré sa neprekrývajú (napr. podľa počtu ťažkých predmetov).",
    "Spočítaj každý prípad" to "Z každej skupiny vyber zvlášť kombinačným číslom a počty vynásob (násobiaci princíp).",
    "Sčítaj prípady" to "Prípady sa neprekrývajú, ich počty sa sčítajú (sčítací princíp).",
)

sealed interface KomVyber { val answer: Long }

/**
 * [a] light subjects for few credits, [b] light for many, [c] hard for many (hard ones are all for many credits);
 * choose [k] different subjects, at most [h] hard and exactly [j] for many credits. Rozstřel: 5, 4, 4; 4, 1, 3.
 */
data class KomPredmety(val a: Int, val b: Int, val c: Int, val k: Int, val j: Int, val h: Int) : KomVyber {
    /** Cases by the number t of hard subjects: t and its count. */
    val cases: List<Pair<Int, Long>> = (0..minOf(h, c, j)).map { t -> t to komBinom(c, t) * komBinom(b, j - t) * komBinom(a, k - j) }.filter { it.second > 0 }
    override val answer = cases.sumOf { it.second }
    companion object {
        val all: List<KomPredmety> = buildList {
            // as the rozstřel: at most one or two hard ones, so the cases by the number of hard ones are at least two
            for (a in 3..6) for (b in 3..5) for (c in 3..5) for (k in 3..5) for (j in 2 until k) for (h in 1..2)
                if (h < j && k - j <= a) KomPredmety(a, b, c, k, j, h).let { if (it.cases.size >= 2) add(it) }
        }
    }
}

/** A council of [p] carnivores and [q] herbivores; [k] seats; the carnivores may not outnumber the herbivores. Quiz: 3, 5, 4. */
data class KomRada(val p: Int, val q: Int, val k: Int) : KomVyber {
    val cases: List<Pair<Int, Long>> = (0..k / 2).map { t -> t to komBinom(p, t) * komBinom(q, k - t) }.filter { it.second > 0 }
    override val answer = cases.sumOf { it.second }
    companion object { val all = buildList { for (p in 2..4) for (q in 4..6) for (k in 3..5) add(KomRada(p, q, k)) } }
}

/** Animals all different, [counts] of each kind (dogs, cats, guinea pigs, hamsters); two of different kinds. Quiz: 3, 4, 2. */
data class KomDvojica(val counts: List<Int>) : KomVyber {
    val pairs: List<Triple<Int, Int, Long>> = counts.indices.flatMap { i -> (i + 1 until counts.size).map { j -> Triple(i, j, counts[i].toLong() * counts[j]) } }
    override val answer = pairs.sumOf { it.third }
    companion object {
        val all: List<KomDvojica> = buildList {
            for (x in 2..5) for (y in 2..5) for (z in 2..5) { add(KomDvojica(listOf(x, y, z))); for (w in 2..5) add(KomDvojica(listOf(x, y, z, w))) }
        }
    }
}

private val KindsPl = listOf(listOf("pes", "psy", "psov"), listOf("mačka", "mačky", "mačiek"), listOf("morča", "morčatá", "morčiat"), listOf("škrečok", "škrečky", "škrečkov"))
private fun kinds(counts: List<Int>) = counts.mapIndexed { i, n -> sk(n, KindsPl[i][0], KindsPl[i][1], KindsPl[i][2]) }.let { it.dropLast(1).joinToString(", ") + " a " + it.last() }

fun komVyberTask(rnd: Random): KomVyber = when (rnd.nextInt(3)) {
    0 -> KomPredmety.all.random(rnd)
    1 -> KomRada.all.random(rnd)
    else -> KomDvojica.all.random(rnd)
}

fun komVyberExercise(rnd: Random): Exercise = komVyberExercise(komVyberTask(rnd))

fun komVyberExercise(t: KomVyber): Exercise {
    val (split, each, sum) = KomVyberPostup
    return when (t) {
        is KomPredmety -> {
            val hard = if (t.h == 1) "najviac jeden ťažký" else "najviac dva ťažké"
            val total = komBinom(t.b + t.c, t.j) * komBinom(t.a, t.k - t.j)
            Exercise(
                "dml-kom-vyber", "Výber predmetov", "Rozstřel 11. 1. 2023 a 29. 1. 2026",
                mm("Na výber je §${t.a + t.b + t.c}§ rôznych predmetov: ľahké za málo kreditov §${t.a}§, ľahké za veľa kreditov §${t.b}§, ťažké za veľa kreditov §${t.c}§. " +
                    "Zapíšem si ${sk(t.k, "predmet", "rôzne predmety", "rôznych predmetov")}, z toho $hard a práve §${t.j}§ za veľa kreditov."),
                parts = listOf { _ ->
                    Part(mm("Koľko je takých výberov predmetov (na poradí nezáleží)?"), count(t.answer, "§${t.answer}§", listOf(
                        total to "Chýba podmienka na ťažké predmety. Toľko je výberov s práve §${t.j}§ za veľa kreditov bez ohľadu na to, koľko z nich je ťažkých.",
                        (t.cases.lastOrNull()?.second ?: -1L) to "Toto je len jeden prípad. „Najviac“ zahŕňa aj menej ťažkých predmetov, sčítaj všetky prípady.",
                        (t.cases.sumOf { komBinom(t.c, it.first) * komBinom(t.b, t.j - it.first) }) to "Chýbajú predmety za málo kreditov. Zvyšných §${t.k - t.j}§ vyber z §${t.a}§ a vynásob.",
                    ), "Rozdeľ výbery podľa počtu ťažkých predmetov; v každom prípade vyber zvlášť ťažké, ľahké za veľa a ľahké za málo kreditov."))
                },
                postup = KomVyberPostup,
                solution = {
                    KomVyberPostup.solve {
                        split(mm("Ťažké predmety sú medzi tými za veľa kreditov; rozdelím výbery podľa počtu ťažkých §t\\in\\{${t.cases.joinToString(",") { "${it.first}" }}\\}§."))
                        for ((h, n) in t.cases) each(mm("Pri §t=$h§ vyberiem zvlášť ťažké, ľahké za veľa kreditov (do §${t.j}§) a ľahké za málo kreditov (do §${t.k}§)."),
                            "${bt(t.c, h)}\\cdot${bt(t.b, t.j - h)}\\cdot${bt(t.a, t.k - t.j)}=$n")
                        sum(mm("Prípady sa neprekrývajú, preto ich sčítam."), t.cases.joinToString("+") { "${it.second}" } + "=${t.answer}")
                    }
                },
                hint = mm("Rozdeľ podľa počtu ťažkých predmetov. Ťažké sú vždy za veľa kreditov, takže zvyšok z §${t.j}§ za veľa kreditov sú ľahké."),
            )
        }
        is KomRada -> {
            val all = komBinom(t.p + t.q, t.k)
            Exercise(
                "dml-kom-vyber", "Zloženie rady", "Kvíz Kombinatorika (MARAST), otázka o rade",
                mm("Zastupiteľstvo má §${t.p + t.q}§ rôznych členov: mäsožravcov §${t.p}§ a bylinožravcov §${t.q}§. Do rady sa z nich vyberá §${t.k}§; poradie ani úlohy sa nerozlišujú."),
                parts = listOf { _ ->
                    Part(mm("Koľko je zložení rady, v ktorých nie je viac mäsožravcov než bylinožravcov?"), count(t.answer, "§${t.answer}§", listOf(
                        all to "Toto sú všetky zloženia rady. Vynechaj tie, v ktorých majú mäsožravci prevahu.",
                        (t.cases.filter { 2 * it.first < t.k }.sumOf { it.second }) to "Chýba prípad rovnakého počtu. Rovnaký počet mäsožravcov a bylinožravcov prevahu nedáva.",
                        (all - t.answer) to "Toto sú zloženia, v ktorých mäsožravci prevahu majú. Treba ostatné.",
                    ), "Rozdeľ podľa počtu mäsožravcov §t\\leq ${t.k / 2}§ a v každom prípade vyber zvlášť mäsožravcov a bylinožravcov."))
                },
                postup = KomVyberPostup,
                solution = {
                    KomVyberPostup.solve {
                        split(mm("Mäsožravcov §t§ smie byť najviac toľko ako bylinožravcov §${t.k}-t§, teda §t\\leq ${t.k / 2}§."))
                        for ((h, n) in t.cases) each(mm("Pri §t=$h§ vyberiem zvlášť mäsožravcov a bylinožravcov (do §${t.k}§)."), "${bt(t.p, h)}\\cdot${bt(t.q, t.k - h)}=$n")
                        sum(mm("Prípady sa neprekrývajú, preto ich sčítam."), t.cases.joinToString("+") { "${it.second}" } + "=${t.answer}")
                    }
                },
                hint = mm("Rozdeľ podľa počtu mäsožravcov v rade; rovnaký počet ako bylinožravcov je dovolený."),
            )
        }
        is KomDvojica -> {
            val n = t.counts.sum()
            Exercise(
                "dml-kom-vyber", "Dve zvieratá rôzneho druhu", "Kvíz Kombinatorika (MARAST), otázka o zvieratách",
                mm("Obchod má ${kinds(t.counts)}; každé zviera je iné."),
                parts = listOf { _ ->
                    Part(mm("Koľkými spôsobmi možno vybrať dve zvieratá rôzneho druhu (na poradí nezáleží)?"), count(t.answer, "§${t.answer}§", listOf(
                        komBinom(n, 2) to "Toto sú všetky dvojice, aj rovnakého druhu. Odpočítaj dvojice z jedného druhu.",
                        2 * t.answer to "Každú dvojicu rátaš dvakrát. Na poradí nezáleží, dvojica je množina.",
                        t.counts.fold(1L) { a, x -> a * x } to "Toto je výber po jednom z každého druhu. Vyberajú sa len dve zvieratá.",
                    ), "Rozdeľ podľa toho, z ktorých dvoch druhov zvieratá sú, a v každom prípade vynásob počty."))
                },
                postup = KomVyberPostup,
                solution = {
                    KomVyberPostup.solve {
                        split(mm("Dvojicu určuje, z ktorých dvoch druhov je; takých dvojíc druhov je §${bt(t.counts.size, 2)}=${t.pairs.size}§."))
                        each(mm("Z každého z dvoch druhov vyberiem jedno zviera."), t.pairs.map { (i, j, c) -> Formula("${t.counts[i]}\\cdot${t.counts[j]}=$c", "${KindsPl[i][0]} a ${KindsPl[j][0]}") })
                        sum(mm("Prípady sa neprekrývajú, preto ich sčítam."), t.pairs.joinToString("+") { "${it.third}" } + "=${t.answer}")
                    }
                },
                hint = mm("Rozdeľ podľa dvojice druhov a v každom prípade vynásob počty zvierat."),
            )
        }
    }
}

/* ---- 2. A choice where pieces of one kind are alike ------------------------------------------------------------------ */

val KomZvierataPostup = postup(
    "Premeň na rovnicu" to "Počet kusov druhu §i§ je §x_i§; výber je riešenie §x_1+\\dots+x_m=k§ v §\\mathbb{N}_0§.",
    "Hranice" to "Povinné kusy (aspoň jeden) odober vopred; zásoba, ktorá sa dá prekročiť, sa odčíta doplnkom.",
    "Guličky a priečky" to "§r§ guličiek a §m-1§ priečok v rade: §\\binom{r+m-1}{m-1}§ (Tvrzení 8.3).",
)

sealed interface KomOpak { val answer: Long }

/** [stocks] of each kind (all ≥ [k], so they never bind), animals of one kind alike, choose [k]. Rozstřel: 6, 5, 4; 4. */
data class KomZvierata(val stocks: List<Int>, val k: Int) : KomOpak {
    val m get() = stocks.size
    override val answer = komBinom(k + m - 1, m - 1)
    companion object {
        val all: List<KomZvierata> = buildList {
            for (m in 3..4) for (k in 3..6) {
                val opts = (k..k + 2).toList()
                fun rec(acc: List<Int>) { if (acc.size == m) add(KomZvierata(acc, k)) else for (s in opts) rec(acc + s) }
                rec(emptyList())
            }
        }
    }
}

/** [c] colours, [s] balls of each, alike within a colour; choose [k], every colour at least once (k ≤ 2s + c − 1: at most one colour can run out). Quiz: 4, 4, 8. */
data class KomGulicky(val c: Int, val s: Int, val k: Int) : KomOpak {
    val free = komBinom(k - 1, c - 1)
    val over = komBinom(k - s - 1, c - 1)
    override val answer = free - c * over
    companion object {
        val all = buildList { for (c in 3..4) for (s in 3..5) for (k in c + 1..minOf(c * s, 2 * s + c - 1)) KomGulicky(c, s, k).let { if (it.over > 0) add(it) } }
    }
}

private val Colours = listOf("červené", "modré", "zelené", "biele")

fun komOpakTask(rnd: Random): KomOpak = if (rnd.nextBoolean()) KomZvierata.all.random(rnd) else KomGulicky.all.random(rnd)

fun komZvierataExercise(rnd: Random): Exercise = komZvierataExercise(komOpakTask(rnd))

fun komZvierataExercise(t: KomOpak): Exercise {
    val (eq, bounds, stars) = KomZvierataPostup
    return when (t) {
        is KomZvierata -> Exercise(
            "dml-kom-zvierata", "Zvieratá rovnakého druhu", "Rozstřel 29. 1. 2026",
            mm("Obchod má ${kinds(t.stocks)}; zvieratá jedného druhu považujeme za rovnaké."),
            parts = listOf { _ ->
                Part(mm("Koľkými rôznymi spôsobmi možno z tejto ponuky vybrať ${sk(t.k, "zviera", "zvieratá", "zvierat")}?"), count(t.answer, "§${t.answer}§", listOf(
                    komBinom(t.stocks.sum(), t.k) to "Takto by bolo každé zviera iné. Zvieratá jedného druhu sú rovnaké, rozhoduje len počet z každého druhu.",
                    komBinom(t.k + t.m - 1, t.k - 1) to "Priečok je o jednu menej než druhov. Pre §${t.m}§ druhy je ich §${t.m - 1}§, nie §${t.k - 1}§.",
                    komBinom(t.k + t.m, t.m) to "Priečok je o jednu menej než druhov. Rad má §${t.k}+${t.m - 1}§ miest, nie §${t.k}+${t.m}§.",
                    komPow(t.m, t.k) to "Toto rozlišuje poradie výberu. Výber je len počet kusov z každého druhu.",
                ), "Výber je riešenie §${(1..t.m).joinToString("+") { "x_$it" }}=${t.k}§ v §\\mathbb{N}_0§; zásoby sú aspoň §${t.k}§, nič neobmedzia."))
            },
            postup = KomZvierataPostup,
            solution = {
                KomZvierataPostup.solve {
                    eq(mm("Výber určujú počty kusov z každého druhu, teda riešenie rovnice v §\\mathbb{N}_0§."), "${(1..t.m).joinToString("+") { "x_$it" }}=${t.k}")
                    bounds(mm("Každý druh má aspoň ${sk(t.k, "kus", "kusy", "kusov")}, takže zásoby žiadny výber neobmedzia."))
                    stars(mm("Kusy sú guličky, medzi druhy dám ${sk(t.m - 1, "priečku", "priečky", "priečok")}; vyberiem miesta priečok v rade."), "${bt(t.k + t.m - 1, t.m - 1)}=${t.answer}")
                }
            },
            hint = mm("Rozhoduje len počet zvierat z každého druhu: hľadaj riešenia §${(1..t.m).joinToString("+") { "x_$it" }}=${t.k}§ v §\\mathbb{N}_0§."),
        )
        is KomGulicky -> {
            val cols = Colours.take(t.c)
            Exercise(
                "dml-kom-zvierata", "Guličky každej farby", "Kvíz Kombinatorika (MARAST), otázka o guličkách",
                mm("V krabici sú guličky ${if (t.c == 3) "troch" else "štyroch"} farieb, od každej §${t.s}§: " + cols.joinToString(", ").let { s -> s.substringBeforeLast(", ") + " a " + s.substringAfterLast(", ") } + ". Guličky jednej farby sú rovnaké."),
                parts = listOf { _ ->
                    Part(mm("Koľkými spôsobmi možno vybrať ${sk(t.k, "guličku", "guličky", "guličiek")} (bez poradia) tak, aby bola od každej farby aspoň jedna?"), count(t.answer, "§${t.answer}§", listOf(
                        t.free to "Chýba horná hranica: každej farby je len ${sk(t.s, "gulička", "guličky", "guličiek")}. Odpočítaj výbery, kde má jedna farba viac.",
                        komBinom(t.k + t.c - 1, t.c - 1) to "Chýba podmienka „aspoň jedna od každej farby“. Najprv daj do výberu od každej farby jednu.",
                        (t.free - t.over) to "Prekročiť zásobu môže ktorákoľvek z §${t.c}§ farieb. Odpočítaj §${t.c}§-krát.",
                    ), "Najprv daj od každej farby jednu guličku, zvyšok rozdeľ hviezdičkami a priečkami a odčítaj výbery, kde jedna farba prekročí §${t.s}§."))
                },
                postup = KomZvierataPostup,
                solution = {
                    KomZvierataPostup.solve {
                        eq(mm("Výber určujú počty §x_i§ guličiek každej farby."), "${(1..t.c).joinToString("+") { "x_$it" }}=${t.k},\\quad 1\\leq x_i\\leq ${t.s}")
                        bounds(mm("Od každej farby dám jednu vopred a zvyšných §${t.k - t.c}§ rozdeľujem voľne. Zásobu prekročí najviac jedna, lebo dve by potrebovali aspoň §${2 * (t.s + 1) + t.c - 2}§ guličiek."),
                            "${bt(t.k - 1, t.c - 1)}=${t.free}")
                        stars(mm("Farba nad zásobou dostane vopred §${t.s + 1}§, ostatné po jednej, zvyšok §${t.k - t.s - t.c}§ ide voľne."),
                            "${bt(t.k - 1, t.c - 1)}-${t.c}\\cdot${bt(t.k - t.s - 1, t.c - 1)}=${t.free}-${t.c * t.over}=${t.answer}")
                    }
                },
                hint = mm("Od každej farby daj jednu vopred. Potom odčítaj výbery, v ktorých má niektorá farba viac než ${sk(t.s, "guličku", "guličky", "guličiek")}."),
            )
        }
    }
}

/* ---- 3. Strings --------------------------------------------------------------------------------------------------------- */

val KomRetazcePostup = postup(
    "Čo sa vyberá" to "Reťazec dĺžky §n§ je usporiadaná §n§-tica znakov; urči, ktoré pozície alebo znaky podmienka určuje.",
    "Pozície" to "Pozície daných znakov sú podmnožina pozícií: §\\binom{n}{k}§ (Tvrzení 8.2); voľné pozície §q^r§ (Tvrzení 8.1).",
    "Spoj prípady" to "Nezávislé voľby vynásob, disjunktné prípady sčítaj, pri „aspoň“ často odčítaj doplnok.",
)

sealed interface KomRetazec { val answer: Long }

/** Strings of length [n] over the first [a] letters A, B, C, …, exactly one A and one B. Rozstřel: 4, 4 → 48. */
data class KomAB(val n: Int, val a: Int) : KomRetazec {
    override val answer = n.toLong() * (n - 1) * komPow(a - 2, n - 2)
    companion object { val all = buildList { for (n in 3..6) for (a in 3..5) add(KomAB(n, a)) } }
}

/** A yes/no questionnaire of [n] questions, [k] of them "yes" (which ones unknown): fillings to be sure of one all right. Quiz: 10, 6 → 210. */
data class KomDotaznik(val n: Int, val k: Int) : KomRetazec {
    override val answer = komBinom(n, k)
    companion object { val all = buildList { for (n in 6..12) for (k in 2..n - 2) add(KomDotaznik(n, k)) } }
}

/** Binary strings of length 1 to [nMax], as many 0s as 1s. Quiz and 15. 1. 2023: 10 → 350. */
data class KomVyvazene(val nMax: Int) : KomRetazec {
    val terms = (1..nMax / 2).map { j -> j to komBinom(2 * j, j) }
    override val answer = terms.sumOf { it.second }
    companion object { val all = (4..12).map { KomVyvazene(it) } }
}

/** Binary strings of length [n] with at least two 1s. Quiz: n symbolic, 2^n − 1 − n. */
data class KomAspon2(val n: Int) : KomRetazec {
    override val answer = komPow(2, n) - 1 - n
    companion object { val all = (4..12).map { KomAspon2(it) } }
}

/** Binary strings of length [n] with exactly [z] zeros, no two of them adjacent. Quiz: C(n − m + 1, m). */
data class KomNesusedne(val n: Int, val z: Int) : KomRetazec {
    override val answer = komBinom(n - z + 1, z)
    companion object { val all = buildList { for (n in 5..12) for (z in 2..n / 2) add(KomNesusedne(n, z)) } }
}

fun komRetazecTask(rnd: Random): KomRetazec = when (rnd.nextInt(5)) {
    0 -> KomAB.all.random(rnd)
    1 -> KomDotaznik.all.random(rnd)
    2 -> KomVyvazene.all.random(rnd)
    3 -> KomAspon2.all.random(rnd)
    else -> KomNesusedne.all.random(rnd)
}

fun komRetazceExercise(rnd: Random): Exercise = komRetazceExercise(komRetazecTask(rnd))

private val Letters = listOf("A", "B", "C", "D", "E")

fun komRetazceExercise(t: KomRetazec): Exercise {
    val (what, pos, join) = KomRetazcePostup
    fun ex(label: String, src: String, prompt: String, q: String, known: List<Pair<Long, String>>, fallback: String, hint: String, sol: SolutionScope.() -> Unit) = Exercise(
        "dml-kom-retazce", label, src, mm(prompt),
        parts = listOf { _ -> Part(mm(q), count(t.answer, "§${t.answer}§", known, fallback)) },
        postup = KomRetazcePostup, solution = { KomRetazcePostup.solve(sol) }, hint = mm(hint),
    )
    return when (t) {
        is KomAB -> {
            val abc = Letters.take(t.a).joinToString(", ")
            val rest = Letters.drop(2).take(t.a - 2)
            ex("Reťazce s jedným A a jedným B", "Rozstřel 11. 1. 2022",
                "Reťazce dĺžky §${t.n}§ tvoríme z písmen §$abc§ (písmená sa smú opakovať).",
                "Koľko je reťazcov, v ktorých je práve jedno §A§ a práve jedno §B§?", listOf(
                    komBinom(t.n, 2) * komPow(t.a - 2, t.n - 2) to "Pozície §A§ a §B§ sú usporiadaná dvojica. Záleží na tom, kde je §A§ a kde §B§.",
                    t.n.toLong() * (t.n - 1) to "Chýbajú ostatné pozície. Na každú z §${t.n - 2}§ zvyšných ide jedno z §${t.a - 2}§ písmen.",
                    t.n.toLong() * (t.n - 1) * komPow(t.a, t.n - 2) to "Na zvyšné pozície už §A§ ani §B§ nesmie. Ostáva len §${t.a - 2}§ písmen.",
                ), "Vyber pozíciu §A§, potom pozíciu §B§ a zvyšok vyplň ostatnými písmenami.",
                "Pozícia §A§: §${t.n}§ možností, §B§: §${t.n - 1}§, ostatné pozície len z ${if (rest.size == 1) "písmena §${rest[0]}§" else "písmen §${rest.joinToString(",")}§"}.") {
                what(mm("Podmienka určuje pozíciu jedného §A§ a jedného §B§; ${if (t.n == 3) "zvyšná pozícia je" else "zvyšné pozície sú"} z ${if (rest.size == 1) "písmena §${rest[0]}§" else "písmen §${rest.joinToString(",")}§"}."))
                pos(mm("Pozície §A§ a §B§ sú usporiadaná dvojica rôznych pozícií; zvyšné pozície vyplním s opakovaním."), listOfNotNull(Formula("${t.n}\\cdot ${t.n - 1}"), if (t.a == 3) null else Formula(if (t.n == 3) "${t.a - 2}" else "${t.a - 2}^{${t.n - 2}}=${komPow(t.a - 2, t.n - 2)}")))
                join(mm("Voľby sú nezávislé, vynásobím ich."), "${t.n}\\cdot ${t.n - 1}\\cdot ${komPow(t.a - 2, t.n - 2)}=${t.answer}")
            }
        }
        is KomDotaznik -> ex("Dotazník áno a nie", "Kvíz Kombinatorika (MARAST), otázka o dotazníku",
            "V dotazníku je §${t.n}§ otázok s odpoveďou áno alebo nie. Na práve §${t.k}§ z nich je správne áno, na ostatné nie, ale nevieme, na ktoré.",
            "Koľkokrát treba dotazník vyplniť (zakaždým inak), aby aspoň jedno vyplnenie bolo isto celé správne?", listOf(
                komPow(2, t.n) to "Toto sú všetky vyplnenia. Stačia tie, v ktorých je práve §${t.k}§-krát áno.",
                komBinom(t.n, t.k) * komFact(t.k) to "Na poradí áno odpovedí nezáleží. Vyplnenie určuje len množina otázok s áno.",
            ), "Vyplnenie s práve §${t.k}§ odpoveďami áno určuje množina tých otázok.",
            "Vyplnenie určuje, na ktoré §${t.k}§ otázky odpovieš áno.") {
            what(mm("Správne vyplnenie má áno práve na §${t.k}§ otázkach; isto ho trafím, len keď skúsim všetky také."))
            pos(mm("Vyplnenie s §${t.k}§ áno určuje §${t.k}§-prvková podmnožina §${t.n}§ otázok."), "${bt(t.n, t.k)}=${t.answer}")
            join(mm("Toľko vyplnení treba: každé iné môže byť to správne."), "${t.answer}")
        }
        is KomVyvazene -> ex("Rovnako núl ako jednotiek", "Kvíz Kombinatorika (MARAST), rozstřel 15. 1. 2023",
            "Uvažujme binárne reťazce dĺžky aspoň §1§ a najviac §${t.nMax}§.",
            "Koľko z nich obsahuje rovnaký počet núl ako jednotiek?", listOf(
                komBinom(2 * (t.nMax / 2), t.nMax / 2) to "Toto je len najdlhšia párna dĺžka. Sčítaj všetky párne dĺžky od §2§.",
                (t.answer + 1) to "Prázdny reťazec sa neráta, dĺžka je aspoň §1§.",
            ), "Rovnaký počet núl a jednotiek má len reťazec párnej dĺžky §2j§; spočítaj každú dĺžku zvlášť.",
            "Reťazec s rovnakým počtom núl a jednotiek má párnu dĺžku §2j§ a práve §j§ jednotiek.") {
            what(mm("Rovnaký počet núl a jednotiek má len reťazec párnej dĺžky §2j§, s §j§ jednotkami, pre §1\\leq j\\leq ${t.nMax / 2}§."))
            pos(mm("Pri dĺžke §2j§ vyberiem pozície §j§ jednotiek."), t.terms.map { (j, c) -> Formula("${bt(2 * j, j)}=$c") })
            join(mm("Rôzne dĺžky sa neprekrývajú, preto ich sčítam."), t.terms.joinToString("+") { "${it.second}" } + "=${t.answer}")
        }
        is KomAspon2 -> ex("Aspoň dve jednotky", "Kvíz Kombinatorika (MARAST), otázka o dvoch jednotkách",
            "Uvažujme binárne reťazce §w\\in\\{0,1\\}^{${t.n}}§ (dĺžky §${t.n}§).",
            "Koľko z nich obsahuje aspoň dve jednotky?", listOf(
                komPow(2, t.n) - 1 to "Odpočítal si len reťazec bez jednotiek. Aj reťazce s jednou jednotkou majú menej než dve.",
                komPow(2, t.n) - t.n to "Odpočítal si len reťazce s jednou jednotkou. Aj reťazec bez jednotiek má menej než dve.",
                komBinom(t.n, 2) to "Toto sú reťazce s práve dvoma jednotkami. „Aspoň“ zahŕňa aj viac.",
            ), "Odčítaj od všetkých reťazce s nula a s jednou jednotkou.",
            "Doplnok: reťazce s menej než dvoma jednotkami.") {
            what(mm("Všetkých reťazcov je §2^{${t.n}}§; menej než dve jednotky má reťazec s nula alebo s jednou jednotkou."))
            pos(mm("Bez jednotiek je jediný, s jednou jednotkou §${t.n}§ (pozícia jednotky)."), "${bt(t.n, 0)}+${bt(t.n, 1)}=${1 + t.n}")
            join(mm("Odčítam doplnok od všetkých."), "2^{${t.n}}-1-${t.n}=${t.answer}")
        }
        is KomNesusedne -> ex("Nuly, žiadne dve vedľa seba", "Kvíz Kombinatorika (MARAST), otázka o nesusedných nulách",
            "Uvažujme binárne reťazce §w\\in\\{0,1\\}^{${t.n}}§ (dĺžky §${t.n}§).",
            "Koľko z nich obsahuje práve ${sk(t.z, "nulu", "nuly", "núl")}, z ktorých žiadne dve nie sú vedľa seba?", listOf(
                komBinom(t.n, t.z) to "Toto sú všetky reťazce so §${t.z}§ nulami. Niektoré nuly v nich stoja vedľa seba.",
                komBinom(t.n - t.z, t.z) to "Rátaj aj oba okraje. Medzier spolu s okrajmi je o jednu viac než jednotiek.",
            ), "Napíš §${t.n - t.z}§ jednotiek; nuly idú do medzier medzi nimi a na okraje, do každej najviac jedna.",
            "Najprv jednotky, nuly do medzier medzi nimi.") {
            what(mm("Jednotiek je §${t.n - t.z}§; nuly nesmú byť vedľa seba, takže každá ide do inej medzery medzi jednotkami alebo na okraj."))
            pos(mm("Medzier vrátane okrajov je §${t.n - t.z + 1}§; vyberiem tie, do ktorých pôjde nula."), "${bt(t.n - t.z + 1, t.z)}=${t.answer}")
            join(mm("Každý výber medzier dáva iný reťazec a každý vhodný reťazec tak vznikne."), "${t.answer}")
        }
    }
}

/* ---- 4. Order matters: staircases, medals, couples ------------------------------------------------------------------ */

val KomPoradiePostup = postup(
    "Záleží na poradí?" to "Ak sa výsledky líšia poradím alebo priradením (poschodie, medaila), počítaš usporiadané §k§-tice; inak podmnožiny.",
    "Opakovanie?" to "Ak sa voľba smie opakovať, každá pozícia má všetky možnosti, §n^k§; inak §\\frac{n!}{(n-k)!}§ (Tvrzení 8.1).",
    "Vynásob" to "Nezávislé voľby vynásob (násobiaci princíp).",
)

sealed interface KomPoradie { val answer: Long }

/** From the ground floor (0) to floor [f], [s] staircases between each two neighbouring floors. Rozstřel: 5, 2 → 32. */
data class KomSchody(val f: Int, val s: Int) : KomPoradie {
    override val answer = komPow(s, f)
    companion object { val all = buildList { for (f in 3..8) for (s in 2..3) add(KomSchody(f, s)) } }
}

/** Gold, silver and bronze among [n] competitors, each at most one. Quiz: n!/(n − 3)!. */
data class KomMedaily(val n: Int) : KomPoradie {
    override val answer = n.toLong() * (n - 1) * (n - 2)
    companion object { val all = (4..12).map { KomMedaily(it) } }
}

/** [p] mixed couples (a man and a woman) from [a] men and [b] women, nobody in two couples, the couples unordered. Quiz: 5, 3, 2 → 60. */
data class KomPary(val a: Int, val b: Int, val p: Int) : KomPoradie {
    override val answer = komBinom(a, p) * komBinom(b, p) * komFact(p)
    companion object { val all = buildList { for (a in 3..6) for (b in 2..5) for (p in 2..minOf(a, b, 3)) add(KomPary(a, b, p)) } }
}

fun komPoradieTask(rnd: Random): KomPoradie = when (rnd.nextInt(3)) {
    0 -> KomSchody.all.random(rnd)
    1 -> KomMedaily.all.random(rnd)
    else -> KomPary.all.random(rnd)
}

fun komPoradieExercise(rnd: Random): Exercise = komPoradieExercise(komPoradieTask(rnd))

fun komPoradieExercise(t: KomPoradie): Exercise {
    val (order, rep, mult) = KomPoradiePostup
    fun ex(label: String, src: String, prompt: String, q: String, known: List<Pair<Long, String>>, fallback: String, hint: String, sol: SolutionScope.() -> Unit) = Exercise(
        "dml-kom-poradie", label, src, mm(prompt),
        parts = listOf { _ -> Part(mm(q), count(t.answer, "§${t.answer}§", known, fallback)) },
        postup = KomPoradiePostup, solution = { KomPoradiePostup.solve(sol) }, hint = mm(hint),
    )
    return when (t) {
        is KomSchody -> ex("Cesta po schodoch", "Rozstřel 4. 1. 2022",
            "Pán Vocásek chodí z prízemia (poschodie §0§) do kancelárie na poschodí §${t.f}§. Medzi každými dvoma susednými poschodiami vedú ${sk(t.s, "schodisko", "schodiská", "schodísk")}.",
            "Koľko rôznych ciest hore môže zvoliť (cesta je výber schodiska na každom úseku)?", listOf(
                komPow(t.f, t.s) to "Základ a exponent sú vymenené. Na každom z §${t.f}§ úsekov sa volí jedno z §${t.s}§ schodísk.",
                t.s.toLong() * t.f to "Voľby sa násobia, nesčítajú. Každý úsek sa kombinuje s každým.",
            ), "Na každom z §${t.f}§ úsekov vyber jedno z §${t.s}§ schodísk a voľby vynásob.",
            "Úsekov je §${t.f}§, na každom sa volí schodisko nezávisle.") {
            order(mm("Cesta je usporiadaná §${t.f}§-tica schodísk, jedno na každý úsek medzi susednými poschodiami."))
            rep(mm("Na každom úseku sa volí jedno z §${t.s}§ schodísk, nezávisle od ostatných."))
            mult(mm("Voľby vynásobím."), "${t.s}^{${t.f}}=${t.answer}")
        }
        is KomMedaily -> ex("Tri medaily", "Kvíz Kombinatorika (MARAST), otázka o medailách",
            "Počet pretekárov je §${t.n}§. Rozdeľujú sa zlatá, strieborná a bronzová medaila, každý pretekár dostane najviac jednu.",
            "Koľkými spôsobmi možno medaily rozdeliť?", listOf(
                komBinom(t.n, 3) to "Medaily sú rôzne, záleží na tom, kto má zlatú. Toto je len výber trojice.",
                komPow(t.n, 3) to "Jeden pretekár nedostane dve medaily. Bez opakovania.",
            ), "Zlatá: §${t.n}§ možností, strieborná už len §${t.n - 1}§, bronzová §${t.n - 2}§.",
            "Na poradí záleží (zlatá, strieborná, bronzová), pretekár sa neopakuje.") {
            order(mm("Rozdelenie je usporiadaná trojica pretekárov (zlatý, strieborný, bronzový)."))
            rep(mm("Pretekár dostane najviac jednu medailu, teda variácie bez opakovania (Tvrzení 8.1)."), "\\frac{${t.n}!}{${t.n - 3}!}")
            mult(mm("Po zlatej ostane o jedného menej, po striebornej o ďalšieho."), "${t.n}\\cdot ${t.n - 1}\\cdot ${t.n - 2}=${t.answer}")
        }
        is KomPary -> ex("Zmiešané páry", "Kvíz Kombinatorika (MARAST), otázka o pároch",
            "Máme ${sk(t.a, "muža", "mužov", "mužov")} a ${sk(t.b, "ženu", "ženy", "žien")}. Vyberáme ${sk(t.p, "zmiešaný pár", "zmiešané páry", "zmiešaných párov")} (pár je muž a žena), nikto nie je v dvoch pároch.",
            "Koľkými spôsobmi ich možno vybrať (na poradí párov nezáleží)?", listOf(
                komBinom(t.a, t.p) * komBinom(t.b, t.p) to "Chýba, kto s kým tvorí pár. Vybraných mužov a ženy treba ešte spárovať, §${t.p}!§ spôsobmi.",
                komBinom(t.a, t.p) * komBinom(t.b, t.p) * komFact(t.p) * komFact(t.p) to "Páry sú množina, na ich poradí nezáleží. Druhé §${t.p}!§ je navyše.",
                komBinom(t.a * t.b, t.p) to "Toto pripúšťa, že niekto je v dvoch pároch. Každý smie byť len v jednom.",
            ), "Vyber §${t.p}§ mužov, §${t.p}§ ženy a potom priraď mužom ženy.",
            "Vyber mužov, vyber ženy, potom ich spáruj.") {
            order(mm("Na poradí párov nezáleží, ale záleží na tom, kto je s kým."))
            rep(mm("Vyberiem §${t.p}§ mužov a §${t.p}§ ženy, potom mužom v pevnom poradí priradím ženy bez opakovania."), "${bt(t.a, t.p)}\\cdot${bt(t.b, t.p)}\\cdot ${t.p}!")
            mult(mm("Každý výber mužov a žien sa dá spárovať rovnako, §${t.p}!§ spôsobmi, preto násobím."), "${komBinom(t.a, t.p)}\\cdot ${komBinom(t.b, t.p)}\\cdot ${komFact(t.p)}=${t.answer}")
        }
    }
}

/* ---- 5. Classical probability: a digit at least once ---------------------------------------------------------------- */

val KomCifryPostup = postup(
    "Priestor" to "§\\Omega§ sú všetky čísla danej dĺžky z povolených cifier, každé rovnako pravdepodobné; §|\\Omega|§ sú variácie s opakovaním.",
    "Doplnok" to "„Aspoň raz“ je doplnok k „ani raz“: čísla bez tej cifry majú o jednu cifru menej na výber.",
    "Pravdepodobnosť" to "§P(A)=\\frac{|A|}{|\\Omega|}=1-P(\\overline{A})§ (Definice 8.2).",
)

/** [len]-digit numbers of the digits 1 to [d]; the chance that a random one has the digit [g] at least once. Quiz: 5, 5, 5 → 2101/3125. */
data class KomCifry(val len: Int, val d: Int, val g: Int) {
    val omega = komPow(d, len)
    val none = komPow(d - 1, len)
    val answer: Frac = Frac.of(omega - none, omega)
    companion object { val all = buildList { for (len in 3..5) for (d in 3..6) for (g in 1..d) add(KomCifry(len, d, g)) } }
}

fun komCifryExercise(rnd: Random): Exercise = komCifryExercise(KomCifry.all.random(rnd))

fun komCifryExercise(t: KomCifry): Exercise {
    val (space, compl, prob) = KomCifryPostup
    val wrongNone = Frac.of(t.none, t.omega)
    val wrongOne = Frac.of(t.len.toLong() * komPow(t.d - 1, t.len - 1), t.omega)
    val wrongSimple = Frac.of(t.len.toLong(), t.d.toLong())
    return Exercise(
        "dml-kom-cifry", "Cifra aspoň raz", "Kvíz Kombinatorika (MARAST), otázka o cifre",
        mm("Uvažujme všetky §${t.len}§-ciferné čísla, ktoré obsahujú len cifry z množiny §\\{1,\\dots,${t.d}\\}§ (cifry sa smú opakovať). Jedno z nich vyberieme náhodne, každé s rovnakou pravdepodobnosťou."),
        parts = listOf { _ ->
            Part(mm("Aká je pravdepodobnosť, že vybrané číslo obsahuje cifru §${t.g}§ aspoň raz? Zadaj ju ako zlomok."),
                Answer.Numbers(listOf("P"), null, listOf(t.answer), mm("§P=${t.answer.tex()}§"), fractions = true, diagnose = { g ->
                    val v = g.firstOrNull()
                    mm(when (v) {
                        wrongNone -> "Toto je pravdepodobnosť, že cifra §${t.g}§ nepadne ani raz. Treba doplnok."
                        wrongOne -> "Toto je pravdepodobnosť práve jedného výskytu. „Aspoň raz“ zahŕňa aj viac."
                        wrongSimple -> "Výskyty na rôznych pozíciách sa prekrývajú, pravdepodobnosti sa nesčítajú. Počítaj doplnkom."
                        else -> "Spočítaj §|\\Omega|=${t.d}^{${t.len}}§ a čísla bez cifry §${t.g}§, §${t.d - 1}^{${t.len}}§, a použi doplnok."
                    })
                }))
        },
        postup = KomCifryPostup,
        solution = {
            KomCifryPostup.solve {
                space(mm("Číslo je usporiadaná §${t.len}§-tica cifier z §${t.d}§ možností, s opakovaním."), "|\\Omega|=${t.d}^{${t.len}}=${t.omega}")
                compl(mm("Čísla bez cifry §${t.g}§ majú na každej pozícii §${t.d - 1}§ možností."), "|\\overline{A}|=${t.d - 1}^{${t.len}}=${t.none}")
                prob(mm("Jav „aspoň raz“ je opačný k javu „ani raz“."), "P(A)=1-\\frac{${t.none}}{${t.omega}}=${t.answer.tex()}")
            }
        },
        hint = mm("Počítaj doplnkom: koľko čísel cifru §${t.g}§ vôbec neobsahuje?"),
    )
}

/* ---- 6. Exercise: x1 + … + xm = n with lower bounds -------------------------------------------------------------------- */

val KomRovnicaPostup = postup(
    "Dolné hranice" to "Povinné hodnoty odpočítaj vopred: §y_i=x_i-l_i\\geq 0§ a súčet klesne o §\\sum l_i§.",
    "Guličky a priečky" to "§r§ guličiek a §m-1§ priečok v rade: §\\binom{r+m-1}{m-1}§ riešení (Tvrzení 8.3).",
)

/** x1 + … + xm = [n] over N0 with xi ≥ [low] i. Příklad 8.5: 29, (1, 2, 3, 0). */
data class KomRovnica(val n: Int, val low: List<Int>) {
    val m get() = low.size
    val r get() = n - low.sum()
    val answer = komBinom(r + m - 1, m - 1)
    companion object {
        val all: List<KomRovnica> = buildList {
            for (m in 3..4) for (n in 6..20) {
                fun rec(acc: List<Int>) { if (acc.size == m) { if (acc.sum() >= 1 && n - acc.sum() >= 3) add(KomRovnica(n, acc)) } else for (l in 0..3) rec(acc + l) }
                rec(emptyList())
            }
        }
    }
}

fun komRovnicaExercise(rnd: Random): Exercise = komRovnicaExercise(KomRovnica.all.random(rnd))

fun komRovnicaExercise(t: KomRovnica): Exercise {
    val (low, stars) = KomRovnicaPostup
    val xs = (1..t.m).joinToString("+") { "x_$it" }
    val bounds = t.low.withIndex().filter { it.value > 0 }.map { "x_${it.index + 1}\\geq ${it.value}" }
    return Exercise(
        "dml-kom-rovnica", "Riešenia rovnice s dolnými hranicami", "Cvičenie k Příkladu 8.5",
        mm("Riešenie rovnice §$xs=${t.n}§ je usporiadaná §${t.m}§-tica §(${(1..t.m).joinToString(",") { "x_$it" }})§ čísel z §\\mathbb{N}_0§."),
        parts = listOf { _ ->
            Part(mm("Koľko riešení má" + if (bounds.isEmpty()) "?" else ", ak " + bounds.joinToString(", ") { "§$it§" }.let { s -> if (bounds.size > 1) s.substringBeforeLast(", ") + " a " + s.substringAfterLast(", ") else s } + "?"),
                count(t.answer, "§${t.answer}§", listOf(
                    komBinom(t.n + t.m - 1, t.m - 1) to "Dolné hranice chýbajú. Povinné hodnoty odpočítaj od §${t.n}§ vopred.",
                    komBinom(t.r + t.m - 1, t.m) to "Priečok je §${t.m - 1}§, o jednu menej než premenných.",
                    komBinom(t.r - 1, t.m - 1) to "Toto ráta len kladné §y_i§. Po odpočítaní hraníc smú byť §y_i§ aj nulové.",
                ), "Odpočítaj dolné hranice a rozdeľ zvyšných §${t.r}§ jednotiek do §${t.m}§ premenných."))
        },
        postup = KomRovnicaPostup,
        solution = {
            KomRovnicaPostup.solve {
                if (bounds.isEmpty()) low(mm("Dolné hranice nie sú, rozdeľujem všetkých §${t.n}§ jednotiek."))
                else low(mm("Substitúcia §y_i=x_i-l_i§ dáva rovnicu v §\\mathbb{N}_0§ s menším súčtom."), "${(1..t.m).joinToString("+") { "y_$it" }}=${t.n}-${t.low.sum()}=${t.r}")
                stars(mm("Jednotky sú guličky, medzi premenné dám ${sk(t.m - 1, "priečku", "priečky", "priečok")}; vyberiem miesta priečok v rade."), "${bt(t.r + t.m - 1, t.m - 1)}=${t.answer}")
            }
        },
        hint = mm("Odpočítaj povinné hodnoty a zvyšok rozdeľ hviezdičkami a priečkami."),
    )
}

/* ---- 7. Exercise: permutations with repetition ------------------------------------------------------------------------ */

val KomSlovoPostup = postup(
    "Spočítaj druhy" to "Zisti dĺžku §n§ a koľkokrát sa opakuje každý druh: §n_1,\\dots,n_k§.",
    "Permutácie s opakovaním" to "Počet rôznych radov je §\\frac{n!}{n_1!\\cdots n_k!}§ (Tvrzení 8.4).",
)

/** A word whose letters are rearranged ([word] set), or a row of beads of [counts] (word null). */
data class KomSlovo(val word: String?, val counts: List<Int>) {
    val n get() = counts.sum()
    val answer = komFact(n) / counts.fold(1L) { a, c -> a * komFact(c) }
    companion object {
        /** Words of capital letters without diacritics (Á is another letter than A). */
        val words = listOf("ANANAS", "KOKOS", "KAKADU", "TATRA", "ALABAMA", "BREKEKE", "MISSISSIPPI", "ABRAKADABRA", "BARBORA", "KAKAO", "PAPAJA")
        private fun countsOf(w: String) = w.groupingBy { it }.eachCount().entries.sortedWith(compareBy({ -it.value }, { w.indexOf(it.key) })).map { it.value }
        val all: List<KomSlovo> = words.map { KomSlovo(it, countsOf(it)) } + buildList {
            for (k in 2..3) {
                fun rec(acc: List<Int>) { if (acc.size == k) { if (acc.sum() in 5..9 && acc == acc.sortedDescending()) add(KomSlovo(null, acc)) } else for (c in 1..4) rec(acc + c) }
                rec(emptyList())
            }
        }
    }
}

private val BeadColours = listOf("červené", "modré", "biele")

fun komSlovoExercise(rnd: Random): Exercise = komSlovoExercise(KomSlovo.all.random(rnd))

fun komSlovoExercise(t: KomSlovo): Exercise {
    val (kinds, perm) = KomSlovoPostup
    val letters = t.word?.let { w -> w.groupingBy { it }.eachCount().entries.sortedWith(compareBy({ -it.value }, { w.indexOf(it.key) })).map { "${it.key}" } }
    val what = if (t.word != null) "písmen" else "korálok"
    return Exercise(
        "dml-kom-slovo", "Permutácie s opakovaním", "Cvičenie k Tvrzení 8.4",
        if (t.word != null) mm("Preusporiadaním písmen slova ${t.word} vznikajú reťazce (aj nezmyselné) dĺžky §${t.n}§.")
        else mm("Na stôl ukladáme zľava doprava do radu korálky: " + t.counts.mapIndexed { i, c -> "${BeadColours[i]} §$c§" }.joinToString(", ") + "; korálky jednej farby sú rovnaké."),
        parts = listOf { _ ->
            Part(mm(if (t.word != null) "Koľko rôznych reťazcov vznikne (vrátane pôvodného slova)?" else "Koľko rôznych radov vznikne?"),
                count(t.answer, "§${t.answer}§", listOf(
                    komFact(t.n) to "Toto rozlišuje aj rovnaké $what medzi sebou. Vydeľ počtom ich preusporiadaní, §n_i!§ pre každý druh.",
                    komFact(t.n) / komFact(t.counts.max()) to "Vydelil si len najčastejší druh. Každý druh s §n_i>1§ treba vydeliť jeho §n_i!§.",
                ), "Spočítaj, koľkokrát sa opakuje každý druh, a použi §\\frac{n!}{n_1!\\cdots n_k!}§."))
        },
        postup = KomSlovoPostup,
        solution = {
            KomSlovoPostup.solve {
                if (letters != null) kinds(mm("Slovo má §${t.n}§ písmen: " + letters.zip(t.counts).joinToString(", ") { (l, c) -> "$l §$c§-krát" } + "."))
                else kinds(mm("Korálok je §${t.n}§, farieb §${t.counts.size}§ s počtami " + t.counts.joinToString(", ") { "§$it§" } + "."))
                perm(mm("Výmena rovnakých kusov nedáva nový rad, preto delím faktoriálmi ich počtov."), "\\frac{${t.n}!}{" + t.counts.joinToString("\\cdot ") { "$it!" } + "}=${t.answer}")
            }
        },
        hint = mm("Rovnaké kusy sa nerozlišujú: §n!§ vydeľ §n_i!§ pre každý druh."),
    )
}

/* ---- 8. Exercise: the complement and two sets ------------------------------------------------------------------------- */

val KomDoplnokPostup = postup(
    "Všetky a zlé" to "Ak sa ľahšie spočítajú tie, ktoré podmienku nespĺňajú, odčítaj ich od všetkých (doplnkový princíp).",
    "Prípady alebo prekrytie" to "Disjunktné prípady sčítaj; pri dvoch prekrývajúcich sa množinách §|A\\cup B|=|A|+|B|-|A\\cap B|§ (Věta 8.3).",
    "Výsledok" to "Dosaď a dopočítaj.",
)

sealed interface KomDoplnok { val answer: Long }

/** Binary strings of length [n] with fewer than [k] ones. Lecture 9. 12.: 8, 4 → 93. */
data class KomMenej(val n: Int, val k: Int) : KomDoplnok {
    val terms = (0 until k).map { j -> j to komBinom(n, j) }
    override val answer = terms.sumOf { it.second }
    companion object { val all = buildList { for (n in 5..10) for (k in 3..4) add(KomMenej(n, k)) } }
}

/** Binary strings of length [n] with two adjacent 1s (11 in them). Lecture 9. 12.: 8 → 256 − 55 = 201. */
data class KomSusedne(val n: Int) : KomDoplnok {
    /** Strings without 11, by the number j of ones: the ones into the n − j + 1 gaps around the zeros. */
    val terms = (0..(n + 1) / 2).map { j -> j to komBinom(n - j + 1, j) }.filter { it.second > 0 }
    val none = terms.sumOf { it.second }
    override val answer = komPow(2, n) - none
    companion object { val all = (4..10).map { KomSusedne(it) } }
}

/** Numbers of {1, …, [big]} divisible by [a] or [b] (neither divides the other). Cvičení 8.22. */
data class KomDelitelne(val big: Int, val a: Int, val b: Int) : KomDoplnok {
    val l = lcm(a, b)
    override val answer = (big / a + big / b - big / l).toLong()
    companion object {
        private fun gcd(x: Int, y: Int): Int = if (y == 0) x else gcd(y, x % y)
        fun lcm(x: Int, y: Int) = x / gcd(x, y) * y
        val all = buildList { for (big in 30..120) for (a in 2..9) for (b in a + 1..9) if (b % a != 0 && lcm(a, b) <= big) add(KomDelitelne(big, a, b)) }
    }
}

fun komDoplnokTask(rnd: Random): KomDoplnok = when (rnd.nextInt(3)) {
    0 -> KomMenej.all.random(rnd)
    1 -> KomSusedne.all.random(rnd)
    else -> KomDelitelne.all.random(rnd)
}

fun komDoplnokExercise(rnd: Random): Exercise = komDoplnokExercise(komDoplnokTask(rnd))

fun komDoplnokExercise(t: KomDoplnok): Exercise {
    val (all, cases, end) = KomDoplnokPostup
    fun ex(label: String, src: String, prompt: String, q: String, known: List<Pair<Long, String>>, fallback: String, hint: String, sol: SolutionScope.() -> Unit) = Exercise(
        "dml-kom-doplnok", label, src, mm(prompt),
        parts = listOf { _ -> Part(mm(q), count(t.answer, "§${t.answer}§", known, fallback)) },
        postup = KomDoplnokPostup, solution = { KomDoplnokPostup.solve(sol) }, hint = mm(hint),
    )
    return when (t) {
        is KomMenej -> ex("Menej jednotiek", "Cvičenie k Příkladu 8.8",
            "Uvažujme binárne reťazce dĺžky §${t.n}§.",
            "Koľko z nich obsahuje menej než §${t.k}§ jednotky?", listOf(
                komBinom(t.n, t.k - 1) to "Toto je len prípad §${t.k - 1}§ jednotiek. Menej než §${t.k}§ zahŕňa aj §0§ až §${t.k - 2}§.",
                t.answer + komBinom(t.n, t.k) to "Prípad §${t.k}§ jednotiek tam nepatrí, „menej než“ ho vylučuje.",
                komPow(2, t.n) - t.answer to "Toto je doplnok, reťazce s aspoň §${t.k}§ jednotkami.",
            ), "Rozdeľ podľa počtu jednotiek §j<${t.k}§ a sčítaj §\\binom{${t.n}}{j}§.",
            "Rozdeľ podľa presného počtu jednotiek.") {
            all(mm("Menej než §${t.k}§ jednotiek dáva len §${t.k}§ prípadov, spočítam ich priamo."))
            cases(mm("Prípady podľa počtu jednotiek §j§ sa neprekrývajú; pri každom vyberiem pozície jednotiek."), t.terms.joinToString("+") { bt(t.n, it.first) })
            end(mm("Sčítam."), t.terms.joinToString("+") { "${it.second}" } + "=${t.answer}")
        }
        is KomSusedne -> ex("Dve susedné jednotky", "Cvičenie k Příkladu 8.8 (prednáška 9. 12.)",
            "Uvažujme binárne reťazce dĺžky §${t.n}§.",
            "Koľko z nich obsahuje aspoň jeden výskyt podreťazca §11§ (dve jednotky vedľa seba)?", listOf(
                (t.n - 1).toLong() * komPow(2, t.n - 2) to "Prípady „dvojica §11§ na pozícii §i§“ sa prekrývajú, reťazec s viac dvojicami rátaš viackrát. Počítaj doplnkom.",
                t.none to "Toto sú reťazce bez dvoch susedných jednotiek. Treba doplnok k nim.",
            ), "Doplnok: spočítaj reťazce bez dvoch susedných jednotiek podľa počtu jednotiek a odčítaj od §2^{${t.n}}§.",
            "Doplnok: reťazce, v ktorých žiadne dve jednotky nie sú vedľa seba.") {
            all(mm("Priamo sa prípady prekrývajú, preto rátam doplnok: reťazce bez §11§."), "2^{${t.n}}=${komPow(2, t.n)}")
            cases(mm("Bez §11§ s §j§ jednotkami: jednotky idú do §${t.n}-j+1§ medzier okolo núl, do každej najviac jedna."), t.terms.joinToString("+") { bt(t.n - it.first + 1, it.first) } + "=${t.none}")
            end(mm("Odčítam doplnok od všetkých."), "${komPow(2, t.n)}-${t.none}=${t.answer}")
        }
        is KomDelitelne -> ex("Deliteľné jedným z dvoch čísel", "Cvičenie 8.22 (Věta 8.3 pre dve množiny)",
            "Uvažujme množinu §\\{1,\\dots,${t.big}\\}§.",
            "Koľko jej čísel je deliteľných §${t.a}§ alebo §${t.b}§ (aspoň jedným z nich)?", listOf(
                (t.big / t.a + t.big / t.b).toLong() to "Čísla deliteľné oboma si rátal dvakrát. Odpočítaj násobky §${t.l}§.",
                (t.big / t.a + t.big / t.b - t.big / (t.a * t.b)).toLong() to "Oboma číslami sú deliteľné násobky ich najmenšieho spoločného násobku §${t.l}§, nie súčinu §${t.a * t.b}§.",
                (t.big / t.a + t.big / t.b - 2 * (t.big / t.l)).toLong() to "Toto sú čísla deliteľné práve jedným z nich. „Alebo“ zahŕňa aj oboma.",
            ), "Spočítaj násobky §${t.a}§, násobky §${t.b}§ a odpočítaj násobky §${t.l}§.",
            "§|A\\cup B|=|A|+|B|-|A\\cap B|§; v prieniku sú násobky najmenšieho spoločného násobku §${t.a}§ a §${t.b}§.") {
            all(mm("§A§ sú násobky §${t.a}§, §B§ násobky §${t.b}§ v §\\{1,\\dots,${t.big}\\}§; hľadám §|A\\cup B|§."),
                "|A|=\\lfloor ${t.big}/${t.a}\\rfloor=${t.big / t.a}", "|B|=\\lfloor ${t.big}/${t.b}\\rfloor=${t.big / t.b}")
            cases(mm("Oboma sú deliteľné práve násobky ich najmenšieho spoločného násobku §${t.l}§."), "|A\\cap B|=\\lfloor ${t.big}/${t.l}\\rfloor=${t.big / t.l}")
            end(mm("Princíp inklúzie a exklúzie pre dve množiny."), "|A\\cup B|=${t.big / t.a}+${t.big / t.b}-${t.big / t.l}=${t.answer}")
        }
    }
}
