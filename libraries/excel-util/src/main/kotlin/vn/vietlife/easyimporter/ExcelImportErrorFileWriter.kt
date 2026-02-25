package vn.vietlife.easyimporter

interface ExcelImportErrorFileWriter<T> {
    fun writeError(
        successList: List<T>,
        errors: List<ExcelImportCellError>,
    ): ByteArray
}