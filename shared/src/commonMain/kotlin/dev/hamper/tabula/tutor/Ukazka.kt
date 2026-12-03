package dev.hamper.tabula.tutor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import dev.hamper.tabula.compat.json.JSONObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * A tutor without a phone or a network, for screenshots and UI tests (snap/TutorShots, screens/TutorFlowUiTest): the
 * camera hands over one page at once, the "model" calls [nastroj] first, returns a fixed transcript, judgement and
 * explanation, or fails as [chyba] says. Everything between them (the engine, the screen, the states) is the real code.
 */
class UkazkovyTutor(
    private val prepis: String,
    private val vysvetlenie: String = "",
    private val chyba: TutorChyba? = null,
    pripojenie: Pripojenie = Pripojenie.Pripojeny("student@example.com", true),
    override var vyvojar: Boolean = true,
    /** The general tutor: the tool its first round calls (over_postup_gem, posud_papier…), and the paper's reading and judgement. */
    private val nastroj: String? = null,
    private val prepisTextu: String = "",
    private val posudok: String = "",
    /** The whole solution (tutor/CeleRiesenie.kt): the paper as read and the grader's answer. */
    private val prepisCely: String = UkazkaCele.prepis,
    private val hodnotenieCele: String = UkazkaCele.hodnotenie,
    /** The photos of a whole solution its camera hands over; none given: the stand-in's handwritten page ([UkazkaCele]). */
    private val fotkyCele: List<ByteArray>? = null,
    /**
     * The paper's first reading calls its photo turned 90° (4. 12., a sheet photographed sideways); the next reading
     * says on the console whether the photo it got was turned (the browser check reads it).
     */
    private val otocena: Boolean = false,
) : TutorSluzba {
    private val stav = MutableStateFlow(pripojenie)
    override val pripojenie: StateFlow<Pripojenie> = stav
    val volania = ArrayList<JSONObject>()

    override fun pripoj(suhlas: Boolean) { stav.value = Pripojenie.Pripojeny("student@example.com", true) }
    override fun odpoj() { stav.value = Pripojenie.Nepripojeny }
    override fun zrusPrihlasenie() { stav.value = Pripojenie.Nepripojeny }
    override suspend fun modely() = listOf("gpt-6.2-sol")
    override fun spravovatVyuzitie() {}
    override var poucenyOPlane = true
    override fun drz(dovod: String?) {}

    override fun klient(): ResponsesKlient = object : ResponsesKlient {
        override suspend fun odpoved(telo: JSONObject, onText: (String) -> Unit): Odpoved {
            volania += telo
            chyba?.let { throw it }
            val schema = telo.optJSONObject("text")?.optJSONObject("format")?.optString("name")
            if (schema == null && nastroj != null && telo.optJSONArray("tools") != null && telo.opt("tool_choice") == null) {
                val inp = telo.optJSONArray("input")
                val uz = inp != null && (0 until inp.length()).any { inp.optJSONObject(it)?.optString("type") == "function_call_output" }
                if (!uz) return Odpoved("", "gpt-6.2-sol", Spotreba(3000, 0, 50), -1, 150, null,
                    listOf(JSONObject().put("type", "function_call").put("call_id", "c1").put("name", nastroj).put("arguments", "{}")))
            }
            val t = when (schema) { "prepis" -> prepis; "prepis_textu" -> prepisTextu; "posudok" -> posudok; "prepis_celeho" -> citanieCele(telo); "hodnotenie" -> hodnotenieCele; else -> vysvetlenie }
            // a JSON answer streams too, in pieces, as the service sends it (the screens show what has arrived)
            if (schema == null) t.split(' ').forEach { onText("$it ") } else t.chunked(48).forEach { onText(it) }
            return Odpoved(t, "gpt-6.2-sol", Spotreba(4000, 0, 400), 100, 200, null)
        }
        override suspend fun modely() = listOf("gpt-6.2-sol")
    }

    private var prveCitanie: String? = null

    private fun citanieCele(telo: JSONObject): String {
        if (!otocena) return prepisCely
        val fotka = telo.optJSONArray("input").toString()
        val prve = prveCitanie ?: run { prveCitanie = fotka; return prepisCely.replace("\"otocenie\":0", "\"otocenie\":90") }
        println("ukazka: druhé čítanie " + if (fotka != prve) "otočenej fotky" else "tej istej fotky")
        return prepisCely
    }

    /** The photos of a whole solution, at once and without a camera window (screens/CeleRiesenie.kt, OdfotCele). */
    suspend fun fotkyCele(): List<ByteArray> = fotkyCele ?: listOf(runCatching { dev.hamper.tabula.res.Res.readBytes(UkazkaCele.fotka) }.getOrDefault(ByteArray(0)))

    @Composable
    override fun Fotak(maxStran: Int, onHotovo: (List<ByteArray>) -> Unit, onZavri: () -> Unit) {
        LaunchedEffect(Unit) { onHotovo(listOf(ByteArray(0))) }
    }
}

/**
 * A whole-solution answer that fits any problem (the web check's stand-in, `?tutor=ukazka`): a handwritten page of three
 * lines ([fotka], drawn by the harness, the regions where it drew them) with nothing the app checks, and a grader who
 * takes one point on the first scoring line for a missing reason on the second line of the paper.
 */
object UkazkaCele {
    const val fotka = "files/tutor/ukazka-papier.jpg"
    const val prepis = """{"strany":[{"strana":1,"citatelnost":"ok","otocenie":0,"problem":null}],"riadky":[
        {"text":"Riešenie celého príkladu","strana":1,"oblast":[0.046,0.103,0.438,0.136]},
        {"text":"výpočet a postup","strana":1,"oblast":[0.068,0.145,0.337,0.177]},
        {"text":"výsledok je podčiarknutý","strana":1,"oblast":[0.060,0.187,0.468,0.219]}],"nejasne":[],"ine_zadanie":false,"hodnoty":[],"vypocty":[]}"""
    const val hodnotenie = """{"citatelne":"ano","riadky":[{"riadok":1,"strhy":[{"kod":"zdovodnenie","kde":[2],"preco":"Pri „výpočet a postup“ nie je napísané, prečo krok platí."}]}],"zhrnutie":"Body ťa stálo chýbajúce zdôvodnenie: ku každému kroku napíš, prečo platí."}"""
}
