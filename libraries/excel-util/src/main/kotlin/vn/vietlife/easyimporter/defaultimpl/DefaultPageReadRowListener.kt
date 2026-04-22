package vn.vietlife.easyimporter.defaultimpl

import com.alibaba.excel.context.AnalysisContext
import vn.vietlife.easyimporter.ExcelImportAnalysisEventListener
import vn.vietlife.easyimporter.ExcelImportRowValidator
import vn.vietlife.easyimporter.ExcelImportSuccessHandler
import vn.vietlife.easyimporter.dto.ExcelImportCellError

class DefaultPageReadRowListener<T : Any>(
    validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
    successList: MutableList<T>,
    errors: MutableList<ExcelImportCellError>,
    private val successHandler: ExcelImportSuccessHandler<T>,
    //-1 sẽ lấy all
    private val batchSize: Int = -1,
) : ExcelImportAnalysisEventListener<T>(
    validator,
    successList,
    errors,
) {

    private var cachedDataList: MutableList<T> = if (batchSize > 0) ArrayList(batchSize) else mutableListOf()


    override fun invoke(
        data: T,
        context: AnalysisContext,
        validator: ExcelImportRowValidator<T>,
        errors: MutableList<ExcelImportCellError>,
        successList: MutableList<T>,
    ) {
        val rowIndex = context.readRowHolder().rowIndex
        val businessErrors = validator.validate(data, rowIndex, context)

        if (businessErrors.isEmpty()) {
            cachedDataList.add(data)
            successList.add(data)
        } else {
            errors.addAll(businessErrors)
        }

        // Chỉ xử lý batch nếu batchSize > 0
        if (batchSize > 0 && cachedDataList.size >= batchSize) {
            sendToConsumer(successList)
        }
    }


    override fun doAfterAllAnalysed(
        context: AnalysisContext,
        validator: ExcelImportRowValidator<T>,
        successList: MutableList<T>,
        errors: MutableList<ExcelImportCellError>,
    ) {
        sendToConsumer(successList)
    }

    private fun sendToConsumer(successList: MutableList<T>) {
        if (cachedDataList.isNotEmpty()) {
            try {
                successHandler.handle(cachedDataList)
            } finally {
                if (batchSize > 0) {
                    successList.removeAll(cachedDataList) // Clear để giải phóng RAM cho All list
                    cachedDataList = ArrayList(batchSize)
                }
            }
        }
    }
}