package dev.hamper.tabula.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.Env
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.math.Rich
import dev.hamper.tabula.platform.installJvmAssets
import dev.hamper.tabula.tutor.LocalTutor
import dev.hamper.tabula.tutor.Odpoved
import dev.hamper.tabula.tutor.Pripojenie
import dev.hamper.tabula.tutor.ResponsesKlient
import dev.hamper.tabula.tutor.Spotreba
import dev.hamper.tabula.tutor.TutorChyba
import dev.hamper.tabula.tutor.TutorSluzba
import dev.hamper.tabula.ui.T
import dev.hamper.tabula.ui.TabulaTheme
import dev.hamper.tabula.ui.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/**
 * The tutor's motion frame by frame on a virtual clock (docs/TUTOR.md, "Pohyb"): a model with the timing of the real
 * streams (the recordings in resources/tutor/stream: a page read in ~10 s line by line, a tool round, tokens in bursts),
 * the real panel and step, a frame every 40 ms. Writes the frames (`-Ppohyb.out=DIR`, `-Ppohyb.dark=true` for the dark
 * theme; `ffmpeg -framerate 25` makes a video of them) and is skipped without it: it is a look, not a gate.
 */
@OptIn(ExperimentalTestApi::class)
class TutorPohybTest {
    @Before fun setUp() { Env.install(debug = true, clipsGuestToken = "", versionName = "test"); installJvmAssets() }

    private val out = System.getProperty("pohyb.out")?.takeIf { it.isNotBlank() }?.let(::File)
    private val dark = System.getProperty("pohyb.dark") == "true"

    /** A page of "handwriting" for the thumbnails: a light sheet with a few lines. */
    private fun stranka(): ByteArray {
        val img = java.awt.image.BufferedImage(300, 400, java.awt.image.BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.color = java.awt.Color(0xF4, 0xF1, 0xE8); g.fillRect(0, 0, 300, 400)
        g.color = java.awt.Color(0x2A, 0x3A, 0x6A); g.stroke = java.awt.BasicStroke(3f)
        for (i in 0 until 9) g.drawLine(30, 50 + i * 36, 120 + (i * 53) % 150, 50 + i * 36 + (i % 3))
        g.dispose()
        return java.io.ByteArrayOutputStream().also { javax.imageio.ImageIO.write(img, "png", it) }.toByteArray()
    }

    /**
     * ChatGPT as the phone sees it: [mysli] ms before the first token, tokens of ~4 characters in the bursts a mobile
     * network delivers; a tool round first when [nastroj] is set; the page's reading streams its lines from ~4 s on (the
     * real page took 10 s, recording 09). [chyby]: the first requests fail with these.
     */
    inner class PomalyTutor(private val odpovede: List<String>, private val nastroj: String? = null, private val prepisTextu: String = "", private val posudok: String = "",
                            private val mysli: Long = 1400, private val tokenMs: Long = 28, prihlaseny: Boolean = true, private val chyby: MutableList<TutorChyba.Druh> = mutableListOf()) : TutorSluzba {
        override val pripojenie = MutableStateFlow<Pripojenie>(if (prihlaseny) Pripojenie.Pripojeny("student@example.com", true) else Pripojenie.Nepripojeny)
        override fun pripoj(suhlas: Boolean) { pripojenie.value = Pripojenie.Pripaja }
        override fun zrusPrihlasenie() { pripojenie.value = Pripojenie.Nepripojeny }
        override fun odpoj() {}
        override suspend fun modely() = listOf("gpt-6.2-sol", "gpt-6.1-terra")
        override fun spravovatVyuzitie() {}
        override var poucenyOPlane = true
        override var vyvojar = false
        override fun drz(dovod: String?) {}
        private var otazka = 0

        private suspend fun pis(t: String, onText: (String) -> Unit) {
            var i = 0; var n = 0
            while (i < t.length) {
                val k = minOf(t.length, i + 3 + (n % 3)); onText(t.substring(i, k)); i = k; n++
                // a burst every few tokens, as a phone on mobile data gets them
                delay(if (n % 6 == 0) tokenMs * 5 else tokenMs / 2)
            }
        }

        override fun klient(): ResponsesKlient = object : ResponsesKlient {
            override suspend fun odpoved(telo: JSONObject, onText: (String) -> Unit): Odpoved {
                val schema = telo.optJSONObject("text")?.optJSONObject("format")?.optString("name")
                if (schema == null && nastroj != null && telo.optJSONArray("tools") != null && telo.opt("tool_choice") == null) {
                    val inp = telo.optJSONArray("input")
                    val uz = inp != null && (0 until inp.length()).any { inp.optJSONObject(it)?.optString("type") == "function_call_output" }
                    if (!uz) {
                        delay(mysli)
                        chyby.removeFirstOrNull()?.let { throw TutorChyba(it, "test", "test") }
                        return Odpoved("", "gpt-6.2-sol", Spotreba(3000, 0, 50), -1, 150, null,
                            listOf(JSONObject().put("type", "function_call").put("call_id", "c1").put("name", nastroj).put("arguments", "{}")))
                    }
                }
                return when (schema) {
                    "prepis_textu" -> {
                        // the lines come one by one, as the real reading streams them
                        delay(3600)
                        val i = prepisTextu.indexOf("\"riadky\"")
                        var at = 0
                        for (m in Regex("\"(?:[^\"\\\\]|\\\\.)*\"").findAll(prepisTextu, i + 9)) { onText(prepisTextu.substring(at, m.range.last + 1)); at = m.range.last + 1; delay(700) }
                        onText(prepisTextu.substring(at))
                        Odpoved(prepisTextu, "gpt-6.1-terra", Spotreba(), -1, 9000, null)
                    }
                    "posudok" -> { delay(2600); pis(posudok, onText); Odpoved(posudok, "gpt-6.2-sol", Spotreba(), 2600, 5000, null) }
                    else -> {
                        delay(mysli)
                        chyby.removeFirstOrNull()?.let { throw TutorChyba(it, "test", "test") }
                        val o = odpovede[minOf(otazka++, odpovede.size - 1)]
                        pis(o, onText); Odpoved(o, "gpt-6.2-sol", Spotreba(), mysli, 4000, null)
                    }
                }
            }
            override suspend fun modely() = listOf("gpt-6.2-sol", "gpt-6.1-terra")
        }

        @Composable
        override fun Fotak(maxStran: Int, onHotovo: (List<ByteArray>) -> Unit, onZavri: () -> Unit) {
            LaunchedEffect(Unit) { onHotovo(listOf(stranka())) }
        }
    }

    private val odpoved = "Krok je správny, lebo pripočítať násobok iného riadku nemení riadkový priestor matice. " +
        "Preto sa nezmení ani hodnosť: $\\operatorname{rank} \\mathbf{A} = \\operatorname{rank} \\mathbf{A}'$.\n\n" +
        "Skús si to na druhom riadku: od neho odčítaš dvojnásobok prvého a dostaneš nulu v prvom stĺpci. " +
        "Tá nula je to, o čo ti ide, lebo z nej sa skladá stupňovitý tvar."
    private val odpoved2 = "Áno. Výmena riadkov je úprava (G1): riadky ostanú tie isté, len v inom poradí, takže ich lineárny obal sa nezmení."

    private val dokaz = dev.hamper.tabula.data.ProofById.getValue("p-dim3")
    private val prepisDokazu = """{"strany":[{"strana":1,"citatelnost":"ok","otocenie":0,"problem":null}],"riadky":["Nech $\\dim P = 3$ a ${'$'}M = (\\mathbf{u}, \\mathbf{v}, \\mathbf{w})$ je LN.","Báza = LN a generuje, LN je predpoklad.","Sporom: nech ${'$'}M$ negeneruje ${'$'}P$.","Potom existuje $\\mathbf{x} \\in P$, $\\mathbf{x} \\notin \\langle M \\rangle$.","Pridám $\\mathbf{x}$ a mám 4 LN vektory v ${'$'}P$,","spor s $\\dim P = 3$.","Teda ${'$'}M$ generuje ${'$'}P$ a je to báza."],"nejasne":[]}"""
    private val posudokDokazu = """{"verdikt":"s_vyhradou","text":"Uznal by som to s výhradou: spor s dimenziou je presne to, čo treba. Chýba ale veta, prečo je rozšírený súbor stále LN – napíš, že $\\mathbf{x} \\notin \\langle M \\rangle$, a teda $(\\mathbf{u}, \\mathbf{v}, \\mathbf{w}, \\mathbf{x})$ je LN, a potom to sedí.","body_splnene":[1,2,4],"istota":"vysoka"}"""

    private fun ComposeUiTest.ram(t: TutorSluzba, obsah: @Composable () -> Unit) {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(2f)) {
                TabulaTheme(if (dark) ThemeMode.Dark else ThemeMode.Light) { CompositionLocalProvider(LocalTutor provides t) {
                    Box(Modifier.size(411.dp, 820.dp).background(T.c.bg).testTag("ram")) { obsah() }
                } }
            }
        }
        waitForIdle()
    }

    private val m = dev.hamper.tabula.tutor.MiestoAppky("Hodnosť matice", "la1", "Príklad: hodnosť matice.", route = "gen:la1-k3-rank")

    /** A question, the answer written word by word after a tool, then a follow-up. */
    @Test fun otazka() {
        assumeTrue("frames only with -Ppohyb.out", out != null)
        runDesktopComposeUiTest(width = 900, height = 1700) {
            val t = PomalyTutor(listOf(odpoved, odpoved2), nastroj = "tvrdenie")
            ram(t) { TutorPanel(m, false, { _, _ -> }, {}) }
            mainClock.autoAdvance = false
            frames("otazka", 13_000, mapOf(
                400L to { onNode(hasSetTextAction()).performTextInput("Prečo je tento krok správny?") },
                1200L to { onNode(hasContentDescription("Poslať")).performClick() },
                9000L to { onNode(hasSetTextAction()).performTextInput("A výmena riadkov tiež?") },
                9600L to { onNode(hasContentDescription("Poslať")).performClick() },
            ))
        }
    }

    /** The photo of a proof in the step: the page read line by line (~10 s), judged, the verdict and what to fix. */
    @Test fun papier() {
        assumeTrue("frames only with -Ppohyb.out", out != null)
        runDesktopComposeUiTest(width = 900, height = 1700) {
            val t = PomalyTutor(listOf(""), nastroj = "posud_papier", prepisTextu = prepisDokazu, posudok = posudokDokazu)
            val miesto = { dev.hamper.tabula.tutor.miesto(dokaz, dev.hamper.tabula.tutor.polozkyDokazu(dokaz)) }
            ram(t) {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(16.dp))
                    dev.hamper.tabula.ui.Label("Vzor")
                    Spacer(Modifier.height(8.dp))
                    Rich("Nech $\\dim P = 3$ a \$M$ je LN súbor troch vektorov z \$P$. Ak by \$M$ negeneroval \$P$, pridáme vektor mimo $\\langle M \\rangle$ a dostaneme štyri LN vektory, spor.", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, color = T.c.ink)
                    Spacer(Modifier.height(12.dp))
                    PorovnanieSPapierom(miesto, dev.hamper.tabula.tutor.polozkyDokazu(dokaz), null, { _, _ -> })
                }
            }
            mainClock.autoAdvance = false
            frames("papier", 19_000, mapOf(600L to { onAllNodes(hasText("Odfoť riešenie", substring = true) and hasClickAction()).onFirst().performClick() }))
        }
    }

    /** Not signed in: the sign-in in place, the browser, back in the panel where the student was. */
    @Test fun prihlasenie() {
        assumeTrue("frames only with -Ppohyb.out", out != null)
        runDesktopComposeUiTest(width = 900, height = 1700) {
            val t = PomalyTutor(listOf(odpoved2), prihlaseny = false)
            ram(t) { TutorPanel(m, false, { _, _ -> }, {}) }
            mainClock.autoAdvance = false
            frames("prihlasenie", 6000, mapOf(
                800L to { onAllNodes(hasText("Prihlásiť sa", substring = true) and hasClickAction()).onFirst().performClick() },
                3200L to { t.pripojenie.value = Pripojenie.Pripojeny("student@example.com", true) },
            ))
        }
    }

    /** No network: the error in words and the one way on, then the answer. */
    @Test fun chyba() {
        assumeTrue("frames only with -Ppohyb.out", out != null)
        runDesktopComposeUiTest(width = 900, height = 1700) {
            val t = PomalyTutor(listOf(odpoved2), chyby = mutableListOf(TutorChyba.Druh.OFFLINE))
            ram(t) { TutorPanel(m, false, { _, _ -> }, {}) }
            mainClock.autoAdvance = false
            frames("chyba", 9000, mapOf(
                320L to { onNode(hasSetTextAction()).performTextInput("Prečo je hodnosť 2?") },
                800L to { onNode(hasContentDescription("Poslať")).performClick() },
                4200L to { onAllNodes(hasText("Skúsiť znova", substring = true) and hasClickAction()).onFirst().performClick() },
            ))
        }
    }

    /** The sign-in ran out mid-conversation: sign in again in place, and the question goes again by itself. */
    @Test fun vyprsalo() {
        assumeTrue("frames only with -Ppohyb.out", out != null)
        runDesktopComposeUiTest(width = 900, height = 1700) {
            val t = PomalyTutor(listOf(odpoved2), chyby = mutableListOf(TutorChyba.Druh.ODPOJENE))
            ram(t) { TutorPanel(m, false, { _, _ -> }, {}) }
            mainClock.autoAdvance = false
            frames("vyprsalo", 9000, mapOf(
                320L to { onNode(hasSetTextAction()).performTextInput("Prečo je hodnosť 2?") },
                800L to { onNode(hasContentDescription("Poslať")).performClick() },
                3600L to { onAllNodes(hasText("Prihlásiť sa znova", substring = true) and hasClickAction()).onFirst().performClick() },
                5600L to { t.pripojenie.value = Pripojenie.Pripojeny("student@example.com", true) },
            ))
        }
    }

    private fun ComposeUiTest.frames(name: String, ms: Long, akcie: Map<Long, () -> Unit> = emptyMap()) {
        val dir = File(out, name + if (dark) "-dark" else "").also { it.mkdirs() }
        var t = 0L
        while (t <= ms) {
            akcie[t]?.let { it(); mainClock.advanceTimeByFrame() }
            javax.imageio.ImageIO.write(onNodeWithTag("ram").captureToImage().toAwtImage(), "png", File(dir, "%05d.png".format(t)))
            mainClock.advanceTimeBy(40); t += 40
        }
    }
}
