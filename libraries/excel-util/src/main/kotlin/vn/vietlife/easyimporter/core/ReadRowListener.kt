package vn.vietlife.easyimporter.core

import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.event.AnalysisEventListener
import com.alibaba.excel.exception.ExcelDataConvertException
import com.alibaba.excel.metadata.data.ReadCellData
import org.slf4j.LoggerFactory
import vn.vietlife.easyimporter.ExcelImportErrorFileWriter
import vn.vietlife.easyimporter.ExcelImportRowValidator
import vn.vietlife.easyimporter.ExcelImportSuccessHandler
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportErrorFileWriter
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportSuccessHandler
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportValidator
import vn.vietlife.easyimporter.dto.ExcelImportCellError
import vn.vietlife.easyimporter.utils.getCellRawValue

class ReadRowListener<T : Any>(
    private val clazz: Class<T>,
    private val validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
    private val successHandler: ExcelImportSuccessHandler<T> = DefaultExcelImportSuccessHandler(clazz),
    private val errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(clazz),

    private val errors: MutableList<ExcelImportCellError> = mutableListOf(),
    private val successList: MutableList<T> = mutableListOf(),
) : AnalysisEventListener<T>() {

    private val logger = LoggerFactory.getLogger(ReadRowListener::class.java)

    override fun invoke(data: T, context: AnalysisContext) {
        val rowIndex = context.readRowHolder().rowIndex

        val businessErrors = validator.validate(data, rowIndex, context)
        errors.addAll(businessErrors)

        if (businessErrors.isEmpty()) {
            successList.add(data)
        }
    }

    override fun onException(exception: Exception, context: AnalysisContext) {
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

    override fun doAfterAllAnalysed(context: AnalysisContext) {
    }
}