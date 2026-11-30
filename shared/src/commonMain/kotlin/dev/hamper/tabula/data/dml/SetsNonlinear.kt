package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.*
import dev.hamper.tabula.data.dsl.*
import kotlin.math.sqrt
import kotlin.random.Random

/*
 * Injectivity and surjectivity of a map that is not linear, as the past 2nd tests ask it: f(a,b) = 2^a·4^b on ℕ×ℕ (2024,
 * variant F, 2b, 6 b), f(m,n) = (m+n, m-n, mn) on ℤ² (3. 12. 2025, variant B, from a student's note), square roots on
 * (ℝ⁺)³ (5. 12. 2025, variant K, 2c; its transcription is unsure, the shape here is a variant of it), and the textbook's
 * n³+n and n²+n on ℤ (Skriptá, kapitola 5, after Definice 5.9). Each family proves its claims in words of the course
 * (balík kap. 5, "Dokázanie injektivity" to "Vyvrátenie surjektivity"), and every claim is checked on numbers when the
 * exercise is drawn: the counterexample's two points have one image, the point without a preimage has none in a box, an
 * injective map has no two points of one image in a box, the preimage formula of a surjective one gives the point back.
 */

private fun mm(s: String) = m(s)

/** One map: its definition as on the test, the two verdicts, the steps of each proof (under the method's two aims). */
internal class NlMap(
    val text: String, val src: String, val inj: Boolean, val sur: Boolean,
    /** One sentence why, for the choice's feedback. */
    val injWhy: String, val surWhy: String,
    val injSteps: SolutionScope.(Aim) -> Unit, val surSteps: SolutionScope.(Aim) -> Unit,
    /** The claims checked on numbers (true = they hold). */
    val check: () -> Boolean,
)

/** f applied to a variable or a tuple: "f(n)", "f(a,b)", never "f((a,b))". */
private fun at(v: String) = if (v.startsWith("(")) "f$v" else "f($v)"
private fun injDef(dom: String, v1: String, v2: String, eq: String) = Formula("(\\forall $v1,$v2\\in $dom)\\big(${at(v1)}=${at(v2)}\\Rightarrow $eq\\big)")
private fun surDef(cod: String, y: String, dom: String, x: String) = Formula("(\\forall $y\\in $cod)(\\exists $x\\in $dom)\\big(${at(x)}=$y\\big)")
private const val InjD = "Podľa Definície 5.9 je §f§ prosté, ak z rovnosti obrazov plynie rovnosť argumentov."
private const val SurD = "Podľa Definície 5.9 je §f§ na, ak každý prvok cieľa má vzor."

/** f(a,b) = p^a·q^b on ℕ×ℕ with q = p^k: the image depends on a + kb only (2024 F, 2b, there 2^a·4^b). */
private fun powerMap(r: Random): NlMap {
    val p = listOf(2L, 3L).random(r); val k = if (p == 2L) listOf(2, 3).random(r) else 2
    val q = miIpow(p, k)
    fun f(a: Int, b: Int) = miIpow(p, a) * miIpow(q, b)
    val dom = "\\mathbb{N}\\times\\mathbb{N}"
    return NlMap(
        "f:$dom\\to\\mathbb{N},\\quad f(a,b)=$p^{a}\\cdot $q^{b}", "Šablóna z písomky 2024 (variant F), príklad 2b",
        inj = false, sur = false,
        injWhy = "§f(${k + 1},1)=f(1,2)=${f(k + 1, 1)}§, dva rôzne body s rovnakým obrazom.",
        surWhy = "§1§ nemá vzor: §f(a,b)\\geq $p\\cdot $q>1§ pre všetky §a,b\\in\\mathbb{N}§.",
        injSteps = { aim ->
            aim(mm("$InjD Keďže §$q=${Terms.pow(p, k)}§, je §f(a,b)=$p^{a+${k}b}§: obraz závisí len od §a+${k}b§."), injDef(dom, "(a,b)", "(a',b')", "(a,b)=(a',b')"),
                Formula("f(a,b)=$p^{a}\\cdot($p^{$k})^{b}=$p^{a+${k}b}"))
            aim(mm("Dva rôzne body s rovnakým §a+${k}b=${2 * k + 1}§ majú rovnaký obraz. Zobrazenie **nie je** injektívne, protipríklad:"),
                Formula("f(${k + 1},1)=$p^{${k + 1}}\\cdot $q=${f(k + 1, 1)}=$p\\cdot $q^{2}=f(1,2),\\quad (${k + 1},1)\\neq(1,2)"))
        },
        surSteps = { aim ->
            aim(mm("$SurD Zvolím §1\\in\\mathbb{N}§ a ukážem, že ho nedá žiadna dvojica."), surDef("\\mathbb{N}", "y", dom, "(a,b)"))
            aim(mm("Pre všetky §a,b\\in\\mathbb{N}§ je §a\\geq 1§ aj §b\\geq 1§, preto §f(a,b)=$p^{a}\\cdot $q^{b}\\geq $p\\cdot $q=${p * q}>1§. Číslo §1§ teda vzor nemá a zobrazenie **nie je** surjektívne."))
        },
        check = { f(k + 1, 1) == f(1, 2) && (1..6).all { a -> (1..4).all { b -> f(a, b) != 1L } } },
    )
}

/** f(m,n) = (m+kn, m-kn, mn) on ℤ² (3. 12. 2025, variant B, 2: (m+n, m-n, mn)). */
private fun sumDiffMap(r: Random): NlMap {
    val k = listOf(1L, 1L, 2L, 3L).random(r)
    val kn = Terms.times(k, "n"); val kn2 = Terms.times(k, "n'")
    fun f(m: Long, n: Long) = Triple(m + k * n, m - k * n, m * n)
    return NlMap(
        "f:\\mathbb{Z}^{2}\\to\\mathbb{Z}^{3},\\quad f(m,n)=(m+$kn,m-$kn,mn)", "Šablóna z písomky 3. 12. 2025 (variant B), príklad 2",
        inj = true, sur = false,
        injWhy = "Z prvých dvoch zložiek sa dá §m§ aj §n§ dopočítať: ich súčet je §2m§, rozdiel §${Terms.times(2 * k, "n")}§.",
        surWhy = "§(0,1,0)§ nemá vzor: z prvých dvoch zložiek by bolo §2m=1§, a to v §\\mathbb{Z}§ nejde.",
        injSteps = { aim ->
            aim(mm("$InjD Z rovnosti obrazov plynú rovnosti zložiek; stačia prvé dve."), injDef("\\mathbb{Z}^{2}", "(m,n)", "(m',n')", "(m,n)=(m',n')"),
                Formula("f(m,n)=f(m',n')\\Rightarrow(m+$kn=m'+$kn2)\\wedge(m-$kn=m'-$kn2)"))
            aim(mm("Sčítaním rovníc §2m=2m'§, teda §m=m'§. Odčítaním §${Terms.times(2 * k, "n")}=${Terms.times(2 * k, "n'")}§ a §${2 * k}\\neq 0§, teda §n=n'§. Zobrazenie **je** injektívne."))
        },
        surSteps = { aim ->
            aim(mm("$SurD Zvolím §(0,1,0)\\in\\mathbb{Z}^{3}§ a ukážem, že ho nedá žiadna dvojica."), surDef("\\mathbb{Z}^{3}", "y", "\\mathbb{Z}^{2}", "(m,n)"),
                Formula("f(m,n)=(0,1,0)\\Rightarrow(m+$kn=0)\\wedge(m-$kn=1)\\Rightarrow 2m=1"))
            aim(mm("Rovnica §2m=1§ nemá riešenie v §\\mathbb{Z}§, bod §(0,1,0)§ teda vzor nemá a zobrazenie **nie je** surjektívne."))
        },
        check = {
            val box = (-6L..6L).flatMap { m -> (-6L..6L).map { n -> Pair(m, n) } }
            box.groupBy { f(it.first, it.second) }.all { it.value.size == 1 } && box.none { f(it.first, it.second) == Triple(0L, 1L, 0L) }
        },
    )
}

/** f(m,n) = (m+n, mn+c) on ℤ²: symmetric, so neither (a variant of the map of 3. 12. 2025, variant B). */
private fun symMap(r: Random): NlMap {
    val c = (-2L..2L).random(r)
    val second = Terms.sum("mn", if (c == 0L) "" else "$c")
    fun f(m: Long, n: Long) = Pair(m + n, m * n + c)
    return NlMap(
        "f:\\mathbb{Z}^{2}\\to\\mathbb{Z}^{2},\\quad f(m,n)=(m+n,$second)", "Obmena písomky 3. 12. 2025 (variant B), príklad 2",
        inj = false, sur = false,
        injWhy = "Predpis sa nezmení výmenou §m§ a §n§: §f(0,1)=f(1,0)=(1,$c)§.",
        surWhy = "§(0,${1 + c})§ nemá vzor: §m+n=0§ by dalo §mn=-m^2\\leq 0<1§.",
        injSteps = { aim ->
            aim(mm("$InjD Predpis sa výmenou §m§ a §n§ nezmení, to navádza na protipríklad."), injDef("\\mathbb{Z}^{2}", "(m,n)", "(m',n')", "(m,n)=(m',n')"))
            aim(mm("Zobrazenie **nie je** injektívne, protipríklad:"), Formula("f(0,1)=(1,${Terms.sum("0", "$c")})=f(1,0),\\quad(0,1)\\neq(1,0)"))
        },
        surSteps = { aim ->
            aim(mm("$SurD Zvolím §(0,${1 + c})\\in\\mathbb{Z}^{2}§ a ukážem, že ho nedá žiadna dvojica."), surDef("\\mathbb{Z}^{2}", "y", "\\mathbb{Z}^{2}", "(m,n)"),
                Formula("f(m,n)=(0,${1 + c})\\Rightarrow(m+n=0)\\wedge(${second}=${1 + c})\\Rightarrow n=-m\\wedge mn=1"))
            aim(mm("Z §n=-m§ je §mn=-m^2\\leq 0§, teda nikdy §1§. Bod §(0,${1 + c})§ vzor nemá a zobrazenie **nie je** surjektívne."))
        },
        check = { f(0, 1) == f(1, 0) && (-8L..8L).none { m -> (-8L..8L).any { n -> f(m, n) == Pair(0L, 1 + c) } } },
    )
}

/** f(n) = n³+kn on ℤ (the textbook's n³+n): injective by factoring, 1 has no preimage. */
private fun cubeMap(r: Random): NlMap {
    val k = (1L..3L).random(r)
    val kn = Terms.times(k, "n")
    fun f(n: Long) = n * n * n + k * n
    return NlMap(
        "f:\\mathbb{Z}\\to\\mathbb{Z},\\quad f(n)=n^{3}+$kn", "Skriptá, kapitola 5, príklad za Definíciou 5.9 (§n^3+n§)",
        inj = true, sur = false,
        injWhy = "§f(m)-f(n)=(m-n)(m^2+mn+n^2+$k)§ a druhý činiteľ nie je nikdy nulový.",
        surWhy = "§1§ nemá vzor: z §n(n^2+$k)=1§ by §n\\mid 1§, ale §f(1)=${f(1)}§ a §f(-1)=${f(-1)}§.",
        injSteps = { aim ->
            aim(mm("$InjD Rovnosť obrazov upravím na súčin."), injDef("\\mathbb{Z}", "m", "n", "m=n"),
                Formula("f(m)=f(n)\\Leftrightarrow m^{3}-n^{3}+${Terms.times(k, "(m-n)")}=0\\Leftrightarrow(m-n)(m^{2}+mn+n^{2}+$k)=0"))
            aim(mm("Druhý činiteľ ako kvadratický výraz v §m§ má diskriminant §n^2-4(n^2+$k)=-3n^2-${4 * k}<0§, preto nie je nulový pre žiadne §m§. Ostáva §m-n=0§, teda §m=n§. Zobrazenie **je** injektívne."))
        },
        surSteps = { aim ->
            aim(mm("$SurD Zvolím §1\\in\\mathbb{Z}§ a ukážem, že ho nedá žiadne celé §n§."), surDef("\\mathbb{Z}", "y", "\\mathbb{Z}", "n"),
                Formula("f(n)=1\\Leftrightarrow n(n^{2}+$k)=1"))
            aim(mm("Súčin celých čísel je §1§, teda §n\\mid 1§ a §n\\in\\{1,-1\\}§. Ale §f(1)=${f(1)}§ a §f(-1)=${f(-1)}§, ani jedno nie je §1§. Bod §1§ vzor nemá a zobrazenie **nie je** surjektívne."))
        },
        check = { (-20L..20L).groupBy { f(it) }.all { it.value.size == 1 } && (-20L..20L).none { f(it) == 1L } },
    )
}

/** f(n) = n²+kn on ℤ, k odd (the textbook's n²+n): f(0) = f(-k), and every value is even. */
private fun squareMap(r: Random): NlMap {
    val k = listOf(1L, 3L, 5L).random(r)
    val kn = Terms.times(k, "n")
    fun f(n: Long) = n * n + k * n
    return NlMap(
        "f:\\mathbb{Z}\\to\\mathbb{Z},\\quad f(n)=n^{2}+$kn", "Skriptá, kapitola 5, príklad za Definíciou 5.9 (§n^2+n§)",
        inj = false, sur = false,
        injWhy = "§f(0)=f(-$k)=0§, dva rôzne body s rovnakým obrazom.",
        surWhy = "§1§ nemá vzor: §f(n)=n(n+$k)§ je vždy párne.",
        injSteps = { aim ->
            aim(mm("$InjD Rovnosť obrazov rozložím: §f(n)=n(n+$k)§ je nula pre §n=0§ aj §n=-$k§."), injDef("\\mathbb{Z}", "m", "n", "m=n"))
            aim(mm("Zobrazenie **nie je** injektívne, protipríklad:"), Formula("f(0)=0=(-$k)^{2}+$k\\cdot(-$k)=f(-$k),\\quad 0\\neq -$k"))
        },
        surSteps = { aim ->
            aim(mm("$SurD Zvolím §1\\in\\mathbb{Z}§ a ukážem, že ho nedá žiadne celé §n§."), surDef("\\mathbb{Z}", "y", "\\mathbb{Z}", "n"), Formula("f(n)=n(n+$k)"))
            aim(mm("Číslo §$k§ je nepárne, preto §n§ a §n+$k§ majú rôznu paritu: jedno z nich je párne. Súčin §n(n+$k)§ je teda vždy párny, nepárne §1§ vzor nemá a zobrazenie **nie je** surjektívne."))
        },
        check = { f(0) == f(-k) && (-30L..30L).all { f(it) % 2 == 0L } },
    )
}

/** f(x,y,z) = (√(yz), √(xz), √(xy)) on (ℝ⁺)³: a bijection (a variant of 5. 12. 2025, variant K, 2c). */
private fun rootMap(@Suppress("UNUSED_PARAMETER") r: Random): NlMap {
    val sp = "(\\mathbb{R}^{+})^{3}"
    fun f(x: Double, y: Double, z: Double) = listOf(sqrt(y * z), sqrt(x * z), sqrt(x * y))
    return NlMap(
        "f:$sp\\to $sp,\\quad f(x,y,z)=(\\sqrt{yz},\\sqrt{xz},\\sqrt{xy})", "Obmena písomky 5. 12. 2025 (variant K), príklad 2c",
        inj = true, sur = true,
        injWhy = "Zo zložiek sa dá dopočítať §xyz§ a z neho každá neznáma.",
        surWhy = "Ku každému §(a,b,c)§ je vzor §\\big(\\frac{bc}{a},\\frac{ac}{b},\\frac{ab}{c}\\big)§, kladný.",
        injSteps = { aim ->
            aim(mm("$InjD Zložky sú kladné, rovnosť zložiek môžem umocniť."), injDef(sp, "(x,y,z)", "(x',y',z')", "(x,y,z)=(x',y',z')"),
                Formula("f(x,y,z)=f(x',y',z')\\Rightarrow(yz=y'z')\\wedge(xz=x'z')\\wedge(xy=x'y')"))
            aim(mm("Vynásobením §(xyz)^2=(x'y'z')^2§, a keďže sú obe kladné, §xyz=x'y'z'§. Vydelením rovnosťou §yz=y'z'§ je §x=x'§, podobne §y=y'§, §z=z'§. Zobrazenie **je** injektívne."))
        },
        surSteps = { aim ->
            aim(mm("$SurD K ľubovoľnému §(a,b,c)\\in $sp§ hľadám kladné §x,y,z§ s §yz=a^2§, §xz=b^2§, §xy=c^2§."), surDef(sp, "(a,b,c)", sp, "(x,y,z)"),
                Formula("(x,y,z)=\\Big(\\frac{bc}{a},\\frac{ac}{b},\\frac{ab}{c}\\Big)\\in $sp"))
            aim(mm("Overenie: §\\sqrt{yz}=\\sqrt{\\frac{ac}{b}\\cdot\\frac{ab}{c}}=\\sqrt{a^2}=a§, lebo §a>0§; podobne druhá zložka §b§ a tretia §c§. Zobrazenie **je** surjektívne."))
        },
        check = {
            val pts = listOf(Triple(1.0, 2.0, 3.0), Triple(0.5, 4.0, 7.0), Triple(2.0, 2.0, 0.25))
            pts.all { (a, b, c) -> f(b * c / a, a * c / b, a * b / c).zip(listOf(a, b, c)).all { (u, v) -> kotlin.math.abs(u - v) < 1e-9 } }
        },
    )
}

/** Every family, the test's own shapes twice. */
private val NlFamilies: List<(Random) -> NlMap> = listOf(::powerMap, ::powerMap, ::sumDiffMap, ::sumDiffMap, ::symMap, ::cubeMap, ::squareMap, ::rootMap)

/** Injectivity and surjectivity of a map that is not linear (template dml-mz-injsurj, as its affine maps). */
fun nonlinearExercise(r: Random): Exercise = nonlinearExercise(NlFamilies.random(r)(r))

internal fun nonlinearExercise(f: NlMap): Exercise {
    check(f.check()) { "the claims of ${f.text} do not hold on numbers" }
    val sol = InjSurjPostup.solve { f.injSteps(this, InjSurjPostup[0]); f.surSteps(this, InjSurjPostup[1]) }
    val yn = listOf("Áno", "Nie")
    return Exercise(
        "dml-mz-injsurj", "Injektivita a surjektivita", f.src,
        mm("Vyšetřete injektivitu a surjektivitu zobrazení §${f.text}§. $InjSurjAsk"),
        parts = listOf(
            // a right answer does not give the proof away: the witness is the paper's to find (the model shows it after)
            { _ -> Part(mm("Je §f§ injektívne?"), Answer.Choice(yn, if (f.inj) 0 else 1, mm(if (f.inj) "Áno. ${f.injWhy}" else "Nie. ${f.injWhy}"),
                mapOf((if (f.inj) 1 else 0) to mm(if (f.inj) "Protipríklad neexistuje. ${f.injWhy}" else "Nie je. ${f.injWhy}"))),
                after = mm(if (f.inj) "Na papieri to dokážeš z definície." else "Na papieri nájdeš dva rôzne prvky s rovnakým obrazom."),
                hint = mm("Z §f(u)=f(v)§ skús odvodiť §u=v§. Ak to nejde, hľadaj dva rôzne prvky s rovnakým obrazom."), aim = 0) },
            { _ -> Part(mm("Je §f§ surjektívne?"), Answer.Choice(yn, if (f.sur) 0 else 1, mm(if (f.sur) "Áno. ${f.surWhy}" else "Nie. ${f.surWhy}"),
                mapOf((if (f.sur) 1 else 0) to mm(if (f.sur) "Je. ${f.surWhy}" else "Nie je. ${f.surWhy}"))),
                after = mm(if (f.sur) "Na papieri vyjadríš vzor ľubovoľného prvku cieľa." else "Na papieri nájdeš prvok cieľa a ukážeš, že ho nedá žiadny prvok."),
                hint = mm("Z §f(x)=y§ skús vyjadriť vzor pre ľubovoľné §y§ a over, či leží v definičnom obore."), aim = 1) },
            injSurjPaper(sol, f.inj, f.sur),
        ),
        postup = InjSurjPostup,
        solution = { sol },
        hint = mm("Injektivita: z §f(u)=f(v)§ odvoď §u=v§. Surjektivita: z §f(x)=y§ vyjadri vzor a pozri, či je v definičnom obore."),
    )
}
