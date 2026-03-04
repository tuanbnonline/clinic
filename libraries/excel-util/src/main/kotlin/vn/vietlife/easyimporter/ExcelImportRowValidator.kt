package vn.vietlife.easyimporter

import com.alibaba.excel.context.AnalysisContext
import vn.vietlife.easyimporter.dto.ExcelImportCellError

fun interface ExcelImportRowValidator<T> {
    fun validate(row: T, rowIndex: Int, context: AnalysisContext): List<ExcelImportCellError>
}