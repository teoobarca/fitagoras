@file:OptIn(ExperimentalWasmJsInterop::class, kotlin.io.encoding.ExperimentalEncodingApi::class)

package dev.hamper.tabula.web

import dev.hamper.tabula.compat.json.JSONArray
import dev.hamper.tabula.state.Odkladisko
import kotlinx.coroutines.await
import kotlin.io.encoding.Base64

/**
 * [Odkladisko] in this site's IndexedDB (web.js, "kept bytes"): survives a reload and a closed tab, not a private
 * window closed, nor the browser clearing the site's data (Safari after 7 days without a visit unless the app is on
 * the home screen). A failure (storage full or off) throws, so the photo is said to be kept only in memory.
 */
object WebOdkladisko : Odkladisko {
    private fun ok(r: String): String { if (r.startsWith("!")) error("IndexedDB: ${r.drop(1)}"); return r }

    override suspend fun zapis(kluc: String, data: ByteArray) { ok(jsKeptPut(kluc, Base64.Default.encode(data)).await<JsString>().toString()) }

    override suspend fun citaj(kluc: String): ByteArray? {
        val r = ok(jsKeptGet(kluc).await<JsString>().toString())
        return if (r.startsWith("=")) Base64.Default.decode(r.substring(1)) else null
    }

    override suspend fun kluce(predpona: String): List<String> {
        val a = JSONArray(ok(jsKeptKeys(predpona).await<JsString>().toString()))
        return (0 until a.length()).mapNotNull { a.opt(it) as? String }
    }

    override suspend fun zmaz(kluc: String) { ok(jsKeptDelete(kluc).await<JsString>().toString()) }
}
