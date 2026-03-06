package vn.vietlife.easyimporter

import vn.vietlife.easyimporter.dto.ExcelImportCellError
import java.io.InputStream

fun interface ExcelImportErrorFileWriter<T> {
    fun writeError(
        successList: MutableList<T>,
        errors: List<ExcelImportCellError>,
        importFile: InputStream,
    ): ByteArray
}