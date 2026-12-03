package dev.hamper.tabula.tutor

import dev.hamper.tabula.math.unknownCommands

/*
 * A model's sentence on its way to the screen (3. 12., the first real paper: the summary read
 * "19²⁴equiv1":"pmod52"). The reader and the judge answer in JSON, and their TeX has to keep each backslash through
 * that JSON. It does not always: in 6 586 cached answers of 2. 12., 2.6 % of the judge's answers had a sentence whose
 * backslash came out as a control character ("\u0000gcd", "\u001dmathbb", a tab eating the t of "\times"), as JSON
 * punctuation ("\":\"pmod{52}" decodes to `":"pmod{52}`), or not at all (a bare "gcd" in a formula). The JSON is valid
 * each time, so nothing failed: the screen drew what was left.
 *
 * One way for every such text: [opravTex] puts back what the JSON took where it can tell what it was (the command
 * must be one the typesetter knows), [jeVysaditelny] says whether the result is drawable as maths and words, and a text
 * that is not is never shown (a sentence of the judge drops; the app's own words stand without it).
 */

/** Commands a formula may lose the backslash of and still be told apart from letters: no word of a formula looks like these. */
private val holePrikazy = setOf(
    "equiv", "pmod", "bmod", "gcd", "lcm", "varphi", "phi", "cdot", "cdots", "ldots", "mathbb", "mathrm", "operatorname", "frac", "dfrac", "tfrac",
    "sqrt", "overset", "text", "sim", "mid", "nmid", "neq", "leq", "geq", "notin", "subseteq", "setminus", "emptyset", "forall",
    "circ", "exists", "infty", "Rightarrow", "Leftrightarrow", "Leftarrow", "rightarrow", "implies", "iff", "times", "alpha", "lambda",
    "det", "rank", "dim", "ker",
)

/** The relations of [holePrikazy]: a letter before one may negate it. */
private val vztahy = setOf("equiv", "sim", "mid", "neq", "leq", "geq", "notin", "subseteq", "Rightarrow", "Leftrightarrow", "Leftarrow", "rightarrow", "implies", "iff")

/** A name's braces (\operatorname{gcd}, \text{mod 5}) hold words, not commands. */
private val menoVZatvorke = Regex("""\\(text|mathrm|operatorname|mathbb|mathbf|mathcal|begin|end)\{[^}]*\}""")
private val holyPrikaz = Regex("""(?<![\\A-Za-z{])(""" + holePrikazy.sortedByDescending { it.length }.joinToString("|") + """)(?![A-Za-z])|(?<![\\A-Za-z])(begin|end)(?=\{)""")

/** [f] over the parts of a formula outside a name's braces. */
private fun mimoMien(tex: String, f: (String) -> String): String {
    val out = StringBuilder(); var at = 0
    for (m in menoVZatvorke.findAll(tex)) { out.append(f(tex.substring(at, m.range.first))).append(m.value); at = m.range.last + 1 }
    return out.append(f(tex.substring(at))).toString()
}

/** A command word without its backslash in a formula (outside a name's braces). */
private fun maHoleSlovo(tex: String): Boolean { var n = false; mimoMien(tex) { p -> if (holyPrikaz.containsMatchIn(p)) n = true; p }; return n }

/** A letter with a háček (ř of a row "ř₂"), as one character where Unicode has it. */
private fun hacek(c: Char): String = when (c) {
    'r' -> "ř"; 'c' -> "č"; 's' -> "š"; 'z' -> "ž"; 'e' -> "ě"; 'n' -> "ň"; 'd' -> "ď"; 't' -> "ť"
    'R' -> "Ř"; 'C' -> "Č"; 'S' -> "Š"; 'Z' -> "Ž"; else -> "$c\u030C"
}

/** A JSON escape that took the letter after the backslash: the control character it left, and that letter. */
private val pismenoUnikov = mapOf('\b' to 'b', '\t' to 't', '\u000C' to 'f', '\r' to 'r', '\n' to 'n')

/** Whether the typesetter draws `\name` (with arguments where it takes some). */
private fun znamy(name: String): Boolean = name.isNotEmpty() && when (name) {
    // an environment, and a name the repair sets as a command or upright (\operatorname{sgn})
    "begin", "end", "operatorname" -> true
    else -> unknownCommands("\\$name{a}{b}").isEmpty()
}

private val vzorec = Regex("""\$\$(.+?)\$\$|\$([^$]+)\$""", RegexOption.DOT_MATCHES_ALL)

/** [f] over each formula of [s] (between $…$ or $$…$$), the text around it as it is. */
private fun vzorce(s: String, f: (String) -> String): String = vzorec.replace(s) { m ->
    val d = m.groupValues[1].isNotEmpty()
    val tex = if (d) m.groupValues[1] else m.groupValues[2]
    val x = f(tex)
    if (d) "$$" + x + "$$" else "$" + x + "$"
}

/** Real commands the typesetter does not draw whose ending is one it does: never "repaired" into it (\otimes is not \times). */
private val skutocne = setOf("nexists", "otimes", "ltimes", "rtimes", "boxtimes", "sqsubseteq", "sqsupseteq", "lneq", "gneq", "bigcirc", "eqcirc",
    "circledcirc", "nsim", "nleq", "ngeq", "nequiv", "precsim", "succsim", "backsim", "lesssim", "gtrsim", "nsubseteq", "varsubsetneq")

private val RIADIACI = "[\u0000-\u0009\u000B-\u001F]"
private val unikText = Regex("""\\u([0-9a-fA-F]{4})""")
private val rozdelenySpatny = Regex("""\u0000(5[cC])(?=[A-Za-z])|\u0005[cC](?=[A-Za-z])""")
private val rozdelenyGrecky = Regex("""\u0000(3[9a-cA-C][0-9a-fA-F])(?![0-9a-fA-F])""")
private val rozdelenaMedzera = Regex("""\u000020(?=[\u0000\\])""")
private val riadiaciPriLomke = Regex("""\\$RIADIACI+(?=[A-Za-z])|$RIADIACI+(?=\\)""")
private val riadiaciPredPismenami = Regex("""($RIADIACI)([A-Za-z]+)""")
private val riadiaci = Regex(RIADIACI)
private val novyRiadok = Regex("""\n([A-Za-z]+)""")
private val riadiaciPredMedzerou = Regex("""$RIADIACI(?=\s)""")
private val jsonPredPrikazom = Regex(""""\s*[:,]\s*\[?\s*"([A-Za-z]+)""")
private val jsonNaKonci = Regex("""\s*"\s*[\]}]+\s*$""")
private val lomkaSlovom = Regex("""\\backslash\s*(?=[A-Za-z])|\\\\(?=[A-Za-z])""")
private val pismena = Regex("[A-Za-z]+")
private val dvojitaPredZnakom = Regex("""\\\\(?=[{}|,;:! ])""")
private val zalomenie = Regex("""\\\\(?![A-Za-z])\s*""")
private val osamelaVMatici = Regex("""(?<!\\)\\(?=[0-9&-])""")
private val check = Regex("""\\check(?![A-Za-z]{2})\s*\{?([A-Za-z])\}?""")
private val lomkaPredZnakom = Regex("""\\([^\x00-\x7F])""")
private val nicNehovori = Regex("""\\(notag|nobreak)(?![A-Za-z])\s*""")
private val prikaz = Regex("""\\([A-Za-z]+)""")
private val operatorname = Regex("""\\operatorname\{([A-Za-z]+)\}""")
private val uvodzovka = Regex("\"")

/**
 * What the JSON took from the model's TeX put back, where it is clear what it was; [zJson]: the text came out of a
 * JSON string (a newline before letters inside a formula was "\n…" there). Text that was fine stays as it is.
 */
fun opravTex(s: String, zJson: Boolean = true): String {
    var t = s
    // "\u0000" written as text (the model escaped the escape): the character it names
    if ("\\u" in t) t = unikText.replace(t) { m -> m.groupValues[1].toInt(16).toChar().toString() }
    if (riadiaci.containsMatchIn(t)) {
        // an escape split in two: "\u0000" and the rest of the hex the model meant ("\u0000" "5c" for "\u005c", a
        // backslash; "\u0000" "3b1" for "\u03b1", α; "\u0005" "c" for "\u005c")
        t = rozdelenySpatny.replace(t, "\\\\")
        t = rozdelenyGrecky.replace(t) { m -> m.groupValues[1].toInt(16).toChar().toString() }
        t = rozdelenaMedzera.replace(t, " ")
        // a control character next to a backslash that is there: the backslash is the command's, the character a leftover
        t = riadiaciPriLomke.replace(t) { m -> if (m.value.startsWith("\\")) "\\" else "" }
        // a control character before letters: a backslash the JSON turned into it. Either the escape ate the command's
        // first letter (\t of \times, \f of \frac, \b of \bmod) or it replaced the backslash alone (\u0000 of \gcd,
        // \u000B of \equiv); the one the typesetter knows is the one. A newline is a line break outside a formula.
        t = riadiaciPredPismenami.replace(t) { m ->
            val c = m.groupValues[1][0]; val w = m.groupValues[2]
            val s1 = pismenoUnikov[c]?.let { "$it$w" }
            when {
                s1 != null && znamy(s1) -> "\\" + s1
                znamy(w) -> "\\" + w
                else -> m.value
            }
        }
    }
    if ('$' !in t) return t
    if (zJson && '\n' in t) t = vzorce(t) { f -> novyRiadok.replace(f) { m -> if (znamy("n" + m.groupValues[1])) "\\n" + m.groupValues[1] else m.value } }
    return vzorce(t) { f -> opravVzorec(f) }
}

/** One formula of the model's text repaired (opravTex); a formula that draws as it is stays untouched. */
private fun opravVzorec(f: String): String {
    if (!riadiaci.containsMatchIn(f) && '"' !in f && "\\\\" !in f && "\\backslash" !in f && unknownCommands(f).isEmpty() && !maHoleSlovo(f) &&
        !("\\begin" in f && osamelaVMatici.containsMatchIn(f))) return f
    var g = f
    // a control space the JSON turned into a control character
    g = riadiaciPredMedzerou.replace(g, "\\\\")
    // JSON punctuation where a backslash was: the escape "\"" closed a string that never ended (`1":"pmod{52}`), and
    // what closed that array or object at the formula's end (`"]`; only a quote without its pair: \text{"abba"} keeps its)
    g = jsonPredPrikazom.replace(g) { m -> if (znamy(m.groupValues[1])) "\\" + m.groupValues[1] else m.value }
    if (g.count { it == '"' } % 2 == 1) g = jsonNaKonci.replace(g, "")
    if ("\\begin" !in g) {
        // a backslash written as a word, or doubled before a command ("\backslash pmod", "\\mid"): only before a command
        // no letters of a formula look like (\backslash U is set difference)
        g = lomkaSlovom.replace(g) { m -> val w = pismena.find(g, m.range.last + 1)?.value.orEmpty(); if ((m.value.startsWith("\\\\") || w in holePrikazy) && znamy(w)) "\\" else m.value }
        // a doubled escape of a brace, a space or a thin space ("\\{3,\\dots\\}") is that escape
        g = g.replace(dvojitaPredZnakom, "\\\\")
        // a line break of a display (a system quoted on its two lines) in a formula in the text: a wide space
        g = g.replace(zalomenie, "\\\\quad ")
    } else {
        // a matrix written with one backslash at a row's end ("2\3&4"): the row break it was
        g = g.replace(osamelaVMatici, "\\\\\\\\")
    }
    // a háček over a row's letter (\check{r}, "\ř"), the root sign; "\notag", "\nobreak" say nothing
    g = check.replace(g) { m -> hacek(m.groupValues[1][0]) }
    g = lomkaPredZnakom.replace(g) { m -> m.groupValues[1] }
    g = g.replace("\\surd", "√").replace(nicNehovori, "").replace("\\nexists", "\\not\\exists")
    // letters glued before a command the typesetter knows ("\badcdot", "\vvarphi", "\bigequiv"): the command; at most
    // three letters, never an "n" before a relation ("\nequiv" may mean ≢), never a real command of another meaning
    g = prikaz.replace(g) { m ->
        val w = m.groupValues[1]
        if (w in skutocne || znamy(w)) m.value else (1..minOf(3, w.length - 3)).map { w.substring(it) }
            .firstOrNull { it in holePrikazy && znamy(it) && !(w.startsWith("n") && (it in vztahy || it == "exists")) }?.let { "\\$it" } ?: m.value
    }
    // a name the typesetter sets in its own way (\operatorname{sgn} is \sgn), else upright as a name
    g = operatorname.replace(g) { m -> m.groupValues[1].let { w -> if (znamy(w)) "\\$w " else "\\mathrm{$w}" } }
    // a command written without its backslash; never inside a name's braces (\operatorname{gcd}, \text{mod})
    return mimoMien(g) { p -> holyPrikaz.replace(p) { m -> m.value.let { w -> if (znamy(w)) "\\" + w else w } } }
}

private val prikazVProze = Regex("""\\[A-Za-z]""")
private val jsonVProze = Regex(""""\s*[:,]\s*["\[]|"\s*[\]}]|[\[{]\s*"""")

/**
 * The model's text is drawable as maths and words: no control character, every formula closed and drawn by the
 * typesetter, no command or JSON punctuation outside a formula, no quote or command word without its backslash
 * inside one. Anything else would put raw or mangled markup on the screen.
 */
fun jeVysaditelny(s: String): Boolean {
    if (riadiaci.containsMatchIn(s)) return false
    if (unikText.containsMatchIn(s)) return false
    val proza = vzorec.replace(s, " ")
    if ('$' in proza) return false
    if (prikazVProze.containsMatchIn(proza)) return false
    if (jsonVProze.containsMatchIn(proza)) return false
    for (m in vzorec.findAll(s)) {
        val f = m.groupValues[1].ifEmpty { m.groupValues[2] }
        if ('"' in f) return false
        if (unknownCommands(f).isNotEmpty()) return false
        if (maHoleSlovo(f)) return false
    }
    return true
}

/**
 * A formula broken over two lines by the reader ("…, $x_4,x_1," then "x_3$; …"): the line closed on the side the
 * formula is open. Before its first "$" a line that goes on from the line above holds a piece of maths ("x_3"), one
 * that opens a formula holds words.
 */
fun uzavriVzorec(s: String): String {
    if (vzorec.replace(s, " ").count { it == '$' } == 0) return s
    val pred = s.substringBefore('$').trim()
    val pokracuje = pred.isNotEmpty() && !Regex("""\p{L}{2,}\s""").containsMatchIn("$pred ") || pred.isEmpty() && s.trimEnd().endsWith("$")
    val poradie = if (pokracuje) listOf("$" + s, s + "$") else listOf(s + "$", "$" + s)
    return poradie.firstOrNull { jeVysaditelny(it) } ?: s
}
