package vn.vietlife.importer.jxls.reader

data class ExcelImportResponse<T>(
    var status: Boolean? = null,
    var result: ReadImportResponse<T>? = null,
    var returnFile: ByteArray? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ExcelImportResponse<*>

        if (status != other.status) return false
        if (result != other.result) return false
        if (returnFile != null) {
            if (other.returnFile == null) return false
            if (!returnFile.contentEquals(other.returnFile)) return false
        } else if (other.returnFile != null) return false

        return true
    }

    override fun hashCode(): Int {
        var result1 = status?.hashCode() ?: 0
        result1 = 31 * result1 + (result?.hashCode() ?: 0)
        result1 = 31 * result1 + (returnFile?.contentHashCode() ?: 0)
        return result1
    }
}
