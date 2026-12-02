package dev.hamper.tabula.data

import dev.hamper.tabula.compat.time.*
import dev.hamper.tabula.state.Store

/*
 * What a problem of the test asks from memory, item by item (Teo, 2. 12.: "ťuknem na Definícia: tu by mi mohlo dať,
 * ktoré tam sú … len v rámci množín, nie všetko"): the definitions, theorems and proofs its parts linked to on the past
 * papers (files/test/<exam>.json, ProblemShape.asked), each with how often it was asked and its cards. The same items
 * make the cards of that problem ("Na písomku" by problem, screens/Cards.kt).
 */

private val TheoryPrefixes = listOf("concept:", "proof:", "theorem:")

/** A definition, a theorem or a proof: written from memory on the test, not computed. */
fun isTheory(route: String) = TheoryPrefixes.any { route.startsWith(it) }

/**
 * The items a kind of task links to that the course offers now, in the order of the papers: a theorem whose proof is
 * listed too is left out (the proof carries its statement).
 */
fun kindItems(k: TaskKind, course: Course): List<String> {
    val shown = course.shown()
    val rs = k.routes.filter { isTheory(it) && shown.offersKey(it) }.distinct()
    val proven = rs.filter { it.startsWith("proof:") }.mapNotNull { ProofById[it.removePrefix("proof:")]?.let(::theoremOf)?.id }.toSet()
    return rs.filterNot { it.startsWith("theorem:") && it.removePrefix("theorem:") in proven }
}

/**
 * A kind the student writes rather than computes: the papers' definitions and proofs, a theorem's statement, and a
 * kind without a problem type whose parts link to a definition or a proof (a small proof). A computation that only
 * leans on a theorem (Frobenius for "pre ktoré a") is computed.
 */
fun TaskKind.writes(course: Course): Boolean = kind == "definition" || kind == "proof" || kind.endsWith("statement") ||
    (routes.none { it.startsWith("gen:") } && kindItems(this, course).any { it.startsWith("concept:") || it.startsWith("proof:") })

fun KindEstimate.writes(course: Course): Boolean = kind.writes(course)

/** The items of one kind of a problem, the most often asked in this kind first. */
fun kindItemsByAsked(p: ProblemShape, k: TaskKind, course: Course): List<String> = kindItems(k, course).sortedByDescending { k.asked[it] ?: 0 }

/**
 * Every item a problem of the test asks from memory (its kinds that are written, not computed), the most often asked
 * first: a theorem a computation leans on is not one of them.
 */
fun problemItems(p: ProblemShape, course: Course): List<String> =
    p.kinds.filter { it.writes(course) }.flatMap { k -> kindItems(k, course).map { it to (k.asked[it] ?: 0) } }
        .groupBy({ it.first }, { it.second }).entries.sortedByDescending { e -> e.value.max() }.map { it.key }

/** The item a card about [route] names: a proof's cards are its theorem's (a proof of a test's task has none). */
private fun cardTarget(route: String): String =
    if (route.startsWith("proof:")) ProofById[route.removePrefix("proof:")]?.let(::theoremOf)?.let { "theorem:${it.id}" } ?: route else route

/** The cards of one item among the [offered] ones (offeredCards, read once for a whole list), in the deck's order. */
fun itemCards(route: String, offered: List<StudyCard>): List<StudyCard> {
    val t = cardTarget(route)
    return offered.filter { it.link == t }
}

/**
 * The cards of a problem of the test, as one round: first the cards that ask an item's statement as the papers ask it
 * (its whole statement, its blanks), item by item from the most often asked, then the rest of its cards; each part
 * through [cardsInFull], so what is known comes last and nothing about spacing changes. [kind]: only that kind's items
 * (the definitions of the problem).
 */
fun problemCards(p: ProblemShape, course: Course, states: Map<String, CardState>, today: LocalDate, kind: String? = null, now: LocalDateTime = LocalDateTime.now()): List<StudyCard> {
    val items = if (kind == null) problemItems(p, course) else p.kinds.firstOrNull { it.kind == kind }?.let { kindItemsByAsked(p, it, course) }.orEmpty()
    val offered = offeredCards(course, now)
    val cards = items.flatMap { itemCards(it, offered) }.distinctBy { it.id }
    val (verbatim, rest) = cards.partition { it.kind == CardKind.Whole || it.kind == CardKind.Fill }
    return cardsInFull(verbatim, states, today) + cardsInFull(rest, states, today)
}

/** How a definition or proof went when written from memory: never, the last time wrong, mastered, or in between. */
enum class Written { Never, Wrong, Partly, Mastered }

fun written(route: String, store: Store): Written? {
    if (!route.startsWith("concept:") && !route.startsWith("proof:")) return null
    val h = store.history(route)
    return when {
        h.isEmpty() -> Written.Never
        store.mastered(route) -> Written.Mastered
        !h.last().ok -> Written.Wrong
        else -> Written.Partly
    }
}

/** How many of an item's cards were last answered "Viem", of how many it has. */
fun cardsKnown(cards: List<StudyCard>, states: Map<String, CardState>): Int = cards.count { (states[it.id]?.step ?: 0) > 0 }

/** "9–10 b" when the papers gave a problem different points, "10 b" when always the same; null without points. */
fun pointsSpan(p: ProblemShape): String? {
    val ps = p.paperPoints.takeIf { it.isNotEmpty() } ?: return null
    return if (ps.min() == ps.max()) "${ps.min()} b" else "${ps.min()}–${ps.max()} b"
}
