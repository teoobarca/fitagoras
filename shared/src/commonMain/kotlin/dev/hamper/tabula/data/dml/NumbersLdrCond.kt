package dev.hamper.tabula.data.dml

import dev.hamper.tabula.la.Frac
import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dml.numbers.*
import kotlin.random.Random

/*
 * A linear Diophantine equation with side conditions (Cvičení 6.8 with the conditions of Cvičení 6.10 and 6.11): all
 * solutions, then those with x and y positive (an interval of the parameter, empty, one or several) and those with x
 * divisible by a small m (a linear congruence for the parameter, Věty 6.13 and 6.17, maybe without a solution).
 * Everything is computed from the REA's particular solution as the textbook gets it; NumbersLdrCondTest checks every
 * answer against brute force.
 */

private fun tx(s: String) = s.replace('§', '$')
private fun p(n: Long) = if (n < 0) "($n)" else "$n"
private fun sk(n: Long, one: String, few: String, many: String) = "§$n§ " + when { n == 1L -> one; n in 2..4 -> few; else -> many }
private fun nums(labels: List<String>, expected: List<Long>, shown: String, diag: (List<Long>) -> String) =
    Answer.Numbers(labels, null, expected.map { Frac.of(it) }, tx(shown), diagnose = { g -> tx(diag(g.map { if (it.isInt) it.num else Long.MIN_VALUE })) })

/** The method: all solutions, the positive ones, the ones with x divisible by m. */
val TcLdrCondPostup = postup(
    "Všetky riešenia" to "REA dá §\\gcd§ a jedno riešenie; všetky sú §(x_0,y_0)+k\\cdot(b/\\gcd,-a/\\gcd)§, §k\\in\\mathbb{Z}§.",
    "Kladné riešenia" to "Z §x\\geq 1§ a §y\\geq 1§ vyjdú dve hranice pre celé §k§; vypíš všetky §k§ medzi nimi.",
    "§x§ deliteľné zadaným číslom" to "Podmienka na §x§ je lineárna kongruencia pre §k§; vyrieš ju a §k§ dosaď.",
    "Záver" to "Napíš obe množiny riešení, aj prázdnu.",
)

/** ax + by = c (a, b > 0, gcd(a, b) | c), the positive solutions and those with m | x. */
data class TcLdrCondTask(val a: Long, val b: Long, val c: Long, val m: Long) {
    val l: Ldr get() = ldr(a, b, c)!!
    val g get() = gcd(a, b)
    /** x = x0 + s·k, y = y0 − t·k. */
    val s get() = b / g
    val t get() = a / g
    /** k ≥ kLo from x ≥ 1, k ≤ kHi from y ≥ 1. */
    val kLo get() = (1 - l.x0 + s - 1).floorDiv(s)
    val kHi get() = (l.y0 - 1).floorDiv(t)
    val positive: List<Pair<Long, Long>> get() = (kLo..kHi).map { k -> l.x0 + s * k to l.y0 - t * k }

    /** s·k ≡ −x0 (mod m) reduced: the coefficient, the right side, h = gcd(coefficient, m). */
    val ca get() = md(s, m)
    val cb get() = md(-l.x0, m)
    val h get() = gcd(ca, m)
    /** The class of k (k ≡ k1 mod mm), or null when the congruence has no solution. */
    val kClass: Pair<Long, Long>? get() {
        if (cb % h != 0L) return null
        val mm = m / h
        if (mm == 1L) return 0L to 1L
        val inv = inverse(ca / h, mm)!!
        return md(inv * (cb / h), mm) to mm
    }
    /** The solutions with m | x: (x1, y1) + j·(u, −v), x1 the least x ≥ 0. */
    val divisible: Triple<Long, Long, Long>? get() = kClass?.let { (k1, mm) ->
        val u = s * mm
        val x1 = md(l.x0 + s * k1, u)
        Triple(x1, (c - a * x1) / b, u)
    }
}

/** The positive solutions by brute force over x (for the tests). */
fun tcLdrPositiveBrute(a: Long, b: Long, c: Long): List<Pair<Long, Long>> =
    (1L..c / a).mapNotNull { x -> val rest = c - a * x; if (rest >= b && rest % b == 0L) x to rest / b else null }

fun tcLdrCondTask(r: Random): TcLdrCondTask {
    // how many positive solutions: none, one, or several, each drawn on purpose
    val want = listOf(0, 1, 2, 2).random(r)
    // whether some x is divisible by m: a quarter of the draws have none
    val wantDiv = r.nextInt(4) > 0
    while (true) {
        val g = listOf(1L, 1L, 1L, 2L, 3L).random(r)
        val a1 = r.nextLong(2, 16); val b1 = r.nextLong(2, 16)
        if (a1 == b1 || gcd(a1, b1) != 1L) continue
        val a = g * a1; val b = g * b1
        val c = g * r.nextLong(maxOf(a1, b1), 3 * a1 * b1 + 1)
        val m = r.nextLong(2, 6)
        val t = TcLdrCondTask(a, b, c, m)
        val n = t.positive.size
        if (want == 0 && n != 0 || want == 1 && n != 1 || want == 2 && n !in 2..5) continue
        if ((t.divisible != null) != wantDiv) continue
        // a particular solution of reasonable size on paper
        if (kotlin.math.abs(t.l.x0) > 400 || kotlin.math.abs(t.l.y0) > 400) continue
        return t
    }
}

private fun lin(x0: Long, step: Long, v: String) = Terms.sum("$x0", Terms.times(step, v))

/** num/den as a TeX number or fraction, sign in front. */
private fun ratio(num: Long, den: Long): String = when {
    num % den == 0L -> "${num / den}"
    num < 0 -> "-\\frac{${-num}}{$den}"
    else -> "\\frac{$num}{$den}"
}

fun tcLdrCond(task: TcLdrCondTask): Exercise {
    val (a, b, c, m) = task
    val g = task.g; val l = task.l; val s = task.s; val t = task.t
    val x0 = l.x0; val y0 = l.y0
    val tt = if (a >= b) rea(a, b) else rea(b, a)
    val (al, be) = if (a >= b) tt.alpha to tt.beta else tt.beta to tt.alpha
    val q = c / g
    val pos = task.positive
    val nonneg = (0L..c / a).count { x -> (c - a * x) >= 0 && (c - a * x) % b == 0L }.toLong()
    val div = task.divisible
    val kc = task.kClass
    val parts = ArrayList<(List<Any>) -> Part>()
    parts += { _ -> Part(tx("Všetky riešenia sú §(x_0,y_0)+k\\cdot(s,-t)§, §k\\in\\mathbb{Z}§. Zadaj §s,t>0§:"), nums(listOf("s", "t"), listOf(s, t), if (g == 1L) "§s=$s§, §t=$t§" else "§s=\\frac{$b}{$g}=$s§, §t=\\frac{$a}{$g}=$t§") { gv ->
        when {
            g > 1 && gv == listOf(b, a) -> "Nevydelil si §\\gcd=$g§. Krok §($b,-$a)§ vynechá riešenia medzi nimi (Věta 6.8)."
            gv == listOf(t, s) && s != t -> "Prehodil si: pri §x§ je §b/\\gcd=$s§, pri §y§ je §-a/\\gcd=-$t§ (Věta 6.8)."
            else -> "Krok rieši §${a}x+${b}y=0§ a je najmenší: §(b/\\gcd,-a/\\gcd)=($s,-$t)§ (Věta 6.8)."
        }
    }, aim = 0, hint = tx("Rozdiel dvoch riešení rieši §${a}x+${b}y=0§. Najmenší krok dostaneš, keď §a§ aj §b§ vydelíš ich §\\gcd§.")) }
    parts += { _ -> Part(tx("Koľko riešení má §x§ aj §y§ kladné?"), nums(listOf("\\text{počet}"), listOf(pos.size.toLong()), "§${pos.size}§") { gv ->
        val v = gv[0]
        when {
            v == nonneg && nonneg != pos.size.toLong() -> "Zarátal si aj riešenie s nulou. Kladné znamená §x\\geq 1§ a §y\\geq 1§; nula kladná nie je."
            g > 1 && pos.isNotEmpty() && v == pos.filterIndexed { i, _ -> i % g == 0L }.size.toLong() && v != pos.size.toLong() -> "Krok riešení je §($s,-$t)§, nie §($b,-$a)§: koeficienty majú §\\gcd=$g§ (Věta 6.8)."
            else -> "Z §${lin(x0, s, "k")}\\geq 1§ je §k\\geq ${task.kLo}§, z §${lin(y0, -t, "k")}\\geq 1§ je §k\\leq ${task.kHi}§; " + (if (pos.isEmpty()) "taký celý §k§ nie je." else "to je " + sk(pos.size.toLong(), "hodnota", "hodnoty", "hodnôt") + " §k§.")
        }
    }, aim = 1, hint = tx("Do §x\\geq 1§ a §y\\geq 1§ dosaď všeobecné riešenie; dostaneš dve nerovnosti pre celé §k§.")) }
    if (pos.isNotEmpty()) {
        val (px, py) = pos.minByOrNull { it.first }!!
        parts += { _ -> Part(tx("Kladné riešenie s najmenším §x§:"), nums(listOf("x", "y"), listOf(px, py), "§(x,y)=($px,$py)§") { gv ->
            val v = gv[0] * a + gv[1] * b
            when {
                v != c -> "Nie je to riešenie: §$a\\cdot ${p(gv[0])}+$b\\cdot ${p(gv[1])}=$v\\neq $c§."
                gv[0] < 1 || gv[1] < 1 -> "Je to riešenie, ale nie kladné: kladné znamená §x\\geq 1§ aj §y\\geq 1§."
                else -> "Je to kladné riešenie, len §x§ nie je najmenšie: §($px,$py)§ má §x=$px§."
            }
        }, aim = 1, hint = tx("Najmenšie §x§ je pri najmenšom prípustnom §k=${task.kLo}§.")) }
    }
    parts += { _ -> Part(tx("Existuje riešenie s §x§ deliteľným §$m§?"), Answer.Choice(listOf("Áno", "Nie"), if (div != null) 0 else 1,
        tx(if (div != null) "Áno: §$m\\mid x§ znamená §${Terms.times(task.ca, "k")}\\equiv ${task.cb}\\pmod{$m}§, a tá má riešenie, lebo §\\gcd(${task.ca},$m)=${task.h}§ delí §${task.cb}§ (Věta 6.17)." else
            "Nie: §$m\\mid x§ znamená §${Terms.times(task.ca, "k")}\\equiv ${task.cb}\\pmod{$m}§, a tá nemá riešenie, lebo §\\gcd(${task.ca},$m)=${task.h}§ nedelí §${task.cb}§ (Věta 6.17)."),
        mapOf((if (div != null) 1 else 0) to tx(if (div != null) "Také riešenie je: napríklad §(x,y)=(${div.first},${div.second})§ a §$m\\mid ${div.first}§." else
            "Každé §x§ je §${lin(x0, s, "k")}§, a to dáva modulo §${task.h}§ vždy zvyšok §${md(x0, task.h)}§, lebo §${task.h}\\mid $s§. Číslo deliteľné §$m§ by malo zvyšok §0§."))),
        aim = 2, hint = tx("§$m\\mid ${lin(x0, s, "k")}§ je kongruencia §${s}k\\equiv ${-x0}\\pmod{$m}§. Riešenie má práve vtedy, keď §\\gcd§ koeficientu a modulu delí pravú stranu.")) }
    if (div != null) {
        val (x1, y1, u) = div
        val mm = kc!!.second
        parts += { _ -> Part(tx("Tie riešenia sú §(x_1,y_1)+j\\cdot(u,-v)§, §j\\in\\mathbb{Z}§. Najmenšie §x_1\\geq 0§, jeho §y_1§ a krok §u>0§:"), nums(listOf("x_1", "y_1", "u"), listOf(x1, y1, u), "§(x_1,y_1)=($x1,$y1)§, §u=$s\\cdot $mm=$u§") { gv ->
            val (gx, gy, gu) = gv
            when {
                gx * a + gy * b != c -> "§(x_1,y_1)§ nie je riešenie: §$a\\cdot ${p(gx)}+$b\\cdot ${p(gy)}=${gx * a + gy * b}\\neq $c§."
                gx % m != 0L -> "§x_1=$gx§ nie je deliteľné §$m§."
                gx != x1 -> "Je to riešenie s §$m\\mid x§, ale najmenšie nezáporné §x§ je §$x1§."
                gu == s && mm > 1 -> "Krok §$s§ by bral každé §k§; podmienku spĺňa len každé §$mm§-té, preto §u=$s\\cdot $mm=$u§."
                gu == m && u != m -> "Krok v §x§ nie je §$m§: musí to byť aj násobok §$s§, preto §u=$u§."
                else -> "§k\\equiv ${kc.first}\\pmod{$mm}§, teda §k=${Terms.sum("${kc.first}", Terms.times(mm, "j"))}§; v §x§ to dá krok §$s\\cdot $mm=$u§."
            }
        }, aim = 2, hint = tx("Vyrieš §${s}k\\equiv ${-x0}\\pmod{$m}§, dostaneš §k=k_1+n j§. Dosaď do §x§ a §y§.")) }
    }
    val solution = { _: List<Any> ->
        val (allAim, posAim, divAim, end) = TcLdrCondPostup
        TcLdrCondPostup.solve {
            allAim(tx("REA na §${tt.a}§ a §${tt.b}§ dá §\\gcd§ aj jeho Bézoutove koeficienty. Každý zvyšok si totiž pamätám ako kombináciu oboch čísel (Poznámka 6.2)."),
                Formula(reaWalk(tt, swap = a < b), tx("Stĺpec §\\alpha§ patrí k §x§, §\\beta§ k §y§.")), Formula("\\gcd($a,$b)=$g=${p(al)}\\cdot $a+${p(be)}\\cdot $b"))
            allAim(tx("§$g§ delí §$c§, preto riešenie existuje; Bézoutovu rovnosť vynásobím číslom §$c/$g=$q§ (Věta 6.7, Důsledek 6.1)."), "$c=${p(al * q)}\\cdot $a+${p(be * q)}\\cdot $b")
            allAim(tx("Rozdiel dvoch riešení rieši homogénnu rovnicu a po vydelení §\\gcd§ sú jej koeficienty nesúdeliteľné, preto sú všetky riešenia (Věta 6.8):"),
                "x=${lin(x0, s, "k")},\\quad y=${lin(y0, -t, "k")},\\qquad k\\in\\mathbb{Z}")
            val loTex = "${lin(x0, s, "k")}\\geq 1\\ \\Leftrightarrow\\ k\\geq ${ratio(1 - x0, s)}" + (if ((1 - x0) % s != 0L) "\\ \\Leftrightarrow\\ k\\geq ${task.kLo}" else "")
            val hiTex = "${lin(y0, -t, "k")}\\geq 1\\ \\Leftrightarrow\\ k\\leq ${ratio(y0 - 1, t)}" + (if ((y0 - 1) % t != 0L) "\\ \\Leftrightarrow\\ k\\leq ${task.kHi}" else "")
            posAim(tx("Kladné znamená §x\\geq 1§ a §y\\geq 1§, lebo sú to celé čísla väčšie než §0§. Každá podmienka dá hranicu pre celé §k§."), Formula(loTex), Formula(hiTex))
            if (pos.isEmpty()) posAim(tx("Žiadne celé §k§ nespĺňa §${task.kLo}\\leq k\\leq ${task.kHi}§, preto kladné riešenie neexistuje."))
            else posAim(tx(if (pos.size == 1) "Vyhovuje jediné §k=${task.kLo}§, teda jedno kladné riešenie:" else "Vyhovuje §k\\in\\{" + (if (pos.size <= 3) (task.kLo..task.kHi).joinToString(",") else "${task.kLo},\\dots,${task.kHi}") + "\\}§, teda " + sk(pos.size.toLong(), "kladné riešenie", "kladné riešenia", "kladných riešení") + ":"),
                pos.joinToString(",\\ ") { "(${it.first},${it.second})" })
            val cong = "${Terms.times(s, "k")}\\equiv ${-x0}\\pmod{$m}"
            val red = "${Terms.times(task.ca, "k")}\\equiv ${task.cb}\\pmod{$m}"
            divAim(tx("§$m\\mid x§ znamená §${lin(x0, s, "k")}\\equiv 0\\pmod{$m}§, teda lineárnu kongruenciu pre §k§; koeficienty zredukujem modulo §$m§."),
                if (cong == red) listOf(Formula(cong)) else listOf(Formula("$cong\\ \\Leftrightarrow\\ $red")))
            val posEnd = if (pos.isEmpty()) "Kladné riešenia neexistujú." else "Kladné riešenia: §" + pos.joinToString(",\\ ") { "(${it.first},${it.second})" } + "§."
            if (kc == null) {
                divAim(tx("Kongruencia nemá riešenie, lebo §${task.h}=\\gcd(${task.ca},$m)§ nedelí §${task.cb}§ (Věta 6.17). Inak povedané, každé §x§ má modulo §${task.h}§ zvyšok §${md(x0, task.h)}§, lebo §${task.h}\\mid $s§."))
                end(tx(posEnd))
                end(tx("Riešenia s §x§ deliteľným §$m§ neexistujú."))
            } else {
                val (k1, mm) = kc
                if (mm == 1L) divAim(tx("Pravá aj ľavá strana sú modulo §$m§ nulové, preto vyhovuje každé §k\\in\\mathbb{Z}§: každé riešenie má §x§ deliteľné §$m§."))
                else {
                    val a1 = task.ca / task.h; val b1 = task.cb / task.h
                    val inv = inverse(a1, mm)!!
                    if (task.h > 1) divAim(tx("§\\gcd(${task.ca},$m)=${task.h}§ delí §${task.cb}§, preto riešenie existuje a celú kongruenciu aj s modulom vydelím §${task.h}§ (Věty 6.13 a 6.17)."), "${Terms.times(a1, "k")}\\equiv $b1\\pmod{$mm}")
                    else divAim(tx("§\\gcd(${task.ca},$m)=1§, preto riešenie existuje a koeficient má inverziu modulo §$m§ (Věty 6.12 a 6.17)."))
                    if (b1 == 0L) divAim(tx("Pravá strana je §0§ a koeficient §$a1§ je nesúdeliteľný s §$mm§, preto §$mm\\mid k§."), "k=${Terms.times(mm, "j")},\\quad j\\in\\mathbb{Z}")
                    else if (a1 % mm == 1L) divAim(tx("Koeficient je §1§, preto §k\\equiv $k1\\pmod{$mm}§."), "k=${Terms.sum("$k1", Terms.times(mm, "j"))},\\quad j\\in\\mathbb{Z}")
                    else divAim(tx("Inverzia §$a1§ modulo §$mm§ je §$inv§, lebo §$a1\\cdot $inv=${a1 * inv}\\equiv 1§; obe strany ňou vynásobím."),
                        "k\\equiv $inv\\cdot $b1=${inv * b1}\\equiv $k1\\pmod{$mm},\\quad k=${Terms.sum("$k1", Terms.times(mm, "j"))},\\ j\\in\\mathbb{Z}")
                }
                val (x1, y1, u) = div!!
                val v = t * mm
                val xa = x0 + s * k1; val ya = y0 - t * k1
                divAim(tx("Dosadím §k§ do všeobecného riešenia; §j§ prebieha celé čísla."), "(x,y)=($xa,$ya)+j\\cdot($u,-$v),\\qquad j\\in\\mathbb{Z}")
                if (xa != x1) divAim(tx("Pre §j=${(x1 - xa) / u}§ vyjde najmenšie nezáporné §x=$x1§, preto tú istú množinu zapíšem od neho."), "(x,y)=($x1,$y1)+j\\cdot($u,-$v),\\qquad j\\in\\mathbb{Z}")
                end(tx(posEnd))
                end(tx("Riešenia s §x§ deliteľným §$m§ sú práve §(x,y)=(${Terms.sum("$x1", Terms.times(u, "j"))},\\ ${Terms.sum("$y1", Terms.times(-v, "j"))})§, §j\\in\\mathbb{Z}§."))
            }
        }
    }
    return Exercise(
        "dml-tc-ldr-podmienky", "Diofantická rovnica s podmienkami", "Šablóna Cvičení 6.8, 6.10 a 6.11; Věty 6.7, 6.8, 6.17",
        tx("Řešte diofantickou rovnici §$a\\cdot x+$b\\cdot y=$c§. Dále určete všechna její řešení, ve kterých jsou §x§ i §y§ kladná, a všechna její řešení, ve kterých je §x§ dělitelné číslem §$m§."),
        parts = parts,
        postup = TcLdrCondPostup,
        solution = solution,
        hint = tx("Najprv všetky riešenia s parametrom §k§. Kladnosť dá interval pre §k§, deliteľnosť §x§ lineárnu kongruenciu pre §k§."),
    )
}
