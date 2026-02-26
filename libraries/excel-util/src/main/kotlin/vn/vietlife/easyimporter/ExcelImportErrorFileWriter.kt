package vn.vietlife.easyimporter

import java.io.InputStream

interface ExcelImportErrorFileWriter<T> {
    fun writeError(
        successList: MutableList<T>,
        errors: List<ExcelImportCellError>,
        importFile: InputStream,
    ): ByteArray
}