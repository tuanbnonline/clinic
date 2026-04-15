package vn.vietlife.easyimporter

import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.event.AnalysisEventListener
import com.alibaba.excel.exception.ExcelDataConvertException
import com.alibaba.excel.metadata.data.ReadCellData
import org.slf4j.LoggerFactory
import vn.vietlife.easyimporter.dto.ExcelImportCellError
import vn.vietlife.easyimporter.utils.getCellRawValue

abstract class ExcelImportAnalysisEventListener<T>(
    private val validator: ExcelImportRowValidator<T>,
    val successList: MutableList<T>,
    val errors: MutableList<ExcelImportCellError>,
) : AnalysisEventListener<T>() {

    private val logger = LoggerFactory.getLogger(ExcelImportAnalysisEventListener::class.java)

    abstract fun invoke(
        data: T,
        context: AnalysisContext,
        validator: ExcelImportRowValidator<T>,
        errors: MutableList<ExcelImportCellError>,
        successList: MutableList<T>,
    )

    open fun onException(
        exception: Exception?, context: AnalysisContext,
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

    open fun doAfterAllAnalysed(
        context: AnalysisContext,
        validator: ExcelImportRowValidator<T>,
        successList: MutableList<T>,
        errors: MutableList<ExcelImportCellError>,
    ) {

    }

    override fun invoke(data: T, context: AnalysisContext) {
        invoke(data, context, validator, errors, successList)
    }

    override fun onException(exception: Exception?, context: AnalysisContext) {
        onException(exception, context, validator, errors, successList)
    }

    override fun doAfterAllAnalysed(context: AnalysisContext) {
        doAfterAllAnalysed(context, validator, successList, errors)
    }
}