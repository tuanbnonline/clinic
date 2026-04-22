package vn.vietlife.easyimporter.defaultimpl

import com.alibaba.excel.context.AnalysisContext
import vn.vietlife.easyimporter.ExcelImportAnalysisEventListener
import vn.vietlife.easyimporter.ExcelImportRowValidator
import vn.vietlife.easyimporter.dto.ExcelImportCellError

class DefaultReadRowListener<T : Any>(
    validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
    successList: MutableList<T>,
    errors: MutableList<ExcelImportCellError>,
) : ExcelImportAnalysisEventListener<T>(
    validator,
    successList,
    errors,
) {

    override fun invoke(
        data: T,
        context: AnalysisContext,
        validator: ExcelImportRowValidator<T>,
        errors: MutableList<ExcelImportCellError>,
        successList: MutableList<T>,
    ) {
        val rowIndex = context.readRowHolder().rowIndex

        val businessErrors = validator.validate(data, rowIndex, context)
        errors.addAll(businessErrors)

        if (businessErrors.isEmpty()) {
            successList.add(data)
        }
    }


}