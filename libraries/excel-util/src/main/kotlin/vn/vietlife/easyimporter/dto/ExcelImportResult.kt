package vn.vietlife.easyimporter.dto


data class ExcelImportResult<T>(
    val successList: List<T>,
    val errors: List<ExcelImportCellError>,
    val errorFile: ByteArray? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ExcelImportResult<*>

        if (successList != other.successList) return false
        if (errors != other.errors) return false
        if (!errorFile.contentEquals(other.errorFile)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = successList.hashCode()
        result = 31 * result + errors.hashCode()
        result = 31 * result + (errorFile?.contentHashCode() ?: 0)
        return result
    }


}
