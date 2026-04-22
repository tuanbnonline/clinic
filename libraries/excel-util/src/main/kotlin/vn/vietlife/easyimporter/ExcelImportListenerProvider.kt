package vn.vietlife.easyimporter

import vn.vietlife.easyimporter.dto.ExcelImportCellError

fun interface ExcelImportListenerProvider<T> {
    fun provide(
        successList: MutableList<T>,
        errors: MutableList<ExcelImportCellError>,
        successHandler: ExcelImportSuccessHandler<T>,
    ): ExcelImportAnalysisEventListener<T>
}