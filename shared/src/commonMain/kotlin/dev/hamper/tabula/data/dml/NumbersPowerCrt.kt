package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dml.numbers.*
import dev.hamper.tabula.la.Frac
import kotlin.random.Random

private fun crtText(s: String) = s.replace('§', '$')
private fun crtNumbers(labels: List<String>, values: List<Long>, shown: String, diagnose: (List<Long>) -> String) =
    Answer.Numbers(labels, null, values.map { Frac.of(it) }, crtText(shown), diagnose = { xs ->
        crtText(diagnose(xs.map { if (it.isInt) it.num else Long.MIN_VALUE }))
    })

/** Prime-power factors make the direct, non-coprime case decidable on paper, including powers of a shared prime. */
data class TcPowerCrtTask(val a: Long, val n: Long, val m: Long) {
    val factors get() = factor(m).map { (p, k) -> pow(p, k) }.sorted()
    val residues get() = factors.map { powMod(a, n, it) }
}

fun tcPowerCrtTask(r: Random): TcPowerCrtTask {
    val m = listOf<Long>(35, 44, 56, 60, 72, 99, 105, 112, 120, 140, 180).random(r)
    val shared = r.nextBoolean()
    while (true) {
        val a = r.nextLong(2, m)
        if ((gcd(a, m) > 1) != shared) continue
        if (factor(m).all { (p, _) -> a % p == 0L }) continue
        val n = r.nextLong(100, 1000)
        val t = TcPowerCrtTask(a, n, m)
        // A short remaining power, like the paper examples; even an exponent of zero must be handled correctly.
        if (t.factors.any { gcd(a, it) == 1L && n % phi(it) > TcSmallPower }) continue
        return t
    }
}

val TcPowerCrtPostup = postup(
    "Rozklad modulu" to "Rozlož §m§ na mocniny rôznych prvočísel, ktoré sú navzájom nesúdeliteľné.",
    "Mocnina modulo každý činiteľ" to "Pri §\\gcd(a,q)=1§ použi Eulerovu vetu, inak spočítaj mocninu z deliteľnosti prvočíslom.",
    "Sústava kongruencií" to "Zapíš §x\\equiv r_i\\pmod{q_i}§ pre každý vypočítaný zvyšok.",
    "Spojenie a výsledok" to "Sústavu vyrieš postupným dosadzovaním; ČVOZ dá jediný zvyšok modulo súčinu činiteľov.",
)

fun tcPowerCrt(t: TcPowerCrtTask): Exercise {
    val (a, n, m) = t
    require(n >= 100 && m in 2..199 && t.factors.size in 2..3)
    val qs = t.factors
    val rs = t.residues
    val sol = crt(rs.zip(qs))!!
    check(sol.mod == m && sol.x == powMod(a, n, m))
    val factorTex = qs.joinToString("\\cdot ")
    val sys = "\\begin{matrix}" + qs.indices.joinToString("\\\\") { "x\\equiv ${rs[it]}\\pmod{${qs[it]}}" } + "\\end{matrix}"
    fun reason(i: Int): String {
        val q = qs[i]
        return if (gcd(a, q) == 1L)
            "§\\gcd($a,$q)=1§, preto platí Eulerova veta (Věta 6.15). §\\varphi($q)=${phi(q)}§, teda §$n=${n / phi(q)}\\cdot ${phi(q)}+${n % phi(q)}§."
        else {
            val (p, k) = factor(q).single()
            "§$p\\mid $a§, preto §$q\\mid $a^{$n}§. Keďže §$q=${Terms.pow(p, k)}§ a §$n\\geq $k§, už §${Terms.pow(a, k)}§ je násobok §$q§; Eulerovu vetu nepoužívame."
        }
    }
    fun resultDiag(g: List<Long>): String = when {
        g[0] == sol.x && g[1] != m -> "Zvyšok sedí, modul nie. Činitele sú navzájom nesúdeliteľné, preto ČVOZ (Věta 6.19) dáva modul §$factorTex=$m§."
        gcd(a, m) > 1 && g[0] == powMod(a, n % phi(m), m) && g[0] != sol.x ->
            "Eulerovu vetu nemožno použiť na celý modul. §\\gcd($a,$m)=${gcd(a, m)}>1§; exponent modulo §\\varphi($m)§ tu redukovať nesmieš (Věta 6.15)."
        gcd(a, m) > 1 && g[0] == 0L && sol.x != 0L -> "Nula platí len pre niektoré činitele. Modulo §${qs[rs.indexOfFirst { it != 0L }]}§ je zvyšok nenulový, preto celkový zvyšok nemôže byť nula."
        else -> "Over zvyšky dosadením do sústavy. ČVOZ (Věta 6.19) dáva jediný výsledok v §\\mathbb{Z}_{$m}§, teda §${sol.x}§."
    }
    val parts = ArrayList<(List<Any>) -> Part>()
    parts += { _ -> Part(crtText("Rozložte §$m§ na mocniny různých prvočísel §q_1<\\cdots<q_${qs.size}§ podle velikosti:"),
        crtNumbers(qs.indices.map { "q_${it + 1}" }, qs.sorted(), "§$m=" + qs.sorted().joinToString("\\cdot ") + "§") {
            "Činitele musia byť navzájom nesúdeliteľné. Zoskup všetky mocniny rovnakého prvočísla a zoraď ich podľa veľkosti: §$m=" + qs.sorted().joinToString("\\cdot ") + "§."
        }, aim = 0, hint = "Spoj všetky rovnaké prvočísla do jednej mocniny a činitele zoraď.") }
    qs.indices.forEach { i ->
        val q = qs[i]
        val unit = gcd(a, q) == 1L
        parts += { _ -> Part(crtText("Ako odôvodníš výpočet §$a^{$n}§ v §\\mathbb{Z}_{$q}§?"),
            Answer.Choice(listOf(crtText("Eulerova veta: §\\gcd($a,$q)=1§"), crtText("Deliteľnosť mocninou prvočísla, bez Eulerovej vety")),
                if (unit) 0 else 1, crtText(reason(i)), wrong = mapOf((if (unit) 1 else 0) to crtText(
                    if (unit) "Základ je s týmto činiteľom nesúdeliteľný. " + reason(i)
                    else "Podmienka Eulerovej vety tu neplatí. §\\gcd($a,$q)=${gcd(a, q)}>1§; " + reason(i)))), aim = 1, hint = crtText("Eulerova veta vyžaduje §\\gcd($a,$q)=1§; over podmienku pre tento činiteľ.")) }
        parts += { _ -> Part(crtText("Zvyšok §$a^{$n}\\bmod $q§ v §\\{0,\\dots,${q - 1}\\}§:"),
            crtNumbers(listOf("r_${i + 1}"), listOf(rs[i]), "§$a^{$n}\\equiv ${rs[i]}\\pmod{$q}§. " + reason(i)) {
                "Zvyšok modulo §$q§ nesedí. " + reason(i) + if (unit) " Zostáva §${Terms.pow(md(a, q), (n % phi(q)).toInt())}\\equiv ${rs[i]}\\pmod{$q}§." else " Zvyšok je §0§."
            }, aim = 1, hint = crtText("Pri nesúdeliteľnom základe redukuj exponent modulo §\\varphi($q)§, inak použi rozklad §$q§ na prvočísla.")) }
    }
    parts += { _ -> Part(crtText("Zapíš sústavu pre §x\\in\\mathbb{Z}§: §x\\equiv r_i\\pmod{q_i}§, činitele v poradí §${qs.joinToString(",")}§. Zadaj §r_i§:"),
        crtNumbers(qs.indices.map { "r_${it + 1}" }, rs, "§$sys§") {
            "Každý zvyšok patrí k svojmu modulu. Použi vypočítané zvyšky v poradí činiteľov §${qs.joinToString(",")}§."
        }, aim = 2, hint = "Každý vypočítaný zvyšok napíš k tomu činiteľu, pre ktorý si ho počítal.") }
    parts += { _ -> Part(crtText("Spoj sústavu: §x\\equiv x_0\\pmod{M}§, §0\\leq x_0<M§. Výsledok v §\\mathbb{Z}_{$m}§ je §x_0§:"),
        crtNumbers(listOf("x_0", "M"), listOf(sol.x, m), "§$a^{$n}\\bmod $m=${sol.x}§, §M=$m§", ::resultDiag), aim = 3, hint = crtText("Z prvej kongruencie napíš §x=r_1+q_1t§ a dosaď do ďalšej; modul je súčin činiteľov.")) }
    return Exercise("dml-tc-pow-crt", "Veľká mocnina cez ČVOZ", "Šablóna Cvičení 6.25; Věty 6.15 a 6.19",
        crtText("Vypočtěte §$a^{$n}\\bmod $m§ v §\\mathbb{Z}_{$m}§ rozkladem modulu na ${if (qs.size == 2) "dva" else "tři"} nesoudělné činitele a čínskou větou o zbytcích. U každého činitele ověřte podmínku Eulerovy věty; není-li splněna, použijte dělitelnost."),
        parts = parts, postup = TcPowerCrtPostup, solution = { _ ->
            val (split, each, system, join) = TcPowerCrtPostup
            TcPowerCrtPostup.solve {
                split("Mocniny rôznych prvočísel sú navzájom nesúdeliteľné.", "$m=$factorTex")
                qs.indices.forEach { i ->
                    val q = qs[i]
                    each(crtText(reason(i)), "$a^{$n}\\equiv ${rs[i]}\\pmod{$q}")
                    if (gcd(a, q) == 1L) each("Zvyšnú malú mocninu spočítam násobením a redukciou.",
                        "$a\\equiv ${md(a, q)}\\pmod{$q}", "${Terms.pow(md(a, q), (n % phi(q)).toInt())}\\equiv ${rs[i]}\\pmod{$q}")
                    if (gcd(a, q) == 1L && n % phi(q) >= 2)
                        each("Násobím základom a po každom kroku redukujem.", chainFormula(a, n % phi(q), q))
                }
                system(crtText("Hľadané celé číslo §x§ má súčasne všetky vypočítané zvyšky."), sys)
                var x = rs[0]; var mod = qs[0]
                qs.indices.drop(1).forEach { i ->
                    val s = lkon(mod, rs[i] - x, qs[i])!!
                    val next = crt(listOf(x to mod, rs[i] to qs[i]))!!
                    join(crtText("Dosadím §x=$x+${mod}t§, §t\\in\\mathbb{Z}§ do ďalšej kongruencie."),
                        "${mod}t\\equiv ${rs[i] - x}\\pmod{${qs[i]}}",
                        "t\\equiv ${s.x0}\\pmod{${s.n}}",
                        "x\\equiv $x+$mod\\cdot ${s.x0}\\equiv ${next.x}\\pmod{${next.mod}}")
                    x = next.x; mod = next.mod
                }
                join(crtText("Činitele sú navzájom nesúdeliteľné, preto je riešenie jediné modulo §$m§ (ČVOZ, Věta 6.19)."),
                    "$a^{$n}\\bmod $m=${sol.x}")
            }
        }, hint = crtText("Rozlož modul, pre každý činiteľ zvlášť over §\\gcd§, vypočítaj zvyšok a spoj ich ČVOZ."))
}
