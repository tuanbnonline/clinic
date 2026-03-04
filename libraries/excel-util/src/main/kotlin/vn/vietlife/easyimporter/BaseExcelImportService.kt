package vn.vietlife.easyimporter

import vn.vietlife.easyimporter.dto.ExcelImportResult


abstract class BaseExcelImportService<T : Any> : ExcelImportService<T> {
    override fun import(
        file: ByteArray,
        sheetName: String,
    ): ExcelImportResult<T> {
        return import(file.inputStream(), sheetName = sheetName)
    }

    override fun import(
        file: ByteArray,
        sheetIdx: Int,
    ): ExcelImportResult<T> {
        return import(file.inputStream(), sheetIdx = sheetIdx)

    }

}