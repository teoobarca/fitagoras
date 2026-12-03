package dev.hamper.tabula.tutor.harness

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.data.Courses
import dev.hamper.tabula.data.Generators
import dev.hamper.tabula.data.Rubriky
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
import kotlin.math.abs
import kotlin.random.Random

/*
 * The whole-solution check in the harness (docs/TUTOR.md, "Celé riešenie"): written solutions of known quality, drawn
 * as phone photos of handwriting, through the same code as the phone (reading, the app's checks, the judge, the app's
 * rules), against what a grader would do.
 *
 *   cele export --out F.json [--seed N] [--typy id,id | --kurz dml|la1 | --ciele gen:id:seed,paper:id:n]   problem
 *                                                types (default: the 2nd DML test's): task, values, rubric, model solution
 *   cele hodnot --sada F.jsonl --out DIR [--paralelne 4] [--len id,id] [--citanie model:effort] [--sudca model:effort]
 *                                                the reader and the judge (default: what the app picks for practice)
 *   cele kresli --sada F.jsonl --out DIR [--len id,id]   only the photos, as a grading run draws them
 * Both take [--zdaleka] (the page photographed as a student holds the phone: a third of a cluttered frame, turned, at an
 * angle, a small hand) and [--vyrez] (the app cuts the photo to its page before sending, tutor/Strana.kt); with
 * --zdaleka also [--otoc] (the sheet turned by 90°, 180° or 270°, by the case), [--ine] (another problem's work above a
 * hand-drawn line on the same page) and [--odrez] (the frame cuts off a side of the page, for half the cases through the
 * writing): the owner's second real paper (4. 12.).
 *
 * A case: {"id", "ciel": "gen:<id>:<seed>" | "paper:<paper>:<n>", "druh": "spravne" | "forma" | "postup" | "vypocet" |
 * "zdovodnenie" | "necitatelne", "riadky": [...], "rozmazat": bool, "ocakavane": {"kody": [...]}, "poznamka"}; a real
 * paper's own task: "zadanie" and "vzor" next to a "gen:" target of its type (its rubric, no values the app checks).
 * The truth: a right paper ("spravne") keeps every point and gets no deduction but a remark (one that costs nothing);
 * "necitatelne" is not graded; a paper whose expected codes are all remarks keeps its points and gets one of them; every
 * other kind loses points and gets at least one of the expected codes. Reported per type, with the two hard rules: no right
 * paper loses points, no paper whose result the app found wrong keeps full points, no paper scores below the floor its
 * confirmed results give it (HodnotenieCele.dno).
 */
object Cele {
    val Typy = listOf(
        "dml-tc-combo", "dml-tc-crt", "dml-tc-tower", "dml-tc-pow", "dml-tc-lkon", "dml-tc-inv-min", "dml-tc-inv", "dml-tc-rea", "dml-tc-ldr",
        "dml-mi-matica", "dml-mi-rek", "dml-mi-postupnost", "dml-mz-injsurj", "dml-mz-rovnost", "dml-mz-velkosti",
    )

    fun uloha(ciel: String): UlohaCela? {
        val p = ciel.split(':')
        return when (p[0]) {
            "gen" -> Generators[p[1]]?.invoke(Random(p.getOrNull(2)?.toIntOrNull() ?: 0))?.let { ulohaCela(it, kurz(p[1])) }
            "paper" -> Courses.firstNotNullOfOrNull { c -> c.papers.firstOrNull { it.id == p[1] }?.let { c to it } }?.let { (c, paper) ->
                paper.problems.firstOrNull { it.n == p[2].toInt() }?.let { ulohaCela("${paper.name}, príklad ${it.n}", it, c.id) }
            }
            else -> null
        }
    }

    /** A real paper's own task on a generated type's rubric ("zadanie", "vzor" in the case): the app checks none of its values. */
    private fun vlastna(u: UlohaCela, c: JSONObject): UlohaCela = c.optString("zadanie").ifEmpty { null }?.let { z ->
        u.copy(nazov = "${u.nazov} (vlastné zadanie)", zadanie = z, vzor = c.optString("vzor"), hladane = emptyList(), gemy = emptyList(), kontextGem = null, neoverene = true)
    } ?: u

    /** The framing of each case (Rukopis.Zaber) from the flags, given the case and all cases of the set. */
    private fun zabery(args: List<String>): (JSONObject, List<JSONObject>) -> Zaber = { c, vsetky ->
        val k = abs(c.getString("id").hashCode())
        Zaber(
            otoc = if ("--otoc" in args) listOf(90, 270, 180)[k % 3] else 0,
            // another problem's first lines (up to six): a case of another type, half the set away
            ine = if ("--ine" !in args) emptyList() else vsetky.indexOf(c).let { i -> (1 until vsetky.size).map { vsetky[(i + vsetky.size / 2 + it) % vsetky.size] }
                .first { it.getString("ciel").substringBeforeLast(':') != c.getString("ciel").substringBeforeLast(':') && it.optString("druh") != "necitatelne" } }
                .getJSONArray("riadky").let { a -> (0 until minOf(6, a.length())).map { a.getString(it) } },
            odrez = if ("--odrez" in args) 1 + (k / 3) % 2 else 0,
        )
    }

    /** A box (0–1 of a photo) on the photo turned [stupne] clockwise. */
    private fun otocBox(b: List<Double>, stupne: Int): List<Double> {
        fun bod(x: Double, y: Double) = when (stupne) { 90 -> (1 - y) to x; 180 -> (1 - x) to (1 - y); 270 -> y to (1 - x); else -> x to y }
        val p = listOf(bod(b[0], b[1]), bod(b[2], b[3]))
        return listOf(p.minOf { it.first }, p.minOf { it.second }, p.maxOf { it.first }, p.maxOf { it.second })
    }

    private fun kurz(gen: String) = dev.hamper.tabula.data.courseOfRoute("gen:$gen")?.id ?: if (gen.startsWith("dml")) "dml" else "la1"

    fun main(args: List<String>): Int {
        dev.hamper.tabula.platform.installJvmAssets()
        fun opt(k: String) = args.getOrNull(args.indexOf(k) + 1)?.takeIf { k in args }
        return when (args.firstOrNull()) {
            "export" -> export(File(opt("--out") ?: error("--out")), opt("--seed")?.toInt() ?: 1,
                opt("--typy")?.split(',') ?: opt("--kurz")?.let { k -> Generators.keys.filter { kurz(it) == k }.sorted() } ?: Typy, opt("--ciele")?.split(','))
            "kresli" -> kresli(File(opt("--sada") ?: error("--sada")), File(opt("--out") ?: "/tmp/cele-fotky"), opt("--len")?.split(',')?.toSet(), "--zdaleka" in args, "--vyrez" in args, zabery(args))
            "hodnot" -> runBlocking { hodnot(File(opt("--sada") ?: error("--sada")), File(opt("--out") ?: "/tmp/cele"), opt("--paralelne")?.toInt() ?: 4, opt("--len")?.split(',')?.toSet(),
                opt("--citanie")?.let(::volba), opt("--sudca")?.let(::volba), "--zdaleka" in args, "--vyrez" in args, zabery(args)) }
            // the seeds of a generator whose task holds a text (spaces and backslashes aside): `cele najdi --typ T --text S`
            "najdi" -> { val t = opt("--typ") ?: error("--typ"); val text = (opt("--text") ?: error("--text")).filter { !it.isWhitespace() && it != '\\' }
                (0 until (opt("--do")?.toInt() ?: 20000)).filter { s -> Generators[t]?.invoke(Random(s))?.let { ulohaCela(it, kurz(t)).zadanie.filter { c -> !c.isWhitespace() && c != '\\' }.contains(text) } == true }
                    .take(5).forEach { println("gen:$t:$it  " + ulohaCela(Generators[t]!!(Random(it)), kurz(t)).zadanie.take(160)) }; 0 }
            // a real photo graded the app's way: `cele skutocna --foto F --ciel gen:T:S --out DIR [--vyrez]` (with --vyrez the
            // app of 4. 12.: cut to the page, turned upright; without, as before), the verdict and its marks in DIR
            "skutocna" -> runBlocking { skutocna(File(opt("--foto") ?: error("--foto")), opt("--ciel") ?: error("--ciel"), File(opt("--out") ?: error("--out")), "--vyrez" in args) }
            // a real photo (from disk) cut to its page as the app would: `cele orez --foto F.jpg --out G.jpg`
            "orez" -> { val f = File(opt("--foto") ?: error("--foto")); val img = javax.imageio.ImageIO.read(f)
                val o = orez(Fotka(Rukopis.jpeg(img, 0.95f), emptyList(), 0, emptyMap(), surova = img))
                File(opt("--out") ?: error("--out")).writeBytes(o.jpeg); println("${f.name}: výrez ${o.styl["vyrez"]}"); 0 }
            else -> { System.err.println("cele export|hodnot|kresli|orez"); 2 }
        }
    }

    /** "gpt-6.2-sol:high" → the model and its effort ("-" or none: the route's default). */
    private fun volba(s: String): Pair<String, String?> = s.substringBefore(':') to s.substringAfter(':', "").takeIf { it.isNotEmpty() && it != "-" }

    private fun export(out: File, seed: Int, typy: List<String>, ciele: List<String>? = null): Int {
        val a = JSONArray()
        for (ciel in ciele ?: typy.map { "gen:$it:$seed" }) {
            val t = ciel.split(':')[1]
            val u = uloha(ciel) ?: continue
            a.put(JSONObject().put("typ", t).put("ciel", ciel).put("nazov", u.nazov).put("zadanie", u.zadanie).put("body", u.body)
                .put("vlastna_rubrika", dev.hamper.tabula.data.Rubriky.kurzu(kurz(t))?.typ(t) != null)
                .put("casti", JSONArray().apply { if (ciel.startsWith("gen:")) Generators[t]?.invoke(Random(ciel.split(':')[2].toInt()))?.let { ex -> casti(ex).forEach { put(it) } } })
                .put("riadky_rubriky", JSONArray().apply { u.riadky.forEach { put("${it.text} (${it.body} b)") } })
                .put("hladane", JSONArray().apply { u.hladane.forEach { put("${it.otazka}" + (it.moznosti?.let { m -> " [možnosti: ${m.joinToString(" | ")}]" } ?: "") + " → správne: ${it.spravne}" + if (it.konecny) " (výsledok)" else "") } })
                .put("katalog", JSONArray().apply { u.strhy.forEach { put("${it.id}: ${it.co}") } })
                .put("vzor", u.vzor))
        }
        out.writeText(a.toString()); println("${a.length()} typov → $out"); return 0
    }

    /** Each part of an exercise: its kind and question, along the right answers (what the reader could look for). */
    private fun casti(ex: dev.hamper.tabula.data.Exercise): List<String> {
        val ans = ArrayList<Any>(); val out = ArrayList<String>()
        for (b in ex.parts) {
            val p = runCatching { b(ans) }.getOrNull() ?: break
            out += when (val a = p.answer) {
                is dev.hamper.tabula.data.Answer.Numbers -> { ans.add(a.expected); "Numbers ${a.labels} = ${a.shown}" }
                is dev.hamper.tabula.data.Answer.Choice -> { ans.add(a.correct); "Choice ${a.options} → ${a.correct}" }
                is dev.hamper.tabula.data.Answer.Pick -> { val r = (0 until (1 shl a.options.size)).map { m -> (0 until a.options.size).filter { m shr it and 1 == 1 }.toSet() }.firstOrNull { it.size in a.count && a.ok(it) } ?: emptySet(); ans.add(r); "Pick ${a.options} ${a.count} → $r" }
                is dev.hamper.tabula.data.Answer.Vectors -> { ans.add(a.example); "Vectors ${a.cells} p=${a.p} count=${a.count} group=${a.group} → ${a.example}" }
                is dev.hamper.tabula.data.Answer.Paper -> { ans.add(1); "Paper ${a.look} ${a.pts}" }
            } + " | " + p.q.take(160)
        }
        return out
    }

    /** Only the photos of the cases, as the grading run draws them (to look at the sample papers). */
    private fun kresli(sada: File, dir: File, len: Set<String>?, zdaleka: Boolean, vyrez: Boolean, zaber: (JSONObject, List<JSONObject>) -> Zaber = { _, _ -> Zaber() }): Int {
        dir.mkdirs()
        val rk = Rukopis(File(tutorData, "fonts").listFiles { f -> f.extension == "ttf" }?.sortedBy { it.name }.orEmpty(), null)
        var fotiek = 0; var orezane = 0; var cele = 0; val plochy = ArrayList<Double>(); val odrezane = ArrayList<String>()
        val vsetky = sada.readLines().filter { it.isNotBlank() }.map { JSONObject(it) }
        for (c in vsetky.filter { len == null || it.getString("id") in len }) {
            val id = c.getString("id")
            val riadky = c.getJSONArray("riadky").let { a -> (0 until a.length()).map { a.getString(it) } }
            val kresby = rk.nakresliText(riadky, Random(id.hashCode()), c.optBoolean("rozmazat"), zdaleka, zaber(c, vsetky)).map { if (vyrez) orez(it) else it }
            kresby.forEachIndexed { i, f -> File(dir, "$id-${i + 1}.jpg").writeBytes(f.jpeg) }
            for ((i, f) in kresby.withIndex()) {
                fotiek++
                val v = f.styl["vyrez"]?.takeIf { it != "-" } ?: continue
                orezane++; plochy += v.replace(',', '.').toDouble()
                if (f.styl["strana_cela"] != "nie") cele++ else odrezane += "$id-${i + 1}"
            }
            // where each line was drawn: [line from 0, photo from 0, x0, y0, x1, y1] as fractions of the photo
            File(dir, "$id-oblasti.json").writeText(JSONArray().apply { kresby.forEachIndexed { s, f -> f.oblasti.forEachIndexed { k, b -> put(JSONArray().put(f.riadky[k]).put(s).put(b[0]).put(b[1]).put(b[2]).put(b[3])) } } }.toString())
        }
        if (vyrez) println("výrez: orezaných $orezane/$fotiek, celá strana vo výreze $cele/$orezane, plocha medián ${plochy.sorted().getOrNull(plochy.size / 2)?.let { "%.2f".format(it) }}" +
            if (odrezane.isNotEmpty()) "; strana odrezaná: ${odrezane.joinToString(", ")}" else "")
        println("→ $dir"); return 0
    }

    private val Mena = mapOf("spravne" to "správne", "forma" to "forma", "postup" to "zlý postup", "vypocet" to "chyba vo výpočte", "zdovodnenie" to "chýba zdôvodnenie", "necitatelne" to "nečitateľné")

    /** Every failed call by model and kind (refused, limited, busy), counted also when a retry then succeeded. */
    private class Pocitadlo(val k: dev.hamper.tabula.tutor.ResponsesKlient) : dev.hamper.tabula.tutor.ResponsesKlient {
        val chyby = java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.atomic.AtomicInteger>()
        val volania = java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.atomic.AtomicInteger>()
        override suspend fun odpoved(telo: JSONObject, onText: (String) -> Unit): dev.hamper.tabula.tutor.Odpoved {
            val m = telo.optString("model") + ":" + (telo.optJSONObject("reasoning")?.optString("effort") ?: "-")
            volania.getOrPut(m) { java.util.concurrent.atomic.AtomicInteger() }.incrementAndGet()
            try { return k.odpoved(telo, onText) } catch (e: TutorChyba) {
                chyby.getOrPut("$m ${e.druh} ${e.kod}") { java.util.concurrent.atomic.AtomicInteger() }.incrementAndGet(); throw e
            }
        }
        override suspend fun modely() = k.modely()
    }

    /** The numbers written on a paper (as digits, in any notation), to compare what was drawn with what was read. */
    private fun cisla(riadky: List<String>): Map<String, Int> = riadky.joinToString(" ").replace("θ", "0").replace("\\theta", "0").replace("\\mathbf{o}", "0").replace("\\mathbf{0}", "0")
        .replace(Regex("""\\(begin|end)\{[a-z]*\}(\{[^}]*\})?"""), " ").replace(Regex("""\\[a-zA-Z]+"""), " ")
        .let { t -> Regex("\\d+").findAll(t).map { it.value.trimStart('0').ifEmpty { "0" } } }.groupingBy { it }.eachCount()

    private fun rozdiel(a: Map<String, Int>, b: Map<String, Int>) = (a.keys + b.keys).sumOf { kotlin.math.abs((a[it] ?: 0) - (b[it] ?: 0)) }

    private fun percentil(xs: List<Long>, p: Double) = xs.sorted().let { if (it.isEmpty()) 0 else it[((it.size - 1) * p).toInt()] }

    /**
     * The photo as the app sends it with the page cut out and turned straight (tutor/Strana.kt): from the camera's frame
     * when there is one, else from the photo; the drawn lines' boxes moved onto the cut. Says in its style how much of the
     * frame was kept, the tilt, and whether the whole page is in the cut.
     */
    fun orez(f: Fotka): Fotka {
        val img = f.surova ?: javax.imageio.ImageIO.read(java.io.ByteArrayInputStream(f.jpeg))
        val maly = Rukopis.zmensi(img, dev.hamper.tabula.tutor.STRANA_NAHLAD)
        val v = dev.hamper.tabula.tutor.vyrezStrany(maly.getRGB(0, 0, maly.width, maly.height, null, 0, maly.width), maly.width, maly.height)
            ?: return f.copy(styl = f.styl + ("vyrez" to "-"), surova = null)
        // drawn at full size, then shrunk as any photo (a 2× shrink in one bilinear step would lose thin strokes)
        val r = v.rez(img.width, img.height, 0, Int.MAX_VALUE)
        val out = java.awt.image.BufferedImage(r.sirka, r.vyska, java.awt.image.BufferedImage.TYPE_INT_RGB)
        out.createGraphics().apply {
            color = java.awt.Color(128, 128, 128); fillRect(0, 0, r.sirka, r.vyska)
            setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            drawImage(img, java.awt.geom.AffineTransform(r.m[0], r.m[3], r.m[1], r.m[4], r.m[2], r.m[5]), null); dispose()
        }
        val W = img.width.toDouble(); val H = img.height.toDouble()
        fun bod(x: Double, y: Double) = java.awt.geom.Point2D.Double(r.x(x * W, y * H) / r.sirka, r.y(x * W, y * H) / r.vyska)
        // a line's box: its corners on the page, through the photo onto the cut (a frame box of a turned line would hold its neighbours)
        val naRam = f.naRam
        val oblasti = if (naRam != null) f.oblastiNaStrane.map { b -> listOf(b[0] to b[1], b[2] to b[1], b[2] to b[3], b[0] to b[3]).map { (x, y) -> naRam(x, y).let { q -> bod(q.x, q.y) } }
            .let { p -> listOf(p.minOf { it.x }, p.minOf { it.y }, p.maxOf { it.x }, p.maxOf { it.y }) } }
            else f.oblasti.map { b -> listOf(bod(b[0], b[1]), bod(b[2], b[1]), bod(b[2], b[3]), bod(b[0], b[3])).let { p -> listOf(p.minOf { it.x }, p.minOf { it.y }, p.maxOf { it.x }, p.maxOf { it.y }) } }
        val rohy = f.rohy.map { bod(it.x, it.y) }
        val cela = rohy.isEmpty() || rohy.all { it.x in -1e-6..1 + 1e-6 && it.y in -1e-6..1 + 1e-6 }
        val plocha = v.sirka * v.vyska * maxOf(W, H) * maxOf(W, H) / (W * H)
        return f.copy(jpeg = Rukopis.jpeg(Rukopis.zmensi(out, 2048), 0.85f), oblasti = oblasti,
            styl = f.styl + ("vyrez" to "%.2f".format(plocha)) + ("vyrez_uhol" to "%.0f".format(v.uhol)) + ("strana_cela" to if (cela) "áno" else "nie"), surova = null, rohy = rohy, naRam = null)
    }

    /** A real photo through the app's whole way (ohodnotCele), with what the screen would draw on it. */
    private suspend fun skutocna(foto: File, ciel: String, dir: File, vyrez: Boolean): Int {
        dir.mkdirs()
        val u = uloha(ciel) ?: error("no task $ciel")
        val src = javax.imageio.ImageIO.read(foto)
        val img = java.awt.image.BufferedImage(src.width, src.height, java.awt.image.BufferedImage.TYPE_INT_RGB).apply { createGraphics().apply { drawImage(src, 0, 0, null); dispose() } }
        val f0 = Fotka(Rukopis.jpeg(Rukopis.zmensi(img, 2048), 0.85f), emptyList(), 0, emptyMap(), surova = img)
        val f = if (vyrez) orez(f0) else f0
        File(dir, "poslana.jpg").writeBytes(f.jpeg)
        val k = Pocitadlo(HttpResponses(harnessSiwc(), logCli))
        val n = Nastavenie.z(k.modely()) ?: error("no model")
        var fotky = listOf(f.jpeg)
        val t0 = System.currentTimeMillis()
        // as on the phone; without --vyrez the app before 4. 12.: one reading, as the photo came
        val h = if (vyrez) dev.hamper.tabula.tutor.ohodnotCele(k, n, n.cele, u, fotky, onStav = { System.err.println(it) }, onFotky = { fotky = it })
            else {
                val p = dev.hamper.tabula.tutor.sOpakovanim { citajCele(k, n.copy(modelCitania = n.cele.citanie.first().model, usilieCitania = n.cele.citanie.first().usilie), u, fotky) }.first
                val kk = over(u, p)
                if (p.ineZadanie || p.necitatelne || p.riadky.isEmpty()) vyhodnot(u, p, kk, null)
                else vyhodnot(u, p, kk, dev.hamper.tabula.tutor.sOpakovanim { hodnotCele(k, n.copy(modelVysvetlenia = n.cele.sudca.first().model), u, p, kk, n.cele.sudca.first().usilie) }.first)
            }
        fotky.forEachIndexed { i, b -> File(dir, "precitana-${i + 1}.jpg").writeBytes(b) }
        val (znacky, fajky) = dev.hamper.tabula.screens.znackyHodnotenia(h, fotky.size)
        fun ob(o: dev.hamper.tabula.tutor.Oblast) = JSONArray().put(o.strana).put(o.x0).put(o.y0).put(o.x1).put(o.y1)
        val out = JSONObject().put("ciel", ciel).put("zadanie", u.zadanie).put("vyrez", f.styl["vyrez"] ?: "-").put("ms", System.currentTimeMillis() - t0)
            .put("body", h.body).put("max", h.max).put("necitatelne", h.necitatelne).put("cast_neprecitana", h.castNeprecitana).put("zhrnutie", h.zhrnutie)
            .put("strany", JSONArray().apply { h.prepis.strany.forEach { put(JSONObject().put("strana", it.strana).put("citatelnost", it.citatelnost.name).put("otocenie", it.otocenie).put("problem", it.problem ?: JSONObject.NULL)) } })
            .put("riadky", JSONArray().apply { h.prepis.riadky.forEachIndexed { i, r -> put(JSONObject().put("text", r).put("oblast", h.prepis.oblasti[i + 1]?.let(::ob) ?: JSONObject.NULL)) } })
            .put("strhy", JSONArray().apply { h.strhy.forEach { put(JSONObject().put("kod", it.strh.id).put("body", it.body).put("kde", JSONArray(it.kde)).put("preco", it.preco).put("appka", it.appka).put("neprecitane", h.neprecitane(it))) } })
            .put("znacky", JSONArray().apply { znacky.forEach { z -> put(JSONObject().put("cislo", z.cislo).put("kod", z.strh.strh.id).put("neprecitana", z.neprecitana).put("oblasti", JSONArray().apply { z.oblasti.forEach { put(ob(it)) } })) } })
            .put("fajky", JSONArray().apply { fajky.forEach { put(ob(it.oblast)) } })
            .put("necitane", JSONArray().apply { dev.hamper.tabula.screens.necitaneOblasti(h, fotky.size).forEach { put(ob(it)) } })
        File(dir, "verdikt.json").writeText(out.toString())
        println("${foto.name}: ${h.body}/${h.max}" + (if (h.castNeprecitana) " (časť neprečítaná)" else "") + (if (h.necitatelne) " nečitateľné" else "") +
            ", otočenie ${h.prepis.strany.map { it.otocenie }}, výrez ${f.styl["vyrez"] ?: "-"}, kódy ${h.strhy.map { it.strh.id }} → $dir")
        return 0
    }

    /** How tall the page is on a photo as sent, in pixels (from its corners), and as the reader gets it (`detail: high` shrinks to about 1 830 px). */
    private fun vyskaStrany(f: Fotka): Pair<Int, Int>? {
        if (f.rohy.isEmpty()) return null
        val img = javax.imageio.ImageIO.read(java.io.ByteArrayInputStream(f.jpeg))
        val px = (f.rohy.maxOf { it.y } - f.rohy.minOf { it.y }) * img.height
        return px.toInt() to (px * minOf(1.0, 1830.0 / maxOf(img.width, img.height))).toInt()
    }

    private suspend fun hodnot(sada: File, dir: File, paralelne: Int, len: Set<String>?, citanie: Pair<String, String?>?, sudca: Pair<String, String?>?,
                               zdaleka: Boolean = false, vyrez: Boolean = false, zaber: (JSONObject, List<JSONObject>) -> Zaber = { _, _ -> Zaber() }): Int = kotlinx.coroutines.coroutineScope {
        dir.mkdirs()
        val fotkyDir = File(dir, "fotky").apply { mkdirs() }
        val fonts = File(tutorData, "fonts").listFiles { f -> f.extension == "ttf" }?.sortedBy { it.name }.orEmpty()
        val rk = Rukopis(fonts, null)
        val pk = Pocitadlo(HttpResponses(harnessSiwc(), logCli))
        val k: dev.hamper.tabula.tutor.ResponsesKlient = pk
        val z = Nastavenie.z(k.modely()) ?: error("no model")
        // the reader and the judge of a whole solution: given, or what the app picks for a practice problem
        val volbaCitania = citanie ?: (z.cele.citanie.first().model to z.cele.citanie.first().usilie)
        val volbaSudcu = sudca ?: (z.cele.sudca.first().model to z.cele.sudca.first().usilie)
        val n = Nastavenie(volbaCitania.first, volbaCitania.second, volbaSudcu.first)
        val usilieSudcu = volbaSudcu.second
        fun meno(v: Pair<String, String?>) = v.first + "_" + (v.second ?: "-")
        // what the models said is cached by exactly what they were given: the reading by its model, effort, prompt, the task
        // as the reader sees it and the photos; the judge by its model, effort and whole input. A changed rubric asks the
        // judge again only where its input changed, and the app's rules run on every report.
        val rubriky = listOf("dml", "la1").joinToString("") { runCatching { dev.hamper.tabula.platform.Assets.read("rubriky/$it.json") }.getOrDefault("") }
        val cfg = "${meno(volbaCitania)}-${meno(volbaSudcu)}-" + (PokynCitaniaCeleho + PokynHodnoteniaCeleho + rubriky).hashCode().toUInt().toString(16)
        val cache = File(dir, "cache").apply { mkdirs() }
        fun h(vararg x: String) = java.security.MessageDigest.getInstance("SHA-256").digest(x.joinToString("\u0000").toByteArray()).joinToString("") { "%02x".format(it) }.take(24)
        val vsetky = sada.readLines().filter { it.isNotBlank() }.map { JSONObject(it) }
        val pripady = vsetky.filter { len == null || it.getString("id") in len }
        val sem = Semaphore(paralelne)
        val vysledky = pripady.map { c ->
            async(Dispatchers.IO) {
                sem.withPermit {
                    val id = c.getString("id")
                    val u = uloha(c.getString("ciel"))?.let { vlastna(it, c) } ?: return@withPermit null
                    val riadky = c.getJSONArray("riadky").let { a -> (0 until a.length()).map { a.getString(it) } }
                    val r = Random(id.hashCode())
                    var kresby = rk.nakresliText(riadky, r, c.optBoolean("rozmazat"), zdaleka, zaber(c, vsetky)).map { if (vyrez) orez(it) else it.copy(surova = null) }
                    val fotky = kresby.mapIndexed { i, f -> File(fotkyDir, "$id-${i + 1}.jpg").also { it.writeBytes(f.jpeg) }.readBytes() }
                    // a photo of a framing other than the plain one is known by its bytes (the plain one by what is on it, as cached before)
                    val foto = if (zdaleka || vyrez) h(*fotky.map { b -> java.security.MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) } }.toTypedArray())
                        else h(riadky.joinToString("\n"), if (c.optBoolean("rozmazat")) "rozmazat-2" else "")
                    val ramovanie = (JSONArray().apply { kresby.forEach { f -> put(JSONObject().put("vyrez", f.styl["vyrez"] ?: JSONObject.NULL).put("strana_cela", f.styl["strana_cela"] ?: JSONObject.NULL)
                        .apply { for (k in listOf("otoc", "ine", "odrez", "narovnane")) f.styl[k]?.let { put(k, it) } }
                        .put("vyska_strany", vyskaStrany(f)?.let { JSONArray().put(it.first).put(it.second) } ?: JSONObject.NULL)) } })
                    val gemKontext = u.kontextGem?.takeIf { u.gemy.isNotEmpty() }
                    // a task with a set or vectors to read: "v2", the transcript keeps them (v1 dropped them)
                    val verzia = if (u.hladane.any { it.vyber || it.vektory != null }) listOf("v2") else emptyList()
                    val surove = JSONObject().put("id", id).put("strany", fotky.size).put("ramovanie", ramovanie)
                    // the reading of [fotky], known as [foto] in the cache
                    suspend fun precitaj(fotky: List<ByteArray>, foto: String): JSONObject {
                        val fc = File(cache, "citanie-" + h(*(verzia + listOf(meno(volbaCitania), PokynCitaniaCeleho, dev.hamper.tabula.tutor.vstupCitaniaCeleho(u, fotky.size), foto, gemKontext?.zadanie ?: "-")).toTypedArray()) + ".json")
                        if (fc.exists()) return JSONObject(fc.readText())
                        val t0 = System.currentTimeMillis()
                        // the GEM reader in parallel, as on the phone (tutor/CeleRiesenie.kt, ohodnotCele); its raw text is cached
                        val gemText = kotlinx.coroutines.coroutineScope { async { gemKontext?.let { kg -> runCatching { dev.hamper.tabula.tutor.sOpakovanim { dev.hamper.tabula.tutor.citaj(k, n, kg, fotky) }.second.text }.getOrNull() } } }
                        val (prep, _) = dev.hamper.tabula.tutor.sOpakovanim { citajCele(k, n, u, fotky) }
                        return JSONObject().put("prepis", dev.hamper.tabula.tutor.prepisCelyJson(prep)).put("gem", gemText.await() ?: JSONObject.NULL).put("ms_citanie", System.currentTimeMillis() - t0)
                            .also { fc.writeText(it.toString()) }
                    }
                    try {
                        var citanie = precitaj(fotky, foto)
                        // the app's way (--vyrez): a photo the reader calls turned is turned upright and read again; the truth turns with it
                        // (at most twice, as ohodnotCele)
                        var f = fotky
                        if (vyrez) repeat(2) {
                            val prep0 = prepisZJson(citanie.getJSONObject("prepis"), u)
                            val rovne = dev.hamper.tabula.tutor.narovnaj(prep0, f) ?: return@repeat
                            val o = dev.hamper.tabula.tutor.otocenia(prep0, f.size)
                            val prve = citanie.optLong("ms_citanie")
                            f = rovne
                            citanie = precitaj(rovne, h(*rovne.map { b -> java.security.MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) } }.toTypedArray()))
                            citanie = JSONObject(citanie.toString()).put("ms_citanie", prve + citanie.optLong("ms_citanie"))
                            rovne.forEachIndexed { i, b -> File(fotkyDir, "$id-${i + 1}.jpg").writeBytes(b) }
                            kresby = kresby.mapIndexed { i, k -> if (o[i] == 0) k else k.copy(jpeg = rovne[i], oblasti = k.oblasti.map { otocBox(it, o[i]) }, styl = k.styl + ("narovnane" to ((k.styl["narovnane"]?.let { "$it+" } ?: "") + o[i]))) }
                            for (i in 0 until ramovanie.length()) kresby[i].styl["narovnane"]?.let { ramovanie.getJSONObject(i).put("narovnane", it) }
                        }
                        val prep = prepisZJson(citanie.getJSONObject("prepis"), u)
                        val gt = citanie.opt("gem") as? String
                        val kk = over(u, prep, gemVysledok(u, gt))
                        var sudca: JSONObject? = null
                        if (!(prep.ineZadanie || prep.necitatelne || prep.riadky.isEmpty())) {
                            val fs = File(cache, "sudca-" + h(meno(volbaSudcu), PokynHodnoteniaCeleho, vstupHodnoteniaCeleho(u, prep, kk)) + ".json")
                            sudca = if (fs.exists()) JSONObject(fs.readText()) else {
                                val t1 = System.currentTimeMillis()
                                val s = dev.hamper.tabula.tutor.sOpakovanim { hodnotCele(k, n, u, prep, kk, usilieSudcu) }.first
                                sudcaJson(s).put("ms_sudca", System.currentTimeMillis() - t1).also { fs.writeText(it.toString()) }
                            }
                        }
                        surove.put("prepis", citanie.getJSONObject("prepis")).put("gem", citanie.opt("gem") ?: JSONObject.NULL).put("sudca", sudca ?: JSONObject.NULL)
                            .put("ms_citanie", citanie.optLong("ms_citanie")).put("ms_sudca", sudca?.optLong("ms_sudca") ?: 0L).put("ms", citanie.optLong("ms_citanie") + (sudca?.optLong("ms_sudca") ?: 0L))
                    } catch (e: TutorChyba) {
                        if (e.druh == TutorChyba.Druh.LIMIT) System.err.println("LIMIT: ${e.popis()}")
                        surove.put("chyba", e.popis())
                    }
                    val o = JSONObject(surove.toString())
                    if (!o.has("chyba")) {
                        val prep = prepisZJson(o.getJSONObject("prepis"), u)
                        val kk = over(u, prep, gemVysledok(u, o.opt("gem") as? String))
                        val s = o.optJSONObject("sudca")?.let { sudcaZ(it, u) }
                        val v = vyhodnot(u, prep, kk, s)
                        o.put("vystup", zapis(v)).put("vstup_sudcu", if (s != null) vstupHodnoteniaCeleho(u, prep, kk) else "")
                            .put("zle_cisla", rozdiel(cisla(riadky), cisla(prep.riadky)))
                            .put("app_zle_hodnoty", kk.hodnoty.count { it.ok == false && u.hladane[it.h].konecny }).put("app_dobre_hodnoty", kk.hodnoty.count { it.ok == true && u.hladane[it.h].konecny })
                            .put("app_zle_pocty", kk.zlePocty.count { !it.nasleduje }).put("app_nasledujuce_pocty", kk.zlePocty.count { it.nasleduje }).put("app_zla_gem", kk.zlaGem.size)
                            .put("lokalizacia", Lokalizacia.merania(v, riadky, kresby))
                    }
                    System.err.println("  $id: " + (o.optString("chyba").ifEmpty { o.getJSONObject("vystup").let { "${it.getInt("body")}/${it.getInt("max")} " + it.getJSONArray("kody") } }))
                    c to o
                }
            }
        }.awaitAll().filterNotNull()

        // the verdict against the truth
        val rows = ArrayList<JSONObject>()
        // deductions that cost nothing (a remark, Strh.poznamka): a right paper may get one, a paper whose only flaw is one keeps its points
        val poznamky = listOf("dml", "la1").mapNotNull { Rubriky.kurzu(it) }.flatMap { r -> r.strhy.values.filter { it.poznamka }.map { it.id } }.toSet()
        for ((c, o) in vysledky) {
            val id = c.getString("id"); val druh = c.getString("druh")
            if (o.has("chyba")) { rows += JSONObject().put("id", id).put("zlyhanie", o.getString("chyba")); continue }
            val v = o.getJSONObject("vystup")
            val kody = v.getJSONArray("kody").let { a -> (0 until a.length()).map { a.getString(it) } }.toSet()
            val ocak = c.optJSONObject("ocakavane")?.optJSONArray("kody")?.let { a -> (0 until a.length()).map { a.getString(it) } }.orEmpty().toSet()
            val plne = v.getBoolean("plne"); val necit = v.getBoolean("necitatelne")
            val lenPoznamka = ocak.isNotEmpty() && ocak.all { it in poznamky }
            val zhoda = when {
                druh == "spravne" -> plne && kody.all { it in poznamky }
                druh == "necitatelne" -> necit
                lenPoznamka -> plne && !necit && kody.any { it in ocak }
                else -> !plne && !necit && (ocak.isEmpty() || kody.any { it in ocak })
            }
            // the paper's result is right on every kind but a slip mid-way (whose slip need not reach every result, so it
            // says nothing here); its arithmetic is right where neither the form nor the numbers are the paper's fault
            val vysledokDobry = druh in setOf("spravne", "forma", "postup", "zdovodnenie")
            val bezPoctovejChyby = druh in setOf("spravne", "zdovodnenie")
            val appka = v.getJSONArray("riadky").let { a -> (0 until a.length()).sumOf { i -> a.getJSONObject(i).getJSONArray("strhy").let { s -> (0 until s.length()).count { s.getString(it).endsWith("[appka]") } } } }
            rows += JSONObject().put("id", id).put("typ", c.getString("ciel").split(':')[1]).put("druh", druh).put("zhoda", zhoda)
                .put("body", v.getInt("body")).put("max", v.getInt("max")).put("kody", JSONArray(kody.toList())).put("ocakavane", JSONArray(ocak.toList()))
                .put("spravne_stratilo", druh == "spravne" && !plne && !necit)
                .put("zly_vysledok_plne", v.getBoolean("zly_vysledok") && plne)
                .put("pod_dnom", !necit && v.getInt("body") < v.optInt("dno"))
                .put("prehliadnute", druh in setOf("forma", "postup", "vypocet", "zdovodnenie") && plne && !lenPoznamka)
                .put("necitatelne_hodnotene", druh == "necitatelne" && !necit)
                .put("citatelne_odmietnute", druh != "necitatelne" && necit)
                .put("zle_cisla", if (druh == "necitatelne") 0 else o.optInt("zle_cisla"))
                .put("zle_precitany_vysledok", vysledokDobry && o.optInt("app_zle_hodnoty") > 0)
                .put("falosny_pocet", bezPoctovejChyby && (o.optInt("app_zle_pocty") > 0 || o.optInt("app_zla_gem") > 0))
                .put("appka_dorovnala", appka > 0)
                .put("ms", o.optLong("ms")).put("ms_citanie", o.optLong("ms_citanie")).put("ms_sudca", o.optLong("ms_sudca")).put("strany", o.optInt("strany"))
                .put("lok", o.optJSONObject("lokalizacia") ?: JSONObject.NULL).put("ramovanie", o.optJSONArray("ramovanie") ?: JSONArray())
        }
        val ok = rows.filter { !it.has("zlyhanie") }
        val md = StringBuilder("# Celé riešenie: $cfg\n\n| typ | zhoda | správne bez straty | zlý výsledok s plnými bodmi |\n|---|---|---|---|\n")
        for ((typ, rs) in ok.groupBy { it.getString("typ") }.toSortedMap()) {
            val spr = rs.filter { it.getString("druh") == "spravne" }
            md.append("| $typ | ${rs.count { it.getBoolean("zhoda") }}/${rs.size} | ${spr.count { !it.getBoolean("spravne_stratilo") }}/${spr.size} | ${rs.count { it.getBoolean("zly_vysledok_plne") }} |\n")
        }
        md.append("\nPo druhoch: " + ok.groupBy { it.getString("druh") }.toSortedMap().entries.joinToString(", ") { (d, rs) -> "$d ${rs.count { it.getBoolean("zhoda") }}/${rs.size}" } + "\n")
        val ms = ok.map { it.getLong("ms") }
        md.append("\nSpolu: zhoda ${ok.count { it.getBoolean("zhoda") }}/${ok.size}, správne so stratou ${ok.count { it.getBoolean("spravne_stratilo") }}, zlý výsledok s plnými bodmi ${ok.count { it.getBoolean("zly_vysledok_plne") }}, potvrdené výsledky pod dnom ${ok.count { it.optBoolean("pod_dnom") }}, zlyhania ${rows.size - ok.size}, medián času ${percentil(ms, 0.5) / 1000} s\n")
        md.append("Prehliadnutá chyba (plné body pri chybnom papieri) ${ok.count { it.getBoolean("prehliadnute") }}, nečitateľné ohodnotené ${ok.count { it.getBoolean("necitatelne_hodnotene") }}, čitateľné odmietnuté ${ok.count { it.getBoolean("citatelne_odmietnute") }}\n")
        md.append("Čítanie: papiere so zle prečítaným číslom ${ok.count { it.getInt("zle_cisla") > 0 }} (čísel spolu ${ok.sumOf { it.getInt("zle_cisla") }}), správny výsledok prečítaný ako zlý ${ok.count { it.getBoolean("zle_precitany_vysledok") }}, nepravdivá chyba výpočtu alebo GEM pri papieri bez nej ${ok.count { it.getBoolean("falosny_pocet") }}\n")
        md.append("Strhnutie doplnila appka (sudca chybu nepomenoval) ${ok.count { it.getBoolean("appka_dorovnala") }}\n")
        md.append("Čas: čítanie medián ${percentil(ok.map { it.getLong("ms_citanie") }, 0.5) / 1000} s, p90 ${percentil(ok.map { it.getLong("ms_citanie") }, 0.9) / 1000} s; sudca medián ${percentil(ok.filter { it.getLong("ms_sudca") > 0 }.map { it.getLong("ms_sudca") }, 0.5) / 1000} s, p90 ${percentil(ok.filter { it.getLong("ms_sudca") > 0 }.map { it.getLong("ms_sudca") }, 0.9) / 1000} s; spolu medián ${percentil(ms, 0.5) / 1000} s, p90 ${percentil(ms, 0.9) / 1000} s, max ${(ms.maxOrNull() ?: 0) / 1000} s\n")
        md.append(Lokalizacia.suhrn(ok)).append("\n")
        val ramy = ok.flatMap { r -> r.getJSONArray("ramovanie").let { a -> (0 until a.length()).map { a.getJSONObject(it) } } }
        val vysky = ramy.mapNotNull { it.optJSONArray("vyska_strany") }
        if (vysky.isNotEmpty()) md.append("Strana na fotke: výška medián ${percentil(vysky.map { it.getLong(0) }, 0.5)} px odoslaných, ${percentil(vysky.map { it.getLong(1) }, 0.5)} px u čitateľa (p10 ${percentil(vysky.map { it.getLong(1) }, 0.1)} px)\n")
        val orezane = ramy.filter { (it.opt("vyrez") as? String)?.let { v -> v != "-" } == true }
        if (ramy.any { it.has("vyrez") && !it.isNull("vyrez") }) md.append("Výrez: orezaných ${orezane.size}/${ramy.size} fotiek, celá strana vo výreze ${orezane.count { it.optString("strana_cela") != "nie" }}/${orezane.size}, plocha výrezu medián ${orezane.map { it.getString("vyrez").replace(',', '.').toDouble() }.sorted().let { if (it.isEmpty()) "-" else "%.2f".format(it[it.size / 2]) }}\n")
        md.append("Volania v tomto behu: " + pk.volania.entries.joinToString(", ") { "${it.key} ${it.value}" }.ifEmpty { "žiadne (všetko z cache)" } + "\n")
        md.append("Odmietnuté alebo obmedzené volania v tomto behu: " + pk.chyby.entries.joinToString(", ") { "${it.key} ${it.value}" }.ifEmpty { "žiadne" } + "\n\n")
        for (r in ok.filter { !it.getBoolean("zhoda") }) md.append("- ✗ ${r.getString("id")} (${Mena[r.getString("druh")]}): ${r.getInt("body")}/${r.getInt("max")}, kódy ${r.getJSONArray("kody")}, čakané ${r.getJSONArray("ocakavane")}\n")
        for (r in rows.filter { it.has("zlyhanie") }) md.append("- ! ${r.getString("id")}: ${r.getString("zlyhanie")}\n")
        File(dir, "report-${sada.nameWithoutExtension}-$cfg.md").writeText(md.toString())
        File(dir, "report-${sada.nameWithoutExtension}-$cfg.json").writeText(JSONArray().apply { rows.forEach { put(it) } }.toString())
        File(dir, "vystupy-${sada.nameWithoutExtension}-$cfg.jsonl").writeText(vysledky.joinToString("\n") { (c, o) -> JSONObject().put("id", c.getString("id")).put("druh", c.getString("druh")).put("riadky", c.getJSONArray("riadky")).put("o", o).toString() })
        println(md)
        0
    }

    /** The engine's check of the GEMs from the GEM reader's raw answer (null: no GEM in the problem, or no answer). */
    private fun gemVysledok(u: UlohaCela, text: String?) = text?.let { dev.hamper.tabula.tutor.prepisZJson(it) }?.let { dev.hamper.tabula.tutor.vyhodnot(u.gemy, it) }

    private fun prepisZJson(o: JSONObject, u: UlohaCela) = dev.hamper.tabula.tutor.prepisCelyZJson(o.toString(), u)!!
    private fun sudcaJson(s: dev.hamper.tabula.tutor.SudcaCely) = JSONObject().put("citatelne", s.citatelne).put("zhrnutie", s.zhrnutie)
        .put("riadky", JSONArray().apply { s.riadky.forEach { (i, r) -> put(JSONObject().put("riadok", i + 1)
            .put("strhy", JSONArray().apply { r.forEach { (kod, kde, preco) -> put(JSONObject().put("kod", kod).put("kde", JSONArray(kde)).put("preco", preco)) } })) } })
    private fun sudcaZ(o: JSONObject, u: UlohaCela) = dev.hamper.tabula.tutor.sudcaZJson(o.toString(), u)

    /** What a verdict says, for the report and for blind judges. */
    fun zapis(v: HodnotenieCele): JSONObject = JSONObject()
        .put("body", v.body).put("max", v.max).put("dno", v.dno).put("plne", v.plne).put("necitatelne", v.necitatelne)
        .put("zly_vysledok", v.kontrola.hodnoty.any { it.ok == false && v.uloha.hladane[it.h].konecny })
        .put("kody", JSONArray(v.riadky.flatMap { r -> r.strhy.map { it.strh.id } }.distinct()))
        .put("prepis", JSONArray(v.prepis.riadky))
        .put("hodnoty", JSONArray().apply { v.kontrola.hodnoty.forEach { put(JSONObject().put("co", v.uloha.hladane[it.h].otazka).put("napisane", it.napisane ?: JSONObject.NULL).put("ok", it.ok ?: JSONObject.NULL)) } })
        .put("pocty", JSONArray().apply { v.kontrola.pocty.forEach { put("${it.zapis}: ${it.ok}") } })
        .put("gem", JSONArray().apply { v.kontrola.gem.forEach { put("${it.ok}: ${it.veta}") } })
        .put("riadky", JSONArray().apply { v.riadky.forEach { r -> put(JSONObject().put("riadok", r.riadok.text).put("ziskane", r.ziskane).put("z", r.riadok.body)
            .put("strhy", JSONArray().apply { r.strhy.forEach { s -> put("${s.strh.id} −${s.body} ${s.kde} ${s.preco}" + if (s.appka) " [appka]" else "") } })) } })
        .put("zhrnutie", v.zhrnutie)
}
