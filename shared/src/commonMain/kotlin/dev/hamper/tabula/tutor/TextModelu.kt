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

/**
 * What the JSON took from the model's TeX put back, where it is clear what it was; [zJson]: the text came out of a
 * JSON string (a newline before letters inside a formula was "\n…" there). Text that was fine stays as it is.
 */
fun opravTex(s: String, zJson: Boolean = true): String {
    var t = s
    // "\u0000" written as text (the model escaped the escape): the character it names
    t = Regex("""\\u([0-9a-fA-F]{4})""").replace(t) { m -> m.groupValues[1].toInt(16).toChar().toString() }
    // an escape split in two: "\u0000" and the rest of the hex the model meant ("\u0000" "5c" for "\u005c", a backslash;
    // "\u0000" "3b1" for "\u03b1", α; "\u0005" "c" for "\u005c")
    t = Regex("""\u0000(5[cC])(?=[A-Za-z])|\u0005[cC](?=[A-Za-z])""").replace(t, "\\\\")
    t = Regex("""\u0000(3[9a-cA-C][0-9a-fA-F])(?![0-9a-fA-F])""").replace(t) { m -> m.groupValues[1].toInt(16).toChar().toString() }
    t = Regex("""\u000020(?=[\u0000\\])""").replace(t, " ")
    // a control character next to a backslash that is there: the backslash is the command's, the character a leftover
    t = Regex("""\\[\u0000-\u0009\u000B-\u001F]+(?=[A-Za-z])|[\u0000-\u0009\u000B-\u001F]+(?=\\)""").replace(t) { m -> if (m.value.startsWith("\\")) "\\" else "" }
    // a control character before letters: a backslash the JSON turned into it. Either the escape ate the command's first
    // letter (\t of \times, \f of \frac, \b of \bmod) or it replaced the backslash alone (\u0000 of \gcd, \u000B of
    // \equiv); the one the typesetter knows is the one. A newline is a line break outside a formula.
    t = Regex("""([\u0000-\u0009\u000B-\u001F])([A-Za-z]+)""").replace(t) { m ->
        val c = m.groupValues[1][0]; val w = m.groupValues[2]
        val s1 = pismenoUnikov[c]?.let { "$it$w" }
        when {
            s1 != null && znamy(s1) -> "\\" + s1
            znamy(w) -> "\\" + w
            else -> m.value
        }
    }
    if (zJson) t = vzorce(t) { f ->
        Regex("""\n([A-Za-z]+)""").replace(f) { m -> if (znamy("n" + m.groupValues[1])) "\\n" + m.groupValues[1] else m.value }
    }
    t = vzorce(t) { f ->
        var g = f
        // a control space the JSON turned into a control character
        g = Regex("""[\u0000-\u0009\u000B-\u001F](?=\s)""").replace(g, "\\\\")
        // JSON punctuation where a backslash was: the escape "\"" closed a string that never ended (`1":"pmod{52}`), and
        // what closed that array or object at the formula's end (`"]`)
        g = Regex(""""\s*[:,]\s*\[?\s*"([A-Za-z]+)""").replace(g) { m -> if (znamy(m.groupValues[1])) "\\" + m.groupValues[1] else m.value }
        g = Regex("""\s*"\s*[\]}]+\s*$""").replace(g, "")
        // a backslash written as a word, or doubled before a command ("\backslash pmod", "\\mid")
        // (in a matrix "\\" ends a row); a line break of a display (a system quoted on its two lines) in a formula in the
        // text: a wide space
        if ("\\begin" !in g) {
            g = Regex("""\\backslash\s*(?=[A-Za-z])|\\\\(?=[A-Za-z])""").replace(g) { m -> val w = Regex("[A-Za-z]+").find(g, m.range.last + 1)?.value.orEmpty(); if (znamy(w)) "\\" else m.value }
            // a doubled escape of a brace, a space or a thin space ("\\{3,\\dots\\}") is that escape
            g = g.replace(Regex("""\\\\(?=[{}|,;:! ])"""), "\\\\")
            g = g.replace(Regex("""\\\\(?![A-Za-z])\s*"""), "\\\\quad ")
        }
        // letters glued before a command the typesetter knows ("\badcdot", "\vvarphi", "\bigequiv"): the command; a
        // háček over a row's letter (\check{r}, "\ř"), the root sign; "\notag", "\nobreak" say nothing
        g = Regex("""\\check\s*\{?([A-Za-z])\}?""").replace(g) { m -> hacek(m.groupValues[1][0]) }
        g = Regex("""\\([^\x00-\x7F])""").replace(g) { m -> m.groupValues[1] }
        g = g.replace("\\surd", "√").replace(Regex("""\\(notag|nobreak)(?![A-Za-z])\s*"""), "")
        g = Regex("""\\([A-Za-z]+)""").replace(g) { m ->
            val w = m.groupValues[1]
            // at most three letters glued on, and never an "n" before a relation: "\nequiv" may mean ≢, not ≡
            if (znamy(w)) m.value else (1..minOf(3, w.length - 3)).map { w.substring(it) }
                .firstOrNull { it in holePrikazy && znamy(it) && !(w.startsWith("n") && it in vztahy) }?.let { "\\$it" } ?: m.value
        }
        // a name the typesetter sets in its own way (\operatorname{sgn} is \sgn), else upright as a name
        g = Regex("""\\operatorname\{([A-Za-z]+)\}""").replace(g) { m -> m.groupValues[1].let { w -> if (znamy(w)) "\\$w " else "\\mathrm{$w}" } }
        // a command written without its backslash; never inside a name's braces (\operatorname{gcd}, \text{mod})
        mimoMien(g) { p -> holyPrikaz.replace(p) { m -> m.value.let { w -> if (znamy(w)) "\\" + w else w } } }
    }
    return t
}

/**
 * The model's text is drawable as maths and words: no control character, every formula closed and drawn by the
 * typesetter, no command or JSON punctuation outside a formula, no quote or command word without its backslash
 * inside one. Anything else would put raw or mangled markup on the screen.
 */
fun jeVysaditelny(s: String): Boolean {
    if (Regex("""[\u0000-\u0009\u000B-\u001F]""").containsMatchIn(s)) return false
    if (Regex("""\\u[0-9a-fA-F]{4}""").containsMatchIn(s)) return false
    val proza = vzorec.replace(s, " ")
    if ('$' in proza) return false
    if (Regex("""\\[A-Za-z]""").containsMatchIn(proza)) return false
    if (Regex(""""\s*[:,]\s*["\[]|"\s*[\]}]|[\[{]\s*"""").containsMatchIn(proza)) return false
    for (m in vzorec.findAll(s)) {
        val f = m.groupValues[1].ifEmpty { m.groupValues[2] }
        if ('"' in f) return false
        if (unknownCommands(f).isNotEmpty()) return false
        if (maHoleSlovo(f)) return false
    }
    return true
}

/** A formula broken over two lines by the reader ("…, $x_4,x_1," then "x_3$; …"): the line closed where it is safe. */
fun uzavriVzorec(s: String): String {
    if (vzorec.replace(s, " ").count { it == '$' } == 0) return s
    return listOf(s + "$", "$" + s).firstOrNull { jeVysaditelny(it) } ?: s
}
