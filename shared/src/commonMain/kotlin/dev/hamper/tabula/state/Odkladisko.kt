package dev.hamper.tabula.state

/**
 * Bytes the app keeps outside the progress document, so they outlive the process: the photos of a timed practice test
 * until it is graded (screens/CeleRiesenie.kt, FotkyNacviku). Android: files in the app's no-backup folder
 * (SuboroveOdkladisko); the web: this site's IndexedDB (web/WebOdkladisko); tests and the desktop: memory unless a test
 * installs a folder. Keys are paths of plain segments ("nacvik/dml-2026-r/2/0").
 */
interface Odkladisko {
    suspend fun zapis(kluc: String, data: ByteArray)
    suspend fun citaj(kluc: String): ByteArray?
    /** Every key that starts with [predpona], in no particular order. */
    suspend fun kluce(predpona: String): List<String>
    suspend fun zmaz(kluc: String)

    companion object {
        /** The device's; set once at start (Android: AndroidContext.install, the web: main). */
        var aktualne: Odkladisko = PametoveOdkladisko()
    }
}

/** In memory: gone with the process. */
class PametoveOdkladisko : Odkladisko {
    private val m = LinkedHashMap<String, ByteArray>()
    override suspend fun zapis(kluc: String, data: ByteArray) { m[kluc] = data.copyOf() }
    override suspend fun citaj(kluc: String) = m[kluc]?.copyOf()
    override suspend fun kluce(predpona: String) = m.keys.filter { it.startsWith(predpona) }
    override suspend fun zmaz(kluc: String) { m.remove(kluc) }
}
