package dev.hamper.tabula.data.dml

import dev.hamper.tabula.compat.JMath
import dev.hamper.tabula.la.Frac
import dev.hamper.tabula.data.*
import kotlin.random.Random

/*
 * For which n an inequality of the textbook's shapes holds (Cvičení 4.3 b) n! against a power, d) a power against a
 * polynomial), asked in the words of the tests ("Určete pro která všechna přirozená čísla n platí následující
 * nerovnost. Vaše tvrzení pak dokažte matematickou indukcí"): the first values show where the inequality starts to
 * hold, weak induction proves it from there. No paper drew these shapes: the tests asked it of a sum (5. 12. 2024,
 * variant H, Σ 1/i² < (n−1)/(n+1)) and of a recurrence (5. 1. 2026, Ř), neither drawn here. Only families whose step
 * closes by one clean estimate valid for every n from the threshold are drawn:
 *   b^n > n^2 + c    (b = 2, 3)   b·(n^2 + c) = (n+1)^2 + c + R(n), R(n) ≥ 0 for every n ≥ 0
 *   2^n > a·n + c                 2(an + c) = a(n+1) + c + a(n-1) + c, which is ≥ a(n+1) + c for n ≥ 1
 *   3^n > n^3 + c                 3n^3 + 3c ≥ n^3 + 6n^2 + 3c ≥ (n+1)^3 + c for n ≥ 3
 *   n! > b^n + c     (b = 2, 3)   (n+1)(b^n + c) = b^{n+1} + (n+1-b)·b^n + (n+1)c ≥ b^{n+1} + c for n ≥ b-1
 * A task is drawn only when the inequality fails for every n of the domain below the threshold and the step is valid
 * from it, so "exactly for n ≥ n0" is the whole answer (InductionIneqTest checks it against brute force).
 */

private fun tx(s: String) = s.replace('§', '$')

/** For which n an inequality holds, then weak induction from the threshold (Cvičení 4.3 b) and d)). */
val MiIneqPostup = postup(
    "Prvé hodnoty a odhad" to "Dosaď malé §n§ a nájdi, od ktorého §n_0§ nerovnosť platí; odhad zapíš ako §V(n)§ pre §n\\geq n_0§.",
    "Základný krok (ZK)" to "Over §V(n_0)§: obe strany zvlášť ako čísla.",
    "Indukčný krok (IK)" to "Ľavú stranu §V(n+1)§ vyjadri cez ľavú stranu §V(n)§, použi IP a zvyšok odhadni algebrou platnou pre §n\\geq n_0§.",
    "Záver" to "Podľa slabého princípu MI platí §V(n)§ pre všetky §n\\geq n_0§; pre menšie §n§ nie, to ukázali prvé hodnoty.",
)

enum class MiIneqKind { PowQuad, PowLin, PowCube, Fact }

/**
 * [kind] with its numbers: PowQuad b^n > n^2 + c, PowLin 2^n > a·n + c, PowCube 3^n > n^3 + c, Fact n! > b^n + c.
 * [zero]: n ∈ ℕ_0 (else ℕ = {1, 2, …}, as the course has it); [n0] the threshold.
 */
data class MiIneqTask(val kind: MiIneqKind, val b: Long, val a: Long, val c: Long, val zero: Boolean, val n0: Int) {
    val first get() = if (zero) 0 else 1

    fun left(n: Int): Long = when (kind) {
        MiIneqKind.Fact -> (1..n).fold(1L) { acc, k -> JMath.multiplyExact(acc, k.toLong()) }
        else -> miIpow(b, n)
    }

    fun right(n: Int): Long {
        val nl = n.toLong()
        return when (kind) {
            MiIneqKind.PowQuad -> nl * nl + c
            MiIneqKind.PowLin -> a * nl + c
            MiIneqKind.PowCube -> nl * nl * nl + c
            MiIneqKind.Fact -> miIpow(b, n) + c
        }
    }

    fun holds(n: Int) = left(n) > right(n)

    /** From which n the step's estimate is valid. */
    val stepFrom: Int get() = when (kind) {
        MiIneqKind.PowQuad -> 0
        MiIneqKind.PowLin -> 1
        MiIneqKind.PowCube -> 3
        MiIneqKind.Fact -> (b - 1).toInt()
    }
}

/** The first n of the domain from which the inequality holds for good, when every n below it fails; else null. */
internal fun miIneqThreshold(kind: MiIneqKind, b: Long, a: Long, c: Long, zero: Boolean): Int? {
    val t = MiIneqTask(kind, b, a, c, zero, 0)
    val n0 = (t.first..12).firstOrNull { t.holds(it) } ?: return null
    return n0.takeIf { it >= t.stepFrom && it >= 2 }
}

fun miIneqTask(r: Random): MiIneqTask {
    while (true) {
        val roll = r.nextInt(20)
        val zero = r.nextInt(3) == 0
        val draft = when {
            roll < 6 -> MiIneqTask(MiIneqKind.PowQuad, 2, 0, r.nextLong(2, 31), zero, 0)
            roll < 8 -> MiIneqTask(MiIneqKind.PowQuad, 3, 0, r.nextLong(2, 41), zero, 0)
            roll < 12 -> MiIneqTask(MiIneqKind.PowLin, 2, r.nextLong(2, 9), r.nextLong(0, 13), zero, 0)
            roll < 15 -> MiIneqTask(MiIneqKind.PowCube, 3, 0, r.nextLong(2, 31), zero, 0)
            roll < 18 -> MiIneqTask(MiIneqKind.Fact, 2, 0, r.nextLong(0, 21), zero, 0)
            else -> MiIneqTask(MiIneqKind.Fact, 3, 0, r.nextLong(0, 11), zero, 0)
        }
        val n0 = miIneqThreshold(draft.kind, draft.b, draft.a, draft.c, zero) ?: continue
        if (n0 > 7) continue
        return draft.copy(n0 = n0)
    }
}

/** The left side at [v] ("n", "n+1"). */
private fun MiIneqTask.leftTex(v: String): String = when (kind) {
    MiIneqKind.Fact -> if (v == "n") "n!" else "($v)!"
    else -> Terms.pow(b, v)
}

/** The right side at [v] ("n", "n+1"). */
private fun MiIneqTask.rightTex(v: String): String {
    val x = if (v == "n") "n" else "($v)"
    return when (kind) {
        MiIneqKind.PowQuad -> Terms.sum("$x^2", "$c")
        MiIneqKind.PowLin -> Terms.sum(Terms.times(a, x), "$c")
        MiIneqKind.PowCube -> Terms.sum("$x^3", "$c")
        MiIneqKind.Fact -> Terms.sum(Terms.pow(b, v), "$c")
    }
}

/** The claim V(n). */
fun miIneqClaim(t: MiIneqTask) = t.leftTex("n") + ">" + t.rightTex("n")

/** The IP multiplied by the step's factor, as written in the step ("2\cdot 2^{n}>2(n^2+2)"). */
private fun MiIneqTask.ipTimes(): String = when (kind) {
    MiIneqKind.Fact -> "(n+1)\\cdot n!\\stackrel{IP}{>}(n+1)" + (if (c == 0L) "\\cdot " + Terms.pow(b, "n") else "(" + rightTex("n") + ")")
    else -> "$b\\cdot " + Terms.pow(b, "n") + "\\stackrel{IP}{>}" + b + "(" + rightTex("n") + ")"
}

/** The step: the chain of (in)equalities from the left side of V(n+1) to its right side, and why the last estimate holds. */
private fun MiIneqTask.stepChain(): Pair<String, String> {
    val goal = rightTex("n+1")
    return when (kind) {
        MiIneqKind.PowQuad -> {
            val expanded = Terms.sum(Terms.times(b, "n^2"), "${b * c}")
            val rest = if (b == 2L) Terms.sum("(n-1)^2", "${c - 2}") else Terms.sum("2n(n-1)", "${2 * c - 1}")
            val why = if (b == 2L) (if (c == 2L) "§(n-1)^2\\geq 0§" else "§(n-1)^2\\geq 0§ a §${c - 2}>0§") else "§2n(n-1)\\geq 0§ pre celé §n\\geq 0§ a §${2 * c - 1}>0§"
            ("${leftTex("n+1")}=$b\\cdot ${Terms.pow(b, "n")}\\stackrel{IP}{>}$b(${rightTex("n")})=$expanded=$goal+$rest\\geq $goal") to
                tx("Posledný odhad: zvyšok §$rest§ je nezáporný, lebo $why. Že §$expanded=$goal+$rest§, overíš roznásobením.")
        }
        MiIneqKind.PowLin -> {
            val expanded = Terms.sum(Terms.times(2 * a, "n"), "${2 * c}")
            val rest = Terms.sum(Terms.times(a, "(n-1)"), "$c")
            ("${leftTex("n+1")}=2\\cdot 2^{n}\\stackrel{IP}{>}2(${rightTex("n")})=$expanded=$goal+$rest\\geq $goal") to
                tx("Posledný odhad: §$rest\\geq 0§, lebo §n\\geq $n0\\geq 1§, teda §n-1\\geq 0§.")
        }
        MiIneqKind.PowCube -> {
            val c3 = Terms.sum("2n^3", "${3 * c}")
            ("${leftTex("n+1")}=3\\cdot 3^{n}\\stackrel{IP}{>}3(${rightTex("n")})=n^3+$c3\\geq " + Terms.sum("n^3", "6n^2", "${3 * c}") + "\\geq " + (if (c > 0) "(n^3+3n^2+3n+1)+$c" else "n^3+3n^2+3n+1") + "=$goal") to
                tx("Prvý odhad: §2n^3\\geq 6n^2§, lebo §n\\geq 3§. Druhý: §6n^2=3n^2+3n^2§ a §3n^2\\geq 3n+1§, lebo §3n(n-1)\\geq 6>1§ pre §n\\geq 2§" + (if (c > 0) "; navyše §${3 * c}\\geq $c§." else "."))
        }
        MiIneqKind.Fact -> {
            val pn = Terms.pow(b, "n")
            val spare = if (b == 2L) "(n-1)\\cdot $pn" else "(n-2)\\cdot $pn"
            val split = if (c == 0L) "$b\\cdot $pn+$spare" else "$b\\cdot $pn+$spare+(n+1)\\cdot $c"
            ("${leftTex("n+1")}=" + ipTimes() + "=" + split + "\\geq " + Terms.pow(b, "n+1") + (if (c == 0L) "" else "+$c")) to
                tx("Rozpísal som §n+1=$b+(n${if (b == 2L) "-1" else "-2"})§. Posledný odhad: §$spare\\geq 0§, lebo §n\\geq $n0\\geq ${b - 1}§" + (if (c > 0) ", a §(n+1)\\cdot $c\\geq $c§." else "."))
        }
    }
}

fun miIneq(t: MiIneqTask): Exercise {
    val n0 = t.n0
    val claim = miIneqClaim(t)
    val domain = if (t.zero) "\\mathbb{N}_0" else "\\mathbb{N}"
    val below = (t.first until n0).toList()
    val belowTex = when (below.size) {
        1 -> "n=${below[0]}"
        2 -> "n=${below[0]},${below[1]}"
        else -> "n=${below[0]},\\dots,${below.last()}"
    }
    fun cmp(n: Int) = "n=$n:\\quad ${t.left(n)}" + (if (t.holds(n)) ">" else "\\leq ") + "${t.right(n)}"
    val (chain, chainWhy) = t.stepChain()
    val look = listOf(
        "Prvé hodnoty a odpoveď: práve pre §n\\geq $n0§, pre §$belowTex§ nie",
        "ZK pre §n=$n0§: §${t.left(n0)}>${t.right(n0)}§",
        "IP §V(n)§ pre pevné ľubovoľné §n\\geq $n0§ a cieľ §V(n+1)§",
        "Odhad §${t.leftTex("n+1")}>\\dots\\geq ${t.rightTex("n+1")}§ s vyznačeným IP a zdôvodneným zvyškom",
        "Záver podľa slabého princípu MI",
    )
    // split like the rubric of the sum inequality of 5. 12. 2024 (H) in Induction.kt, scaled to 10: the step with the IP marked carries the most
    val rubric = look.zip(listOf(2, 1, 2, 4, 1)).map { (s, p) -> Rubric(tx(s), p, "dml-mi-nerovnost") }
    val (first, zk, ik, end) = MiIneqPostup
    val sol = MiIneqPostup.solve {
        first(tx("Dosadím prvé §n\\in $domain§ a porovnám obe strany ako čísla."), (t.first..n0).map { Formula(cmp(it)) })
        first(tx("Pre §$belowTex§ nerovnosť neplatí. Od §n=$n0§ odhadujem, že platí stále, a dokážem to slabou indukciou ako výrok §V(n)§ pre §n\\geq $n0§."), claim)
        zk(tx("Pre §n=$n0§ je ľavá strana §${t.left(n0)}§ a pravá §${t.right(n0)}§, nerovnosť platí."), "${t.left(n0)}>${t.right(n0)}")
        ik(tx("Nech §n\\geq $n0§ je pevné ľubovoľné a platí §V(n)§ (IP). Dokazujem §V(n+1)§, teda implikáciu §V(n)\\Rightarrow V(n+1)§."), "${t.leftTex("n+1")}>${t.rightTex("n+1")}")
        ik(tx("Ľavú stranu vyjadrím cez §${t.leftTex("n")}§ a IP vynásobím kladným §${if (t.kind == MiIneqKind.Fact) "n+1" else "${t.b}"}§; ostrá nerovnosť ostane."), Formula(chain, chainWhy))
        ik(tx("Vyšlo §${t.leftTex("n+1")}>${t.rightTex("n+1")}§, teda §V(n+1)§."))
        end(tx("Podľa slabého princípu MI platí §$claim§ pre všetky §n\\geq $n0§; pre §$belowTex§ nie. Odpoveď: práve pre §n\\geq $n0§."))
    }
    val factor = if (t.kind == MiIneqKind.Fact) "n+1" else "${t.b}"
    val ipOpt = t.ipTimes().replace("\\stackrel{IP}{>}", ">")
    val algebraOpt = when (t.kind) {
        MiIneqKind.Fact -> "(n+1)(" + t.rightTex("n") + ")\\geq " + t.rightTex("n+1")
        else -> "${t.b}(" + t.rightTex("n") + ")\\geq " + t.rightTex("n+1")
    }
    val unfoldOpt = t.leftTex("n+1") + "=" + (if (t.kind == MiIneqKind.Fact) "(n+1)\\cdot n!" else "${t.b}\\cdot " + Terms.pow(t.b, "n"))
    val order = listOf(0, 1, 2).shuffled(Random(t.hashCode()))
    val opts = listOf(ipOpt, algebraOpt, unfoldOpt).let { o -> order.map { tx("§${o[it]}§") } }
    return Exercise(
        "dml-mi-nerovnost", tx("Pre ktoré §n§ platí nerovnosť"), "Skriptá, Cvičení 4.3 b) a d)",
        tx(if (t.zero) "Určete pro která všechna čísla §n\\in\\mathbb{N}_0§ platí následující nerovnost. Vaše tvrzení pak dokažte matematickou indukcí. §$claim§. Nezapomeňte uvést, jak vypadá Váš indukční krok, a kde využíváte indukční předpoklad."
            else "Určete pro která všechna přirozená čísla §n§ platí následující nerovnost. Vaše tvrzení pak dokažte matematickou indukcí. §$claim§. Nezapomeňte uvést, jak vypadá Váš indukční krok, a kde využíváte indukční předpoklad."),
        parts = listOf(
            { _ -> Part(tx("Nerovnosť platí práve pre všetky §n\\geq n_0§; zadaj §n_0§."), Answer.Numbers(listOf("n_0"), null, listOf(Frac.of(n0.toLong())), tx("§n_0=$n0§"), diagnose = { g ->
                val v = g[0].let { if (it.isInt && it.num in -1000L..1000L) it.num.toInt() else Int.MIN_VALUE }
                tx(when {
                    v in t.first until n0 && t.left(v) == t.right(v) -> "Pre §n=$v§ sa strany rovnajú, §${t.left(v)}=${t.right(v)}§; ostrá nerovnosť neplatí."
                    v in t.first until n0 -> "Pre §n=$v§ ešte neplatí: §${t.left(v)}\\leq ${t.right(v)}§."
                    v in n0 + 1..n0 + 6 -> "Už pre §n=$n0§ platí: §${t.left(n0)}>${t.right(n0)}§."
                    v != Int.MIN_VALUE && v < t.first -> if (t.zero) "§n§ je z §\\mathbb{N}_0§, najmenšie je §0§; tam §${t.left(0)}\\leq ${t.right(0)}§." else "Prirodzené čísla začínajú §1§; nula do §\\mathbb{N}§ nepatrí."
                    else -> "Dosaď §n=${t.first},${t.first + 1},\\dots§ a porovnaj obe strany. Prvé §n§, kde ľavá strana vyhrá, je §$n0§."
                })
            }), aim = 0, hint = tx("Spočítaj obe strany pre §n=${t.first},${t.first + 1},\\dots§ ako čísla. Hľadaj prvé §n§, kde je ľavá strana väčšia.")) },
            { _ -> Part(tx("V indukčnom kroku: kde sa použije IP?"), Answer.Choice(opts, order.indexOf(0),
                tx("IP je §V(n)§, teda §$claim§; vynásobený kladným §$factor§ dá §$ipOpt§. To je miesto, kde ho vyznačíš."),
                mapOf(
                    order.indexOf(1) to tx("Toto je algebraický odhad bez IP: platí pre §n\\geq ${t.stepFrom}§ sám od seba. Bez IP by si ale nemal ako sa dostať od §${t.leftTex("n+1")}§ k nemu."),
                    order.indexOf(2) to tx("Toto je len rozpísanie ľavej strany, platí pre každé §n§. IP prichádza hneď potom, keď §${t.leftTex("n")}§ nahradíš menším výrazom."),
                )), aim = 2, hint = tx("IP hovorí niečo o §${t.leftTex("n")}§. Kde sa v kroku §${t.leftTex("n")}§ odhaduje?")) },
            { _ -> Part(tx("Na papier: celý dôkaz s prvými hodnotami, ZK pre §n=$n0§, krokom s vyznačeným IP a záverom."), paperOf(sol, rubric,
                tx("Odpoveď potrebuje aj to, prečo pre §$belowTex§ nerovnosť neplatí, a krok s odhadom zvyšku. ZK je §n=$n0§, nie §n=${t.first}§.")),
                aim = 2, hint = tx("ZK §n=$n0§; v kroku §${t.leftTex("n+1")}=${if (t.kind == MiIneqKind.Fact) "(n+1)\\cdot n!" else "${t.b}\\cdot " + Terms.pow(t.b, "n")}§ a IP.")) },
        ),
        postup = MiIneqPostup,
        solution = { _ -> sol },
        hint = tx("Najprv prvé hodnoty: od ktorého §n§ platí? Potom slabá indukcia od neho, IP vynásobený kladným číslom."),
    )
}
