package dev.hamper.tabula.data.dml

import dev.hamper.tabula.data.RefName

/** The quoted items of the DML chapters the cards ask (dml/RefNamesK<n>.kt), one list a chapter. */
object DmlChapterRefNames {
    val all: List<RefName> get() = DmlRefNamesK2 + DmlRefNamesK3 + DmlRefNamesK4 + DmlRefNamesK5 + DmlRefNamesK7 + DmlRefNamesK8
}
