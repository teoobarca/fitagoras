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
 * coords(v,V) (the coordinates of v in the basis V). Determinants and permutations (LA1 kapitola 5): det(A) (from
 * Definice 5.12, over Q or Z_p), a permutation of {1..n} as the vector of its values [π(1),…,π(n)]: ninv(π) (the number of
 * inversions), sgn(π), pcomp(π,σ) (π∘σ, first σ), pinv(π), transp(i,j,n) (τ_ij in S_n).
 *
 * DML: a formula of propositional logic in quotes, 'p & ~q -> (r <-> s)' (~ not, & and, | or, -> implies, <-> equivalence,
 * xor, nand, nor, 1 and 0; no '='): taut(F), sat(F), contra(F), lequiv(F,G) (logically equivalent), entails(F1,…,Fk,G) (G is a
 * consequence of F1 to Fk), models(F) (how many valuations of its variables satisfy it), tt(F) (its truth table as a vector,
 * the valuations in the textbook's order 1…1 first, the variables alphabetically), val(F,'pq',[1,0]) (its value at p=1, q=0).
 * Integers: fact(n), fib(n) (f_0=0, f_1=1, Definice 4.9), binom(n,k). Sets {…} of numbers, pairs [a,b] or sets: union, inter,
 * minus (A∖B), card, elem(x,A), subset(A,B) (A ⊆ B), pset(A) (all subsets), prod(A,B) (the pairs), range(a,b) ({a,…,b}).
 * A relation or a map is a set of pairs: dom(R), ran(R), rinv(R), comp(R,S) (R∘S: x(R∘S)z ⇔ ∃y xSy ∧ yRz, first S; for maps
 * (f∘g)(x)=f(g(x))), rpow(R,n,X) (R^n on X, R^0 the diagonal), diag(X), refl(R,X), irefl(R,X), sym(R), asym(R), antisym(R),
 * trans(R), tclos(R) (the transitive closure), rtclos(R,X), rmat(R,X,Y) (its 0/1 matrix, rows X and columns Y in increasing
 * order), image(f,A), preimage(f,B), ismap(f,X,Y) (f: X → Y), inj(f), surj(f,Y). Equivalences and orders: classes(R,X) (X/R,
 * the class of a is {x | xRa}), divrel(X) (the pairs a|b of X), and for an order R and a set M: minel(R,M) and maxel(R,M)
 * (its minimal and maximal elements), least(R,M) and greatest(R,M) (none when there is none).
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
                '\'' -> { val end = s.indexOf('\'', i + 1).also { require(it > i) { "unclosed ' in '$s'" } }; return Formula(s.substring(i + 1, end)).also { i = end + 1 } }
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
        fun form(k: Int) = (a[k] as? Formula ?: error("$f: argument ${k + 1} is a formula in quotes")).text
        @Suppress("UNCHECKED_CAST") fun set(k: Int) = a[k] as? Set<Any> ?: error("$f: argument ${k + 1} is a set")
        fun rel(k: Int): Set<Pair<Any, Any>> = set(k).map { e -> (e as? Mat)?.takeIf { it.m == 2 && it.n == 1 }?.let { it.rows[0][0] to it.rows[1][0] } ?: error("$f: $e is not a pair") }.toSet()
        fun perm(k: Int): List<Int> = mat(k).vector.map { it.int.toInt() }.also { p -> require(p.sorted() == (1..p.size).toList()) { "$p is not a permutation of 1..${p.size}" } }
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
            "det" -> field(1).let { k -> val x = mat(0); require(x.m == x.n) { "det of a matrix that is not square" }
                perms(x.n).fold(Q.of(0)) { acc, p -> val t = p.indices.fold(Q.of(sign(p))) { pr, r -> k.mul(pr, x.rows[r][p[r] - 1]) }; k.add(acc, t) } }
            "ninv" -> q(inversions(perm(0)).toBigInteger())
            "sgn" -> Q.of(sign(perm(0)))
            "pcomp" -> perm(0).let { pi -> permVec(perm(1).map { pi[it - 1] }) }
            "pinv" -> perm(0).let { pi -> permVec((1..pi.size).map { v -> pi.indexOf(v) + 1 }) }
            "transp" -> permVec((1..int(2).toInt()).map { k -> when (k) { int(0).toInt() -> int(1).toInt(); int(1).toInt() -> int(0).toInt(); else -> k } })
            "taut" -> Logic.table(form(0)).all { it.second }
            "sat" -> Logic.table(form(0)).any { it.second }
            "contra" -> Logic.table(form(0)).none { it.second }
            "lequiv" -> Logic.vars(form(0), form(1)).let { vs -> Logic.valuations(vs).all { v -> Logic.eval(form(0), v) == Logic.eval(form(1), v) } }
            "entails" -> a.map { (it as Formula).text }.let { fs -> Logic.valuations(Logic.vars(*fs.toTypedArray())).all { v -> fs.dropLast(1).any { !Logic.eval(it, v) } || Logic.eval(fs.last(), v) } }
            "models" -> q(Logic.table(form(0)).count { it.second }.toBigInteger())
            "tt" -> Mat(Logic.table(form(0)).map { listOf(Q.of(if (it.second) 1 else 0)) })
            "val" -> form(1).filter { it.isLetter() }.map { it.toString() }.let { vs -> val bits = mat(2).vector; require(bits.size == vs.size) { "${vs.size} variables, ${bits.size} values" }
                Logic.eval(form(0), vs.indices.associate { vs[it] to !bits[it].zero }) }
            "fact" -> q((1..int(0).toInt()).fold(BigInteger.ONE) { x, k -> x * k.toBigInteger() })
            "fib" -> q(generateSequence(BigInteger.ZERO to BigInteger.ONE) { (x, y) -> y to x + y }.elementAt(int(0).toInt()).first)
            "binom" -> q((0 until int(1).toInt()).fold(BigInteger.ONE) { x, k -> x * (int(0) - k.toBigInteger()) / (k + 1).toBigInteger() })
            "union" -> set(0) + set(1)
            "inter" -> set(0).intersect(set(1))
            "minus" -> set(0) - set(1)
            "card" -> q(set(0).size.toBigInteger())
            "elem" -> a[0] in set(1)
            "subset" -> set(1).containsAll(set(0))
            "pset" -> set(0).toList().let { xs -> (0 until (1 shl xs.size)).map { b -> xs.filterIndexed { k, _ -> b shr k and 1 == 1 }.toSet() }.toSet() }
            "prod" -> set(0).flatMap { x -> set(1).map { y -> pair(x, y) } }.toSet()
            "range" -> (int(0).toInt()..int(1).toInt()).map { Q.of(it) }.toSet()
            "dom" -> rel(0).map { it.first }.toSet()
            "ran" -> rel(0).map { it.second }.toSet()
            "rinv" -> rel(0).map { pair(it.second, it.first) }.toSet()
            "comp" -> comp(rel(0), rel(1))
            "diag" -> set(0).map { pair(it, it) }.toSet()
            "rpow" -> (1..int(1).toInt()).fold(set(2).map { it to it }.toSet()) { acc, _ -> comp(rel(0), acc).map { it.rows[0][0] to it.rows[1][0] }.toSet() }.map { pair(it.first, it.second) }.toSet()
            "refl" -> set(1).all { x -> (x to x) in rel(0) }
            "irefl" -> set(1).none { x -> (x to x) in rel(0) }
            "sym" -> rel(0).all { (x, y) -> (y to x) in rel(0) }
            "asym" -> rel(0).none { (x, y) -> (y to x) in rel(0) }
            "antisym" -> rel(0).all { (x, y) -> x == y || (y to x) !in rel(0) }
            "trans" -> rel(0).all { (x, y) -> rel(0).filter { it.first == y }.all { (_, z) -> (x to z) in rel(0) } }
            "tclos" -> closure(rel(0))
            "rtclos" -> closure(rel(0)) + set(1).map { pair(it, it) }
            "rmat" -> rel(0).let { r -> val xs = sorted(set(1)); val ys = sorted(set(2)); Mat(xs.map { x -> ys.map { y -> Q.of(if ((x to y) in r) 1 else 0) } }) }
            "image" -> rel(0).filter { it.first in set(1) }.map { it.second }.toSet()
            "preimage" -> rel(0).filter { it.second in set(1) }.map { it.first }.toSet()
            "ismap" -> rel(0).let { r -> r.all { it.first in set(1) && it.second in set(2) } && set(1).all { x -> r.count { it.first == x } == 1 } }
            "inj" -> rel(0).let { r -> r.groupBy { it.second }.values.all { g -> g.map { it.first }.toSet().size == 1 } }
            "surj" -> set(1).all { y -> rel(0).any { it.second == y } }
            "divrel" -> set(0).flatMap { x -> set(0).filter { y -> (x as Q).int.let { d -> if (d.signum() == 0) (y as Q).int.signum() == 0 else (y as Q).int.mod(d.abs()).signum() == 0 } }.map { y -> pair(x, y) } }.toSet()
            "classes" -> set(1).map { x -> rel(0).filter { it.second == x }.map { it.first }.toSet() }.toSet()
            "minel" -> set(1).filter { a0 -> set(1).none { x -> x != a0 && (x to a0) in rel(0) } }.toSet()
            "maxel" -> set(1).filter { b0 -> set(1).none { x -> x != b0 && (b0 to x) in rel(0) } }.toSet()
            "least" -> set(1).firstOrNull { a0 -> set(1).all { x -> (a0 to x) in rel(0) } } ?: "none"
            "greatest" -> set(1).firstOrNull { b0 -> set(1).all { x -> (x to b0) in rel(0) } } ?: "none"
            else -> error("unknown function $f")
        }
    }

    /** A formula of propositional logic as written in a check ('p -> q'). */
    data class Formula(val text: String)

    private fun pair(x: Any, y: Any): Mat = Mat(listOf(listOf(x as? Q ?: error("a pair holds numbers, not $x")), listOf(y as? Q ?: error("a pair holds numbers, not $y"))))
    private fun sorted(xs: Set<Any>): List<Any> = xs.sortedBy { (it as Q).let { q -> q.n.toDouble() / q.d.toDouble() } }
    /** x(R∘S)z ⇔ (∃y) xSy ∧ yRz: first S, then R (Definice 7.7). */
    private fun comp(r: Set<Pair<Any, Any>>, s: Set<Pair<Any, Any>>): Set<Mat> = s.flatMap { (x, y) -> r.filter { it.first == y }.map { (_, z) -> pair(x, z) } }.toSet()
    private fun closure(r: Set<Pair<Any, Any>>): Set<Mat> {
        var c = r
        while (true) { val n = c + comp(r, c).map { it.rows[0][0] to it.rows[1][0] }; if (n.size == c.size) return c.map { pair(it.first, it.second) }.toSet(); c = n }
    }
    private fun perms(n: Int): List<List<Int>> = if (n == 0) listOf(emptyList()) else perms(n - 1).flatMap { p -> (0..p.size).map { k -> p.take(k) + n + p.drop(k) } }
    private fun inversions(p: List<Int>): Int = p.indices.sumOf { i -> (i + 1 until p.size).count { j -> p[i] > p[j] } }
    private fun sign(p: List<Int>): Int = if (inversions(p) % 2 == 0) 1 else -1
    private fun permVec(p: List<Int>): Mat = Mat(p.map { listOf(Q.of(it)) })

    /** Truth tables (DML kapitola 2): valuations listed as the textbook lists them, all ones first. */
    private object Logic {
        fun vars(vararg fs: String): List<String> = fs.flatMap { f -> Regex("""[a-z][a-z0-9]*""").findAll(f).map { it.value }.filter { it !in setOf("xor", "nand", "nor") } }.distinct().sorted()
        fun valuations(vs: List<String>): List<Map<String, Boolean>> = (0 until (1 shl vs.size)).map { b -> vs.indices.associate { k -> vs[k] to ((b shr (vs.size - 1 - k)) and 1 == 0) } }
        fun table(f: String): List<Pair<Map<String, Boolean>, Boolean>> = valuations(vars(f)).map { it to eval(f, it) }
        fun eval(f: String, v: Map<String, Boolean>): Boolean = P(f, v).run { equivalence().also { require(done()) { "cannot read formula '$f' at $i" } } }

        private class P(val s: String, val v: Map<String, Boolean>) {
            var i = 0
            fun skip() { while (i < s.length && s[i] == ' ') i++ }
            fun done(): Boolean { skip(); return i == s.length }
            fun eat(t: String): Boolean { skip(); if (s.startsWith(t, i) && !(t[0].isLetter() && s.getOrNull(i + t.length)?.isLetterOrDigit() == true)) { i += t.length; return true }; return false }
            fun equivalence(): Boolean { var x = implication(); while (eat("<->")) { val y = implication(); x = x == y }; return x }
            fun implication(): Boolean { val x = disjunction(); return if (eat("->")) implication().let { y -> !x || y } else x }
            fun disjunction(): Boolean {
                var x = conjunction()
                while (true) x = when {
                    eat("|") -> conjunction().let { y -> x || y }
                    eat("xor") -> conjunction().let { y -> x != y }
                    eat("nand") -> conjunction().let { y -> !(x && y) }
                    eat("nor") -> conjunction().let { y -> !(x || y) }
                    else -> return x
                }
            }
            fun conjunction(): Boolean { var x = unary(); while (eat("&")) { val y = unary(); x = x && y }; return x }
            fun unary(): Boolean {
                if (eat("~")) return !unary()
                if (eat("(")) { val x = equivalence(); require(eat(")")) { "')' expected at $i in '$s'" }; return x }
                if (eat("1")) return true
                if (eat("0")) return false
                skip()
                val m = Regex("""[a-z][a-z0-9]*""").matchAt(s, i) ?: error("a variable expected at $i in '$s'")
                i = m.range.last + 1
                return v[m.value] ?: error("no value for ${m.value}")
            }
        }
    }
}
