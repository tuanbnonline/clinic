package vn.vietlife.easyimporter

import com.alibaba.excel.EasyExcel
import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.event.AnalysisEventListener


class ExcelImport<T : Any>(
    private val clazz: Class<T>,
    private val validator: ExcelImportRowValidator<T>,
    private val successHandler: ExcelImportSuccessHandler<T>,
    private val errorWriter: ExcelImportErrorFileWriter<T>,
) : ExcelImportService<T> {
    override fun import(
        file: ByteArray,
        sheetName: String,
    ): ExcelImportResult<out T> {
        return importBase(file, sheetName = sheetName)
    }

    override fun import(
        file: ByteArray,
        sheetIdx: Int,
    ): ExcelImportResult<out T> {
        return importBase(file, sheetIdx = sheetIdx)

    }

    private fun importBase(
        file: ByteArray,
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

                val rowIndex = context.readRowHolder()?.rowIndex ?: return
                val columnIndex =
                    context.readRowHolder()?.cellMap?.keys?.firstOrNull() ?: 0

                errors.add(
                    ExcelImportCellError(
                        rowIndex,
                        columnIndex,
                        exception.message ?: "Format error"
                    )
                )
            }

            override fun doAfterAllAnalysed(context: AnalysisContext) {}
        }

        EasyExcel.read(file.inputStream(), clazz, listener)
            .run {
                if (sheetIdx != null) {
                    this.sheet(sheetIdx)
                } else {
                    this.sheet(sheetName)
                }
            }
            .doRead()

        val errorFile = if (errors.isNotEmpty()) {
            errorWriter.write(successList, errors)
        } else null

        if (errors.isEmpty()) {
            successHandler.handle(successList)
        }

        return ExcelImportResult(successList, errors, errorFile)


    }


}