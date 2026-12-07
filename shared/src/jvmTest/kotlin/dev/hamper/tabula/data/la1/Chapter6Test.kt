package dev.hamper.tabula.data.la1

import dev.hamper.tabula.data.Answer
import dev.hamper.tabula.data.Exercise
import dev.hamper.tabula.data.La1Topics
import dev.hamper.tabula.data.assembleGenerated
import dev.hamper.tabula.la.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * The kapitola 6 exercises pinned to the regular exams (4. 1. 2024 až 2. 2. 2026): a classifier per problem shape, written
 * from the papers and independent of the generators, accepts every paper's matrix and every generated one, and every
 * paper's shape is drawn. The answers are recomputed here from the definition of the determinant, with no code of the
 * generators: the characteristic polynomial as det(B − tE) at many points, the eigenvalues and ν_a by trying every
 * factorisation, ν_g by rank.
 */
class Chapter6Test {
    private val R = Field.R
    private fun mat(vararg rows: List<Int>) = Mat(rows.map { r -> r.map { it.q() } })
    private fun shift(a: Mat, t: Frac) = Mat(a.rows.mapIndexed { i, r -> r.mapIndexed { j, x -> if (i == j) x - t else x } })
    private fun det(a: Mat, t: Int) = R.detByDefinition(shift(a, t.q()))

    /** The integer eigenvalues of [a] with ν_a, when det(A − tE) = (−1)^n ∏(t − λ)^ν splits so over Z; else null. */
    private fun spectrum(a: Mat): Map<Int, Int>? {
        val n = a.n
        val roots = (-20..20).filter { det(a, it).isZero }
        fun splits(m: Map<Int, Int>) = (40..40 + n).all { t ->
            det(a, t) == m.entries.fold(if (n % 2 == 0) Frac.ONE else -Frac.ONE) { acc, (l, k) -> acc * (1..k).fold(Frac.ONE) { p, _ -> p * (t - l).q() } }
        }
        fun tries(rest: List<Int>, left: Int): List<Map<Int, Int>> =
            if (rest.isEmpty()) (if (left == 0) listOf(emptyMap()) else emptyList())
            else (1..left - rest.size + 1).flatMap { k -> tries(rest.drop(1), left - k).map { it + (rest[0] to k) } }
        if (roots.isEmpty() || roots.size > n) return null
        return tries(roots, n).firstOrNull(::splits)
    }
    private fun nuG(a: Mat, l: Int) = a.n - R.rank(shift(a, l.q()).rows)
    private fun Mat.zeros() = rows.sumOf { r -> r.count { it.isZero } }
    private fun Mat.maxAbs() = rows.maxOf { r -> r.maxOf { kotlin.math.abs(it.num) } }
    private fun Mat.offZero(i: Int, row: Boolean) = (0 until n).all { j -> j == i || (if (row) this[i, j] else this[j, i]).isZero }
    private fun Mat.zeroLine() = (0 until n).any { offZero(it, true) || offZero(it, false) }
    private fun Mat.triangular() = (0 until n).all { i -> (0 until i).all { this[i, it].isZero } } || (0 until n).all { i -> (i + 1 until n).all { this[i, it].isZero } }
    private fun Mat.zeroRowOrColumn() = (0 until n).any { i -> (0 until n).all { this[i, it].isZero } || (0 until n).all { this[it, i].isZero } }

    /** Príklad 1, "vlastné čísla a bázy vlastných podpriestorov": the shape's key, or null when no paper drew it. */
    private fun eigenShape(a: Mat, given: List<Int>?, within: Boolean): String? {
        val s = spectrum(a) ?: return null
        val n = a.n
        if (given == null) {
            if (a.maxAbs() > 4 || s.keys.any { kotlin.math.abs(it) > 3 }) return null
            if (n == 2) return if (s.size == 2 && !(a[0, 1].isZero && a[1, 0].isZero)) "2x2" else null
            if (n != 3 || a.zeros() !in 2..3 || !a.zeroLine() || a.triangular()) return null
            return when {
                s.size == 3 -> "3x3 rôzne"
                s.size == 2 && s.all { (l, k) -> k == 1 || nuG(a, l) == 1 } -> "3x3 dvojnásobné, nu_g 1"
                else -> null
            }
        }
        if (a.maxAbs() > 9 || a.zeros() > 2 || a.zeroLine() || s.size != 2 || s.any { (l, k) -> nuG(a, l) != k }) return null
        if (within) return if (n == 4 && given == listOf(1, 2, 3) && s.keys.all { it in given }) "4x4 sigma v {1,2,3}" else null
        return if (n in 3..4 && s.keys.sorted() == given && given.all { it in -2..4 }) "${n}x$n sigma dané" else null
    }

    private fun vectorShape(b: Mat, x: Vec, y: Vec): Boolean {
        fun eig(v: Vec): Frac? {
            val bv = b.rows.map { r -> r.indices.fold(Frac.ZERO) { acc, k -> acc + r[k] * v[k] } }
            val k = v.indexOfFirst { !it.isZero }
            val l = bv[k] / v[k]
            return l.takeIf { v.indices.all { bv[it] == l * v[it] } }
        }
        fun ok(v: Vec) = v.all { it.isInt && it.num in -1..2 } && v.count { !it.isZero } in 2..3
        val ls = listOf(eig(x), eig(y))
        return b.n == 4 && b.maxAbs() <= 4 && b.zeros() in 4..8 && !b.zeroRowOrColumn() && ok(x) && ok(y) &&
            ls.count { it != null } == 1 && ls.filterNotNull().all { it.isInt && kotlin.math.abs(it.num) in 1..3 }
    }

    private fun numberShape(b: Mat, alpha: Int, beta: Int): Boolean =
        b.n == 4 && b.maxAbs() <= 3 && b.zeros() in 6..8 && !b.zeroRowOrColumn() && alpha != beta && alpha in -3..3 && beta in -3..3 &&
            listOf(det(b, alpha), det(b, beta)).count { it.isZero } == 1

    // ---- the papers ---------------------------------------------------------------------------------------------

    /** The matrices of príklad 1 as the papers print them (variant, date), with the spectrum when the paper gives it. */
    private val eigenPapers = listOf(
        Triple("Tarski 19. 1. 2026 M", mat(listOf(-2, 0), listOf(2, 1)), null),
        Triple("Tarski 19. 1. 2026 N", mat(listOf(3, -1), listOf(4, -2)), null),
        Triple("Frobenius 31. 1. 2024 M", mat(listOf(-1, -3), listOf(2, 4)), null),
        Triple("Frobenius 31. 1. 2024 N", mat(listOf(1, 3), listOf(0, 2)), null),
        Triple("Riemann a Hilbert 26. 1. 2026", mat(listOf(1, 0, 1), listOf(1, -2, 1), listOf(0, 0, -1)), null),
        Triple("Eukleides 2. 2. 2026", mat(listOf(2, -3, 0), listOf(0, 3, 0), listOf(4, 1, 2)), null),
        Triple("Dirichlet 2025", mat(listOf(2, 0, -4), listOf(-3, 2, -1), listOf(0, 0, -2)), null),
        Triple("Stirling 2024", mat(listOf(1, 2, 0), listOf(0, 2, 1), listOf(0, 1, 2)), null),
        Triple("Heine 2024", mat(listOf(2, 1, 0), listOf(1, 2, 0), listOf(0, 2, 3)), null),
        Triple("Dirichlet 2024", mat(listOf(2, 1, -1), listOf(0, 0, 1), listOf(0, -1, 2)), null),
        Triple("Abel 2024", mat(listOf(-3, 1, 1), listOf(-1, -1, -2), listOf(0, 0, 1)), null),
        Triple("Bolzano 15. 1. 2025", mat(listOf(1, -1, -1, 2), listOf(-2, 0, -2, 4), listOf(-1, -1, 1, 2), listOf(-3, -3, -3, 8)), listOf(2, 4)),
        Triple("Kurzweil 15. 1. 2025", mat(listOf(1, -1, -1), listOf(-2, 0, -2), listOf(-1, -1, 1)), listOf(-2, 2)),
        Triple("Jarník 14. 1. 2026", mat(listOf(1, -2, -4, 6), listOf(-2, 1, -4, 6), listOf(-2, -2, -1, 6), listOf(-2, -2, -4, 9)), listOf(1, 2, 3)),
        Triple("Kurzweil 14. 1. 2026", mat(listOf(5, -2, 1, 2), listOf(-1, 3, 0, -1), listOf(-2, 2, 2, -2), listOf(-3, 2, -1, 0)), listOf(1, 2, 3)),
    )

    private fun paperShape(name: String, a: Mat, g: List<Int>?) = eigenShape(a, g, name.contains("14. 1. 2026"))

    @Test fun every_paper_has_its_shape() {
        for ((name, a, g) in eigenPapers) assertTrue(name, paperShape(name, a, g) != null)
        val rb = mat(listOf(2, 0, 1, 0), listOf(0, 3, -1, 0), listOf(-1, 0, 1, 0), listOf(0, 1, 0, 1))
        // 26. 1. 2026 Riemann 4C: x = (1,0,−1,0) is no eigenvector, y = (0,2,0,1) is one of λ = 3
        assertTrue(vectorShape(rb, listOf(1, 0, -1, 0).map { it.q() }, listOf(0, 2, 0, 1).map { it.q() }))
        // 27. 1. 2025 Möbius 2D: z = (1,0,2,0) of λ = 1, x = (1,1,−1,0) no eigenvector
        val mg = mat(listOf(1, 1, 0, 2), listOf(-4, 0, 2, 0), listOf(0, -2, 1, -1), listOf(2, 1, -1, 2))
        assertTrue(vectorShape(mg, listOf(1, 0, 2, 0).map { it.q() }, listOf(1, 1, -1, 0).map { it.q() }))
        // 26. 1. 2026 Hilbert 4D (the Riemann matrix): α = 2 no, β = 3 yes; 2. 2. 2026 Bolzano 4D: α = −1 yes, β = 0 no
        assertTrue(numberShape(rb, 2, 3))
        assertTrue(numberShape(mat(listOf(-3, 0, 1, 1), listOf(0, 1, -2, 0), listOf(-1, 0, 1, -1), listOf(0, 1, 0, -2)), -1, 0))
    }

    // ---- reading a generated task --------------------------------------------------------------------------------

    private fun matrixOf(prompt: String): Mat {
        val body = Regex("""\\begin\{pmatrix\}(.*?)\\end\{pmatrix\}""").find(prompt)!!.groupValues[1]
        return mat(*body.split("\\\\").map { r -> r.split("&").map { it.trim().toInt() } }.toTypedArray())
    }
    private fun vectorOf(prompt: String, name: String): Vec =
        Regex("""\\mathbf\{$name\} = \(([^)]*)\)""").find(prompt)!!.groupValues[1].split(",").map { it.trim().toInt().q() }
    private fun givenOf(prompt: String): Pair<List<Int>, Boolean>? =
        Regex("""\\sigma\(\\mathbf\{B\}\)(=|\\subseteq)\\\{([^\\]*)\\\}""").find(prompt)?.let { m ->
            m.groupValues[2].split(",").map { it.trim().toInt() } to (m.groupValues[1] != "=")
        }
    private fun parts(ex: Exercise) = ex.parts.map { it(emptyList()) }

    private fun eigenShapeOf(prompt: String): String? {
        val g = givenOf(prompt)
        return eigenShape(matrixOf(prompt), g?.first, g?.second == true)
    }

    // ---- la1-k6-vlastne ----------------------------------------------------------------------------------------

    @Test fun eigen_exercises_draw_only_the_papers_shapes_and_all_of_them() {
        val drawn = HashSet<String>()
        for (seed in 0 until 1500) {
            val ex = k6VlastneExercise(Random(seed))
            val shape = eigenShapeOf(ex.prompt)
            assertTrue("seed $seed: ${ex.prompt}", shape != null)
            drawn += shape!!
        }
        val papers = eigenPapers.map { (name, a, g) -> paperShape(name, a, g)!! }.toSet()
        assertEquals(papers, drawn)
    }

    @Test fun eigen_answers_are_exact() {
        for (seed in 0 until 600) {
            val ex = k6VlastneExercise(Random(seed))
            val a = matrixOf(ex.prompt); val n = a.n
            val s = spectrum(a)!!
            val lams = s.keys.sorted()
            val ps = parts(ex)
            val msg = "seed $seed: ${ex.prompt}"
            val given = givenOf(ex.prompt)
            for (p in ps) when (val ans = p.answer) {
                is Answer.Numbers -> when {
                    p.q.startsWith("\$p_") -> for (t in -3..3 + n) {
                        // the coefficients at λ^n … 1 against det(B − tE)
                        val v = ans.expected.foldIndexed(Frac.ZERO) { i, acc, c -> acc + c * (1..n - i).fold(Frac.ONE) { x, _ -> x * t.q() } }
                        assertEquals(msg, det(a, t), v)
                    }
                    p.q.startsWith("Vlastné čísla") -> {
                        assertEquals(msg, lams.flatMap { l -> List(s[l]!!) { l.q() } }, ans.expected)
                        assertTrue(msg, ans.ok!!(ans.expected.reversed()))
                        assertFalse(msg, ans.ok(ans.expected.map { -it }.takeIf { it.toSet() != ans.expected.toSet() } ?: listOf(99.q())))
                    }
                    p.q.startsWith("Geometrické") -> assertEquals(msg, lams.map { nuG(a, it).q() }, ans.expected)
                    p.q.startsWith("Algebraické") -> assertEquals(msg, lams.map { s[it]!!.q() }, ans.expected)
                    else -> error("unknown part ${p.q}")
                }
                is Answer.Pick -> {
                    val g = given!!.first
                    val right = g.indices.filter { g[it] in s }.toSet()
                    for (mask in 1 until (1 shl g.size)) {
                        val pick = g.indices.filter { mask shr it and 1 == 1 }.toSet()
                        assertEquals(msg, pick == right, ans.ok(pick))
                    }
                }
                is Answer.Vectors -> checkBasesJudge(msg, a, lams, ans)
                else -> error("unexpected answer ${p.answer}")
            }
            ex.solution(emptyList())
        }
    }

    private fun checkBasesJudge(msg: String, a: Mat, lams: List<Int>, v: Answer.Vectors) {
        val ex = v.example.map { it[0] }
        fun judge(vs: List<Vec>) = v.check(vs.map { listOf(it) }).ok
        fun bv(x: Vec) = a.rows.map { r -> r.indices.fold(Frac.ZERO) { acc, k -> acc + r[k] * x[k] } }
        // the model: eigenvectors, as many for each λ as n − h(B − λE), LN
        for (l in lams) {
            val mine = ex.filter { x -> x.any { !it.isZero } && bv(x) == x.map { it * l.q() } }
            assertEquals(msg, nuG(a, l), mine.size)
            assertEquals(msg, mine.size, R.rank(mine))
        }
        assertEquals(msg, lams.sumOf { nuG(a, it) }, ex.size)
        assertTrue(msg, judge(ex))
        assertTrue(msg, judge(ex.reversed()))
        assertTrue(msg, judge(ex.map { x -> x.map { it * (-2).q() } }))
        assertFalse(msg, judge(ex.drop(1)))
        assertFalse(msg, judge(ex + listOf(ex[0])))
        assertFalse(msg, judge(ex + listOf(ex[0].map { Frac.ZERO })))
        // a sum of eigenvectors of two different eigenvalues is no eigenvector
        assertFalse(msg, judge(ex.drop(1) + listOf(ex.first().zip(ex.last()) { p, q -> p + q })))
        // another basis of an eigen-subspace of dimension 2 is fine
        val l2 = lams.firstOrNull { nuG(a, it) >= 2 }
        if (l2 != null) {
            val (u, w) = ex.filter { x -> bv(x) == x.map { it * l2.q() } }
            assertTrue(msg, judge(ex.filter { it != u } + listOf(u.zip(w) { p, q -> p + q })))
            assertFalse(msg, judge(ex.filter { it != u } + listOf(w.map { it * 3.q() })))
        }
    }

    @Test fun the_generated_exam_draws_problem_4_from_the_papers_shapes() {
        val drawn = HashSet<String>()
        for (seed in 1..200) {
            val paper = assembleGenerated("la1gen-", seed, La1Topics, "la1-skuska")
            val p = paper.problems.single { it.n == 4 }
            val text = p.units.first().text
            val shape = eigenShapeOf(text)
            assertTrue("seed $seed: $text", shape != null)
            val fixes = p.units.flatMap { it.checklist }.mapNotNull { it.fix }.toSet()
            if ("la1-k6-mocnina" in fixes) {
                // 19. 1. 2026 (Tarski): A) 5, B) 3, C) 2, D) 2
                assertEquals(setOf("la1-k6-mocnina"), fixes)
                assertEquals(listOf(5, 3, 2, 2), p.units.map { it.pts })
                drawn += "2x2 dvojica"
            } else {
                assertEquals("seed $seed", setOf("la1-k6-vlastne", "la1-k6-diag"), fixes)
                assertEquals(11, p.pts)
                drawn += shape!!
            }
            for (u in p.units) assertEquals(u.checklist.sumOf { it.pts }, u.pts)
            p.solution?.let { assertEquals("seed $seed", emptyList<String>(), it.problems()) }
        }
        assertEquals(setOf("2x2 dvojica", "3x3 rôzne", "3x3 dvojnásobné, nu_g 1", "4x4 sigma v {1,2,3}", "3x3 sigma dané", "4x4 sigma dané"), drawn)
    }

    // ---- la1-k6-vektor, la1-k6-cislo ---------------------------------------------------------------------------

    @Test fun eigenvector_exercises_are_the_papers_shape_and_exact() {
        val firstIs = HashSet<Boolean>()
        for (seed in 0 until 1500) {
            val ex = k6VektorExercise(Random(seed))
            val b = matrixOf(ex.prompt.substringAfter("\\mathbf{B}=")); val x = vectorOf(ex.prompt, "x"); val y = vectorOf(ex.prompt, "y")
            val msg = "seed $seed: ${ex.prompt}"
            assertTrue(msg, vectorShape(b, x, y))
            fun bv(v: Vec) = b.rows.map { r -> r.indices.fold(Frac.ZERO) { acc, k -> acc + r[k] * v[k] } }
            fun lam(v: Vec): Frac? { val k = v.indexOfFirst { !it.isZero }; val l = bv(v)[k] / v[k]; return l.takeIf { bv(v) == v.map { it * l } } }
            val ps = parts(ex)
            assertEquals(msg, bv(x), (ps[0].answer as Answer.Numbers).expected)
            assertEquals(msg, bv(y), (ps[1].answer as Answer.Numbers).expected)
            val xIs = lam(x) != null
            firstIs += xIs
            assertEquals(msg, if (xIs) 0 else 1, (ps[2].answer as Answer.Choice).correct)
            assertEquals(msg, listOf(lam(if (xIs) x else y)!!), (ps[3].answer as Answer.Numbers).expected)
            ex.solution(emptyList())
        }
        assertEquals(setOf(true, false), firstIs)
    }

    @Test fun eigenvalue_exercises_are_the_papers_shape_and_exact() {
        val seen = HashSet<String>()
        for (seed in 0 until 1500) {
            val ex = k6CisloExercise(Random(seed))
            val b = matrixOf(ex.prompt)
            val alpha = Regex("""\\alpha=(-?\d+)""").find(ex.prompt)!!.groupValues[1].toInt()
            val beta = Regex("""\\beta=(-?\d+)""").find(ex.prompt)!!.groupValues[1].toInt()
            val msg = "seed $seed: ${ex.prompt}"
            assertTrue(msg, numberShape(b, alpha, beta))
            val ps = parts(ex)
            assertEquals(msg, listOf(det(b, alpha)), (ps[0].answer as Answer.Numbers).expected)
            assertEquals(msg, listOf(det(b, beta)), (ps[1].answer as Answer.Numbers).expected)
            val alphaIs = det(b, alpha).isZero
            assertEquals(msg, if (alphaIs) 0 else 1, (ps[2].answer as Answer.Choice).correct)
            seen += if (alphaIs) "alpha" else "beta"
            if (alpha == 0 || beta == 0) seen += "nula"
            ex.solution(emptyList())
        }
        assertEquals(setOf("alpha", "beta", "nula"), seen)
    }

    // ---- la1-k5-rozvoj -----------------------------------------------------------------------------------------

    @Test fun expansion_answers_are_the_definition() {
        for (seed in 0 until 800) {
            val ex = k5RozvojExercise(Random(seed))
            val a = matrixOf(ex.prompt)
            val msg = "seed $seed: ${ex.prompt}"
            val ps = parts(ex)
            val minors = ps[0].answer as Answer.Numbers
            for ((label, value) in minors.labels.zip(minors.expected)) {
                val (i, k) = Regex("""\\mathbf\{A\}\((\d),(\d)\)""").find(label)!!.destructured
                val minor = Mat(a.rows.filterIndexed { r, _ -> r != i.toInt() - 1 }.map { r -> r.filterIndexed { c, _ -> c != k.toInt() - 1 } })
                assertEquals(msg, R.detByDefinition(minor), value)
            }
            assertEquals(msg, listOf(R.detByDefinition(a)), (ps[1].answer as Answer.Numbers).expected)
            ex.solution(emptyList())
        }
    }
}
