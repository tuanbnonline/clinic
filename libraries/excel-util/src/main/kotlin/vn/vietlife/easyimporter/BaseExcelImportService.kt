package vn.vietlife.easyimporter


abstract class BaseExcelImportService<T : Any> : ExcelImportService<T> {
    fun import(file: ByteArray, sheetName: String) = import(file.inputStream(), sheetName = sheetName)

    fun import(file: ByteArray, sheetIdx: Int) = import(file.inputStream(), sheetIdx = sheetIdx)

}