package dev.hamper.tabula.data

import dev.hamper.tabula.state.Store
import dev.hamper.tabula.compat.time.LocalDate
import dev.hamper.tabula.compat.time.DateTimeFormatter
import dev.hamper.tabula.compat.time.ChronoUnit
import dev.hamper.tabula.compat.time.*

fun daysTo(test: LocalDate, today: LocalDate = LocalDate.now()) = ChronoUnit.DAYS.between(today, test).toInt().coerceAtLeast(0)

/** Days to [test], negative when it is over (daysTo stops at 0). */
fun daysUntil(test: LocalDate, today: LocalDate = LocalDate.now()) = ChronoUnit.DAYS.between(today, test).toInt()
fun dayWord(n: Int) = when (n) { 1 -> "deň"; in 2..4 -> "dni"; else -> "dní" }
private val Weekdays = listOf("pondelok", "utorok", "streda", "štvrtok", "piatok", "sobota", "nedeľa")
private val WeekShort = listOf("Po", "Ut", "St", "Št", "Pi", "So", "Ne")
fun weekday(d: LocalDate) = Weekdays[d.dayOfWeek.value - 1]
fun weekday2(d: dev.hamper.tabula.compat.time.DayOfWeek) = Weekdays[d.value - 1]
val DayFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("d. M.")

/** Where a paper problem is checked in the path: after lesson [after], problem [n] of [paper]. */
data class Checkpoint(val after: String, val paper: String, val n: Int, val title: String, val pts: Int)
val La1Checkpoints = listOf(
    Checkpoint("ln", "slon-2024", 1, "Príklad 1 z testu", 7),
    Checkpoint("obal", "slon-2024", 3, "Príklad 3 z testu", 11),
    Checkpoint("hladanie", "sova-2025", 2, "Príklad 2 z testu", 12),
)
