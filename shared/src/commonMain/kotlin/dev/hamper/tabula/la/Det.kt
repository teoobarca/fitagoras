package dev.hamper.tabula.la

/*
 * Kapitola 5 skrípt LA1 (chap-06.woo, determinant). Permutations of {1, …, n} in the course's short notation
 * π = (π(1), …, π(n)) (Definice 5.1 and the text after it): their inversions and sign (Definice 5.6), composition
 * (π∘σ)(k) = π(σ(k)) and the inverse. The determinant two ways: from the definition (Definice 5.12, a sum over S_n; the
 * oracle) and by Postup 5.29: GEM to an upper triangular matrix, noting what each row operation does to the determinant
 * ((G1) changes its sign, (G2) multiplies it by the number, (G3) keeps it; Věta 5.19, Důsledek 5.21).
 */

/** A permutation of {1, …, n} in the course's notation: the values π(1), …, π(n). */
typealias Perm = List<Int>

fun Perm.isPermutation(): Boolean = sorted() == (1..size).toList()

/** The inversions in π: pairs (π(i), π(j)) with i < j and π(i) > π(j), in the order the course lists them. */
fun Perm.inversions(): List<Pair<Int, Int>> {
    val out = ArrayList<Pair<Int, Int>>()
    for (i in indices) for (j in i + 1 until size) if (this[i] > this[j]) out += this[i] to this[j]
    return out
}

/** sgn π = (-1)^{I_π}. */
fun Perm.sgn(): Int = if (inversions().size % 2 == 0) 1 else -1

/** π∘σ: first σ, then π, as composing maps; (π∘σ)(k) = π(σ(k)). */
infix fun Perm.after(sigma: Perm): Perm { require(size == sigma.size); return sigma.map { this[it - 1] } }

/** The inverse map: π⁻¹(π(k)) = k. */
fun Perm.inverse(): Perm { val r = IntArray(size); forEachIndexed { i, v -> r[v - 1] = i + 1 }; return r.toList() }

/** The transposition τ_ij of S_n (Definice 5.5), i ≠ j, numbered from 1. */
fun transposition(n: Int, i: Int, j: Int): Perm { require(i != j); return (1..n).map { k -> when (k) { i -> j; j -> i; else -> k } } }

/** "(3,1,5,2,4)" as the course writes it. */
fun Perm.tex(): String = "(" + joinToString(",") + ")"

/** All permutations of {1, …, n} in lexicographic order (the identity first). */
fun permutations(n: Int): List<Perm> {
    if (n == 0) return listOf(emptyList())
    return permutations(n - 1).flatMap { p -> (0..p.size).map { at -> p.take(at) + n + p.drop(at) } }.sortedWith { a, b ->
        a.indices.firstOrNull { a[it] != b[it] }?.let { a[it].compareTo(b[it]) } ?: 0
    }
}

fun factorial(n: Int): Long = (1..n).fold(1L) { acc, k -> acc * k }

/** The summand of π in Definice 5.12 without its sign: a_{1,π(1)} ⋯ a_{n,π(n)}. */
fun Field.summand(m: Mat, pi: Perm): Frac = pi.indices.fold(Frac.ONE) { acc, i -> mul(acc, m[i, pi[i] - 1]) }

/** det A straight from Definice 5.12: the sum over S_n of sgn π · a_{1,π(1)} ⋯ a_{n,π(n)}. */
fun Field.detByDefinition(m: Mat): Frac {
    require(m.m == m.n) { "determinant má len štvorcová matica" }
    return permutations(m.n).fold(Frac.ZERO) { acc, pi -> val s = summand(m, pi); add(acc, if (pi.sgn() == 1) s else neg(s)) }
}

/**
 * One ∼ of Postup 5.29: the operations of one kind, the matrix after them and [factor] c with det(before) = c·det(after):
 * (G1) a swap gives -1, (G2) a row times k gives 1/k, (G3) a multiple of another row added gives 1.
 */
data class DetStep(val ops: List<RowOp>, val after: Mat, val factor: Frac)

/** Postup 5.29 on [start]: GEM to the upper triangular [end] and the factor that relates the two determinants. */
class DetWalk(val f: Field, val start: Mat, val steps: List<DetStep>) {
    val end: Mat get() = steps.lastOrNull()?.after ?: start
    /** det start = factor · det end. */
    val factor: Frac get() = steps.fold(Frac.ONE) { acc, s -> f.mul(acc, s.factor) }
    val diagonal: List<Frac> get() = end.rows.indices.map { end[it, it] }
    /** det end: the product of the diagonal (Věta 5.17, bod 2). */
    val diagonalProduct: Frac get() = diagonal.fold(Frac.ONE) { acc, x -> f.mul(acc, x) }
    val det: Frac get() = f.mul(factor, diagonalProduct)
    val swaps: Int get() = steps.sumOf { s -> s.ops.count { it is Swap } }
    val scales: List<Scale> get() = steps.flatMap { s -> s.ops.filterIsInstance<Scale>() }
    /** The same steps as a GEM walk for the shared component. */
    fun walk(): GemWalk = f.walk(start, *steps.map { it.ops }.toTypedArray())
}

/**
 * Postup 5.29: to an upper triangular matrix column by column. The first nonzero element of a column comes to the
 * diagonal by a swap (G1), over R preferably a ±1 (no fractions, as Příklad 5.31 swaps a 1 to the top). Below it, over
 * Z_p, (G3) subtracts the right multiple; over R a row whose element is not an integer multiple of it is first
 * multiplied (G2) so that it is (Příklad 5.31 multiplies ř3 by 3), then (G3). A column without a nonzero element on or
 * under the diagonal is skipped: its diagonal element stays 0.
 */
fun Field.detWalk(start: Mat): DetWalk {
    require(start.m == start.n) { "determinant má len štvorcová matica" }
    val n = start.n
    var cur = Mat(start.rows.map { r -> r.map { norm(it) } })
    val steps = ArrayList<DetStep>()
    fun step(ops: List<RowOp>, factor: Frac) {
        if (ops.isEmpty()) return
        for (o in ops) cur = applyOp(cur, o)
        steps += DetStep(ops, cur, factor)
    }
    val unit = { x: Frac -> x == Frac.ONE || x == -Frac.ONE || (this is Field.Zp && !x.isZero) }
    for (j in 0 until n - 1) {
        val nonzero = (j until n).filter { !cur[it, j].isZero }
        if (nonzero.isEmpty()) continue
        val pivot = when {
            unit(cur[j, j]) -> j
            this is Field.R && nonzero.any { unit(cur[it, j]) } -> nonzero.first { unit(cur[it, j]) }
            !cur[j, j].isZero -> j
            else -> nonzero.first()
        }
        if (pivot != j) step(listOf(Swap(j, pivot)), -Frac.ONE)
        val p = cur[j, j]
        val below = (j + 1 until n).filter { !cur[it, j].isZero }
        if (this is Field.R) {
            val scale = below.mapNotNull { r ->
                val x = cur[r, j]
                if ((x / p).isInt || !p.isInt || !x.isInt) null
                else Scale(r, Frac.of(kotlin.math.abs(p.num) / gcd(kotlin.math.abs(p.num), kotlin.math.abs(x.num))))
            }
            step(scale, scale.fold(Frac.ONE) { acc, s -> mul(acc, inv(s.k)) })
        }
        step(below.map { r -> Combine(r, Frac.ONE, j, neg(div(cur[r, j], p))) }, Frac.ONE)
    }
    return DetWalk(this, Mat(start.rows.map { r -> r.map { norm(it) } }), steps)
}

/**
 * Postup 5.29 with given operations, one kind per ∼ (a lecturer's own steps): `Field.R.detWalkOf(a, listOf(rowTimes(1,
 * half)), listOf(rowSub(2, 2, 1)), listOf(rowSwap(2, 3)))`. Rows from 1; (G3) only as a multiple of another row added.
 */
fun Field.detWalkOf(start: Mat, vararg moves: List<RowOp>): DetWalk {
    var cur = Mat(start.rows.map { r -> r.map { norm(it) } })
    val steps = ArrayList<DetStep>()
    for (ops in moves) {
        require(ops.isNotEmpty() && ops.all { it.kind == ops[0].kind }) { "one kind of operation per ∼: ${ops.map { it.kind }}" }
        val factor = ops.fold(Frac.ONE) { acc, o ->
            mul(acc, when (o) { is Swap -> -Frac.ONE; is Scale -> inv(o.k); is Combine -> { require(o.a == Frac.ONE); Frac.ONE }; else -> error("no factor for $o") })
        }
        for (o in ops) cur = applyOp(cur, o)
        steps += DetStep(ops, cur, norm(factor))
    }
    return DetWalk(this, Mat(start.rows.map { r -> r.map { norm(it) } }), steps)
}

/** Upper triangular: a_ij = 0 whenever i > j (Věta 5.17, bod 2). */
fun Mat.isUpperTriangular(): Boolean = rows.indices.all { i -> (0 until i).all { j -> rows[i][j].isZero } }
