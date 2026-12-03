package dev.hamper.tabula.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import dev.hamper.tabula.ui.ThemeMode
import kotlinx.coroutines.CoroutineScope
import dev.hamper.tabula.compat.IoDispatcher
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.compat.json.JSONObject
import dev.hamper.tabula.compat.time.LocalDate
import dev.hamper.tabula.compat.time.LocalDateTime
import dev.hamper.tabula.data.Course
import dev.hamper.tabula.data.Courses
import dev.hamper.tabula.data.DefaultParallel
import dev.hamper.tabula.data.courseById
import dev.hamper.tabula.data.examStart
import dev.hamper.tabula.system.Telemetry
import dev.hamper.tabula.compat.currentTimeMillis
import dev.hamper.tabula.compat.time.*

/**
 * One answer. [aided]: a hint or the solution was seen first, so it does not count as a clean solution. [got]: the share
 * of the points of a problem written on paper (since 1.7: older records have none, data/Pokrok.kt reads them by [ok]).
 * [via]: how it was solved ([Via]; null in records from before 1.7.8). [max]: the points of a problem graded on paper,
 * [fixed]: of them the points the student took back from a deduction Pytagoras made on a misreading (screens/CeleRiesenie.kt,
 * "Zle prečítané"); [got] already counts them.
 */
data class Attempt(val key: String, val at: Long, val ok: Boolean, val aided: Boolean, val got: Double? = null, val via: String? = null, val max: Int? = null, val fixed: Int = 0)

/** How an answer was solved: its parts typed one by one, the whole on paper photographed, a paper checked by the student. */
object Via { const val Typed = "typ"; const val Photo = "foto"; const val Self = "sam" }

/** Something that went wrong and comes back in review; [route] opens the drill for it. */
data class Mistake(val key: String, val title: String, val detail: String, val route: String, val at: Long)

/** A mock test on paper, graded by the student against the checklist. [got] = points per rubric line. */
/** [nehodnotene]: rubric lines per problem of the parts nothing was said about (no points, but not lost either). */
data class MockResult(val paper: String, val at: Long, val got: List<List<Int>>, val total: Int, val max: Int, val nehodnotene: List<Set<Int>> = emptyList())

data class Report(val item: String, val text: String, val at: Long)

/** The 1.2.x test date as an LA1 sitting: the KOS term that day (the earliest), else that day at 18:00. */
fun migrateTestDate(d: LocalDate): LocalDateTime =
    dev.hamper.tabula.data.La1.exams.first { it.id == "la1-test2" }.terms.filter { it.start.toLocalDate() == d }.minByOrNull { it.start }?.start ?: d.atTime(18, 0)

/**
 * Everything the app remembers, in one JSON document in DataStore (survives app updates, never leaves the phone).
 * Reads once at start; every change writes the whole document in the background. [file]: where (StateFile).
 */
class Store(private val file: StateFile) {
    var theme by mutableStateOf(ThemeMode.System)
    /** The course on screen; null until the student picks one: then the one whose test comes first. */
    var courseId by mutableStateOf<String?>(null)
    /** Lecture parallel per course (default 2) and the picked sitting per exam id, both chosen by the student. */
    val parallels = mutableStateMapOf<String, String>()
    val terms = mutableStateMapOf<String, LocalDateTime>()
    var haptics by mutableStateOf(true)
    /**
     * Short sounds (ui/Sound.kt): on by default since Teo chose them (18. 11.). Kept under a new key: the old "sounds"
     * was saved as false by every install while they were off by default, not chosen by anyone.
     */
    var sounds by mutableStateOf(true)
    /** Lecture clip playback speed, kept across clips and restarts. */
    var clipSpeed by mutableFloatStateOf(1f)
    var reminder by mutableStateOf(false)
    /** The update check (every start of the app, every return to it, at most once a minute); the last answer and a "Neskôr" per version. */
    var autoUpdate by mutableStateOf(true)
    /** The one-line note on what the statistics collect was seen (Today, until "Rozumiem" or Nastavenia). */
    var statsNoticed by mutableStateOf(false)
    /** A tappable symbol in a formula was opened once: the line that says they can be tapped is no longer shown. */
    var symbolTapped by mutableStateOf(false)
    /** That line was really on screen, whole, for a moment: from the next statement on it is not shown again. */
    var symbolHintSeen by mutableStateOf(false)
    var updateCheckedAt = 0L
    var release by mutableStateOf<dev.hamper.tabula.system.Release?>(null)
    var snoozedCode by mutableIntStateOf(0)
    var snoozedUntil by mutableLongStateOf(0L)
    /** Until when an install waiting for the "install apps" permission resumes on its own (the grant may restart the app). */
    var resumeInstallUntil = 0L

    /**
     * What the lessons kept until 1.6.17 (where each stood, which were done and when, today's review round): no screen
     * reads it since the lessons left the app (1.7), but it is written back as it was read, so nothing of the record is
     * lost (Teo, 29. 11.). Keys as the record had them.
     */
    private val kept = LinkedHashMap<String, Any>()
    /** Problem types the student skipped with "Viem to": shown once in review to check, not counted as a mistake. */
    val vouched = mutableStateListOf<String>()
    /** Proofs and definitions whose paper step was put off with "Teraz nie": asked again in review, never a mistake. */
    val unwritten = mutableStateListOf<String>()
    val attempts = mutableStateListOf<Attempt>()
    val mistakes = mutableStateListOf<Mistake>()
    val mocks = mutableStateListOf<MockResult>()
    val reports = mutableStateListOf<Report>()
    /** Days with any learning (ISO dates, the last 400). */
    val activeDays = mutableStateListOf<String>()
    /**
     * Kartičky (data/Cards.kt): per card its step and the day it comes back. Apart from [attempts] on purpose: what the
     * student says about a card is not an answer the app checked, so it never makes anything mastered.
     */
    val cards = mutableStateMapOf<String, dev.hamper.tabula.data.CardState>()
    /**
     * What the student ticked off as known himself ("Viem", data/Pokrok.kt): a kind of task of a test problem
     * ("kind:<exam>:<n>:<kind>") or a definition or proof ("concept:…", "proof:…"), with when. His word, shown as his,
     * never an answer the app checked.
     */
    val ticks = mutableStateMapOf<String, Long>()

    fun tick(key: String, on: Boolean) {
        if (on) ticks[key] = currentTimeMillis() else ticks.remove(key)
        markActive()
        save()
    }

    /** How many photographed papers got each deduction of the rubrics (tutor/CeleRiesenie.kt): "tretíkrát to isté". */
    val strhy = mutableStateMapOf<String, Int>()

    /** One more paper with these deductions: their counts after it. */
    fun zapisStrhy(kody: Collection<String>): Map<String, Int> {
        for (k in kody.toSet()) strhy[k] = (strhy[k] ?: 0) + 1
        save()
        return kody.associateWith { strhy[it] ?: 0 }
    }

    /** Bumped on every change, so screens that compute from history recompose. */
    var version by mutableIntStateOf(0)
        private set

    private val scope = CoroutineScope(SupervisorJob() + IoDispatcher)
    private val lock = Mutex()

    init { load(); dev.hamper.tabula.data.Sittings.picked = { terms[it] } }

    private fun load() {
        val raw = runCatching { file.read() }.getOrNull() ?: return
        runCatching {
            val o = JSONObject(raw)
            // first, on its own: a damaged entry further down (attempts, mocks) must not cost the cards
            runCatching { o.optJSONObject("cards")?.let { m -> m.keys().forEach { k -> runCatching { m.getJSONObject(k).run { cards[k] = dev.hamper.tabula.data.CardState(getInt("s"), LocalDate.parse(getString("d")), LocalDate.parse(getString("f")), optInt("m", 0)) } } } } }
            theme = ThemeMode.entries.firstOrNull { it.name == o.optString("theme") } ?: ThemeMode.System
            o.optString("course").takeIf { it.isNotEmpty() }?.let { courseId = it }
            o.optJSONObject("parallels")?.let { m -> m.keys().forEach { parallels[it] = m.getString(it) } }
            o.optJSONObject("terms")?.let { m -> m.keys().forEach { terms[it] = LocalDateTime.parse(m.getString(it)) } }
            // v1 (1.2.x) kept one date, the LA1 test: it becomes the LA1 sitting on that day
            if (o.optInt("v", 1) < 2) o.optString("testDate").takeIf { it.isNotEmpty() }?.let { terms["la1-test2"] = migrateTestDate(LocalDate.parse(it)) }
            haptics = o.optBoolean("haptics", true)
            sounds = o.optBoolean("sounds2", true)
            clipSpeed = o.optDouble("clipSpeed", 1.0).toFloat().takeIf { it in ClipSpeeds } ?: 1f
            reminder = o.optBoolean("reminder", false)
            autoUpdate = o.optBoolean("autoUpdate", true)
            statsNoticed = o.optBoolean("statsNoticed", false)
            symbolTapped = o.optBoolean("symbolTapped", false)
            symbolHintSeen = o.optBoolean("symbolHintSeen", false)
            updateCheckedAt = o.optLong("updateCheckedAt", 0L)
            release = dev.hamper.tabula.system.UpdateCore.parse(o.optString("release").takeIf { it.isNotEmpty() })
            snoozedCode = o.optInt("snoozedCode", 0)
            snoozedUntil = o.optLong("snoozedUntil", 0L)
            resumeInstallUntil = o.optLong("resumeInstallUntil", 0L)
            for (k in KeptKeys) o.opt(k)?.let { kept[k] = it }
            o.optJSONObject("strhy")?.let { m -> m.keys().forEach { k -> strhy[k] = m.optInt(k) } }
            o.optJSONArray("attempts")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).run {
                attempts += Attempt(getString("k"), getLong("t"), getBoolean("ok"), getBoolean("aided"), if (has("g")) optDouble("g") else null,
                    optString("v").ifEmpty { null }, if (has("m")) optInt("m") else null, optInt("f", 0))
            } }
            o.optJSONArray("mistakes")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).run { mistakes += Mistake(getString("k"), getString("title"), getString("detail"), getString("route"), getLong("t")) } }
            o.optJSONArray("mocks")?.let { a ->
                for (i in 0 until a.length()) a.getJSONObject(i).run {
                    val g = getJSONArray("got")
                    val nh = optJSONArray("nehodnotene")
                    mocks += MockResult(getString("paper"), getLong("t"), (0 until g.length()).map { k -> g.getJSONArray(k).let { r -> (0 until r.length()).map { r.getInt(it) } } }, getInt("total"), getInt("max"),
                        nh?.let { a -> (0 until a.length()).map { k -> a.getJSONArray(k).let { r -> (0 until r.length()).map { r.getInt(it) }.toSet() } } }.orEmpty())
                }
            }
            o.optJSONArray("reports")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).run { reports += Report(getString("item"), getString("text"), getLong("t")) } }
            // last and each on its own: a damaged entry here never costs the record above
            runCatching { o.optJSONArray("vouched")?.let { a -> for (i in 0 until a.length()) a.optString(i).takeIf { it.isNotEmpty() }?.let { vouched += it } } }
            runCatching { o.optJSONArray("days")?.let { a -> for (i in 0 until a.length()) a.optString(i).takeIf { it.isNotEmpty() }?.let { activeDays += it } } }
            // an install from before the day list: its answers say which days it learned on
            if (!o.has("days")) runCatching { (attempts.map { it.at } + mocks.map { it.at }).map { dayOf(it) }.distinct().sorted().forEach { activeDays += it } }
            runCatching { o.optJSONObject("ticks")?.let { m -> m.keys().forEach { k -> ticks[k] = m.optLong(k) } } }
            runCatching { o.optJSONArray("unwritten")?.let { a -> for (i in 0 until a.length()) a.optString(i).takeIf { it.isNotEmpty() }?.let { unwritten += it } } }
        }
    }

    private fun json(): String = JSONObject().apply {
        put("v", 2)
        put("theme", theme.name); put("haptics", haptics); put("sounds2", sounds); put("clipSpeed", clipSpeed.toDouble()); put("reminder", reminder)
        put("autoUpdate", autoUpdate); put("statsNoticed", statsNoticed); put("symbolTapped", symbolTapped); put("symbolHintSeen", symbolHintSeen); put("updateCheckedAt", updateCheckedAt); put("snoozedCode", snoozedCode); put("snoozedUntil", snoozedUntil); put("resumeInstallUntil", resumeInstallUntil)
        release?.let { put("release", it.json()) }
        courseId?.let { put("course", it) }
        put("parallels", JSONObject().apply { parallels.forEach { (k, v) -> put(k, v) } })
        put("terms", JSONObject().apply { terms.forEach { (k, v) -> put(k, v.toString()) } })
        kept.forEach { (k, v) -> put(k, v) }
        put("vouched", JSONArray(vouched.toList()))
        put("unwritten", JSONArray(unwritten.toList()))
        put("days", JSONArray(activeDays.toList()))
        if (cards.isNotEmpty()) put("cards", JSONObject().apply { cards.forEach { (k, v) -> put(k, JSONObject().put("s", v.step).put("d", v.due.toString()).put("f", v.seen.toString()).apply { if (v.miss > 0) put("m", v.miss) }) } })
        if (strhy.isNotEmpty()) put("strhy", JSONObject().apply { strhy.forEach { (k, v) -> put(k, v) } })
        put("attempts", JSONArray().apply { attempts.forEach { put(JSONObject().put("k", it.key).put("t", it.at).put("ok", it.ok).put("aided", it.aided).apply { it.got?.let { g -> put("g", g) }; it.via?.let { v -> put("v", v) }; it.max?.let { m -> put("m", m) }; if (it.fixed > 0) put("f", it.fixed) }) } })
        if (ticks.isNotEmpty()) put("ticks", JSONObject().apply { ticks.forEach { (k, v) -> put(k, v) } })
        put("mistakes", JSONArray().apply { mistakes.forEach { put(JSONObject().put("k", it.key).put("title", it.title).put("detail", it.detail).put("route", it.route).put("t", it.at)) } })
        put("mocks", JSONArray().apply { mocks.forEach { r -> put(JSONObject().put("paper", r.paper).put("t", r.at).put("total", r.total).put("max", r.max).put("got", JSONArray().apply { r.got.forEach { put(JSONArray(it)) } }).apply { if (r.nehodnotene.any { it.isNotEmpty() }) put("nehodnotene", JSONArray().apply { r.nehodnotene.forEach { put(JSONArray(it.sorted())) } }) }) } })
        put("reports", JSONArray().apply { reports.forEach { put(JSONObject().put("item", it.item).put("text", it.text).put("t", it.at)) } })
    }.toString()

    /** Documents handed out and the newest written: writes run in parallel coroutines, an older one must never land last. */
    private var made = 0L
    private var written = 0L

    fun save() {
        version++
        val doc = json()
        val n = ++made
        scope.launch { lock.withLock { if (n > written) { file.write(doc); written = n } } }
    }

    /* ---- course, parallel, test -------------------------------------------------------------------------------- */

    /** The course on screen: the picked one, else the one whose test comes first (then LA1). */
    val course: Course get() = courseId?.let { courseById(it) } ?: Courses.minByOrNull { c ->
        examStart(c.test, terms[c.test.id], LocalDateTime.now())?.takeIf { it.isAfter(LocalDateTime.now()) } ?: LocalDateTime.MAX
    } ?: courseById(null)

    fun parallel(c: Course = course): String = parallels[c.id] ?: DefaultParallel

    /** When this student writes the course's test: the picked sitting, else the next one in KOS. */
    fun testStart(c: Course = course, now: LocalDateTime = LocalDateTime.now()): LocalDateTime =
        examStart(c.test, terms[c.test.id], now) ?: now.plusDays(7)

    fun testDay(c: Course = course): LocalDate = testStart(c).toLocalDate()

    /**
     * The exam period of the course's test while the student has no day for it: no KOS terms yet and none picked (LA1's
     * skúška, 4. 1. to 14. 2.). Then [testStart] is only the window's first day, which no screen may show as the day.
     */
    fun testWindow(c: Course = course): Pair<LocalDate, LocalDate>? =
        c.test.takeIf { it.terms.isEmpty() && terms[it.id] == null }?.from?.let { it to (c.test.to ?: it) }

    /** Is the course's test behind this student: the sitting ended, or for a [testWindow] the whole window. */
    fun testOver(c: Course = course, now: LocalDateTime = LocalDateTime.now()): Boolean =
        if (testWindow(c) != null) dev.hamper.tabula.data.examOver(c.test) < now
        // a day picked without a time ("Iný dátum", stored at midnight) is over only when that day is
        else testStart(c, now).let { t -> if (dev.hamper.tabula.data.hasTime(t)) t.plusMinutes((c.test.minutes ?: 70).toLong()) else t.toLocalDate().atTime(23, 59) } < now

    fun pickCourse(id: String) { courseId = id; save(); Telemetry.opened(course.id, parallels[course.id]) }
    fun pickParallel(c: Course, p: String) { parallels[c.id] = p; save(); Telemetry.opened(c.id, p) }
    /** The sitting of the course's current test (terms are kept per exam, so the next exam starts unpicked). */
    fun pickTerm(c: Course, t: LocalDateTime) { terms[c.test.id] = t; save() }
    /** Forget the sitting picked for [examId] (a mistaken "Áno, 18. 11." in the tab Test): the app asks again. */
    fun unpickTerm(examId: String) { terms.remove(examId); save() }

    /* ---- learning record ---------------------------------------------------------------------------------- */

    fun record(key: String, ok: Boolean, aided: Boolean, mistake: Mistake? = null, got: Double? = null, via: String? = null, max: Int? = null, fixed: Int = 0): Attempt {
        Telemetry.answer(key, ok, aided, history(key).size + 1, course.id, mistake?.title)
        val a = Attempt(key, currentTimeMillis(), ok, aided, got, via, max, fixed)
        attempts += a
        // written on paper at last (whatever came out): no longer put off
        unwritten.remove(key)
        // a skipped type checked once: right without help, it is known; wrong, it is learnt like any other
        if (key in vouched) { if (ok && !aided) mistakes.removeAll { it.key == key } else vouched.remove(key) }
        if (attempts.size > 3000) attempts.removeRange(0, attempts.size - 3000)
        markActive()
        if (!ok && mistake != null) { mistakes.removeAll { it.key == mistake.key }; mistakes += mistake }
        // two clean answers in a row clear a mistake
        if (ok && !aided && mistakes.any { it.key == key }) {
            val last = attempts.filter { it.key == key }.takeLast(2)
            if (last.size == 2 && last.all { it.ok && !it.aided }) mistakes.removeAll { it.key == key }
        }
        save()
        return a
    }

    /**
     * The same answer, said again: a problem's verdict after a retake, a deduction taken back, its parts typed after the
     * photo. It replaces [old] in place (keeping when it was), so one problem stays one answer; null when [old] is gone
     * (cut from the record), then nothing is recorded twice either.
     */
    fun amend(old: Attempt, ok: Boolean, aided: Boolean, got: Double?, via: String?, max: Int?, fixed: Int): Attempt? {
        val i = attempts.indexOfLast { it === old }.takeIf { it >= 0 } ?: return null
        val a = old.copy(ok = ok, aided = aided, got = got, via = via, max = max, fixed = fixed)
        if (a == old) return old
        attempts[i] = a
        save()
        return a
    }

    fun history(key: String) = attempts.filter { it.key == key }


    /**
     * "Viem to" is offered only for a type never tried: then one clean answer in review is a check made after the
     * skip. A type with any history (a mistake, one clean answer) is learnt by the usual rule.
     */
    fun canVouch(key: String) = !tried(key) && mistakes.none { it.key == key }

    /** "Viem to": the problem is skipped, no mistake; review shows it once to check (data/Plan.kt, dueKeys). */
    fun vouch(key: String) { if (key !in vouched && canVouch(key)) { vouched += key; save(); Telemetry.skipped("known") } }

    /**
     * "Teraz nie" on a paper step (a proof or a definition from memory): the lesson goes on with no mistake, and review
     * asks for it once on paper later (data/Plan.kt, dueKeys); writing it, whatever the result, takes it off.
     */
    fun putOff(key: String) { if (key !in unwritten) { unwritten += key; save() }; Telemetry.skipped("later") }

    fun tried(key: String) = attempts.any { it.key == key }

    /** A card answered "Viem" ([known]) or "Neviem" (data/Cards.kt): its next day; a day with learning, never a mastered item. */
    fun cardAnswered(id: String, known: Boolean, today: LocalDate = LocalDate.now()) {
        cards[id] = if (known) dev.hamper.tabula.data.cardKnown(cards[id], today) else dev.hamper.tabula.data.cardUnknown(cards[id], today)
        markActive()
        save()
    }

    /** Today counts as a day with learning; true when it was not one yet. */
    fun markActive(): Boolean {
        val t = LocalDate.now().toString()
        if (t in activeDays) return false
        activeDays += t
        if (activeDays.size > 400) activeDays.removeRange(0, activeDays.size - 400)
        return true
    }

    /** Kept here and sent to the author (Telemetry), with the lesson, the item and the lecture moment. */
    fun report(item: String, text: String) { reports += Report(item, text.trim(), currentTimeMillis()); save(); Telemetry.report(item, text, course.id) }
}

/** What the record kept for the lessons until 1.6.17, carried over unread ([Store] `kept`). */
private val KeptKeys = listOf("lessonAt", "lessonsDone", "runs", "doneOn", "touched", "gaps", "reviewed", "streakCheered")

/** The app's store where a screen deep down needs it (the whole-solution check counts repeated deductions). */
val LocalStore = androidx.compose.runtime.staticCompositionLocalOf<Store?> { null }

/** The speeds a lecture clip offers. */
val ClipSpeeds = listOf(.75f, 1f, 1.25f, 1.5f, 1.75f, 2f)

/** The local day of a moment, as an ISO date. */
fun dayOf(ms: Long): String = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate().toString()
