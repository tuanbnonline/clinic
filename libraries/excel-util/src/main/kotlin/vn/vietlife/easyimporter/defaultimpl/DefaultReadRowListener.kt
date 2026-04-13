package vn.vietlife.easyimporter.defaultimpl

import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.exception.ExcelDataConvertException
import com.alibaba.excel.metadata.data.ReadCellData
import org.slf4j.LoggerFactory
import vn.vietlife.easyimporter.ExcelImportAnalysisEventListener
import vn.vietlife.easyimporter.ExcelImportRowValidator
import vn.vietlife.easyimporter.dto.ExcelImportCellError
import vn.vietlife.easyimporter.utils.getCellRawValue

class DefaultReadRowListener<T : Any>(
    validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
    successList: MutableList<T>,
    errors: MutableList<ExcelImportCellError>,
) : ExcelImportAnalysisEventListener<T>(
    validator,
    successList,
    errors,
) {

    private val logger = LoggerFactory.getLogger(DefaultReadRowListener::class.java)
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

    override fun onException(
        exception: Exception?,
        context: AnalysisContext,
        validator: ExcelImportRowValidator<T>,
        errors: MutableList<ExcelImportCellError>,
        successList: MutableList<T>,
    ) {
        val readRowHolder = context.readRowHolder()
        val cellMap = (readRowHolder?.cellMap ?: emptyMap()) as Map<Int, ReadCellData<T>>
        val rowRawData = cellMap.map { getCellRawValue(it.value) }
        if (exception is ExcelDataConvertException) {
            val rowIndex = exception.rowIndex ?: return
            val columnIndex = exception.columnIndex ?: return

            errors.add(
                ExcelImportCellError(
                    rowIndex,
                    columnIndex,
                    exception.message ?: "ExcelDataConvertException",
                    cellRawData = getCellRawValue(cellMap[columnIndex]),
                    rowRawData = rowRawData
                )
            )

            logger.error(
                "Error at row {}, column {}: {}", exception.rowIndex, exception.columnIndex,
                exception.cellData.data
            )
        }
    }

//    override fun invoke(data: T, context: AnalysisContext) {
//        val rowIndex = context.readRowHolder().rowIndex
//
//        val businessErrors = validator.validate(data, rowIndex, context)
//        errors.addAll(businessErrors)
//
//        if (businessErrors.isEmpty()) {
//            successList.add(data)
//        }
//    }
//
//    override fun onException(exception: Exception, context: AnalysisContext) {
//        val readRowHolder = context.readRowHolder()
//        val cellMap = (readRowHolder?.cellMap ?: emptyMap()) as Map<Int, ReadCellData<T>>
//        val rowRawData = cellMap.map { getCellRawValue(it.value) }
//        if (exception is ExcelDataConvertException) {
//            val rowIndex = exception.rowIndex ?: return
//            val columnIndex = exception.columnIndex ?: return
//
//            errors.add(
//                ExcelImportCellError(
//                    rowIndex,
//                    columnIndex,
//                    exception.message ?: "ExcelDataConvertException",
//                    cellRawData = getCellRawValue(cellMap[columnIndex]),
//                    rowRawData = rowRawData
//                )
//            )
//
//            logger.error(
//                "Error at row {}, column {}: {}", exception.rowIndex, exception.columnIndex,
//                exception.cellData.data
//            )
//        }
//    }

    override fun doAfterAllAnalysed(context: AnalysisContext) {
    }
}