package dev.hamper.tabula.math

import androidx.compose.ui.text.TextLayoutResult

/**
 * Does the platform's text layout count an inline formula (appendInlineContent) as one character, whatever its spoken
 * words? Skia (desktop, web) lays a placeholder out as a single object character; Android keeps all its words under it.
 */
internal expect val InlineContentIsOneChar: Boolean

private const val InlineTag = "androidx.compose.foundation.text.inlineContent"

/**
 * [offset] of the laid-out string as its layout counts it. A formula stands in the string as its spoken words
 * ("A patrí do C n n", math/Compose.kt RichLine), so where the layout counts a formula as one character, a blank, a key
 * word or a link after it would be drawn that many characters further on: it comes back by the words' length less one.
 * An offset inside a formula's words is the formula's start.
 */
fun TextLayoutResult.layoutOffset(offset: Int): Int {
    if (!InlineContentIsOneChar) return offset
    val text = layoutInput.text
    var less = 0
    for (a in text.getStringAnnotations(InlineTag, 0, text.length).sortedBy { it.start }) {
        if (a.end <= offset) less += a.end - a.start - 1
        else if (a.start < offset) return a.start - less
        else break
    }
    return offset - less
}
