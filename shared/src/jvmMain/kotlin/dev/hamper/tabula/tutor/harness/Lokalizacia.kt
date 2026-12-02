package dev.hamper.tabula.tutor.harness

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.tutor.HodnotenieCele
import dev.hamper.tabula.tutor.Oblast
import dev.hamper.tabula.tutor.doveryhodneOblasti
import kotlin.math.max
import kotlin.math.min

/*
 * Where the marks of a verdict land on the photo, against where the generator drew each line (docs/TUTOR.md, "Značky na
 * fotke"). The reader's lines are matched to the written lines by their text (in order; several read lines may be one
 * written line, a chain of matrices), then each region the reader gave is put on the written line it covers most. A
 * region on its own line is a hit; a mark (a deduction at the lines it names) is wrong when a region it is drawn at lies
 * on another written line than the one that read line is.
 */
object Lokalizacia {
    /**
     * The letters, digits and signs of a line, without TeX commands and "mod": enough to tell the lines of one paper
     * apart, also "−727 = (−47)·15 − 7" from "727 = 47·15 + 7" a line above it.
     */
    private fun kostra(s: String): String = s
        .replace(Regex("\\\\(begin|end)\\{[a-zA-Z*]+\\}"), " ")
        .replace(Regex("\\\\[a-zA-Z]+"), " ")
        .lowercase().replace("mod", "").replace('−', '-')
        .filter { it.isLetterOrDigit() || it == '-' || it == '+' }

    private fun lcs(a: String, b: String): Int {
        if (a.isEmpty() || b.isEmpty()) return 0
        val d = IntArray(b.length + 1)
        for (i in a.indices) {
            var pred = 0
            for (j in b.indices) { val t = d[j + 1]; d[j + 1] = if (a[i] == b[j]) pred + 1 else max(d[j + 1], d[j]); pred = t }
        }
        return d[b.length]
    }

    /**
     * How much of the read line is in the written one, halved at most for a length mismatch either way: a part of a
     * matrix line still matches its line, but "n = 0." matches the line "n = 0." better than a longer neighbour that
     * merely contains an n and a 0.
     */
    internal fun podobnost(citane: String, pravda: String): Double {
        val a = kostra(citane); val b = kostra(pravda)
        if (a.length < 2 || b.isEmpty()) return 0.0
        val dlzky = min(a.length, b.length).toDouble() / max(a.length, b.length)
        return lcs(a, b).toDouble() / a.length * (0.5 + 0.5 * dlzky)
    }

    /** Each read line's written line (or -1), in order; several read lines may share one written line. */
    fun zarovnaj(citane: List<String>, pravda: List<String>): IntArray {
        val n = citane.size; val m = pravda.size
        val sim = Array(n) { i -> DoubleArray(m) { j -> podobnost(citane[i], pravda[j]) } }
        // g[i][t+1]: best score of read lines 0..i with the last assigned written line t (-1: none yet)
        val g = Array(n + 1) { DoubleArray(m + 1) { Double.NEGATIVE_INFINITY } }
        val z = Array(n + 1) { IntArray(m + 1) { -2 } }
        g[0][0] = 0.0
        for (i in 0 until n) for (t in -1 until m) {
            val base = g[i][t + 1]; if (base == Double.NEGATIVE_INFINITY) continue
            if (base > g[i + 1][t + 1]) { g[i + 1][t + 1] = base; z[i + 1][t + 1] = -1 * 1000 - (t + 1) }
            for (u in max(t, 0) until m) {
                val s = sim[i][u]; if (s < 0.4) continue
                if (base + s > g[i + 1][u + 1]) { g[i + 1][u + 1] = base + s; z[i + 1][u + 1] = t + 1 }
            }
        }
        val out = IntArray(n) { -1 }
        var t = (0..m).maxBy { g[n][it] }
        for (i in n downTo 1) {
            val p = z[i][t]
            if (p <= -1000) { out[i - 1] = -1; t = -(p + 1000) } else { out[i - 1] = t - 1; t = p }
        }
        return out
    }

    /** The written line (index into the paper) a region covers most, -1 when it covers none. */
    private fun pristala(o: Oblast, kresby: List<Fotka>): Int {
        val f = kresby.getOrNull(o.strana) ?: return -1
        var best = -1; var bestA = 0.0
        f.oblasti.forEachIndexed { k, b ->
            val ix = min(o.x1, b[2]) - max(o.x0, b[0]); val iy = min(o.y1, b[3]) - max(o.y0, b[1])
            if (ix > 0 && iy > 0 && ix * iy > bestA) { bestA = ix * iy; best = f.riadky[k] }
        }
        return best
    }

    fun merania(v: HodnotenieCele, pravda: List<String>, kresby: List<Fotka>): JSONObject {
        val p = v.prepis
        val zar = zarovnaj(p.riadky, pravda)
        val dov = doveryhodneOblasti(p, kresby.size)
        val riadky = JSONArray()
        var sOblastou = 0; var zasah = 0; var dovZ = 0; var dovM = 0; var dovN = 0; var dovery = 0
        for (i in p.riadky.indices) {
            val o = p.oblasti[i + 1]
            val a = zar[i]
            val l = o?.let { pristala(it, kresby) } ?: -2
            val d = (i + 1) in dov
            if (o != null) {
                sOblastou++
                if (a >= 0 && l == a) zasah++
                if (d) { dovery++; if (a < 0) dovN++ else if (l == a) dovZ++ else dovM++ }
            }
            riadky.put(JSONObject().put("i", i + 1).put("pravda", a).put("pristala", l).put("doveryhodna", d)
                .put("oblast", o?.let { JSONArray().put(it.strana).put(it.x0).put(it.y0).put(it.x1).put(it.y1) } ?: JSONObject.NULL))
        }
        val znacky = JSONArray()
        var nakreslene = 0; var zadrzane = 0; var zle = 0; var bezMiesta = 0; var neoverene = 0
        for (s in v.strhy) {
            if (s.kde.isEmpty()) { bezMiesta++; continue }
            val kresli = s.kde.filter { it in dov }
            val zla = kresli.any { k -> val a = zar[k - 1]; a >= 0 && pristala(dov.getValue(k), kresby) != a }
            val nezn = kresli.isNotEmpty() && kresli.all { zar[it - 1] < 0 }
            if (kresli.isEmpty()) zadrzane++ else { nakreslene++; if (zla) zle++; if (nezn) neoverene++ }
            znacky.put(JSONObject().put("kod", s.strh.id).put("kde", JSONArray(s.kde)).put("preco", s.preco).put("appka", s.appka)
                .put("nakreslena", kresli.isNotEmpty()).put("zla", zla)
                .put("citane", JSONArray(s.kde.map { p.riadky.getOrNull(it - 1) ?: "" }))
                .put("pravda", JSONArray(s.kde.map { k -> zar[k - 1].let { if (it >= 0) pravda[it] else "" } }))
                .put("pristala", JSONArray(kresli.map { k -> pristala(dov.getValue(k), kresby).let { if (it >= 0) pravda[it] else "" } })))
        }
        return JSONObject().put("riadkov", p.riadky.size).put("zarovnane", zar.count { it >= 0 }).put("s_oblastou", sOblastou).put("zasah", zasah)
            .put("doveryhodne", dovery).put("doveryhodne_zasah", dovZ).put("doveryhodne_mimo", dovM).put("doveryhodne_nezarovnane", dovN)
            .put("strhov_s_miestom", v.strhy.count { it.kde.isNotEmpty() }).put("nakreslene", nakreslene).put("zadrzane", zadrzane).put("zle_znacky", zle)
            .put("neoverene_znacky", neoverene).put("bez_miesta", bezMiesta)
            .put("riadky", riadky).put("znacky", znacky)
            .put("pravda_oblasti", JSONArray().apply { kresby.forEachIndexed { s, f -> f.oblasti.forEachIndexed { k, b -> put(JSONArray().put(f.riadky[k]).put(s).put(b[0]).put(b[1]).put(b[2]).put(b[3])) } } })
    }

    /** The report's lines: regions on their own line, trusted ones, the marks drawn, withheld and wrong. */
    fun suhrn(rows: List<JSONObject>): String {
        val l = rows.mapNotNull { it.optJSONObject("lok") }
        fun sum(k: String) = l.sumOf { it.optInt(k) }
        fun pct(a: Int, b: Int) = if (b == 0) "–" else "%.1f %%".format(100.0 * a / b)
        return buildString {
            append("\n## Značky na fotke\n\n")
            append("Riadky: ${sum("riadkov")}, zarovnané s pravdou ${sum("zarovnane")}, s oblasťou ${sum("s_oblastou")}; oblasť na svojom riadku ${sum("zasah")} (${pct(sum("zasah"), sum("s_oblastou"))}).\n")
            append("Dôveryhodné oblasti: ${sum("doveryhodne")}; na svojom riadku ${sum("doveryhodne_zasah")}, na inom ${sum("doveryhodne_mimo")}, nezarovnané ${sum("doveryhodne_nezarovnane")}.\n")
            append("Strhnutia s miestom: ${sum("strhov_s_miestom")}; značka nakreslená ${sum("nakreslene")}, zadržaná ${sum("zadrzane")}, zlá ${sum("zle_znacky")}, neoveriteľná ${sum("neoverene_znacky")}; strhnutia bez miesta (niečo chýba) ${sum("bez_miesta")}.\n")
            val papiere = l.size
            append("Papiere: $papiere, s aspoň jednou dôveryhodnou oblasťou ${l.count { it.optInt("doveryhodne") > 0 }}.\n")
        }
    }
}
