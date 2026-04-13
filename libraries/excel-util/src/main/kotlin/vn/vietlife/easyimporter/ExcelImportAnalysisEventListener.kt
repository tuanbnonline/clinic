package vn.vietlife.easyimporter

import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.event.AnalysisEventListener
import vn.vietlife.easyimporter.dto.ExcelImportCellError

abstract class ExcelImportAnalysisEventListener<T>(
    private val validator: ExcelImportRowValidator<T>,
    val successList: MutableList<T>,
    val errors: MutableList<ExcelImportCellError>,
) : AnalysisEventListener<T>() {

    abstract fun invoke(
        data: T,
        context: AnalysisContext,
        validator: ExcelImportRowValidator<T>,
        errors: MutableList<ExcelImportCellError>,
        successList: MutableList<T>,
    )

    abstract fun onException(
        exception: Exception?, context: AnalysisContext,
        validator: ExcelImportRowValidator<T>,
        errors: MutableList<ExcelImportCellError>,
        successList: MutableList<T>,
    )

    override fun invoke(data: T, context: AnalysisContext) {
        invoke(data, context, validator, errors, successList)
    }

    override fun onException(exception: Exception?, context: AnalysisContext) {
        onException(exception, context, validator, errors, successList)
    }
}