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
                if (k.firstLectureEnd(c.lecture) == null) bad += "${c.id}: no lecture of ${c.course} covers ${c.lecture}"
                if (c.refKind == null || c.refNumber == null) bad += "${c.id}: ref '${c.ref}' is not a numbered item"
                else if (c.refNumber!!.substringBefore('.') != chapter.toString()) bad += "${c.id}: ${c.ref} is not in chapter $chapter"
                // the exact statement one tap away: the app has the item (a definition, a theorem or a quote)
                else if (c.target == null) bad += "${c.id}: ${c.ref} has no card in the app (data/Refs.kt: a theorem, a definition or a RefName quote)"
                if (c.kind != CardKind.Whole && c.back.isBlank()) bad += "${c.id}: no answer on the back"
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

    @Test fun spacing() {
        val d = LocalDate.of(2026, 11, 28)
        // "Viem" on each due day: back after 1, 3, 7, 16, 35 days, then every 35
        var s: CardState? = null
        var day = d
        val gaps = (1..7).map { s = cardKnown(s, day); val gap = daysBetween(day, s!!.due); day = s!!.due; gap }
        assertEquals(listOf(1, 3, 7, 16, 35, 35, 35), gaps)
        // "Neviem": the first step again, tomorrow; the day it was first seen stays
        val missed = cardUnknown(s, day)
        assertEquals(CardState(0, day.plusDays(1), d), missed)
        // "Viem" before it is due (the round before the test, or later the same day) changes nothing
        assertEquals(missed, cardKnown(missed, day))
        assertEquals(CardState(1, day.plusDays(2), d), cardKnown(missed, day.plusDays(1)))
    }

    @Test fun ten_new_a_day_and_due_ones_first() {
        val dml = cards.filter { it.course == "dml" }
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
    }

    @Test fun only_what_is_lectured_and_the_test_covers() {
        val dml = courseById("dml")
        // before the first lecture of number theory nothing, after the last one everything
        assertTrue(offeredCards(dml, LocalDateTime.of(2026, 10, 1, 12, 0)).isEmpty())
        assertEquals(cards.count { it.course == "dml" }, offeredCards(dml, LocalDateTime.of(2026, 11, 28, 12, 0)).size)
        val test = dml.exams.first { it.id == "dml-pisomka2" }
        assertTrue(cards.filter { it.course == "dml" }.all { cardForExam(it, test) })
        assertTrue(cards.filter { it.course == "dml" }.none { cardForExam(it, dml.exams.first { e -> e.id == "dml-pisomka1" }) })
    }

    /** Card answers are kept with the record, an old record without them loads, and they never count as answers. */
    @Test fun kept_apart_from_mastery() = kotlinx.coroutines.runBlocking {
        val file = MemoryStateFile("""{"v":2,"lessonsDone":["dml-tc-delitelnost"]}""")
        val store = Store(file)
        val c = cards.first { it.ref == "Definice 6.1" }
        store.cardAnswered(c.id, true, LocalDate.of(2026, 11, 28))
        assertTrue("a card is not an attempt", store.attempts.isEmpty())
        assertTrue("a card never masters its definition", !store.mastered("concept:dml-tc-delitelnost"))
        kotlinx.coroutines.delay(300)
        val again = Store(file)
        assertEquals(store.cards.toMap(), again.cards.toMap())
        assertEquals(listOf("dml-tc-delitelnost"), again.lessonsDone.toList())
    }

    private fun daysBetween(a: LocalDate, b: LocalDate) = (b.toEpochDay() - a.toEpochDay()).toInt()

    private companion object { const val FrontMax = 100 }
}

/**
 * The numbers of a card, recomputed: `f(args)=value`, both sides integer expressions with + - * ^ and parentheses, or
 * the right side true / false / none / {a,b,…}. gcd, lcm, mod (always in 0..m-1), inv(a,m) (none when there is none),
 * phi(n), pow(b,e,m), divides(a,b), cong(a,b,m), solve(a,b,m) (all x in Z_m with a·x ≡ b), crt(a1,m1,a2,m2) (all x in
 * Z_lcm with both congruences).
 */
object Check {
    fun holds(s: String): Boolean {
        val (l, r) = s.split('=', limit = 2).let { it[0].trim() to it[1].trim() }
        return value(l) == value(r)
    }

    private fun value(s: String): Any = when {
        s == "true" -> true
        s == "false" -> false
        s == "none" -> "none"
        s.startsWith("{") -> s.removeSurrounding("{", "}").split(',').filter { it.isNotBlank() }.map { BigInteger(it.trim()) }.toSet()
        else -> Parser(s).run { expr().also { require(done()) { "cannot read '$s'" } } }
    }

    private class Parser(val s: String) {
        var i = 0
        fun done(): Boolean { skip(); return i == s.length }
        fun skip() { while (i < s.length && s[i] == ' ') i++ }
        fun peek(): Char? { skip(); return s.getOrNull(i) }
        fun expr(): Any {
            var v = term()
            while (peek() == '+' || peek() == '-') { val op = s[i++]; val r = term() as BigInteger; v = if (op == '+') (v as BigInteger) + r else (v as BigInteger) - r }
            return v
        }
        fun term(): Any {
            var v = power()
            while (peek() == '*') { i++; v = (v as BigInteger) * (power() as BigInteger) }
            return v
        }
        fun power(): Any {
            val b = unary()
            if (peek() == '^') { i++; return (b as BigInteger).pow((power() as BigInteger).toInt()) }
            return b
        }
        fun unary(): Any = if (peek() == '-') { i++; -(unary() as BigInteger) } else atom()
        fun atom(): Any {
            if (peek() == '(') { i++; val v = expr(); require(peek() == ')'); i++; return v }
            val start = i
            if (s[i].isDigit()) { while (i < s.length && s[i].isDigit()) i++; return BigInteger(s.substring(start, i)) }
            while (i < s.length && s[i].isLetter()) i++
            val name = s.substring(start, i)
            require(peek() == '(') { "a function call expected at '$name'" }
            i++
            val args = ArrayList<BigInteger>()
            while (peek() != ')') { args += expr() as BigInteger; if (peek() == ',') i++ }
            i++
            return call(name, args)
        }
    }

    private fun call(f: String, a: List<BigInteger>): Any {
        fun m(x: BigInteger, n: BigInteger) = x.mod(n)
        return when (f) {
            "gcd" -> a[0].gcd(a[1])
            "lcm" -> if (a[0].signum() == 0 || a[1].signum() == 0) BigInteger.ZERO else (a[0] * a[1]).abs() / a[0].gcd(a[1])
            "mod" -> m(a[0], a[1])
            "inv" -> (1 until a[1].toInt()).map { BigInteger.valueOf(it.toLong()) }.firstOrNull { m(m(a[0], a[1]) * it, a[1]) == BigInteger.ONE } ?: "none"
            "phi" -> (1..a[0].toInt()).count { BigInteger.valueOf(it.toLong()).gcd(a[0]) == BigInteger.ONE }.toBigInteger()
            "pow" -> a[0].modPow(a[1], a[2])
            "divides" -> if (a[0].signum() == 0) a[1].signum() == 0 else a[1].mod(a[0].abs()).signum() == 0
            "cong" -> (a[0] - a[1]).mod(a[2]).signum() == 0
            "solve" -> (0 until a[2].toInt()).map { it.toBigInteger() }.filter { (a[0] * it - a[1]).mod(a[2]).signum() == 0 }.toSet()
            "crt" -> {
                val l = (a[1] * a[3]) / a[1].gcd(a[3])
                (0 until l.toInt()).map { it.toBigInteger() }.filter { m(it, a[1]) == m(a[0], a[1]) && m(it, a[3]) == m(a[2], a[3]) }.toSet()
            }
            else -> error("unknown function $f")
        }
    }
}
