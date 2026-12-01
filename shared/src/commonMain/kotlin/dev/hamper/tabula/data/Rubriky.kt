package dev.hamper.tabula.data

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.platform.Assets

/*
 * What graders take points off for, per problem type (docs/RUBRIKY.md): our own data in files/rubriky/<course>.json,
 * every deduction backed by a source (a lecturer's words with the recording and time, a past paper's wording, the
 * textbook). The whole-solution check (tutor/CeleRiesenie.kt) names deductions only from this catalogue.
 */

/** A source of a deduction: a recording ([rec]), a past paper ([pisomka]) or the textbook, by its name. */
data class RubrikaZdroj(val id: String, val nazov: String, val rec: String? = null, val pisomka: String? = null)

/** One citation: the source, the time in a recording, the exact words; or a theorem of the textbook ([veta], an app id). */
data class Citacia(val zdroj: RubrikaZdroj, val t: String? = null, val citat: String? = null, val veta: String? = null) {
    /** "Dombek, prednáška 23. 11. 2026, 1:07:29" */
    val kde: String get() = listOfNotNull(zdroj.nazov, t, veta?.let { TheoremById[it]?.src?.removePrefix("Skriptá, ") }).joinToString(", ")
}

/**
 * A deduction: [co] what is wrong in a few words (shown to the student), [body] the points it costs (the app's
 * estimate; the papers give points per problem) or [cela] the whole line, [druh] its kind ("vysledok", "vypocet",
 * "krok", "zdovodnenie", "zaver", "chyba", "forma", "nezmysel").
 */
data class Strh(val id: String, val co: String, val body: Int, val cela: Boolean, val druh: String, val zdroje: List<Citacia>)

/** A line of the scoring: what a full-marks paper has there and its points; [vysledok]: the line holds a result the app checks. */
data class RiadokRubriky(val text: String, val body: Int, val vysledok: Boolean = false)

/**
 * A problem type's rubric: its points as on the papers ([bodyZ] the papers; [odhad] when no paper had it alone),
 * its scoring lines (null: the exercise's own scored checklist or the paper's), its deductions, and what graders
 * accept that a student may doubt ([uzna]).
 */
data class TypRubriky(
    val typ: String, val body: Int, val odhad: Boolean, val bodyZ: List<String>, val riadky: List<RiadokRubriky>?,
    val strhy: List<Strh>, val uzna: List<Pair<String, List<Citacia>>>,
)

class Rubriky(val kurz: String, val zdroje: Map<String, RubrikaZdroj>, val strhy: Map<String, Strh>, val typy: Map<String, TypRubriky>, val temy: Map<String, List<Strh>>) {
    /** The rubric of a generator or template id (a variant id falls back to its template). */
    fun typ(id: String): TypRubriky? = typy[id] ?: TemplateOf[id]?.let { typy[it] }

    /** The deductions for a type: its own list, else its topic's (the id's first two parts), always with the general ones. */
    fun strhyPre(id: String?): List<Strh> {
        val vlastne = id?.let { typ(it)?.strhy } ?: id?.let { i -> temy.entries.firstOrNull { i.startsWith(it.key + "-") || i == it.key }?.value }.orEmpty()
        return Vseobecne.mapNotNull { strhy[it] } + vlastne.filter { it.id !in Vseobecne }
    }

    companion object {
        /** The deductions every problem may get: a wrong result, a slip, a step that does not follow, … */
        val Vseobecne = listOf("vysledok", "vypocet", "krok", "zdovodnenie", "zaver", "chyba")

        fun parse(text: String): Rubriky {
            val o = JSONObject(text)
            val kurz = o.getString("kurz")
            val zo = o.getJSONObject("zdroje")
            val zdroje = zo.keys().asSequence().associateWith { k -> zo.getJSONObject(k).let { z -> RubrikaZdroj(k, z.getString("nazov"), z.optString("rec").ifEmpty { null }, z.optString("pisomka").ifEmpty { null }) } }
            fun citacie(a: JSONArray?): List<Citacia> = (0 until (a?.length() ?: 0)).map { i ->
                val c = a!!.getJSONObject(i)
                val z = zdroje[c.getString("z")] ?: error("unknown source ${c.getString("z")}")
                Citacia(z, c.optString("t").ifEmpty { null }, c.optString("citat").ifEmpty { null }, c.optString("veta").ifEmpty { null })
            }
            val so = o.getJSONObject("strhy")
            val strhy = so.keys().asSequence().associateWith { k -> so.getJSONObject(k).let { s ->
                Strh(k, s.getString("co"), s.optInt("body", 0), s.optBoolean("cela", false), s.getString("druh"), citacie(s.optJSONArray("zdroje")))
            } }
            fun zoznam(a: JSONArray?) = (0 until (a?.length() ?: 0)).map { a!!.getString(it) }
            val to = o.getJSONObject("typy")
            val typy = to.keys().asSequence().associateWith { k -> to.getJSONObject(k).let { t ->
                TypRubriky(
                    k, t.getInt("body"), t.optBoolean("odhad", false), zoznam(t.optJSONArray("body_z")),
                    t.optJSONArray("riadky")?.let { a -> (0 until a.length()).map { i -> a.getJSONObject(i).let { r -> RiadokRubriky(r.getString("text"), r.getInt("body"), r.optBoolean("vysledok", false)) } } },
                    zoznam(t.optJSONArray("strhy")).map { strhy[it] ?: error("$k: unknown deduction $it") },
                    t.optJSONArray("uzna")?.let { a -> (0 until a.length()).map { i -> a.getJSONObject(i).let { u -> u.getString("co") to citacie(u.optJSONArray("zdroje")) } } }.orEmpty(),
                )
            } }
            val tm = o.optJSONObject("temy")
            val temy = tm?.keys()?.asSequence()?.associateWith { k -> zoznam(tm.getJSONObject(k).optJSONArray("strhy")).map { strhy[it] ?: error("$k: unknown deduction $it") } }.orEmpty()
            return Rubriky(kurz, zdroje, strhy, typy, temy)
        }

        private val cache = HashMap<String, Rubriky?>()

        /** The rubrics of a course ("dml", "la1"); null when the course has none yet. */
        fun kurzu(kurz: String): Rubriky? = cache.getOrPut(kurz) { runCatching { Assets.read("rubriky/$kurz.json") }.getOrNull()?.let(::parse) }
    }
}
