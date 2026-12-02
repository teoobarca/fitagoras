package dev.hamper.tabula.tutor.harness

import org.junit.Test
import org.junit.Assert.assertEquals

/** The harness's matching of read lines to written lines (Lokalizacia.zarovnaj): what the mark measurement stands on. */
class LokalizaciaTest {
    /** A short line after a long one that contains its letters is its own line (a measured "wrong mark" that was right). */
    @Test fun aShortLineIsItsOwnLine() {
        val pravda = listOf("Nejmenší n ≥ 0, které není ověřené:", "n = 0.", "Odpověď: NE")
        val citane = listOf("Nejmenší \$n\\geq 0\$, které není ověřené:", "\$n=0\$.", "Odpověď: NE")
        assertEquals(listOf(0, 1, 2), Lokalizacia.zarovnaj(citane, pravda).toList())
        val p2 = listOf("tedy x ∈ A ∧ x ∈ B ⇒ x ∈ A ∩ B.", "⇒ A ∩ B = A.", "(⇐) Nechť A ∩ B = A")
        val c2 = listOf("tedy \$x\\in A\\land x\\in B\\Rightarrow x\\in A\\cap B\$.", "\$\\Rightarrow A\\cap B=A\$.", "\$(\\Leftarrow)\$ Nechť \$A\\cap B=A\$")
        assertEquals(listOf(0, 1, 2), Lokalizacia.zarovnaj(c2, p2).toList())
        val p3 = listOf("−727 = ? · 15 + r", "727 = 47·15 + 7", "⇒ −727 = (−47)·15 − 7", "= (−48)·15 + 8")
        val c3 = listOf("\$-727=?\\cdot 15+r\$", "\$727=47\\cdot 15+7\$", "\$\\Rightarrow -727=(-47)\\cdot 15-7\$", "\$=(-48)\\cdot 15+8\$")
        assertEquals(listOf(0, 1, 2, 3), Lokalizacia.zarovnaj(c3, p3).toList())
    }

    /** A line of matrices read as several lines: each part is still that written line. */
    @Test fun partsOfAMatrixLineShareIt() {
        val pravda = listOf("Řeším soustavu GEM:", "[1 2 | 3] ~ [1 2 | 3] ~ [1 0 | 1]", "x = 1")
        val citane = listOf("Řeším soustavu GEM:", "\$\\begin{pmatrix}1&2&3\\end{pmatrix}\$", "\$\\sim\\begin{pmatrix}1&2&3\\end{pmatrix}\\sim\\begin{pmatrix}1&0&1\\end{pmatrix}\$", "\$x=1\$")
        assertEquals(listOf(0, 1, 1, 2), Lokalizacia.zarovnaj(citane, pravda).toList())
    }
}
