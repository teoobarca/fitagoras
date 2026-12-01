package dev.hamper.tabula.tutor.harness

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.data.Courses
import dev.hamper.tabula.data.Generators
import dev.hamper.tabula.tutor.HodnotenieCele
import dev.hamper.tabula.tutor.Nastavenie
import dev.hamper.tabula.tutor.PokynCitaniaCeleho
import dev.hamper.tabula.tutor.PokynHodnoteniaCeleho
import dev.hamper.tabula.tutor.TutorChyba
import dev.hamper.tabula.tutor.UlohaCela
import dev.hamper.tabula.tutor.citajCele
import dev.hamper.tabula.tutor.hodnotCele
import dev.hamper.tabula.tutor.over
import dev.hamper.tabula.tutor.siwc.HttpResponses
import dev.hamper.tabula.tutor.ulohaCela
import dev.hamper.tabula.tutor.vyhodnot
import dev.hamper.tabula.tutor.vstupHodnoteniaCeleho
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.io.File
import kotlin.random.Random

/*
 * The whole-solution check in the harness (docs/TUTOR.md, "Celé riešenie"): written solutions of known quality, drawn
 * as phone photos of handwriting, through the same code as the phone (reading, the app's checks, the judge, the app's
 * rules), against what a grader would do.
 *
 *   cele export --out F.json [--seed N]          every DML problem type of the 2nd test: task, values, rubric, model solution
 *   cele hodnot --sada F.jsonl --out DIR [--paralelne 4] [--len id,id]
 *
 * A case: {"id", "ciel": "gen:<id>:<seed>" | "paper:<paper>:<n>", "druh": "spravne" | "forma" | "postup" | "vypocet" |
 * "zdovodnenie" | "necitatelne", "riadky": [...], "rozmazat": bool, "ocakavane": {"kody": [...]}, "poznamka"}.
 * The truth: a right paper ("spravne") keeps every point and gets no deduction; "necitatelne" is not graded; every other
 * kind loses points and gets at least one of the expected codes. Reported per type, with the two hard rules: no right
 * paper loses points, no paper whose result the app found wrong keeps full points.
 */
object Cele {
    val Typy = listOf(
        "dml-tc-combo", "dml-tc-crt", "dml-tc-tower", "dml-tc-pow", "dml-tc-lkon", "dml-tc-inv-min", "dml-tc-inv", "dml-tc-rea", "dml-tc-ldr",
        "dml-mi-matica", "dml-mi-rek", "dml-mi-postupnost", "dml-mz-injsurj", "dml-mz-rovnost", "dml-mz-velkosti",
    )

    fun uloha(ciel: String): UlohaCela? {
        val p = ciel.split(':')
        return when (p[0]) {
            "gen" -> Generators[p[1]]?.invoke(Random(p.getOrNull(2)?.toIntOrNull() ?: 0))?.let { ulohaCela(it, if (p[1].startsWith("dml")) "dml" else "la1") }
            "paper" -> Courses.firstNotNullOfOrNull { c -> c.papers.firstOrNull { it.id == p[1] }?.let { c to it } }?.let { (c, paper) ->
                paper.problems.firstOrNull { it.n == p[2].toInt() }?.let { ulohaCela("${paper.name}, príklad ${it.n}", it, c.id) }
            }
            else -> null
        }
    }

    fun main(args: List<String>): Int {
        dev.hamper.tabula.platform.installJvmAssets()
        fun opt(k: String) = args.getOrNull(args.indexOf(k) + 1)?.takeIf { k in args }
        return when (args.firstOrNull()) {
            "export" -> export(File(opt("--out") ?: error("--out")), opt("--seed")?.toInt() ?: 1)
            "hodnot" -> runBlocking { hodnot(File(opt("--sada") ?: error("--sada")), File(opt("--out") ?: "/tmp/cele"), opt("--paralelne")?.toInt() ?: 4, opt("--len")?.split(',')?.toSet()) }
            else -> { System.err.println("cele export|hodnot"); 2 }
        }
    }

    private fun export(out: File, seed: Int): Int {
        val a = JSONArray()
        for (t in if ("--vsetky" in System.getProperty("cele.args", "")) Generators.keys.filter { it.startsWith("dml-") }.sorted() else Typy) {
            val ciel = "gen:$t:$seed"
            val u = uloha(ciel) ?: continue
            a.put(JSONObject().put("typ", t).put("ciel", ciel).put("nazov", u.nazov).put("zadanie", u.zadanie).put("body", u.body)
                .put("riadky_rubriky", JSONArray().apply { u.riadky.forEach { put("${it.text} (${it.body} b)") } })
                .put("hladane", JSONArray().apply { u.hladane.forEach { put("${it.otazka}" + (it.moznosti?.let { m -> " [možnosti: ${m.joinToString(" | ")}]" } ?: "") + " → správne: ${it.spravne}" + if (it.konecny) " (výsledok)" else "") } })
                .put("katalog", JSONArray().apply { u.strhy.forEach { put("${it.id}: ${it.co}") } })
                .put("vzor", u.vzor))
        }
        out.writeText(a.toString()); println("${a.length()} typov → $out"); return 0
    }

    private val Mena = mapOf("spravne" to "správne", "forma" to "forma", "postup" to "zlý postup", "vypocet" to "chyba vo výpočte", "zdovodnenie" to "chýba zdôvodnenie", "necitatelne" to "nečitateľné")

    private suspend fun hodnot(sada: File, dir: File, paralelne: Int, len: Set<String>?): Int = kotlinx.coroutines.coroutineScope {
        dir.mkdirs()
        val fotkyDir = File(dir, "fotky").apply { mkdirs() }
        val fonts = File(tutorData, "fonts").listFiles { f -> f.extension == "ttf" }?.sortedBy { it.name }.orEmpty()
        val rk = Rukopis(fonts, null)
        val k = HttpResponses(harnessSiwc(), logCli)
        val n = Nastavenie.z(k.modely()) ?: error("no model")
        // the rubric is part of the judge's input: a changed rubric is a new configuration, never a stale cache
        val cfg = "${n.modelCitania}-${n.modelVysvetlenia}-" + (PokynCitaniaCeleho + PokynHodnoteniaCeleho + dev.hamper.tabula.platform.Assets.read("rubriky/dml.json")).hashCode().toUInt().toString(16)
        val cache = File(dir, "beh-$cfg").apply { mkdirs() }
        val pripady = sada.readLines().filter { it.isNotBlank() }.map { JSONObject(it) }.filter { len == null || it.getString("id") in len }
        val sem = Semaphore(paralelne)
        val vysledky = pripady.map { c ->
            async(Dispatchers.IO) {
                sem.withPermit {
                    val id = c.getString("id")
                    val u = uloha(c.getString("ciel")) ?: return@withPermit null
                    val riadky = c.getJSONArray("riadky").let { a -> (0 until a.length()).map { a.getString(it) } }
                    val r = Random(id.hashCode())
                    val fotky = rk.nakresliText(riadky, r, c.optBoolean("rozmazat")).mapIndexed { i, f -> File(fotkyDir, "$id-${i + 1}.jpg").also { it.writeBytes(f.jpeg) }.readBytes() }
                    val kluc = (riadky.joinToString("\n") + c.getString("ciel") + (if (c.optBoolean("rozmazat")) "rozmazat-2" else "")).hashCode().toUInt().toString(16)
                    val f = File(cache, "$id-$kluc.json")
                    // the cache keeps what the models said (the paper read, the judge's answer); the app's rules run
                    // on it every time, so a report always shows the rules of the code as it is
                    val surove = if (f.exists()) JSONObject(f.readText()) else {
                        val t0 = System.currentTimeMillis()
                        val o = JSONObject().put("id", id)
                        try {
                            val (prep, _) = dev.hamper.tabula.tutor.sOpakovanim { citajCele(k, n, u, fotky) }
                            val t1 = System.currentTimeMillis()
                            val kk = over(u, prep)
                            val s = if (prep.ineZadanie || prep.necitatelne || prep.riadky.isEmpty()) null else dev.hamper.tabula.tutor.sOpakovanim { hodnotCele(k, n, u, prep, kk) }.first
                            o.put("ms_citanie", t1 - t0).put("ms", System.currentTimeMillis() - t0).put("prepis", prepisJson(prep)).put("sudca", s?.let(::sudcaJson) ?: JSONObject.NULL)
                        } catch (e: TutorChyba) {
                            if (e.druh == TutorChyba.Druh.LIMIT) System.err.println("LIMIT: ${e.popis()}")
                            o.put("chyba", e.popis())
                        }
                        if (!o.has("chyba")) f.writeText(o.toString())
                        o
                    }
                    val o = JSONObject(surove.toString())
                    if (!o.has("chyba")) {
                        val prep = prepisZJson(o.getJSONObject("prepis"), u)
                        val kk = over(u, prep)
                        val s = o.optJSONObject("sudca")?.let { sudcaZ(it, u) }
                        val v = vyhodnot(u, prep, kk, s)
                        o.put("vystup", zapis(v)).put("vstup_sudcu", if (s != null) vstupHodnoteniaCeleho(u, prep, kk) else "")
                    }
                    System.err.println("  $id: " + (o.optString("chyba").ifEmpty { o.getJSONObject("vystup").let { "${it.getInt("body")}/${it.getInt("max")} " + it.getJSONArray("kody") } }))
                    c to o
                }
            }
        }.awaitAll().filterNotNull()

        // the verdict against the truth
        val rows = ArrayList<JSONObject>()
        for ((c, o) in vysledky) {
            val id = c.getString("id"); val druh = c.getString("druh")
            if (o.has("chyba")) { rows += JSONObject().put("id", id).put("zlyhanie", o.getString("chyba")); continue }
            val v = o.getJSONObject("vystup")
            val kody = v.getJSONArray("kody").let { a -> (0 until a.length()).map { a.getString(it) } }.toSet()
            val ocak = c.optJSONObject("ocakavane")?.optJSONArray("kody")?.let { a -> (0 until a.length()).map { a.getString(it) } }.orEmpty().toSet()
            val plne = v.getBoolean("plne"); val necit = v.getBoolean("necitatelne")
            val zhoda = when (druh) {
                "spravne" -> plne && kody.isEmpty()
                "necitatelne" -> necit
                else -> !plne && !necit && (ocak.isEmpty() || kody.any { it in ocak })
            }
            rows += JSONObject().put("id", id).put("typ", c.getString("ciel").split(':')[1]).put("druh", druh).put("zhoda", zhoda)
                .put("body", v.getInt("body")).put("max", v.getInt("max")).put("kody", JSONArray(kody.toList())).put("ocakavane", JSONArray(ocak.toList()))
                .put("spravne_stratilo", druh == "spravne" && !plne && !necit)
                .put("zly_vysledok_plne", v.getBoolean("zly_vysledok") && plne)
                .put("ms", o.optLong("ms"))
        }
        val ok = rows.filter { !it.has("zlyhanie") }
        val md = StringBuilder("# Celé riešenie: $cfg\n\n| typ | zhoda | správne bez straty | zlý výsledok s plnými bodmi |\n|---|---|---|---|\n")
        for ((typ, rs) in ok.groupBy { it.getString("typ") }.toSortedMap()) {
            val spr = rs.filter { it.getString("druh") == "spravne" }
            md.append("| $typ | ${rs.count { it.getBoolean("zhoda") }}/${rs.size} | ${spr.count { !it.getBoolean("spravne_stratilo") }}/${spr.size} | ${rs.count { it.getBoolean("zly_vysledok_plne") }} |\n")
        }
        md.append("\nSpolu: zhoda ${ok.count { it.getBoolean("zhoda") }}/${ok.size}, správne so stratou ${ok.count { it.getBoolean("spravne_stratilo") }}, zlý výsledok s plnými bodmi ${ok.count { it.getBoolean("zly_vysledok_plne") }}, zlyhania ${rows.size - ok.size}, medián času ${ok.map { it.getLong("ms") }.sorted().getOrElse(ok.size / 2) { 0 } / 1000} s\n\n")
        for (r in ok.filter { !it.getBoolean("zhoda") }) md.append("- ✗ ${r.getString("id")} (${Mena[r.getString("druh")]}): ${r.getInt("body")}/${r.getInt("max")}, kódy ${r.getJSONArray("kody")}, čakané ${r.getJSONArray("ocakavane")}\n")
        for (r in rows.filter { it.has("zlyhanie") }) md.append("- ! ${r.getString("id")}: ${r.getString("zlyhanie")}\n")
        File(dir, "report-$cfg.md").writeText(md.toString())
        File(dir, "report-$cfg.json").writeText(JSONArray().apply { rows.forEach { put(it) } }.toString())
        File(dir, "vystupy-$cfg.jsonl").writeText(vysledky.joinToString("\n") { (c, o) -> JSONObject().put("id", c.getString("id")).put("druh", c.getString("druh")).put("riadky", c.getJSONArray("riadky")).put("o", o).toString() })
        println(md)
        0
    }

    private fun prepisJson(p: dev.hamper.tabula.tutor.PrepisCely) = JSONObject()
        .put("strany", JSONArray().apply { p.strany.forEach { put(JSONObject().put("strana", it.strana).put("citatelnost", it.citatelnost.name.lowercase()).put("otocenie", it.otocenie).put("problem", it.problem ?: JSONObject.NULL)) } })
        .put("riadky", JSONArray(p.riadky)).put("nejasne", JSONArray(p.nejasne)).put("ine_zadanie", p.ineZadanie)
        .put("hodnoty", JSONArray().apply { p.hodnoty.forEach { (i, h) -> put(JSONObject().put("polozka", i).put("hodnoty", JSONArray().apply { h.hodnoty.forEach { put(it ?: JSONObject.NULL) } }).put("volba", h.volba ?: JSONObject.NULL).put("riadok", h.riadok ?: JSONObject.NULL)) } })
        .put("vypocty", JSONArray().apply { p.vypocty.forEach { (r, z) -> put(JSONObject().put("riadok", r ?: JSONObject.NULL).put("zapis", z)) } })
    private fun prepisZJson(o: JSONObject, u: UlohaCela) = dev.hamper.tabula.tutor.prepisCelyZJson(o.toString(), u)!!
    private fun sudcaJson(s: dev.hamper.tabula.tutor.SudcaCely) = JSONObject().put("citatelne", s.citatelne).put("najprv", s.najprv)
        .put("riadky", JSONArray().apply { s.riadky.forEach { (i, r) -> put(JSONObject().put("riadok", i + 1).put("dobre", r.second)
            .put("strhy", JSONArray().apply { r.first.forEach { (kod, kde, preco) -> put(JSONObject().put("kod", kod).put("kde", JSONArray(kde)).put("preco", preco)) } })) } })
    private fun sudcaZ(o: JSONObject, u: UlohaCela) = dev.hamper.tabula.tutor.sudcaZJson(o.toString(), u)

    /** What a verdict says, for the report and for blind judges. */
    fun zapis(v: HodnotenieCele): JSONObject = JSONObject()
        .put("body", v.body).put("max", v.max).put("plne", v.plne).put("necitatelne", v.necitatelne)
        .put("zly_vysledok", v.kontrola.hodnoty.any { it.ok == false && v.uloha.hladane[it.h].konecny })
        .put("kody", JSONArray(v.riadky.flatMap { r -> r.strhy.map { it.strh.id } }.distinct()))
        .put("prepis", JSONArray(v.prepis.riadky))
        .put("hodnoty", JSONArray().apply { v.kontrola.hodnoty.forEach { put(JSONObject().put("co", v.uloha.hladane[it.h].otazka).put("napisane", it.napisane ?: JSONObject.NULL).put("ok", it.ok ?: JSONObject.NULL)) } })
        .put("pocty", JSONArray().apply { v.kontrola.pocty.forEach { put("${it.zapis}: ${it.ok}") } })
        .put("riadky", JSONArray().apply { v.riadky.forEach { r -> put(JSONObject().put("riadok", r.riadok.text).put("ziskane", r.ziskane).put("z", r.riadok.body).put("dobre", r.dobre)
            .put("strhy", JSONArray().apply { r.strhy.forEach { s -> put("${s.strh.id} −${s.body} ${s.kde} ${s.preco}" + if (s.appka) " [appka]" else "") } })) } })
        .put("najprv", v.najprv)
}
