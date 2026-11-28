package dev.hamper.tabula.data

import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.platform.Assets
import dev.hamper.tabula.platform.ResourceIndex

/*
 * Kartičky (Teo, 28. 11.: "inšpirovať sa Anki kartičkami na učenie definícií, priamo v appke"): one fact per card, a tap
 * turns it, "Viem" / "Neviem". The cards are our own source, one file per course and chapter under files/cards/
 * (docs/CONTENT.md, "Kartičky"), derived from the textbook and the course's official deck, never downloaded. A card
 * names the numbered item it is about; the exact statement and the item's page come from the app's reference data
 * (RefIndexes), so a card never carries a second copy of a statement.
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
    Question("otazka");

    companion object { fun of(key: String) = entries.firstOrNull { it.key == key } }
}

/**
 * One card. [id] is stored in the student's record: never renamed once released. [lecture] the schedule code it was
 * lectured in (TČ3); [ref] the textbook item it is about, as the textbook numbers it ("Věta 6.12", "Lemma 6.1, bod 3");
 * [front] and [back] text with \$math\$; [checks] the facts of an [CardKind.Example] a test recomputes ("inv(3,7)=5").
 * [core]: one of the cards a student most needs (docs/CONTENT.md, "Kartičky"): new ones come core first.
 */
data class StudyCard(
    val id: String, val course: String, val chapter: Int, val lecture: String, val ref: String, val kind: CardKind,
    val front: String, val back: String, val checks: List<String> = emptyList(),
    val core: Boolean = false,
) {
    /** The textbook item the card belongs to: "Lemma 6.1" of "Lemma 6.1, bod 3", "Otázka 1.15" of "Otázka 1.15, a)". */
    val item: String get() = ref.substringBefore(',').trim()
    /** The kind of the numbered item ("def", "veta", "lema", ...), as references are resolved. */
    val refKind: String? get() = refKind(ref.substringBefore(' '))
    /** "6.12" of "Věta 6.12". */
    val refNumber: String? get() = Regex("""\d+\.\d+""").find(ref)?.value
    /** The item in the app: its definition, theorem or quoted text, with the exact statement. */
    val target: RefTarget? get() = refKind?.let { k -> refNumber?.let { n -> RefIndexes[course]?.get(k, n) } }
    /** Its page in the app (a definition or a theorem), null when the item is only quoted. */
    val link: String? get() = target?.route?.takeIf { it.isNotEmpty() }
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
     * "checks"?, "core"?, "url"?}]}`; a question's "url" (its place in the textbook) is for the review, not
     * read here.
     */
    fun parse(json: String): List<StudyCard> {
        val o = JSONObject(json)
        val course = o.getString("course")
        val chapter = o.getInt("chapter")
        val a = o.getJSONArray("cards")
        fun list(c: JSONObject, k: String) = c.optJSONArray(k)?.let { ch -> (0 until ch.length()).map { ch.getString(it) } }.orEmpty()
        return (0 until a.length()).map { i ->
            val c = a.getJSONObject(i)
            StudyCard(
                c.getString("id"), course, chapter, c.getString("lecture"), c.getString("ref"),
                CardKind.of(c.getString("kind")) ?: error("card ${c.getString("id")}: unknown kind ${c.getString("kind")}"),
                m(c.getString("front")), m(c.getString("back")), list(c, "checks"),
                core = c.optBoolean("core"),
            )
        }
    }
}

/** What the student said about one card: [step] successes in a row (0 after "Neviem"), [due] when it comes back, [seen] its first day. */
data class CardState(val step: Int, val due: LocalDate, val seen: LocalDate)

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
    s.due > today -> s
    else -> (s.step + 1).coerceAtMost(CardSteps.size).let { n -> CardState(n, today.plusDays(CardSteps[n - 1]), s.seen) }
}

/** "Neviem": back to the first step and due tomorrow (the round shows it once more today). */
fun cardUnknown(s: CardState?, today: LocalDate): CardState = CardState(0, today.plusDays(1), s?.seen ?: today)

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
 * others after it.
 */
fun newCards(cards: List<StudyCard>, states: Map<String, CardState>): List<StudyCard> {
    val fresh = cards.filter { it.id !in states }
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
