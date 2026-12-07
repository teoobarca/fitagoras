package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*

/*
 * BI-LA1, kapitola 5 skrípt "Determinant matice" (slajdy 5, kód rozvrhu S5): permutácie a znamienko, definícia
 * determinantu, determinant a GEM, regularita, súčin, inverzia a transpozícia, tak ďaleko, ako prednášky došli k 27. 11.
 * 2026 (data/Courses.kt, LecturesCheckedAt). Lessons, theory and generators in Chapter5*.kt, the maths in la/Det.kt.
 * Every id starts with "la1-k5-". Rules: docs/CONTENT.md.
 */

val La1Chapter5 = Topic(
    id = "la1-k5",
    lessons = K5Lessons,
    concepts = K5Concepts,
    theorems = K5Theorems,
    proofs = K5Proofs + K5ExamProofs,
    generators = K5Generators,
    templates = K5Templates,
    generatedProblem = ::k5GeneratedProblem,
)
