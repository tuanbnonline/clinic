package vn.vietlife.easyimporter

import java.io.InputStream


interface ExcelImportService<T> {
    fun import(file: ByteArray, sheetName: String): ExcelImportResult<out T>

    fun import(file: ByteArray, sheetIdx: Int = 0): ExcelImportResult<out T>

    fun import(inputStream: InputStream, sheetName: String): ExcelImportResult<out T>

    fun import(inputStream: InputStream, sheetIdx: Int = 0): ExcelImportResult<out T>
}