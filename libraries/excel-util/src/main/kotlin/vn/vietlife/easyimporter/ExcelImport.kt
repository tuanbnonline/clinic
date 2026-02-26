package vn.vietlife.easyimporter

import com.alibaba.excel.EasyExcel
import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.event.AnalysisEventListener
import com.alibaba.excel.exception.ExcelDataConvertException
import com.alibaba.excel.metadata.data.ReadCellData
import org.slf4j.LoggerFactory
import java.io.InputStream


class ExcelImport<T : Any>(
    private val clazz: Class<T>,
    private val validator: ExcelImportRowValidator<T> = AnnotationRowValidator(),
    private val successHandler: ExcelImportSuccessHandler<T>,
    private val errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(clazz),
) : ExcelImportService<T> {

    private val logger = LoggerFactory.getLogger(ExcelImport::class.java)


    override fun import(
        file: ByteArray,
        sheetName: String,
    ): ExcelImportResult<out T> {
        return importBase(file.inputStream(), sheetName = sheetName)
    }

    override fun import(
        file: ByteArray,
        sheetIdx: Int,
    ): ExcelImportResult<out T> {
        return importBase(file.inputStream(), sheetIdx = sheetIdx)

    }

    override fun import(
        inputStream: InputStream,
        sheetName: String,
    ): ExcelImportResult<out T> {
        return importBase(inputStream, sheetName = sheetName)

    }

    override fun import(
        inputStream: InputStream,
        sheetIdx: Int,
    ): ExcelImportResult<out T> {
        return importBase(inputStream, sheetIdx = sheetIdx)
    }

    private fun importBase(
        file: InputStream,
        sheetName: String? = null,
        sheetIdx: Int? = null,
    ): ExcelImportResult<out T> {
        val successList = mutableListOf<T>()
        val errors = mutableListOf<ExcelImportCellError>()

        val listener = object : AnalysisEventListener<T>() {

            override fun invoke(data: T, context: AnalysisContext) {

                val rowIndex = context.readRowHolder().rowIndex

                val businessErrors = validator.validate(data, rowIndex, context)
                errors.addAll(businessErrors)

                if (businessErrors.isEmpty()) {
                    successList.add(data)
                }
            }

            override fun onException(
                exception: Exception,
                context: AnalysisContext,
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

            override fun doAfterAllAnalysed(context: AnalysisContext) {}
        }

        EasyExcel.read(file, clazz, listener)
            .run {
                if (sheetIdx != null) {
                    this.sheet(sheetIdx)
                } else {
                    this.sheet(sheetName)
                }
            }
            .doRead()

        val errorFile = if (errors.isNotEmpty()) {
            errorWriter.writeError(successList, errors, file)
        } else null

        if (errors.isEmpty()) {
            successHandler.handle(successList)
        }

        return ExcelImportResult(successList, errors, errorFile)


    }


}