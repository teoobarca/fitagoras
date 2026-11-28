package dev.hamper.tabula.data

import java.math.BigInteger

/**
 * The numbers of a card, recomputed (CardsTest): `left=right`, both sides expressions with + - * / ^ and parentheses
 * over exact fractions, or true / false / none / many, a set {a,b,…}, a vector [1,2,3] (a column) or a matrix
 * [[1,2],[3,4]] (its rows). Integers: gcd, lcm, mod (always in 0..m-1), inv(a,m) (none when there is none), phi(n),
 * pow(b,e,m), divides(a,b), cong(a,b,m), solve(a,b,m) (all x in Z_m with a·x ≡ b), crt(a1,m1,a2,m2) (all x in Z_lcm with
 * both congruences). Matrices over Q, or over Z_p with a last argument p (entries then in 0..p-1): mul(A,B), add(A,B),
 * sub(A,B), smul(a,A), tr(A), entry(A,i,j), col(A,j), row(A,i), eye(n), zero(m,n), h(A) (the rank), minv(A) (none when A is
 * not invertible), equiv(A,B) (one is made from the other by GEM), hst(A) (in HST), main(A) (the main columns of a
 * matrix in HST, from 1), nsol(Ab) (how many solutions the system with the augmented matrix Ab has: 0, 1 or many over
 * Q, the exact count over Z_p). Vectors as the rows of V: ln(V) (an LN tuple), dim(V) (of their span), inspan(v,V),
 * coords(v,V) (the coordinates of v in the basis V).
 */
object Check {
    fun holds(s: String): Boolean {
        val (l, r) = s.split('=', limit = 2).also { require(it.size == 2) { "no '=' in '$s'" } }.let { it[0].trim() to it[1].trim() }
        return value(l) == value(r)
    }

    fun value(s: String): Any = Parser(s).run { expr().also { require(done()) { "cannot read '$s' at ${i}" } } }

    /** An exact fraction, always in lowest terms with a positive denominator. */
    data class Q private constructor(val n: BigInteger, val d: BigInteger) {
        operator fun plus(o: Q) = of(n * o.d + o.n * d, d * o.d)
        operator fun minus(o: Q) = of(n * o.d - o.n * d, d * o.d)
        operator fun times(o: Q) = of(n * o.n, d * o.d)
        operator fun div(o: Q) = of(n * o.d, d * o.n)
        operator fun unaryMinus() = of(-n, d)
        val zero get() = n.signum() == 0
        val int: BigInteger get() { require(d == BigInteger.ONE) { "$this is not an integer" }; return n }
        override fun toString() = if (d == BigInteger.ONE) "$n" else "$n/$d"
        companion object {
            fun of(n: BigInteger, d: BigInteger = BigInteger.ONE): Q {
                require(d.signum() != 0) { "division by zero" }
                val g = n.gcd(d).let { if (d.signum() < 0) -it else it }
                return Q(n / g, d / g)
            }
            fun of(n: Int) = of(BigInteger.valueOf(n.toLong()))
        }
    }

    /** A matrix by its rows; a vector is a matrix with one column. */
    data class Mat(val rows: List<List<Q>>) {
        val m get() = rows.size
        val n get() = rows.firstOrNull()?.size ?: 0
        init { require(rows.isNotEmpty() && rows.all { it.size == n && it.isNotEmpty() }) { "rows of different lengths" } }
        override fun toString() = rows.joinToString(",", "[", "]") { it.joinToString(",", "[", "]") }
        /** The entries of a vector, a column or a row. */
        val vector: List<Q> get() = when { n == 1 -> rows.map { it[0] }; m == 1 -> rows[0]; else -> error("$this is not a vector") }
    }

    /** Arithmetic in Q, or in Z_p when [p] is given. */
    private class Field(val p: BigInteger?) {
        fun norm(a: Q): Q = if (p == null) a else Q.of(a.n.mod(p) * a.d.modInverse(p) % p)
        fun add(a: Q, b: Q) = norm(a + b)
        fun sub(a: Q, b: Q) = norm(a - b)
        fun mul(a: Q, b: Q) = norm(a * b)
        fun div(a: Q, b: Q): Q { val bb = norm(b); require(!bb.zero) { "division by zero" }; return if (p == null) a / bb else norm(a * Q.of(bb.n.modInverse(p))) }
        fun mat(a: Mat) = Mat(a.rows.map { r -> r.map(::norm) })

        /** The reduced row echelon form and its main columns (from 0). */
        fun rref(a0: Mat): Pair<Mat, List<Int>> {
            val a = mat(a0).rows.map { it.toMutableList() }.toMutableList()
            val main = ArrayList<Int>()
            var r = 0
            for (c in 0 until a0.n) {
                val k = (r until a.size).firstOrNull { !a[it][c].zero } ?: continue
                a[r] = a[k].also { a[k] = a[r] }
                val lead = a[r][c]
                a[r] = a[r].map { div(it, lead) }.toMutableList()
                for (i in a.indices) if (i != r && !a[i][c].zero) { val f = a[i][c]; a[i] = a[i].indices.map { j -> sub(a[i][j], mul(f, a[r][j])) }.toMutableList() }
                main += c
                if (++r == a.size) break
            }
            return Mat(a) to main
        }
        fun rank(a: Mat) = rref(a).second.size
        fun times(a: Mat, b: Mat): Mat {
            require(a.n == b.m) { "cannot multiply ${a.m}×${a.n} by ${b.m}×${b.n}" }
            return Mat((0 until a.m).map { i -> (0 until b.n).map { j -> (0 until a.n).fold(Q.of(0)) { s, k -> add(s, mul(a.rows[i][k], b.rows[k][j])) } } })
        }
        fun plus(a: Mat, b: Mat, sign: Int): Mat {
            require(a.m == b.m && a.n == b.n) { "cannot add ${a.m}×${a.n} and ${b.m}×${b.n}" }
            return Mat(a.rows.indices.map { i -> a.rows[i].indices.map { j -> if (sign > 0) add(a.rows[i][j], b.rows[i][j]) else sub(a.rows[i][j], b.rows[i][j]) } })
        }
    }

    private fun eye(n: Int) = Mat((0 until n).map { i -> (0 until n).map { j -> Q.of(if (i == j) 1 else 0) } })

    /** Is [a] in HST (Definice 1.47): zero rows only at the bottom, each first nonzero entry right of the one above. */
    private fun hst(a: Mat): Boolean {
        val firsts = a.rows.map { r -> r.indexOfFirst { !it.zero } }
        val k = firsts.indexOfFirst { it < 0 }.let { if (it < 0) firsts.size else it }
        return firsts.drop(k).all { it < 0 } && firsts.take(k).zipWithNext().all { (x, y) -> x < y }
    }

    private class Parser(val s: String) {
        var i = 0
        fun done(): Boolean { skip(); return i == s.length }
        fun skip() { while (i < s.length && s[i] == ' ') i++ }
        fun peek(): Char? { skip(); return s.getOrNull(i) }
        fun expect(c: Char) { require(peek() == c) { "'$c' expected at $i in '$s'" }; i++ }
        fun expr(): Any {
            var v = term()
            while (peek() == '+' || peek() == '-') { val op = s[i++]; val r = term() as Q; v = if (op == '+') (v as Q) + r else (v as Q) - r }
            return v
        }
        fun term(): Any {
            var v = power()
            while (peek() == '*' || peek() == '/') { val op = s[i++]; val r = power() as Q; v = if (op == '*') (v as Q) * r else (v as Q) / r }
            return v
        }
        fun power(): Any {
            val b = unary()
            if (peek() == '^') { i++; val e = (power() as Q).int.toInt(); return if (e >= 0) Q.of((b as Q).n.pow(e), b.d.pow(e)) else Q.of(BigInteger.ONE) / Q.of((b as Q).n.pow(-e), b.d.pow(-e)) }
            return b
        }
        fun unary(): Any = if (peek() == '-') { i++; -(unary() as Q) } else atom()
        fun list(close: Char): List<Any> {
            val out = ArrayList<Any>()
            while (peek() != close) { out += expr(); if (peek() == ',') i++ }
            i++
            return out
        }
        fun atom(): Any {
            when (peek()) {
                '(' -> { i++; val v = expr(); expect(')'); return v }
                '{' -> { i++; return list('}').toSet() }
                '[' -> {
                    i++
                    val items = list(']')
                    return if (items.all { it is Q }) Mat(items.map { listOf(it as Q) })
                    else Mat(items.map { r -> (r as? Mat)?.vector ?: error("a row of a matrix must be a list of numbers") })
                }
            }
            val start = i
            if (s[i].isDigit()) { while (i < s.length && s[i].isDigit()) i++; return Q.of(BigInteger(s.substring(start, i))) }
            while (i < s.length && s[i].isLetter()) i++
            val name = s.substring(start, i)
            require(name.isNotEmpty()) { "unexpected '${s[i]}' at $i in '$s'" }
            when (name) { "true" -> return true; "false" -> return false; "none", "many" -> return name }
            expect('(')
            return call(name, list(')'))
        }
    }

    private fun call(f: String, a: List<Any>): Any {
        fun int(k: Int) = (a[k] as Q).int
        fun q(x: BigInteger) = Q.of(x)
        fun m(x: BigInteger, n: BigInteger) = x.mod(n)
        fun mat(k: Int) = a[k] as Mat
        /** Q, or Z_p when the call has [n] + 1 arguments, the last one p. */
        fun field(n: Int) = Field(if (a.size == n + 1) int(n).also { require(it.isProbablePrime(30)) { "$it is not a prime" } } else null.also { require(a.size == n) { "$f takes $n arguments (or $n and p)" } })
        return when (f) {
            "gcd" -> q(int(0).gcd(int(1)))
            "lcm" -> q(if (int(0).signum() == 0 || int(1).signum() == 0) BigInteger.ZERO else (int(0) * int(1)).abs() / int(0).gcd(int(1)))
            "mod" -> q(m(int(0), int(1)))
            "inv" -> (1 until int(1).toInt()).map { BigInteger.valueOf(it.toLong()) }.firstOrNull { m(m(int(0), int(1)) * it, int(1)) == BigInteger.ONE }?.let(::q) ?: "none"
            "phi" -> q((1..int(0).toInt()).count { BigInteger.valueOf(it.toLong()).gcd(int(0)) == BigInteger.ONE }.toBigInteger())
            "pow" -> q(int(0).modPow(int(1), int(2)))
            "divides" -> if (int(0).signum() == 0) int(1).signum() == 0 else int(1).mod(int(0).abs()).signum() == 0
            "cong" -> (int(0) - int(1)).mod(int(2)).signum() == 0
            "solve" -> (0 until int(2).toInt()).map { it.toBigInteger() }.filter { (int(0) * it - int(1)).mod(int(2)).signum() == 0 }.map(::q).toSet()
            "crt" -> {
                val l = (int(1) * int(3)) / int(1).gcd(int(3))
                (0 until l.toInt()).map { it.toBigInteger() }.filter { m(it, int(1)) == m(int(0), int(1)) && m(it, int(3)) == m(int(2), int(3)) }.map(::q).toSet()
            }
            "mul" -> field(2).times(mat(0), mat(1))
            "add" -> field(2).plus(mat(0), mat(1), 1)
            "sub" -> field(2).plus(mat(0), mat(1), -1)
            "smul" -> field(2).let { k -> k.mat(Mat(mat(1).rows.map { r -> r.map { k.mul(a[0] as Q, it) } })) }
            "tr" -> mat(0).let { x -> Mat((0 until x.n).map { j -> (0 until x.m).map { i -> x.rows[i][j] } }) }
            "entry" -> mat(0).rows[int(1).toInt() - 1][int(2).toInt() - 1]
            "col" -> mat(0).let { x -> Mat(x.rows.map { listOf(it[int(1).toInt() - 1]) }) }
            "row" -> mat(0).let { x -> Mat(listOf(x.rows[int(1).toInt() - 1])) }
            "eye" -> eye(int(0).toInt())
            "zero" -> Mat(List(int(0).toInt()) { List(int(1).toInt()) { Q.of(0) } })
            "h" -> q(field(1).rank(mat(0)).toBigInteger())
            "dim" -> q(field(1).rank(mat(0)).toBigInteger())
            "ln" -> field(1).rank(mat(0)) == mat(0).m
            "minv" -> field(1).let { k ->
                val x = mat(0)
                require(x.m == x.n) { "minv of a matrix that is not square" }
                val (r, main) = k.rref(Mat(x.rows.mapIndexed { i, row -> row + eye(x.n).rows[i] }))
                if (main.size < x.n || main.last() >= x.n) "none" else Mat(r.rows.map { it.drop(x.n) })
            }
            "equiv" -> field(2).let { k -> mat(0).m == mat(1).m && mat(0).n == mat(1).n && k.rref(mat(0)).first == k.rref(mat(1)).first }
            "hst" -> hst(mat(0))
            "main" -> mat(0).let { x -> require(hst(x)) { "main columns of $x, which is not in HST" }; x.rows.map { r -> r.indexOfFirst { !it.zero } }.filter { it >= 0 }.map { Q.of(it + 1) }.toSet() }
            "nsol" -> field(1).let { k ->
                val x = mat(0)
                val ra = k.rank(Mat(x.rows.map { it.dropLast(1) }))
                when {
                    ra < k.rank(x) -> Q.of(0)
                    ra == x.n - 1 -> Q.of(1)
                    k.p == null -> "many"
                    else -> q(k.p.pow(x.n - 1 - ra))
                }
            }
            "inspan" -> field(2).let { k -> k.rank(mat(1)) == k.rank(Mat(mat(1).rows + listOf(mat(0).vector))) }
            "coords" -> field(2).let { k ->
                val v = mat(0).vector
                val basis = mat(1)
                require(k.rank(basis) == basis.m) { "coordinates in $basis, which is not LN" }
                // the columns are the basis vectors, v the right-hand side: one solution or none
                val (r, main) = k.rref(Mat((0 until basis.n).map { j -> basis.rows.map { it[j] } + v[j] }))
                require(main.size == basis.m && main.last() < basis.m) { "$v is not in the span of $basis" }
                Mat(r.rows.take(basis.m).map { listOf(it.last()) })
            }
            else -> error("unknown function $f")
        }
    }
}
