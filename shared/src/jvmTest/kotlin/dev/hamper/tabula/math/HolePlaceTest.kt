package dev.hamper.tabula.math

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import dev.hamper.tabula.Env
import dev.hamper.tabula.platform.installJvmAssets
import dev.hamper.tabula.ui.TabulaTheme
import dev.hamper.tabula.ui.ThemeMode
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.awt.image.BufferedImage

/**
 * A fill-in card's blank (⟦…⟧) after a formula is drawn over its own words. A formula stands in the paragraph's string
 * as its spoken words while Skia lays it out as one character, so the blank's patch and a key word's marker were drawn
 * that many characters further on (Věta 6.9 and Definice 6.3, 5. 12.: the patch over "p_A matice A, tj. právě", the
 * marker under nothing). Each paragraph is drawn twice, with the blank and without it: the dark pixels of the words
 * the blank hides lie under its patch (all but a descender's tip).
 */
@OptIn(ExperimentalTestApi::class)
class HolePlaceTest {
    @Before fun setUp() { Env.install(debug = true, clipsGuestToken = "", versionName = "test"); installJvmAssets() }

    private val paragraphs = listOf(
        // the words of Věta 6.9 as its fill-in card shows them: two formulas, a key word, a blank over a line break
        """Číslo §\blank{\lambda \in \mathbb{C}}§ je vlastním číslem matice §\mathbf{A} \in \mathbb{C}^{n,n}§, ==právě když== ⟦je kořenem charakteristického polynomu⟧ §p_\mathbf{A}§ matice §\mathbf{A}§, tj. právě když §\blank{p_\mathbf{A}(\lambda) = 0}§.""",
        // Definice 6.3: a blank of words and a formula after two formulas
        """Číslo §\blank{\lambda\in \mathbb{C}}§ nazýváme **vlastním číslem matice** §\blank{\mathbf{A} \in \mathbb{C}^{n,n}}§, právě když existuje ⟦nenulový vektor⟧ §\blank{\mathbf{x} \in \mathbb{C}^n}§ splňující""",
        // one line, one formula before the blank
        """§\mathbf{A} \in \mathbb{C}^{n,n}§, právě když ⟦je kořenem⟧ matice.""",
    )

    @Test fun a_blank_covers_its_words() = runDesktopComposeUiTest(width = 400, height = 1200) {
        setContent {
            TabulaTheme(ThemeMode.Light) {
                Column(Modifier.fillMaxWidth()) {
                    paragraphs.forEachIndexed { i, t ->
                        Box(Modifier.fillMaxWidth().testTag("blank$i").background(Color.White).padding(16.dp)) { Rich(t, style = MaterialTheme.typography.bodyLarge) }
                        Box(Modifier.fillMaxWidth().testTag("words$i").background(Color.White).padding(16.dp)) { Rich(t.replace("⟦", "").replace("⟧", ""), style = MaterialTheme.typography.bodyLarge) }
                    }
                }
            }
        }
        waitForIdle()
        paragraphs.indices.forEach { i ->
            val blank = onNodeWithTag("blank$i").captureToImage().toAwtImage()
            val words = onNodeWithTag("words$i").captureToImage().toAwtImage()
            val (uncovered, hidden) = uncovered(blank, words)
            assertTrue("paragraph $i: the blank hides some words", hidden > 0)
            println("paragraph $i: $uncovered of $hidden hidden pixels outside the patch")
            // a descender may reach under the patch's lower edge; a patch beside its words leaves whole letters bare
            assertTrue("paragraph $i: $uncovered of $hidden pixels of the hidden words are outside the blank's patch", uncovered * 50 <= hidden)
        }
    }

    /** Pixels dark in [words] and bare paper in [blank] (the words hidden, no patch over them), of all dark pixels the blank hides. */
    private fun uncovered(blank: BufferedImage, words: BufferedImage): Pair<Int, Int> {
        // on white: the paper, a patch and the letters each have their own colour
        val paper = blank.getRGB(1, 1)
        var bare = 0; var hidden = 0
        for (y in 0 until minOf(blank.height, words.height)) for (x in 0 until minOf(blank.width, words.width)) {
            if (!dark(words.getRGB(x, y)) || dark(blank.getRGB(x, y))) continue
            hidden++
            if (blank.getRGB(x, y) == paper) bare++
        }
        return bare to hidden
    }

    private fun dark(rgb: Int): Boolean = ((rgb shr 16 and 255) * 299 + (rgb shr 8 and 255) * 587 + (rgb and 255) * 114) / 1000 < 110
}
