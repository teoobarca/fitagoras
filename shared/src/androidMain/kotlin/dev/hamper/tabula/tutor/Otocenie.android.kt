package dev.hamper.tabula.tutor

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import java.io.ByteArrayOutputStream

actual fun otocJpeg(jpg: ByteArray, stupne: Int): ByteArray? = runCatching {
    val b = BitmapFactory.decodeByteArray(jpg, 0, jpg.size) ?: return null
    val o = Bitmap.createBitmap(b, 0, 0, b.width, b.height, Matrix().apply { postRotate(stupne.toFloat()) }, true)
    ByteArrayOutputStream().also { o.compress(Bitmap.CompressFormat.JPEG, 90, it) }.toByteArray()
}.getOrNull()
