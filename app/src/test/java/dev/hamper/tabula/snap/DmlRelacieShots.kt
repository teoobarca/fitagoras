package dev.hamper.tabula.snap

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.data.Answer
import dev.hamper.tabula.data.CardDeck
import dev.hamper.tabula.data.Exercise
import dev.hamper.tabula.data.dml.*
import dev.hamper.tabula.screens.CardView
import dev.hamper.tabula.screens.ExerciseView
import dev.hamper.tabula.screens.Frame
import dev.hamper.tabula.screens.SolutionView
import org.junit.Test
import kotlin.random.Random

/*
 * Relácie (REL1 to REL3): the four problem types, the question and the whole solution, and a few of the chapter's
 * cards, front and back. `./gradlew :app:snap -Psnap.test='DmlRelacie*' -Psnap.out=<dir>`.
 */
class DmlRelacieShots : Shots() {
    private val frame = Frame(0, 0, {}, {})

    /** The right answer of every part, the first right set of a Pick. */
    private fun answersOf(ex: Exercise): List<Any> {
        val out = ArrayList<Any>()
        for (b in ex.parts) when (val a = b(out).answer) {
            is Answer.Choice -> out.add(a.correct)
            is Answer.Numbers -> out.add(a.expected)
            is Answer.Pick -> out.add((0 until (1 shl a.options.size)).map { m -> a.options.indices.filter { m shr it and 1 == 1 }.toSet() }.first { it.size in a.count && a.ok(it) })
            else -> error("unexpected answer")
        }
        return out
    }
    private fun question(name: String, ex: Exercise) =
        shoot(name, Snap.looks(theme = "light,dark", width = "pixel,360")) { ExerciseView(ex, false, frame, firstTime = true) { _, _ -> } }
    private fun solution(name: String, ex: Exercise) {
        val sol = ex.solution(answersOf(ex))
        val looks = listOf(Look(false, Narrow.first, 2600, 1f), Look(true, Narrow.first, 2600, 1f))
        shoot(name, looks) { Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) { SolutionView(sol) } }
    }

    // the rozstřel of 29. 1. 2026 #3 (partial orders) and the textbook's Cvičení 7.22 c)
    private val closures get() = closuresExercise(ClosuresTask(4, setOf(0 to 1, 1 to 3, 2 to 1), true, listOf(8, 0, 9, 7)))
    private val properties get() = propertiesExercise(Random(3))
    private val equivalence get() = equivalenceExercise((0 until 200).map { equivalenceTask(Random(it)) }.first { it.equiv && it.n == 5 })
    private val notEquivalence get() = equivalenceExercise((0 until 200).map { equivalenceTask(Random(it)) }.first { !it.equiv && it.fails.size == 2 })
    private val order get() = orderExercise(OrderTask(5, setOf(0 to 3, 1 to 3, 2 to 3, 3 to 4)))

    @Test fun uzavery() { question("uzavery-1-otazka", closures); solution("uzavery-2-riesenie", closures) }
    @Test fun vlastnosti() { question("vlastnosti-1-otazka", properties); solution("vlastnosti-2-riesenie", properties) }
    @Test fun ekvivalencia() { question("ekvivalencia-1-otazka", equivalence); solution("ekvivalencia-2-riesenie", equivalence); solution("ekvivalencia-3-riesenie-nie", notEquivalence) }
    @Test fun usporiadanie() { question("usporiadanie-1-otazka", order); solution("usporiadanie-2-riesenie", order) }
}

/**
 * A few of the chapter's cards, front and back, light and dark: two cards a class, since Robolectric's captures came out
 * empty after about eight in one process (the snap task forks a JVM per class).
 */
abstract class DmlRelacieKarty(private val ids: List<String>) : Shots() {
    @Test fun karty() {
        val looks = listOf(Look(false, Narrow.first, 1100, 1f), Look(true, Narrow.first, 1100, 1f))
        for (id in ids) {
            val card = CardDeck.all.first { it.id == id }
            // a whole-statement card's front is only its title (the dark one reads as an empty screen to shoot)
            // in a column, as Kartičky shows it: the card, and once turned the exact statement under it
            if (!id.endsWith("-znenie")) shoot("karta-$id-predok", looks) { Column(Modifier.padding(16.dp)) { CardView(card, false, {}) } }
            shoot("karta-$id-rub", looks) { Column(Modifier.padding(16.dp)) { CardView(card, true, {}) } }
        }
    }
}
class DmlRelacieKarty1 : DmlRelacieKarty(listOf("dml-7-ekv-rozklad-dopln", "dml-7-usporadani-znenie"))
class DmlRelacieKarty2 : DmlRelacieKarty(listOf("dml-7-pokryti-priklad", "dml-7-hasse-cesta"))
class DmlRelacieKarty3 : DmlRelacieKarty(listOf("dml-7-minimalny-najmensi", "dml-7-otazka-7-11"))
