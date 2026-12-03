package dev.hamper.tabula.snap

import androidx.compose.runtime.CompositionLocalProvider
import dev.hamper.tabula.data.Generators
import dev.hamper.tabula.screens.CelyPriklad
import dev.hamper.tabula.screens.ExerciseView
import dev.hamper.tabula.screens.FotkyNacviku
import dev.hamper.tabula.screens.Frame
import dev.hamper.tabula.screens.MockRunScreen
import dev.hamper.tabula.screens.NacvikZFotiek
import dev.hamper.tabula.screens.paperById
import dev.hamper.tabula.state.LocalStore
import dev.hamper.tabula.state.MemoryStateFile
import dev.hamper.tabula.state.Store
import dev.hamper.tabula.tutor.LocalTutor
import dev.hamper.tabula.tutor.UkazkaCele
import dev.hamper.tabula.tutor.UkazkovyTutor
import org.junit.Test
import kotlin.random.Random

/**
 * The whole solution on paper (screens/CeleRiesenie.kt) with a fake model and the real app checks and rules: the
 * problem with the photo offered, the marked paper, the typed way, a timed test with photos and its grading.
 * `./gradlew :app:snap -Psnap.test=CeleShots -Psnap.theme=light,dark -Psnap.height=2600 -Psnap.out=<dir>`.
 */
class CeleShots : Shots() {
    /** The system of congruences of the 2nd test, seed 1: 21x ≡ 0 (mod 54), 76x ≡ 4 (mod 83). */
    private val ex get() = Generators.getValue("dml-tc-combo")(Random(1))

    /** A student's paper for it, right all through, with "=" written once where "≡" belongs. */
    internal val prepis = """{"strany":[{"strana":1,"citatelnost":"ok","otocenie":0,"problem":null}],"riadky":[
        "1) ${'$'}21x\\equiv 0\\pmod{54}${'$'}, ${'$'}\\gcd(21,54)=3${'$'} a ${'$'}3\\mid 0${'$'}",
        "${'$'}7x\\equiv 0\\pmod{18}${'$'} (krátim 3 aj modul)",
        "${'$'}\\gcd(7,18)=1\\Rightarrow x=0\\pmod{18}${'$'}",
        "2) ${'$'}76x\\equiv 4\\pmod{83}${'$'}, ${'$'}\\gcd(76,83)=1${'$'}",
        "REA: ${'$'}83=1\\cdot 76+7${'$'}, ${'$'}76=10\\cdot 7+6${'$'}, ${'$'}7=1\\cdot 6+1${'$'}",
        "${'$'}1=11\\cdot 7-76=11\\cdot 83-12\\cdot 76${'$'}",
        "${'$'}76^{-1}\\equiv -12\\equiv 71\\pmod{83}${'$'}",
        "${'$'}x\\equiv 4\\cdot 71=284\\equiv 35\\pmod{83}${'$'}",
        "3) ${'$'}\\gcd(18,83)=1${'$'}, ČVZ: jediné riešenie mod ${'$'}1494${'$'}",
        "${'$'}x=18t${'$'}: ${'$'}18t\\equiv 35\\pmod{83}${'$'}, ${'$'}18^{-1}\\equiv 60${'$'}",
        "${'$'}t\\equiv 35\\cdot 60=2100\\equiv 25\\pmod{83}${'$'}",
        "${'$'}x\\equiv 18\\cdot 25=450\\pmod{1494}${'$'}",
        "Najväčšie záporné: ${'$'}450-1494=-1044${'$'}"],
        "nejasne":[],"ine_zadanie":false,
        "hodnoty":[{"polozka":0,"hodnoty":["0","18"],"volba":null,"riadok":3},{"polozka":1,"hodnoty":["35","83"],"volba":null,"riadok":8},
            {"polozka":2,"hodnoty":["450","1494"],"volba":null,"riadok":12},{"polozka":3,"hodnoty":["-1044"],"volba":null,"riadok":13}],
        "vypocty":[{"riadok":1,"zapis":"gcd(21,54) = 3"},{"riadok":5,"zapis":"83 = 1*76 + 7"},{"riadok":5,"zapis":"76 = 10*7 + 6"},{"riadok":5,"zapis":"7 = 1*6 + 1"},
            {"riadok":6,"zapis":"1 = 11*83 - 12*76"},{"riadok":8,"zapis":"4*71 = 284"},{"riadok":8,"zapis":"284 ≡ 35 (mod 83)"},{"riadok":10,"zapis":"18*60 ≡ 1 (mod 83)"},
            {"riadok":11,"zapis":"35*60 = 2100"},{"riadok":11,"zapis":"2100 ≡ 25 (mod 83)"},{"riadok":12,"zapis":"18*25 = 450"},{"riadok":13,"zapis":"450 - 1494 = -1044"}]}"""

    internal val hodnotenie = """{"citatelne":"ano","riadky":[
        {"riadok":1,"strhy":[{"kod":"tc.rovnost","kde":[3],"preco":"Má byť ${'$'}x\\equiv 0\\pmod{18}${'$'}, nie „${'$'}x=0${'$'}“."}]},
        {"riadok":2,"strhy":[]},{"riadok":3,"strhy":[]},{"riadok":4,"strhy":[]}],
        "zhrnutie":"Bod ťa stálo „${'$'}x=0\\pmod{18}${'$'}“: kongruenciu píš vždy so symbolom ${'$'}\\equiv${'$'}."}"""

    private fun tutor() = UkazkovyTutor("", vyvojar = false, prepisCely = prepis, hodnotenieCele = hodnotenie)
    private fun store() = Store(MemoryStateFile()).also { it.strhy["tc.rovnost"] = 2 }
    private val frame = Frame(0, 0, {}, {}, "Zavrieť príklad")

    /** The problem as it opens: the task and the photo first, typing the parts second. */
    @Test fun ponuka() = shoot("cele-ponuka") {
        CompositionLocalProvider(LocalTutor provides tutor()) { ExerciseView(ex, solo = false, frame = frame, doneLabel = "Hotovo", onNew = { _, _ -> }) { _, _ -> } }
    }

    /** LA1 since 1. 12.: a type with its rubric opens with the photo too. */
    @Test fun la1Ponuka() = shoot("cele-la1-ponuka") {
        CompositionLocalProvider(LocalTutor provides tutor()) { ExerciseView(Generators.getValue("la1-k4-solve")(Random(1)), solo = false, frame = frame, doneLabel = "Hotovo", onNew = { _, _ -> }) { _, _ -> } }
    }

    /** A type that asks some things only in its parts (the sets of an image): its questions stand under the task. */
    @Test fun sipkyPonuka() = shoot("cele-sipky-ponuka") {
        CompositionLocalProvider(LocalTutor provides tutor()) { ExerciseView(Generators.getValue("dml-mz-sipky")(Random(1)), solo = false, frame = frame, doneLabel = "Hotovo", onNew = { _, _ -> }) { _, _ -> } }
    }

    /**
     * The photographed paper graded, read without regions (an older model): the points and the summary, the photo
     * without a mark, the deduction in the list under it, what the app recomputed.
     */
    @Test fun verdikt() = shoot("cele-verdikt") {
        CompositionLocalProvider(LocalTutor provides tutor(), LocalStore provides store()) {
            CelyPriklad(ex, false, frame, "Hotovo", { _, _ -> }, null, {}, {}, otvorFotak = true) { _, _ -> }
        }
    }

    /** The stand-in page with its regions: the deduction marked on the photo, a pin that opens it. */
    @Test fun verdiktZnacka() = shoot("cele-verdikt-znacka") {
        CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false), LocalStore provides store()) {
            CelyPriklad(ex, false, frame, "Hotovo", { _, _ -> }, null, {}, {}, otvorFotak = true) { _, _ -> }
        }
    }

    /** A photo nobody can read: nothing counted, the photo shown, a retake offered. */
    @Test fun necitatelne() = shoot("cele-necitatelne") {
        val p = UkazkaCele.prepis.replace("\"citatelnost\":\"ok\"", "\"citatelnost\":\"necitatelne\"")
        CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false, prepisCely = p), LocalStore provides store()) {
            CelyPriklad(ex, false, frame, "Hotovo", { _, _ -> }, null, {}, {}, otvorFotak = true) { _, _ -> }
        }
    }

    /**
     * The first real paper (3. 12., the two remainders of a DML test): the judge's summary as the model really sent it,
     * its TeX's backslashes lost in the JSON (a control character before "equiv", `\":\"` before "pmod"). The screen
     * draws it as maths.
     */
    @Test fun prvyPapier() = shoot("cele-prvy-papier") {
        val prepis = """{"strany":[{"strana":1,"citatelnost":"ok","otocenie":0,"problem":null}],"riadky":[
        "a) ${'$'}123^{175}\\bmod 52${'$'}",
        "${'$'}123^{175}\\equiv 19^{175}\\pmod{52}${'$'}, ${'$'}\\gcd(19,52)=1${'$'}",
        "${'$'}\\varphi(52)=52\\cdot\\frac{1}{2}\\cdot\\frac{12}{13}=24${'$'}",
        "${'$'}175\\bmod 24=7${'$'}, ${'$'}19^{175}\\equiv 19^{7}\\pmod{52}${'$'}",
        "${'$'}19^2=361\\equiv 49${'$'}",
        "${'$'}19^4=49^2=2401\\equiv 9${'$'}",
        "${'$'}19^7\\equiv 9\\cdot 49\\cdot 19\\equiv 7\\pmod{52}${'$'}",
        "b) ${'$'}784^{(123^{175})}\\bmod 53${'$'}, ${'$'}784\\equiv 42\\pmod{53}${'$'}",
        "${'$'}42^2=1764\\equiv 15${'$'}",
        "${'$'}42^4=15^2=225\\equiv 13${'$'}",
        "${'$'}42^7\\equiv 13\\cdot 15\\cdot 42\\equiv 28\\pmod{53}${'$'}"],
        "nejasne":[],"ine_zadanie":false,
        "hodnoty":[{"polozka":0,"hodnoty":["24"],"volba":null,"riadok":3},{"polozka":1,"hodnoty":["7"],"volba":null,"riadok":7},{"polozka":2,"hodnoty":["28"],"volba":null,"riadok":11}],
        "vypocty":[{"riadok":4,"zapis":"175 mod 24 = 7"},{"riadok":5,"zapis":"19^2 ≡ 49 (mod 52)"},{"riadok":6,"zapis":"49^2 ≡ 9 (mod 52)"},{"riadok":7,"zapis":"9*49*19 ≡ 7 (mod 52)"},
            {"riadok":8,"zapis":"784 ≡ 42 (mod 53)"},{"riadok":9,"zapis":"42^2 ≡ 15 (mod 53)"},{"riadok":10,"zapis":"15^2 ≡ 13 (mod 53)"},{"riadok":11,"zapis":"13*15*42 ≡ 28 (mod 53)"}]}"""
        val hodnotenie = """{"citatelne":"ano","riadky":[{"riadok":1,"strhy":[]},
            {"riadok":2,"strhy":[{"kod":"zdovodnenie","kde":[4],"preco":"Pri „${'$'}19^{175}\\equiv 19^{7}${'$'}“ chýba, že podľa Eulerovej vety ${'$'}19^{24}\\equiv 1\\pmod{52}${'$'}."},{"kod":"tc.rovnost","kde":[6],"preco":"V „${'$'}19^4=49^2${'$'}“ má byť prvé ${'$'}=${'$'} znakom ${'$'}\\equiv${'$'}."}]},
            {"riadok":3,"strhy":[{"kod":"zdovodnenie","kde":[11],"preco":"Chýba, že podľa Fermatovej vety ${'$'}42^{52}\\equiv 1\\pmod{53}${'$'}."}]},
            {"riadok":4,"strhy":[{"kod":"tc.rovnost","kde":[10],"preco":"V „${'$'}42^4=15^2${'$'}“ má byť prvé ${'$'}=${'$'} znakom ${'$'}\\equiv${'$'}."}]}],
            "zhrnutie":"Pri skrátení exponentov dopíš, že podľa Eulerovej vety platí ${'$'}19^{24}\u0000equiv 1\":\"pmod{52}${'$'} a podľa Fermatovej vety ${'$'}42^{52}\u0000equiv 1\":[\"pmod{53}\"]${'$'}. V zápisoch „${'$'}19^4 = 49^2${'$'}“ a „${'$'}42^4 = 15^2${'$'}“ nahraď prvé ${'$'}=${'$'} znakom ${'$'}\u0000equiv${'$'}."}"""
        CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false, prepisCely = prepis, hodnotenieCele = hodnotenie), LocalStore provides Store(MemoryStateFile())) {
            CelyPriklad(dev.hamper.tabula.data.dml.tcTower(dev.hamper.tabula.data.dml.TcTowerTask(123, 175, 784, 53)), false, frame, "Hotovo", { _, _ -> }, null, {}, {}, otvorFotak = true) { _, _ -> }
        }
    }

    /**
     * A page photographed from afar (3. 12.), cut to its page by the app (a generated photo: the harness's far framing),
     * its lower part not read: the score says it is of what was read, "Odfotiť znova" with the one hint, the unread lines
     * circled in pencil grey on the photo, the deduction standing on them grey too, the real mistake red.
     */
    @Test fun necitanaCast() = shoot("cele-necitana-cast") {
        fun zdroj(n: String) = javaClass.getResource("/snap/$n")!!.readBytes()
        val t = UkazkovyTutor("", vyvojar = false, prepisCely = zdroj("cela-zdaleka-prepis.json").decodeToString(),
            hodnotenieCele = zdroj("cela-zdaleka-hodnotenie.json").decodeToString(), fotkyCele = listOf(zdroj("cela-zdaleka.jpg")))
        CompositionLocalProvider(LocalTutor provides t, LocalStore provides Store(MemoryStateFile())) {
            CelyPriklad(Generators.getValue("dml-tc-tower")(Random(1)), false, frame, "Hotovo", { _, _ -> }, null, {}, {}, otvorFotak = true) { _, _ -> }
        }
    }

    /** "Zadať výsledky": the guided way, part by part, as before. */
    @Test fun typ() = shoot("cele-typ") {
        ExerciseView(ex, solo = false, frame = frame, doneLabel = "Hotovo", onNew = { _, _ -> }) { _, _ -> }
    }

    private val paper get() = paperById("dml-2026-r")

    /** The timed test: under each problem its photo for later; the second problem already photographed. */
    @Test fun naCas() = shoot("cele-na-cas") {
        FotkyNacviku.fotky.clear()
        CompositionLocalProvider(LocalTutor provides tutor()) { MockRunScreen(paper, dev.hamper.tabula.compat.SystemClock.elapsedRealtime() + 60 * 60_000L) {} }
    }

    /** The first problem photographed, its photo not kept outside memory (the browser's storage full): said under it. */
    @Test fun naCasNeulozene() = shoot("cele-na-cas-neulozene") {
        FotkyNacviku.fotky.clear()
        FotkyNacviku.fotky[FotkyNacviku.kluc(paper.id, 0)] = listOf(ByteArray(0))
        FotkyNacviku.neulozene[FotkyNacviku.kluc(paper.id, 0)] = true
        CompositionLocalProvider(LocalTutor provides tutor()) { MockRunScreen(paper, dev.hamper.tabula.compat.SystemClock.elapsedRealtime() + 60 * 60_000L) {} }
    }

    /** After handing in: the photographed problems graded at once, the rest left to the self-check. */
    @Test fun poOdovzdani() = shoot("cele-po-odovzdani") {
        CompositionLocalProvider(LocalTutor provides UkazkovyTutor("", vyvojar = false)) {
            NacvikZFotiek(paper, mapOf(0 to listOf(ByteArray(0)), 2 to listOf(ByteArray(0))), {}) {}
        }
    }
}
