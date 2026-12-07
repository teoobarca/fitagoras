package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.*

/*
 * BI-LA1, kapitola 6 skrípt "Vlastní čísla a vlastní vektory" (slajdy 6, kód rozvrhu S6), tak ďaleko, ako prednášky
 * došli k 4. 12. 2026 (data/Courses.kt, LecturesCheckedAt): vlastné číslo a vektor, spektrum, vlastný podpriestor,
 * charakteristický polynóm, obe násobnosti, základná veta algebry a existencia vlastného čísla (Definice 6.3 až Věta 6.22).
 * Podobnosť a diagonalizovateľnosť (od Definice 6.25) prídu až na poslednej prednáške; ich časti skúšky čakajú
 * (PendingParts). Bez lekcií: teória a generátory v Chapter6*.kt. Every id starts with "la1-k6-". Rules: docs/CONTENT.md.
 */

val La1Chapter6 = Topic(
    id = "la1-k6",
    lessons = emptyList(),
    concepts = K6Concepts,
    theorems = K6Theorems,
    proofs = K6Proofs + K6FactProofs,
    generators = K6Generators + K6FactGenerators,
    templates = K6Templates + K6FactTemplates,
    generatedProblem = ::k6GeneratedProblem,
)
