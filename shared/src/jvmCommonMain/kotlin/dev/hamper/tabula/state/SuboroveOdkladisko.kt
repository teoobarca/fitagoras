package dev.hamper.tabula.state

import dev.hamper.tabula.compat.IoDispatcher
import kotlinx.coroutines.withContext
import java.io.File

/**
 * [Odkladisko] as files under [dir], one file per key (its segments as folders). A write goes to a temporary file
 * first and is renamed over the old one, so a process killed mid-write leaves the old bytes or the new, never half.
 */
class SuboroveOdkladisko(private val dir: File) : Odkladisko {
    private fun subor(kluc: String): File {
        require(kluc.isNotEmpty() && kluc.split('/').none { it.isEmpty() || it == "." || it == ".." || it.endsWith(".tmp") }) { "kľúč $kluc" }
        return File(dir, kluc)
    }

    override suspend fun zapis(kluc: String, data: ByteArray) = withContext(IoDispatcher) {
        val f = subor(kluc)
        f.parentFile.mkdirs()
        val tmp = File(f.parentFile, f.name + ".tmp")
        tmp.writeBytes(data)
        if (!tmp.renameTo(f)) { f.delete(); check(tmp.renameTo(f)) { "zápis $kluc" } }
    }

    override suspend fun citaj(kluc: String): ByteArray? = withContext(IoDispatcher) { subor(kluc).takeIf { it.isFile }?.readBytes() }

    override suspend fun kluce(predpona: String): List<String> = withContext(IoDispatcher) {
        if (!dir.isDirectory) return@withContext emptyList()
        dir.walkTopDown().filter { it.isFile && !it.name.endsWith(".tmp") }.map { it.relativeTo(dir).invariantSeparatorsPath }.filter { it.startsWith(predpona) }.toList()
    }

    override suspend fun zmaz(kluc: String) = withContext(IoDispatcher) {
        var f: File? = subor(kluc)
        f!!.delete()
        // empty folders go with their last file
        f = f.parentFile
        while (f != null && f != dir && f.isDirectory && f.list()?.isEmpty() == true) { f.delete(); f = f.parentFile }
    }
}
