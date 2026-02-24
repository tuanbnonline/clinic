package vn.vietlife.easyimporter


interface ExcelImportService<T> {
    fun import(file: ByteArray, sheetName: String): ExcelImportResult<out T>

    fun import(file: ByteArray, sheetIdx: Int): ExcelImportResult<out T>
}