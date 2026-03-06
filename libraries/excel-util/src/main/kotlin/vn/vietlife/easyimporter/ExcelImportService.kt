package vn.vietlife.easyimporter

import vn.vietlife.easyimporter.dto.ExcelImportResult
import java.io.InputStream


interface ExcelImportService<T> {
    fun import(file: ByteArray, sheetName: String): ExcelImportResult<T>

    fun import(file: ByteArray, sheetIdx: Int = 0): ExcelImportResult<T>

    fun import(inputStream: InputStream, sheetName: String): ExcelImportResult<T>

    fun import(inputStream: InputStream, sheetIdx: Int = 0): ExcelImportResult<T>
}