package vn.vietlife.easyimporter

interface ExcelImportErrorFileWriter<T> {
    fun write(
        originalData: List<T>,
        errors: List<ExcelImportCellError>,
    ): ByteArray
}