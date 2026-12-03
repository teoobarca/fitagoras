package dev.hamper.tabula.tutor.harness

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.la.Field
import dev.hamper.tabula.la.intMat
import dev.hamper.tabula.tutor.GemUloha
import dev.hamper.tabula.tutor.Kontext
import dev.hamper.tabula.tutor.Nastavenie
import dev.hamper.tabula.tutor.TutorChyba
import dev.hamper.tabula.tutor.citaj
import dev.hamper.tabula.tutor.siwc.HttpResponses
import kotlinx.coroutines.runBlocking
import java.io.File

/**
 * `scripts/tutor.sh sonda [--model M] [--foto F] [--len-usilie]`: what the ChatGPT route accepts, measured with real calls (plan
 * section "Otvorené otázky"): reasoning effort, json_schema with an image in a stream, tokens of one photographed page
 * at three sizes, whether a repeated prefix is cached.
 *
 * `sonda --rozlisenie [--model M] [--usilie E] [--detail high,original] [--out DIR]`: how many pixels of a photo the reader
 * really gets. A chart of digit rows, each smaller than the last, sent at several sizes: the image tokens of each, and the
 * smallest row read right. Where a bigger photo neither costs more tokens nor reads a smaller row, the service shrinks it.
 */
object Sonda {
    fun main(args: List<String>): Int = runBlocking {
        fun opt(k: String) = args.getOrNull(args.indexOf(k) + 1)?.takeIf { k in args }
        val k = HttpResponses(harnessSiwc(), logCli)
        if ("--rozlisenie" in args) return@runBlocking rozlisenie(k, opt("--model") ?: "gpt-6.1-terra", opt("--usilie") ?: "low",
            (opt("--detail") ?: "high").split(','), File(opt("--out") ?: File(tutorData, "runs").path))
        val model = opt("--model") ?: "gpt-6.2-sol"
        if ("--len-usilie" !in args && opt("--foto") == null) { System.err.println("--foto <fotka strany s GEM> (alebo --len-usilie)"); return@runBlocking 2 }
        val foto by lazy { File(opt("--foto")!!) } // only steps 2./3. read a page
        val runs = File(tutorData, "runs").apply { mkdirs() }
        val out = JSONObject().put("model", model)
        fun chyba(t: Throwable) = (t as? TutorChyba)?.popis() ?: t.toString()
        fun text(effort: String?): JSONObject = JSONObject().put("model", model).put("instructions", "Odpovedaj jedným slovom.")
            .put("input", JSONArray().put(JSONObject().put("role", "user").put("content", "Koľko je 2+3? Napíš len číslo."))).also { t -> effort?.let { t.put("reasoning", JSONObject().put("effort", it)) } }

        // 1. reasoning effort
        val efforts = JSONObject()
        for (e in listOf(null, "none", "minimal", "low", "medium", "high", "xhigh")) {
            val r = runCatching { k.odpoved(text(e)) }
            val line = r.fold({ "ok: '${it.text.trim()}' ${it.spoluMs} ms, výstup ${it.usage.vystup} (úvaha ${it.usage.uvazovanie}), model ${it.model}" }, ::chyba)
            efforts.put(e ?: "(bez)", line)
            println("effort ${e ?: "(bez)"}: $line")
        }
        out.put("reasoning_effort", efforts)
        if ("--len-usilie" in args) return@runBlocking 0 // the model matrix only needs which efforts a model takes

        // 2./3. json_schema + image in a stream; tokens of one page at three sizes
        val kontext = Kontext("Spočtěte hodnost matice A = (2 3 2 2; 1 1 1 0; 3 1 2 -1; 4 2 1 5) nad R.", "h(A) =", "4", "3", null, emptyList(),
            listOf(GemUloha(Field.R, intMat(listOf(2, 3, 2, 2), listOf(1, 1, 1, 0), listOf(3, 1, 2, -1), listOf(4, 2, 1, 5)))))
        val sizes = JSONObject()
        for (px in listOf(1536, 2048, 2560)) {
            val jpg = Rukopis.zoSuboru(foto, px)
            val r = runCatching { citaj(k, Nastavenie(model, "medium", model), kontext, listOf(jpg)) }
            val line = r.fold({ (p, o) -> "ok: vstup ${o.usage.vstup} (cache ${o.usage.vstupCache}), výstup ${o.usage.vystup} (úvaha ${o.usage.uvazovanie}), ${o.spoluMs} ms, prvý text ${o.prvyTextMs} ms, ${jpg.size / 1024} kB, blokov GEM ${p.gemy.size}, matíc ${p.gemy.sumOf { it.gem.matice.size }}" }, ::chyba)
            sizes.put("$px", line); println("strana $px px: $line")
            r.getOrNull()?.let { (_, o) -> File(runs, "sonda-prepis-$px.json").writeText(o.text) }
        }
        out.put("strana", sizes)
        // 4. the same request again: is the prefix (instructions + image) cached?
        val again = runCatching { citaj(k, Nastavenie(model, "medium", model), kontext, listOf(Rukopis.zoSuboru(foto, 2048))).second }
        out.put("cache_opakovane", again.fold({ "vstup ${it.usage.vstup}, z cache ${it.usage.vstupCache}" }, ::chyba))
        println("opakovane: ${out.optString("cache_opakovane")}")
        File(runs, "sonda.json").writeText(out.toString())
        0
    }

    /** Digit heights of the chart's rows, in pixels of its 4096 px original (row 1 the biggest). */
    private val Vysky = listOf(96, 72, 56, 44, 36, 28, 22, 18, 14, 11, 9, 7)

    private suspend fun rozlisenie(k: dev.hamper.tabula.tutor.ResponsesKlient, model: String, usilie: String, detaily: List<String>, out: File): Int {
        out.mkdirs()
        val r = kotlin.random.Random(7)
        val kody = Vysky.map { List(4) { (1..5).map { r.nextInt(10) }.joinToString("") } }
        val W = 3072; val H = 4096
        val img = java.awt.image.BufferedImage(W, H, java.awt.image.BufferedImage.TYPE_INT_RGB)
        img.createGraphics().apply {
            setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
            color = java.awt.Color(246, 244, 238); fillRect(0, 0, W, H)
            var y = 200
            for ((i, v) in Vysky.withIndex()) {
                color = java.awt.Color(20, 20, 20); font = java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 110)
                drawString("R%02d".format(i + 1), 80, y + 40)
                // a font whose digits are v px tall (a sans digit is ~0.72 of the size)
                color = java.awt.Color(30, 50, 150); font = java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, (v / 0.72).toInt())
                drawString(kody[i].joinToString("   "), 420, y + 40)
                y += maxOf(170, (v * 2.2).toInt())
            }
            dispose()
        }
        javax.imageio.ImageIO.write(img, "png", File(out, "rozlisenie-tabula.png"))
        val pokyn = "Na obrázku sú riadky R01 až R12, v každom štyri skupiny po päť číslic. Prepíš každý riadok presne v tvare " +
            "„R01: 12345 12345 12345 12345“, jeden riadok textu na riadok obrázka. Číslicu, ktorú nevieš prečítať, nahraď znakom ?. Nič iné nepíš."
        suspend fun spytaj(jpg: ByteArray?, detail: String) = k.odpoved(JSONObject().put("model", model).put("reasoning", JSONObject().put("effort", usilie))
            .put("input", JSONArray().put(JSONObject().put("role", "user").put("content", JSONArray().apply {
                put(JSONObject().put("type", "input_text").put("text", pokyn))
                if (jpg != null) put(JSONObject().put("type", "input_image").put("image_url", "data:image/jpeg;base64," + java.util.Base64.getEncoder().encodeToString(jpg)).put("detail", detail))
            }))))
        val zaklad = runCatching { spytaj(null, "high").usage.vstup }.getOrElse { System.err.println("bez obrázka: $it"); return 1 }
        println("$model $usilie: bez obrázka $zaklad tokenov vstupu")
        val vysledok = JSONObject().put("model", model).put("usilie", usilie).put("vysky_4096", JSONArray(Vysky)).put("zaklad", zaklad)
        for (detail in detaily) for (dlhsia in listOf(1024, 1536, 2048, 3072, 4096)) {
            val jpg = Rukopis.jpeg(Rukopis.zmensi(img, dlhsia), 0.85f)
            val odp = runCatching { spytaj(jpg, detail) }
            val riadok = odp.fold({ o ->
                val citane = Regex("R(\\d\\d)\\s*:\\s*([0-9? ]+)").findAll(o.text).associate { it.groupValues[1].toInt() to it.groupValues[2].replace(" ", "") }
                val presne = Vysky.indices.map { i -> val c = citane[i + 1].orEmpty(); val t = kody[i].joinToString(""); t.indices.count { j -> c.getOrNull(j) == t[j] } * 100 / t.length }
                // the smallest row read without a slip, in pixels as sent and as the 4096 px original
                val najmensi = presne.indices.lastOrNull { i -> (0..i).all { presne[it] == 100 } }
                val px = najmensi?.let { "%.1f".format(Vysky[it] * dlhsia / 4096.0) } ?: "-"
                vysledok.put("$detail-$dlhsia", JSONObject().put("tokeny_obrazka", o.usage.vstup - zaklad).put("riadky_percent", JSONArray(presne)).put("najmensi_bez_chyby", najmensi?.plus(1) ?: 0))
                "obrázok ${o.usage.vstup - zaklad} tokenov, bez chyby po R%02d (${najmensi?.let { Vysky[it] } ?: "-"} px pri 4096, $px px odoslaných), riadky %%: ${presne.joinToString(" ")}".format((najmensi ?: -1) + 1)
            }, { (it as? TutorChyba)?.popis() ?: it.toString() })
            println("detail $detail, dlhšia strana $dlhsia px (${jpg.size / 1024} kB): $riadok")
        }
        File(out, "rozlisenie-$model.json").writeText(vysledok.toString())
        return 0
    }
}
