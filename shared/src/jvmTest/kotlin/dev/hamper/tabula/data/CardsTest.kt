package dev.hamper.tabula.data

import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.state.MemoryStateFile
import dev.hamper.tabula.state.Store
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.math.BigInteger

/** Every card file under files/cards/, read from the source tree (the app reads the same files through Assets). */
fun cardFiles(): List<Pair<File, List<StudyCard>>> {
    val dir = listOf(File("src/commonMain/composeResources/files/cards"), File("shared/src/commonMain/composeResources/files/cards")).first { it.exists() }
    return dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { it to CardDeck.parse(it.readText()) }
}

/**
 * The cards (data/Cards.kt, docs/CONTENT.md "Kartičky") over every card file: each card is about an item the app
 * can show word for word, of a lectured topic, its text is drawable app markup, short enough to read at a glance on its
 * front, and every number of an example is recomputed here. The spacing follows Teo's design (28. 11.).
 */
class CardsTest {
    private val files = cardFiles()
    private val cards = files.flatMap { it.second }

    /** A question card's textbook page by card id, per file ("url" is read by the review only; the app shows the question itself). */
    private val urls = files.associate { (f, _) -> f.name to JSONObject(f.readText()).getJSONArray("cards").let { a -> (0 until a.length()).associate { a.getJSONObject(it).getString("id") to a.getJSONObject(it).optString("url") } } }

    @Before fun assets() = dev.hamper.tabula.platform.installJvmAssets()

    @Test fun files_ids_and_refs() {
        assertTrue("no cards", cards.size > 100)
        val bad = ArrayList<String>()
        for ((f, cs) in files) {
            val (course, chapter) = f.nameWithoutExtension.split('-').let { it[0] to it[1].toInt() }
            for (c in cs) {
                if (c.course != course || c.chapter != chapter) bad += "${c.id}: file ${f.name} is ${course} chapter $chapter"
                // ids are stored in the record: <course>-<chapter>-<slug>, lowercase, never renamed once released
                if (!Regex("""${course}-${chapter}-[a-z0-9]+(-[a-z0-9]+)*""").matches(c.id)) bad += "${c.id}: id must be $course-$chapter-<slug>"
                val k = courseById(c.course)
                if (k.id != c.course) bad += "${c.id}: no course ${c.course}"
                // an LA1 chapter is one slide set (S3 is kapitola 3); DML chapter 6 spans TČ1 to TČ4
                if (course == "la1" && c.lecture != "S$chapter") bad += "${c.id}: chapter $chapter is lectured as S$chapter, not ${c.lecture}"
                if (k.firstLectureEnd(c.lecture) == null) bad += "${c.id}: no lecture of ${c.course} covers ${c.lecture}"
                if (c.proof != null) {
                    // a proof task of the past papers has no textbook number: the card names the proof, which has the task's
                    // own wording (a theorem's proof is carded through its theorem's number) and belongs to the card's course
                    val p = c.proven
                    if (p == null) bad += "${c.id}: no proof ${c.proof}"
                    else {
                        if (p.wording == null) bad += "${c.id}: ${c.proof} proves a theorem; name the theorem in 'ref'"
                        if (courseOf(p.id)?.id != c.course) bad += "${c.id}: ${c.proof} is not a proof of ${c.course}"
                    }
                    if (c.ref.isNotEmpty()) bad += "${c.id}: a proof's card has 'proof' or 'ref', not both"
                }
                else if (c.kind == CardKind.Question) {
                    // the textbook's question has no item in the app: its number and its anchor on the textbook's page
                    if (!Regex("""Otázka $chapter\.\d+(, [a-z]\))?""").matches(c.ref)) bad += "${c.id}: a question's ref is 'Otázka $chapter.<n>' (or 'Otázka $chapter.<n>, a)' for one of its parts), not '${c.ref}'"
                    val url = urls[f.name]?.get(c.id).orEmpty()
                    // DML's pages and anchors have underscores (sec_0405_indukce_silna.html#que_mi_slabasilna)
                    if (!Regex("""https://courses\.fit\.cvut\.cz/${k.code}/textbook/[a-zA-Z0-9_-]+\.html#[A-Za-z0-9_-]+""").matches(url)) bad += "${c.id}: a question needs its textbook page and anchor in 'url', not '$url'"
                }
                else if (c.refKind == null || c.refNumber == null) bad += "${c.id}: ref '${c.ref}' is not a numbered item"
                else if (c.refNumber!!.substringBefore('.') != chapter.toString()) bad += "${c.id}: ${c.ref} is not in chapter $chapter"
                // the exact statement one tap away: the app has the item (a definition, a theorem or a quote)
                else if (c.target == null) bad += "${c.id}: ${c.ref} has no card in the app (data/Refs.kt: a theorem, a definition or a RefName quote)"
                if (c.kind != CardKind.Whole && c.kind != CardKind.Fill && c.back.isBlank()) bad += "${c.id}: no answer on the back"
                if (c.kind == CardKind.Example && c.checks.isEmpty()) bad += "${c.id}: an example without checks of its numbers"
            }
        }
        val dup = cards.groupBy { it.id }.filterValues { it.size > 1 }.keys
        if (dup.isNotEmpty()) bad += "duplicate ids: $dup"
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** A front is read at a glance: one or two lines on a phone. TeX counts by what it draws, roughly. */
    @Test fun fronts_are_short_and_text_is_app_markup() {
        val bad = ArrayList<String>()
        for (c in cards) {
            val seen = c.front.replace(Regex("""\\[a-zA-Z]+"""), "x").replace(Regex("""[{}$^_]"""), "")
            if (seen.length > FrontMax) bad += "${c.id}: front ${seen.length} characters (at most $FrontMax): ${c.front}"
            for ((side, t) in listOf("front" to c.front, "back" to c.back)) {
                if (t.count { it == '$' } % 2 != 0) bad += "${c.id}: $side has an unclosed formula"
                // what an export from the textbook or the official deck leaves behind
                Regex("""<[a-zA-Z/][^>]*>|&[a-z]+;|\\\(|\\\)|\\\[|\\\]|§""").find(t)?.let { bad += "${c.id}: $side has '${it.value}' (HTML or deck markup)" }
                if (t.contains('—') || t.contains('–')) bad += "${c.id}: $side has a dash (docs/CONTENT.md: no em dashes)"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun every_number_of_an_example_is_recomputed() {
        val bad = cards.flatMap { c -> c.checks.mapNotNull { ch -> runCatching { if (!Check.holds(ch)) "${c.id}: $ch is false" else null }.getOrElse { e -> "${c.id}: $ch: ${e.message}" } } }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
        // the checker itself knows a false claim when it sees one
        assertTrue(listOf("gcd(12,18)=3", "inv(3,7)=4", "phi(9)=8", "solve(9,12,15)={3}", "divides(0,5)=true").none(Check::holds))
        assertTrue(listOf("h([[1,2],[2,4]])=2", "h([[1,2],[3,1]],5)=2", "minv([[2,1],[1,1]])=[[1,1],[-1,2]]", "nsol([[1,1,1],[2,2,3]])=many",
            "nsol([[1,1,0],[0,0,0]],3)=9", "hst([[0,1],[1,0]])=true", "coords([1,2,3],[[1,0,0],[1,1,0],[0,0,1]])=[1,2,3]", "1/2+1/3=1").none(Check::holds))
        // and a true one: the textbook's Otázka 2.2 and the inverse of Otázka 3.2
        assertTrue(listOf("coords([1,2,3],[[1,0,0],[1,1,0],[0,0,1]])=[-1,2,3]", "minv([[1,1],[-1,0]])=[[0,-1],[1,1]]", "h([[1,2],[3,1]],5)=1").all(Check::holds))
        // determinants and permutations (LA1 kapitola 5), truth tables, sets and relations (DML): a false claim and a true one each
        assertTrue(listOf("det([[1,2],[3,4]])=2", "det([[1,2],[3,4]],5)=4", "sgn([2,1,3])=1", "ninv([4,1,2,3])=2", "taut('p -> q')=true", "lequiv('p -> q','q -> p')=true",
            "tt('p -> q')=[1,1,0,1]", "entails('p | q','p')=true", "comp({[2,3]},{[1,2]})={[2,1]}", "trans({[1,2],[2,3]})=true", "card(pset({1,2,3}))=6", "fib(10)=89").none(Check::holds))
        assertTrue(listOf("det([[1,2],[3,4]])=-2", "det([[1,2],[3,4]],5)=3", "det([[0,1,0,0],[1,0,0,0],[0,0,1,0],[0,0,0,1]])=-1", "ninv([4,1,2,3])=3", "sgn([4,1,2,3])=-1",
            "pcomp([2,3,1],[2,1,3])=[3,2,1]", "pinv([2,3,1])=[3,1,2]", "transp(1,3,5)=[3,2,1,4,5]", "taut('(p -> q) <-> (~q -> ~p)')=true", "tt('p <-> q')=[1,0,0,1]",
            "tt('p -> q')=[1,0,1,1]", "entails('p -> q','p','q')=true", "models('p | q')=3", "val('p & ~q','pq',[1,0])=true", "comp({[2,3]},{[1,2]})={[1,3]}",
            "tclos({[1,2],[2,3]})={[1,2],[2,3],[1,3]}", "rpow({[1,2],[2,3]},2,{1,2,3})={[1,3]}", "refl({[1,1],[2,2],[1,2]},{1,2})=true", "antisym({[1,2],[2,1]})=false",
            "fib(10)=55", "fact(5)=120", "binom(5,2)=10", "card(pset({1,2,3}))=8", "minus({1,2,3},{2})={1,3}", "inj({[1,2],[2,2]})=false").all(Check::holds))
    }

    /** The file says which items it leaves out on purpose (scripts/karticky.py reads it): none of them has cards. */
    @Test fun skipped_items_have_no_cards() {
        val bad = ArrayList<String>()
        for ((f, cs) in files) {
            val skip = JSONObject(f.readText()).optJSONArray("skip") ?: continue
            for (i in 0 until skip.length()) {
                val ref = skip.getJSONObject(i).getString("ref")
                if (skip.getJSONObject(i).optString("why").isBlank()) bad += "${f.name}: $ref skipped without a reason"
                if (cs.any { it.ref.substringBefore(',') == ref }) bad += "${f.name}: $ref is skipped and has cards"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /**
     * Doplň (docs/CONTENT.md, "Kartičky"): each blank is a piece of the item's exact statement found exactly once, cut
     * where the text or the formula can be cut (never inside a command, a brace group or a cell), blanks never overlap,
     * the statement filled in is the statement word for word, and every formula of it, blank or filled in, is drawable.
     * Every whole statement has its fill-in card, and every fill-in card one whole statement or definition to fill.
     */
    @Test fun fill_in_blanks() {
        val bad = ArrayList<String>()
        for (c in cards.filter { it.kind == CardKind.Fill }) {
            val lines = dev.hamper.tabula.screens.cardText(c)
            if (lines == null) { bad += "${c.id}: a fill-in card needs the item's exact statement (${c.ref})"; continue }
            if (c.blanks.isEmpty() || c.blanks.size > MaxBlanks) bad += "${c.id}: ${c.blanks.size} blanks (1 to $MaxBlanks)"
            if (c.answer != null) bad += "${c.id}: a fill-in card has no typed answer"
            val spans = blankSpans(lines, c.blanks)
            spans.forEachIndexed { k, sp -> if (sp == null) bad += "${c.id}: blank '${c.blanks[k]}' is not exactly once in ${c.item} (a longer piece with [[ ]] around the blank)" }
            val found = spans.filterNotNull()
            for (a in found) for (b in found) if (a !== b && a.line == b.line && a.range.first <= b.range.last && b.range.first <= a.range.last) bad += "${c.id}: blanks overlap"
            for (sp in found) {
                val l = lines[sp.line]
                val text = lineTex(l)
                val piece = text.substring(sp.range.first, sp.range.last + 1)
                if (!piece.any { it.isLetterOrDigit() }) bad += "${c.id}: blank '$piece' hides nothing to recall"
                if (piece != piece.trim()) bad += "${c.id}: blank '$piece' starts or ends with a space"
                if (l is Block) cutFault(text, sp.range)?.let { bad += "${c.id}: blank '$piece' $it" }
                else {
                    val math = mathRanges(text)
                    val inside = math.firstOrNull { sp.range.first in it }
                    when {
                        inside != null -> if (sp.range.last !in inside) bad += "${c.id}: blank '$piece' starts in a formula and ends outside it"
                            else cutFault(text, sp.range)?.let { bad += "${c.id}: blank '$piece' $it" }
                        math.any { sp.range.last in it } -> bad += "${c.id}: blank '$piece' ends inside a formula it does not start in"
                        // a whole formula with its dollars is fine; a blank never starts on a closing dollar or ends on an opening one
                        math.any { m -> sp.range.first in m.last + 1..m.last + 2 || sp.range.last in m.first - 2..m.first - 1 } -> bad += "${c.id}: blank '$piece' cuts a formula's dollars"
                        Regex("""\*\*|==""").findAll(piece).count() % 2 != 0 -> bad += "${c.id}: blank '$piece' cuts a bold or key-word mark"
                    }
                }
            }
            for (shown in listOf(false, true)) {
                val filled = fillLines(lines, c.blanks, shown)
                if (filled.map { unmark(lineTex(it)) } != lines.map(::lineTex)) bad += "${c.id}: filled in, the statement is not word for word ${c.item}"
                for (l in filled) {
                    val lt = lineTex(l); val texs = if (l is Block) listOf(lt) else mathRanges(lt).map { lt.substring(it.first, it.last + 1) }
                    for (x in texs) dev.hamper.tabula.math.unknownCommands(x).takeIf { it.isNotEmpty() }?.let { bad += "${c.id}: cannot draw $it in $x" }
                }
            }
        }
        // the blanks before the whole text: every whole statement has its fill-in card, of the same item and lecture
        for (w in cards.filter { it.kind == CardKind.Whole }) if (cards.none { it.kind == CardKind.Fill && it.course == w.course && it.item == w.item && it.lecture == w.lecture })
            bad += "${w.id}: a whole statement without its fill-in card (${w.item})"
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** Why a blank [r] of a formula [tex] cannot be cut out as one piece: a command, a brace group, an environment or a cell cut. */
    private fun cutFault(tex: String, r: IntRange): String? {
        val piece = tex.substring(r.first, r.last + 1)
        if (r.first > 0 && piece[0].isLetter() && Regex("""\\[a-zA-Z]*$""").containsMatchIn(tex.substring(0, r.first))) return "starts inside a command"
        if (piece.last().isLetter() && tex.getOrNull(r.last + 1)?.isLetter() == true && Regex("""\\[a-zA-Z]*$""").containsMatchIn(piece)) return "ends inside a command"
        if (piece.endsWith("\\")) return "ends on a backslash"
        var depth = 0; var env = 0; var i = 0
        while (i < piece.length) {
            val ch = piece[i]
            when {
                ch == '\\' && piece.startsWith("\\begin", i) -> { env++; i += 6; continue }
                ch == '\\' && piece.startsWith("\\end", i) -> { env--; if (env < 0) return "cuts an environment"; i += 4; continue }
                ch == '\\' && piece.getOrNull(i + 1) == '\\' -> { if (env == 0) return "runs over a row of a table"; i += 2; continue }
                ch == '\\' -> { i += 2; continue }
                ch == '{' -> depth++
                ch == '}' -> { depth--; if (depth < 0) return "cuts a brace group" }
                ch == '&' && env == 0 -> return "runs over a cell of a table"
            }
            i++
        }
        if (depth != 0) return "cuts a brace group"
        if (env != 0) return "cuts an environment"
        return null
    }

    /** A filled-in line without its blank marks: ⟦⟧ ⦃⦄ dropped, \blank{x} and \filled{x} back to x. */
    private fun unmark(t: String): String {
        var s = t.replace(Regex("[⟦⟧⦃⦄]"), "")
        while (true) {
            val m = Regex("""\\(blank|filled)\{""").find(s) ?: return s
            var d = 1; var e = m.range.last + 1
            while (d > 0) { if (s[e] == '{' && s[e - 1] != '\\') d++ else if (s[e] == '}' && s[e - 1] != '\\') d--; e++ }
            s = s.substring(0, m.range.first) + s.substring(m.range.last + 1, e - 1) + s.substring(e)
        }
    }

    /**
     * Jadro (docs/CONTENT.md, "Kartičky"): every numbered item has a core card, every whole statement and its fill-in
     * card are core (for such an item they are its central fact), and the core is a quarter to two fifths of a course's
     * cards: what the tests ask word for word and each item's one central fact, not most of the deck.
     */
    @Test fun core_marking() {
        val bad = ArrayList<String>()
        for (c in cards) if ((c.kind == CardKind.Whole || c.kind == CardKind.Fill && cards.any { w -> w.kind == CardKind.Whole && w.course == c.course && w.item == c.item }) && !c.core) bad += "${c.id}: a whole statement and its fill-in card are core"
        for ((item, cs) in cards.filter { it.kind != CardKind.Question }.groupBy { it.course to it.item }) if (cs.none { it.core }) bad += "${item.first} ${item.second}: no core card"
        for ((course, cs) in cards.groupBy { it.course }) {
            val share = cs.count { it.core }.toDouble() / cs.size
            if (share !in CoreShare) bad += "$course: core is ${(share * 100).toInt()} % of the cards (${CoreShare.start * 100} to ${CoreShare.endInclusive * 100} %)"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /**
     * A value typed before the card turns: numbers the keypad can type (in ℤ_p digits below p), as many labels as values,
     * and the value is what the card's own checks compute: one of them holds with exactly it on the right ([Check]).
     */
    @Test fun typed_answers_are_recomputed() {
        val bad = ArrayList<String>()
        for (c in cards) {
            val a = c.answer ?: continue
            if (a.labels.size != a.values.size) { bad += "${c.id}: ${a.values.size} values, ${a.labels.size} labels"; continue }
            val exp = runCatching { a.expected }.getOrElse { bad += "${c.id}: '${a.values}' are not numbers"; continue }
            if (a.p != null && (a.p !in 2..10 || exp.any { it.den != 1L || it.num !in 0 until a.p })) bad += "${c.id}: in Z_${a.p} a value is one digit below ${a.p}"
            if (exp.any { it.num.toString().length > 6 }) bad += "${c.id}: a value longer than the keypad takes"
            val v = Check.value(if (a.values.size == 1) a.values[0] else a.values.joinToString(",", "[", "]"))
            if (c.checks.none { ch -> runCatching { Check.holds(ch) && Check.value(ch.substringAfter('=')) == v }.getOrDefault(false) }) bad += "${c.id}: no check of the card computes ${a.values}"
            for (l in a.labels) if (l != "?") dev.hamper.tabula.math.unknownCommands(l).takeIf { it.isNotEmpty() }?.let { bad += "${c.id}: label $l: $it" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun spacing() {
        val d = LocalDate.of(2026, 11, 28)
        // "Viem" on each due day: back after 1, 3, 7, 16, 35 days, then every 35
        var s: CardState? = null
        var day = d
        val gaps = (1..7).map { s = cardKnown(s, day); val gap = daysBetween(day, s!!.due); day = s!!.due; gap }
        assertEquals(listOf(1, 3, 7, 16, 35, 35, 35), gaps)
        // "Neviem": the first step again, tomorrow, one miss in a row; the day it was first seen stays
        val missed = cardUnknown(s, day)
        assertEquals(CardState(0, day.plusDays(1), d, 1), missed)
        // "Viem" before it is due (a topic gone through in full, the round before the test, or later the same day) changes
        // nothing but the misses in a row
        assertEquals(missed.copy(miss = 0), cardKnown(missed, day))
        assertEquals(CardState(1, day.plusDays(2), d), cardKnown(missed, day.plusDays(1)))
        // "Neviem" in a row counts, "Viem" ends it
        var m: CardState? = null
        repeat(MissesToExplain) { m = cardUnknown(m, d) }
        assertEquals(MissesToExplain, m!!.miss)
        assertEquals(0, cardKnown(m, d.plusDays(1)).miss)
    }

    @Test fun ten_new_a_day_and_due_ones_first() {
        val dml = offeredCards(courseById("dml"), LocalDateTime.of(2026, 11, 28, 12, 0))
        val d = LocalDate.of(2026, 11, 28)
        val none = cardsToday(dml, emptyMap(), d)
        assertEquals(0, none.due.size); assertEquals(NewCardsADay, none.fresh.size)
        // seven new ones seen today leave three; one seen yesterday and due today comes back first
        val states = dml.take(7).associate { it.id to CardState(1, d.plusDays(1), d) } + (dml[7].id to CardState(1, d, d.minusDays(1)))
        val t = cardsToday(dml, states, d)
        assertEquals(listOf(dml[7].id), t.due.map { it.id })
        assertEquals(NewCardsADay - 7, t.fresh.size)
        assertTrue(t.fresh.none { it.id in states })
        // "Ešte 10": the next ten new ones, whatever today's allowance
        assertEquals(NewCardsADay, moreCards(dml, states).size)
        // the core of every lectured topic before any other card, lecture by lecture; a whole statement after its blanks
        val order = newCards(dml, emptyMap())
        val core = order.count { it.core }
        assertTrue(order.take(core).all { it.core } && order.drop(core).none { it.core })
        assertTrue(order.none { it.kind == CardKind.Whole })
        val fills = dml.filter { it.kind == CardKind.Fill }
        val known = fills.associate { it.id to CardState(1, d.plusDays(1), d) }
        assertTrue(newCards(dml, known).count { it.kind == CardKind.Whole } == dml.count { it.kind == CardKind.Whole })
    }

    /** A topic gone through in full: the open cards first, the core before the rest, then the known ones by their day. */
    @Test fun a_topic_in_full() {
        val dml = courseById("dml")
        val now = LocalDateTime.of(2026, 12, 12, 12, 0)
        val d = LocalDate.of(2026, 12, 12)
        val topics = cardTopics(dml, emptyMap(), d, now)
        assertEquals(cards.count { it.course == "dml" }, topics.sumOf { it.all })
        val code = topics.first().code
        val mine = offeredCards(dml, now).filter { it.lecture == code }
        val states = mine.take(3).associate { it.id to CardState(2, d.plusDays(5), d.minusDays(3)) }
        val run = cardsOfTopic(dml, code, states, d, now)
        assertEquals(mine.toSet(), run.toSet())
        assertEquals(mine.take(3).map { it.id }.toSet(), run.takeLast(3).map { it.id }.toSet())
        val open = run.dropLast(3)
        assertEquals(open.sortedByDescending { it.core }, open)
    }

    @Test fun only_what_is_lectured_and_the_test_covers() {
        val dml = courseById("dml")
        // before the first lecture nothing; a chapter from its first lecture on (induction from 7. 10., number theory from
        // 2. 11.); by 28. 11. everything up to relations (REL1, since 23. 11.), equivalences (REL2) from 30. 11., orders
        // (REL3, one parallel ahead of the plan) from 2. 12., so by 5. 12. everything but combinatorics; that (KOM1) only from
        // parallel 2's lecture of 9. 12. (parallels 1 and 3 spent 7. and 10. 12. on orders)
        assertTrue(offeredCards(dml, LocalDateTime.of(2026, 9, 1, 12, 0)).isEmpty())
        assertTrue(offeredCards(dml, LocalDateTime.of(2026, 10, 1, 12, 0)).none { it.chapter >= 4 })
        assertTrue(offeredCards(dml, LocalDateTime.of(2026, 11, 1, 12, 0)).none { it.chapter >= 6 })
        assertEquals(cards.count { it.course == "dml" && it.lecture !in setOf("REL2", "REL3", "KOM1") }, offeredCards(dml, LocalDateTime.of(2026, 11, 28, 12, 0)).size)
        assertTrue(offeredCards(dml, LocalDateTime.of(2026, 12, 1, 12, 0)).none { it.lecture == "REL3" })
        assertEquals(cards.count { it.course == "dml" && it.lecture != "KOM1" }, offeredCards(dml, LocalDateTime.of(2026, 12, 5, 12, 0)).size)
        assertTrue(offeredCards(dml, LocalDateTime.of(2026, 12, 8, 12, 0)).none { it.lecture == "KOM1" })
        assertEquals(cards.count { it.course == "dml" }, offeredCards(dml, LocalDateTime.of(2026, 12, 9, 20, 0)).size)
        // "Na písomku": the 2nd test takes induction, sets and maps and number theory (chapters 4 to 6), the 1st one logic (2, 3)
        val test = dml.exams.first { it.id == "dml-pisomka2" }
        assertTrue(cards.filter { it.course == "dml" }.all { cardForExam(it, test) == (it.chapter in 4..6) })
        assertTrue(cards.filter { it.course == "dml" }.all { cardForExam(it, dml.exams.first { e -> e.id == "dml-pisomka1" }) == (it.chapter in 2..3) })
        assertEquals("dml-pisomka2", dml.testAt(LocalDateTime.of(2026, 11, 28, 12, 0)).id)
        // LA1: every card is of a chapter some parallel has lectured by now (the determinant from the plan's lecture of
        // 20. 11. on, the eigenvalues from 2. 12. on), and the exam takes those of chapters 3 to 6
        val la1 = courseById("la1")
        val now = LocalDateTime.of(2026, 12, 5, 12, 0)
        assertEquals(cards.count { it.course == "la1" }, offeredCards(la1, now).size)
        assertTrue(offeredCards(la1, LocalDateTime.of(2026, 11, 19, 12, 0)).none { it.chapter == 5 })
        assertTrue(offeredCards(la1, LocalDateTime.of(2026, 11, 28, 12, 0)).none { it.chapter == 6 })
        val exam = la1.testAt(now)
        assertEquals("la1-skuska", exam.id)
        assertEquals(setOf(3, 4, 5, 6), cards.filter { it.course == "la1" && cardForExam(it, exam) }.map { it.chapter }.toSet())
    }

    /** Card answers are kept with the record, an old record without them loads, and they never count as answers. */
    @Test fun kept_apart_from_mastery() = kotlinx.coroutines.runBlocking {
        // a record of 1.6.14: cards without the misses in a row
        val file = MemoryStateFile("""{"v":2,"lessonsDone":["dml-tc-delitelnost"],"cards":{"dml-6-gcd-n0":{"s":2,"d":"2026-12-01","f":"2026-11-25"}}}""")
        val store = Store(file)
        assertEquals(CardState(2, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 25), 0), store.cards["dml-6-gcd-n0"])
        val c = cards.first { it.ref == "Definice 6.1" }
        store.cardAnswered(c.id, true, LocalDate.of(2026, 11, 28))
        assertTrue("a card is not an attempt", store.attempts.isEmpty())
        assertEquals("a card never measures its definition", Stav.Nic, Zaznam.z(store, Dml, "dml-pisomka2").kluc("concept:dml-tc-delitelnost").stav)
        kotlinx.coroutines.delay(300)
        val again = Store(file)
        assertEquals(store.cards.toMap(), again.cards.toMap())
        // what the lessons kept stays in the record, unread (1.7)
        assertEquals("dml-tc-delitelnost", JSONObject(file.read()!!).getJSONArray("lessonsDone").getString(0))
    }

    private fun daysBetween(a: LocalDate, b: LocalDate) = (b.toEpochDay() - a.toEpochDay()).toInt()

    private companion object {
        const val FrontMax = 100
        const val MaxBlanks = 6
        /** The core's share of a course's cards: a quarter to a third as a rule; a chapter of many small items (DML 6) reaches 40 %. */
        val CoreShare = .2..0.45
    }
}
