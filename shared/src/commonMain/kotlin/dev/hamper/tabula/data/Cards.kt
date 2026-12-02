package dev.hamper.tabula.data

import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.la.Frac
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.platform.Assets
import dev.hamper.tabula.platform.ResourceIndex

/*
 * Kartičky (Teo, 28. 11.: "inšpirovať sa Anki kartičkami na učenie definícií, priamo v appke"): one fact per card, a tap
 * turns it, "Viem" / "Neviem". The cards are our own source, one file per course and chapter under files/cards/
 * (docs/CONTENT.md, "Kartičky"), derived from the textbook and the course's official deck, never downloaded. A card
 * names the numbered item it is about; the exact statement and the item's page come from the app's reference data
 * (RefIndexes), so a card never carries a second copy of a statement. A card about a proof task of the past papers
 * (no textbook number) names the proof instead ([StudyCard.proof]): its task's wording and its lines come from the
 * proof's data (data/Theorems.kt and the topics), the same lines the proof is built from in the app.
 *
 * What a card answer means: only that the student says he knows it. It is kept apart from the learning record
 * (Store.cards, not attempts or mistakes): a card never makes a definition mastered or a test ready.
 */

/** How a card asks: the whole statement from its name, one piece of it, a typical confusion, a small instance, a question. */
enum class CardKind(val key: String) {
    /** "Celé znenie": the whole statement from its name, as the tests ask it to be written. */
    Whole("znenie"),
    /** One assumption, condition, side of an equivalence, the notation, what the statement needs or gives. */
    Part("cast"),
    /** A typical confusion (∈ and ⊆, a ≡ b (mod m) and b = a mod m). */
    Trap("pozor"),
    /** A small instance with numbers; its numbers are checked by [StudyCard.checks]. */
    Example("priklad"),
    /** The textbook's own question ("Otázka 1.4"): no item of the app, its ref is its number. */
    Question("otazka"),
    /**
     * "Doplň": the item's exact statement with its key parts blank ([StudyCard.blanks]); the student recalls them and the
     * turn fills them in. Before the whole statement from its name: that card is offered new only once this one is known.
     */
    Fill("dopln");

    companion object { fun of(key: String) = entries.firstOrNull { it.key == key } }
}

/**
 * One card. [id] is stored in the student's record: never renamed once released. [lecture] the schedule code it was
 * lectured in (TČ3); [ref] the textbook item it is about, as the textbook numbers it ("Věta 6.12", "Lemma 6.1, bod 3");
 * [front] and [back] text with \$math\$; [checks] the facts of an [CardKind.Example] a test recomputes ("inv(3,7)=5").
 * [core]: one of the cards a student most needs (docs/CONTENT.md, "Kartičky"): new ones come core first. [blanks]: the
 * parts of the exact statement a [CardKind.Fill] card leaves blank ([fillLines]). [answer]: the value that can be typed
 * before the card turns. [proof]: the id of the proof task of the past papers the card is about, in place of [ref].
 */
data class StudyCard(
    val id: String, val course: String, val chapter: Int, val lecture: String, val ref: String, val kind: CardKind,
    val front: String, val back: String, val checks: List<String> = emptyList(),
    val core: Boolean = false, val blanks: List<String> = emptyList(), val answer: CardAnswer? = null, val proof: String? = null,
) {
    /**
     * The textbook item the card belongs to: "Lemma 6.1" of "Lemma 6.1, bod 3", "Otázka 1.15" of "Otázka 1.15, a)"; a
     * proof task's route ("proof:p-lzlk").
     */
    val item: String get() = proof?.let { "proof:$it" } ?: ref.substringBefore(',').trim()
    /** The proof task the card is about, with its wording and lines. */
    val proven: Proof? get() = proof?.let { ProofById[it] }
    /** The kind of the numbered item ("def", "veta", "lema", ...), as references are resolved. */
    val refKind: String? get() = refKind(ref.substringBefore(' '))
    /** "6.12" of "Věta 6.12". */
    val refNumber: String? get() = Regex("""\d+\.\d+""").find(ref)?.value
    /** The item in the app: its definition, theorem or quoted text, with the exact statement. */
    val target: RefTarget? get() = refKind?.let { k -> refNumber?.let { n -> RefIndexes[course]?.get(k, n) } }
    /** Its page in the app (a definition, a theorem or a proof task), null when the item is only quoted. */
    val link: String? get() = proof?.let { "proof:$it" } ?: target?.route?.takeIf { it.isNotEmpty() }
}

/**
 * A value typed before the card turns, on the keypad of the app's exercises: [values] exact numbers ("5", "-1/2"), one
 * cell each, [labels] what each cell is (TeX, "x"), [p] the ℤ_p keypad (digits below p) when the answer is in ℤ_p.
 */
data class CardAnswer(val values: List<String>, val labels: List<String>, val p: Int? = null) {
    /** The exact numbers; in ℤ_p each one in 0..p-1. */
    val expected: List<Frac> get() = values.map { v -> v.trim().replace("−", "-").let { t -> if ('/' in t) t.split('/').let { (a, b) -> Frac.of(a.trim().toLong(), b.trim().toLong()) } else Frac.of(t.toLong()) } }
    /** Some value is no integer: the keypad offers the fraction bar. */
    val fractions: Boolean get() = expected.any { it.den != 1L }
    /** How the right answer is written: "$x=9$, $y=-12$", or "$5$" for one unnamed cell. */
    val shown: String get() = values.indices.joinToString(", ") { k -> val v = values[k].trim(); if (labels[k] == "?") "$$v$" else "$${labels[k]}=$v$" }
}

/** The cards of every course, read once from files/cards/ (an empty list until the files can be read). */
object CardDeck {
    private var cards: List<StudyCard>? = null
    private var names: Map<String, Map<String, String>> = emptyMap()
    val all: List<StudyCard> get() = cards ?: runCatching { load() }.getOrNull()?.also { cards = it }.orEmpty()

    /** The name a card file gives a lecture's cards ("TČ1" to "Deliteľnosť a Euklidov algoritmus"), by course; else the course's topic name. */
    fun topicName(course: Course, code: String): String { all; return names[course.id]?.get(code) ?: course.topicName(code) }

    private fun load(): List<StudyCard> {
        val files = ResourceIndex.files.filter { it.startsWith("cards/") && it.endsWith(".json") }.sorted().map { Assets.read(it) }
        names = files.map { topics(it) }.fold(emptyMap()) { acc, (c, m) -> acc + (c to (acc[c].orEmpty() + m)) }
        return files.flatMap { parse(it) }
    }

    /** A file's "topics": the names of its lectures' cards on the start screen, when the course's own name says too little. */
    fun topics(json: String): Pair<String, Map<String, String>> {
        val o = JSONObject(json)
        val t = o.optJSONObject("topics")
        return o.getString("course") to (t?.keys()?.asSequence()?.associateWith { t.getString(it) }.orEmpty())
    }

    /**
     * One file: `{"course": "dml", "chapter": 6, "topics"?, "skip"?, "cards": [{"id", "lecture", "ref", "kind", "front", "back",
     * "checks"?, "core"?, "blanks"?, "answer"?, "label"?, "p"?, "url"?}]}`; a question's "url" (its place in the textbook) is for the
     * review, not read here. "answer" and "label" list one value per cell, separated by ";". A card about a proof task has
     * "proof" (its id) in place of "ref".
     */
    fun parse(json: String): List<StudyCard> {
        val o = JSONObject(json)
        val course = o.getString("course")
        val chapter = o.getInt("chapter")
        val a = o.getJSONArray("cards")
        fun list(c: JSONObject, k: String) = c.optJSONArray(k)?.let { ch -> (0 until ch.length()).map { ch.getString(it) } }.orEmpty()
        return (0 until a.length()).map { i ->
            val c = a.getJSONObject(i)
            val answer = c.optString("answer").takeIf { it.isNotBlank() }?.let { v ->
                val values = v.split(';').map { it.trim() }
                val labels = c.optString("label").takeIf { it.isNotBlank() }?.split(';')?.map { m(it.trim()).trim('$') } ?: values.map { "?" }
                CardAnswer(values, labels, c.optInt("p", 0).takeIf { it > 0 })
            }
            StudyCard(
                c.getString("id"), course, chapter, c.getString("lecture"), c.optString("ref"),
                CardKind.of(c.getString("kind")) ?: error("card ${c.getString("id")}: unknown kind ${c.getString("kind")}"),
                m(c.getString("front")), m(c.getString("back")), list(c, "checks"),
                core = c.optBoolean("core"), blanks = list(c, "blanks").map(::m), answer = answer,
                proof = c.optString("proof").takeIf { it.isNotBlank() },
            )
        }
    }
}

/**
 * What the student said about one card: [step] successes in a row (0 after "Neviem"), [due] when it comes back, [seen]
 * its first day, [miss] "Neviem" in a row (0 once known; records before 1.6.15 have none and load with 0).
 */
data class CardState(val step: Int, val due: LocalDate, val seen: LocalDate, val miss: Int = 0)

/** "Neviem" this many times in a row: the back leads with the way to the item's page. */
const val MissesToExplain = 3

/** Days until a known card comes back, one step further with each "Viem" in a row (Teo's design, 28. 11.). */
val CardSteps = listOf(1, 3, 7, 16, 35)

/** New cards a day; "Ešte 10" at the end of a round takes as many more. */
const val NewCardsADay = 10

/**
 * "Viem": a new card or one due today goes one step further; a card not due yet (the round before the test, or one
 * already missed today) stays as it was, so knowing it early never pushes it further away.
 */
fun cardKnown(s: CardState?, today: LocalDate): CardState = when {
    s == null -> CardState(1, today.plusDays(CardSteps[0]), today)
    // not due: the spacing stays; the misses in a row end, the student knew it
    s.due > today -> s.copy(miss = 0)
    else -> (s.step + 1).coerceAtMost(CardSteps.size).let { n -> CardState(n, today.plusDays(CardSteps[n - 1]), s.seen) }
}

/** "Neviem": back to the first step and due tomorrow (the round shows it once more today); one more miss in a row. */
fun cardUnknown(s: CardState?, today: LocalDate): CardState = CardState(0, today.plusDays(1), s?.seen ?: today, (s?.miss ?: 0) + 1)

/** Is [card] lectured by [now] in any parallel, and its item offered (only what has been lectured, docs/CONTENT.md)? */
fun cardLectured(card: StudyCard, course: Course, now: LocalDateTime): Boolean =
    course.firstLectureEnd(card.lecture)?.let { it <= now } == true && card.link?.let { course.shown().shows(it) } != false

/** The cards of [course] the app offers now, lecture by lecture, in the file's order (the textbook's) within one. */
fun offeredCards(course: Course, now: LocalDateTime = LocalDateTime.now()): List<StudyCard> {
    val cs = CardDeck.all.filter { it.course == course.id && cardLectured(it, course, now) }
    val at = cs.map { it.lecture }.distinct().associateWith { course.firstLectureEnd(it) }
    return cs.sortedBy { at[it.lecture] }
}

/**
 * The new cards in the order they are offered: the core of every lectured chapter first (lecture by lecture), the
 * others after it. A whole statement whose item has a [CardKind.Fill] card waits until that one was known once: the
 * blanks first, the whole text from its name after them.
 */
fun newCards(cards: List<StudyCard>, states: Map<String, CardState>): List<StudyCard> {
    val fillKnown = cards.filter { it.kind == CardKind.Fill }.groupBy { it.course to it.item }.mapValues { (_, fs) -> fs.all { f -> (states[f.id]?.step ?: 0) > 0 } }
    val fresh = cards.filter { c -> c.id !in states && !(c.kind == CardKind.Whole && fillKnown[c.course to c.item] == false) }
    return fresh.filter { it.core } + fresh.filterNot { it.core }
}

/** Today's cards: [due] the ones back today (longest waiting first), [fresh] new ones up to today's allowance. */
data class CardsToday(val due: List<StudyCard>, val fresh: List<StudyCard>) {
    val size get() = due.size + fresh.size
}

/**
 * Today's round from the [cards] offered: every card due by [today], then new cards in the textbook's order, as many as
 * [NewCardsADay] less those first seen today; [more] new ones on top ("Ešte 10").
 */
fun cardsToday(cards: List<StudyCard>, states: Map<String, CardState>, today: LocalDate, more: Int = 0): CardsToday {
    val due = cards.filter { c -> states[c.id]?.let { it.due <= today } == true }.sortedBy { states.getValue(it.id).due }
    val newToday = states.values.count { it.seen == today }
    val fresh = newCards(cards, states).take((NewCardsADay - newToday).coerceAtLeast(0) + more)
    return CardsToday(due, fresh)
}

/** The next new cards after today's allowance is used up ("Ešte 10"). */
fun moreCards(cards: List<StudyCard>, states: Map<String, CardState>): List<StudyCard> = newCards(cards, states).take(NewCardsADay)

/** Is the card's lecture in what [exam] covers (its topic codes, as lessons are matched in Course.forExam)? */
fun cardForExam(card: StudyCard, exam: Exam): Boolean = exam.topics.isEmpty() || exam.topics.any { card.lecture == it || card.lecture.startsWith(it) }

/**
 * A run through every card of [scope], whatever its spacing (a chapter picked on the start screen, the test). What is
 * not known yet comes first (new, missed, due), the core before the rest, each in the textbook's order, then the known
 * ones by when they would come back. Answers in it follow [cardKnown] and [cardUnknown] like anywhere: "Viem" on a card
 * not due yet changes nothing, so a run never pushes a card further away; "Neviem" brings it back tomorrow.
 */
fun cardsInFull(scope: List<StudyCard>, states: Map<String, CardState>, today: LocalDate): List<StudyCard> {
    val (open, known) = scope.partition { c -> states[c.id].let { it == null || it.step == 0 || it.due <= today } }
    return open.filter { it.core } + open.filterNot { it.core } + known.sortedBy { states.getValue(it.id).due }
}

/** Before the test: every offered card in the scope of the course's test ([cardsInFull]). */
fun cardsForTest(course: Course, states: Map<String, CardState>, today: LocalDate, now: LocalDateTime = LocalDateTime.now()): List<StudyCard> =
    cardsInFull(offeredCards(course, now).filter { cardForExam(it, course.test) }, states, today)

/** The cards of one lecture's topic picked on the start screen ([CardTopic]), every one of them ([cardsInFull]). */
fun cardsOfTopic(course: Course, code: String, states: Map<String, CardState>, today: LocalDate, now: LocalDateTime = LocalDateTime.now()): List<StudyCard> =
    cardsInFull(offeredCards(course, now).filter { it.lecture == code }, states, today)

/**
 * One row of the start screen: the cards of one lecture's topic ([code], "S3", "TČ2") with what they are now: [due] back
 * by today, [fresh] never seen, [all].
 */
data class CardTopic(val code: String, val name: String, val all: Int, val due: Int, val fresh: Int)

/** The lectured topics of [course] with cards, in lecture order. */
fun cardTopics(course: Course, states: Map<String, CardState>, today: LocalDate, now: LocalDateTime = LocalDateTime.now()): List<CardTopic> =
    offeredCards(course, now).groupBy { it.lecture }.map { (code, cs) ->
        CardTopic(
            code, CardDeck.topicName(course, code), cs.size, cs.count { c -> states[c.id]?.let { it.due <= today } == true }, cs.count { it.id !in states },
        )
    }

/** How many of the offered cards come back on [day] (not counting new ones). */
fun cardsDueOn(cards: List<StudyCard>, states: Map<String, CardState>, day: LocalDate): Int = cards.count { c -> states[c.id]?.let { it.due <= day } == true }

/* ---- Doplň: the exact statement with its key parts blank ------------------------------------------------------- */

/**
 * A proof task written out as on paper, a paragraph a line: its first line, each round's line (its assumption and the
 * right option), the conclusion. A round that opens with no assumption of its own is led by its goal in bold, so that
 * an answer to the round's question reads as a step: its "Áno:" or "Nie:" goes, the goal says it; a goal the line
 * already starts with ("Asociativita: …") is not said twice. A fill-in card of a proof leaves its key justifications
 * blank in these lines.
 */
fun proofLines(p: Proof): List<Line> = (listOf(p.given) + p.rounds.mapIndexed { i, r ->
    val goal = p.goals.getOrNull(i)?.takeIf { r.given == null }?.trimEnd('.', ':')
    val first = goal?.substringBefore(' ')?.lowercase()
    when {
        goal == null || r.line.lowercase().startsWith(first!!) -> r.line
        else -> "**$goal.** " + (r.line.removePrefix("Áno: ").removePrefix("Nie: ").takeIf { it != r.line }?.replaceFirstChar { it.uppercase() } ?: r.line)
    }
} + p.end).map { Para(m(it)) }

/** One blank of a fill-in card found in its statement: [line] of the statement, the characters [range] of its text. */
data class BlankSpan(val line: Int, val range: IntRange)

/** The text of a statement's line as the card data quotes it (math in \$…\$ in a paragraph, raw TeX in a display). */
fun lineTex(l: Line): String = when (l) { is Para -> l.tex; is Item -> l.tex; is Block -> l.tex }

/**
 * Where each of [blanks] is in [lines]: the words of a blank occur exactly once in the statement; when they occur more
 * often, a longer piece that occurs once marks the blank inside it with [[ ]] ("pro [[všechna]] \$i\$"). Null for a
 * blank not found exactly once (CardsTest fails on it).
 */
fun blankSpans(lines: List<Line>, blanks: List<String>): List<BlankSpan?> = blanks.map { b ->
    val open = b.indexOf("[["); val close = b.indexOf("]]")
    val marked = open >= 0 && close > open
    val find = if (marked) b.removeRange(close, close + 2).removeRange(open, open + 2) else b
    val inner = if (marked) open until close - 2 else find.indices
    val hits = lines.indices.flatMap { k -> val t = lineTex(lines[k]); generateSequence(t.indexOf(find).takeIf { it >= 0 }) { at -> t.indexOf(find, at + 1).takeIf { it >= 0 } }.map { k to it }.toList() }
    hits.singleOrNull()?.takeIf { find.isNotEmpty() && !inner.isEmpty() }?.let { (k, at) -> BlankSpan(k, at + inner.first..at + inner.last) }
}

/**
 * The statement of a fill-in card with its [blanks] left blank, or filled in once the card turns ([shown]): every word
 * stays where it is (math/Markup.kt: ⟦…⟧ and ⦃…⦄ in the text, \\blank{…} and \\filled{…} in a formula), so turning only
 * fills the gaps. A blank that runs over text and a formula becomes one piece of each.
 */
fun fillLines(lines: List<Line>, blanks: List<String>, shown: Boolean): List<Line> {
    val spans = blankSpans(lines, blanks).filterNotNull()
    return lines.mapIndexed { k, l ->
        val mine = spans.filter { it.line == k }.sortedByDescending { it.range.first }
        if (mine.isEmpty()) return@mapIndexed l
        var t = lineTex(l)
        for (sp in mine) t = if (l is Block) blankTex(t, sp.range, shown) else blankText(t, sp.range, shown)
        when (l) { is Para -> Para(t); is Item -> Item(t); is Block -> Block(t) }
    }
}

private fun String.wrap(r: IntRange, open: String, close: String) = substring(0, r.first) + open + substring(r.first, r.last + 1) + close + substring(r.last + 1)

/**
 * One blank of a display formula in \\blank{} (\\filled{}); a soft break of the textbook inside it stays outside, between
 * two pieces, so the formula still breaks where the textbook breaks it on a narrow phone.
 */
private fun blankTex(t: String, r: IntRange, shown: Boolean): String {
    val piece = t.substring(r.first, r.last + 1)
    val cuts = ArrayList<IntRange>()
    var depth = 0
    var i = 0
    while (i < piece.length) {
        when {
            piece[i] == '\\' && piece.startsWith("\\softbreak", i) && !piece.getOrElse(i + 10) { ' ' }.isLetter() -> {
                var e = i + 10
                if (piece.getOrNull(e) == '[') e = piece.indexOf(']', e) + 1
                if (depth == 0) cuts += i until e
                i = e; continue
            }
            piece[i] == '\\' -> { i += 2; continue }
            piece[i] == '{' -> depth++
            piece[i] == '}' -> depth--
        }
        i++
    }
    val open = if (shown) "\\filled{" else "\\blank{"
    var out = piece
    // from the last piece to the first: the cuts before it keep their places
    var end = piece.length
    for (c in cuts.reversed() + listOf(-1 until -1)) {
        val from = if (c.first < 0) 0 else c.last + 1
        val seg = out.substring(from, end)
        val lead = seg.length - seg.trimStart().length; val trail = seg.length - seg.trimEnd().length
        if (seg.isNotBlank()) out = out.substring(0, from + lead) + open + seg.trim() + "}" + out.substring(end - trail)
        end = if (c.first < 0) 0 else c.first
    }
    return t.substring(0, r.first) + out + t.substring(r.last + 1)
}

/** The formulas of a paragraph: the characters inside each \$…\$ or \$\$…\$\$, without the dollars. */
internal fun mathRanges(t: String): List<IntRange> {
    val out = ArrayList<IntRange>()
    var i = 0
    while (i < t.length) {
        if (t[i] != '$') { i++; continue }
        val d = if (t.startsWith("$$", i)) "$$" else "$"
        val end = t.indexOf(d, i + d.length).takeIf { it >= 0 } ?: break
        out += (i + d.length) until end
        i = end + d.length
    }
    return out
}

/** One blank of a paragraph: the words around formulas in ⟦⟧ (⦃⦄ shown), the formulas' pieces in \\blank{} (\\filled{}). */
private fun blankText(t: String, r: IntRange, shown: Boolean): String {
    val math = mathRanges(t)
    fun kind(i: Int): Int = math.indexOfFirst { i in it }.let { m -> if (m >= 0) m + 1 else if (t[i] == '$') -1 else 0 }
    // the blank cut into runs of one kind: words (0), one formula (its number), the dollars between them (-1)
    val runs = ArrayList<Pair<IntRange, Int>>()
    var st = r.first
    for (i in r.first + 1..r.last + 1) if (i > r.last || kind(i) != kind(st)) { runs += (st until i) to kind(st); st = i }
    var out = t
    for ((run, k) in runs.reversed()) out = when {
        k < 0 -> out
        k == 0 -> if (run.all { out[it].isWhitespace() } && run.first != r.first && run.last != r.last) out else out.wrap(run, if (shown) "⦃" else "⟦", if (shown) "⦄" else "⟧")
        else -> out.wrap(run, if (shown) "\\filled{" else "\\blank{", "}")
    }
    return out
}
