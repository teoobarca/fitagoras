package dev.hamper.tabula.tutor

import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Surface

// the Skia objects are closed at once (a 2048 px photo is ~16 MB decoded; the web would hold it until finalised)
actual fun otocJpeg(jpg: ByteArray, stupne: Int): ByteArray? = runCatching {
    val img = Image.makeFromEncoded(jpg)
    try {
        val (w, h) = if (stupne % 180 == 0) img.width to img.height else img.height to img.width
        val s = Surface.makeRasterN32Premul(w, h)
        try {
            s.canvas.translate(w / 2f, h / 2f).rotate(stupne.toFloat()).translate(-img.width / 2f, -img.height / 2f).drawImage(img, 0f, 0f)
            val o = s.makeImageSnapshot()
            try { o.encodeToData(EncodedImageFormat.JPEG, 90)?.let { d -> try { d.bytes } finally { d.close() } } } finally { o.close() }
        } finally { s.close() }
    } finally { img.close() }
}.getOrNull()
