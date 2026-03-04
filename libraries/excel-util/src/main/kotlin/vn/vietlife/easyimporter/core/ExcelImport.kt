package vn.vietlife.easyimporter.core

import com.alibaba.excel.EasyExcel
import vn.vietlife.easyimporter.BaseExcelImportService
import vn.vietlife.easyimporter.ExcelImportErrorFileWriter
import vn.vietlife.easyimporter.ExcelImportRowValidator
import vn.vietlife.easyimporter.ExcelImportSuccessHandler
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportErrorFileWriter
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportSuccessHandler
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportValidator
import vn.vietlife.easyimporter.dto.ExcelImportCellError
import vn.vietlife.easyimporter.dto.ExcelImportResult
import java.io.InputStream

class ExcelImport<T : Any>(
    private val clazz: Class<T>,
    private val validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
    private val successHandler: ExcelImportSuccessHandler<T> = DefaultExcelImportSuccessHandler(clazz),
    private val errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(clazz),
) : BaseExcelImportService<T>() {


    override fun import(
        inputStream: InputStream,
        sheetName: String,
    ): ExcelImportResult<T> {
        return importBase(inputStream, sheetName = sheetName)
    }

    override fun import(
        inputStream: InputStream,
        sheetIdx: Int,
    ): ExcelImportResult<T> {
        return importBase(inputStream, sheetIdx = sheetIdx)
    }

    private fun importBase(
        file: InputStream,
        sheetName: String? = null,
        sheetIdx: Int? = null,
    ): ExcelImportResult<T> {
        val successList = mutableListOf<T>()
        val errors = mutableListOf<ExcelImportCellError>()

        val listener = ReadRowListener(
            clazz = clazz,
            validator = validator,
            successHandler = successHandler,
            errorWriter = errorWriter,
            errors = errors,
            successList = successList,
        )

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

    companion object {
        fun <T : Any> create(
            clazz: Class<T>,
            successHandler: ExcelImportSuccessHandler<T> = DefaultExcelImportSuccessHandler(clazz),
            validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
            errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(clazz),
        ): ExcelImport<T> {
            return ExcelImport(
                clazz = clazz,
                validator = validator,
                successHandler = successHandler,
                errorWriter = errorWriter,
            )
        }

        fun <T : Any> builder(clazz: Class<T>): Builder<T> {
            return Builder(clazz)
        }
    }

    class Builder<T : Any>(
        private val clazz: Class<T>,
    ) {
        private var validator: ExcelImportRowValidator<T>? = null
        private var successHandler: ExcelImportSuccessHandler<T>? = null
        private var errorWriter: ExcelImportErrorFileWriter<T>? = null


        fun validator(validator: ExcelImportRowValidator<T>) = apply {
            this.validator = validator
        }

        fun successHandler(handler: ExcelImportSuccessHandler<T>) = apply {
            this.successHandler = handler
        }

        fun errorWriter(errorWriter: ExcelImportErrorFileWriter<T>) = apply {
            this.errorWriter = errorWriter
        }

        fun build(): ExcelImport<T> {

            return ExcelImport(
                clazz = clazz,
                validator = validator ?: DefaultExcelImportValidator(),
                successHandler = successHandler ?: DefaultExcelImportSuccessHandler(clazz),
                errorWriter = errorWriter ?: DefaultExcelImportErrorFileWriter(clazz),
            )
        }
    }


}