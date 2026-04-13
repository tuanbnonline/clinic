package vn.vietlife.easyimporter.core

import com.alibaba.excel.EasyExcel
import vn.vietlife.easyimporter.*
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportErrorFileWriter
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportSuccessHandler
import vn.vietlife.easyimporter.defaultimpl.DefaultExcelImportValidator
import vn.vietlife.easyimporter.defaultimpl.DefaultReadRowListener
import vn.vietlife.easyimporter.dto.ExcelImportCellError
import vn.vietlife.easyimporter.dto.ExcelImportResult
import java.io.InputStream

class ExcelImport<T : Any>(
    private val clazz: Class<T>,
    private val validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
    private val successHandler: ExcelImportSuccessHandler<T> = DefaultExcelImportSuccessHandler(),
    private val errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(clazz),
    private val listenerProvider: ExcelImportListenerProvider<T> = ExcelImportListenerProvider { successList, errors ->
        DefaultReadRowListener(validator, successList, errors)
    },
) : BaseExcelImportService<T>() {

    override fun import(inputStream: InputStream, sheetName: String) = importBase(inputStream, sheetName = sheetName)

    override fun import(inputStream: InputStream, sheetIdx: Int) = importBase(inputStream, sheetIdx = sheetIdx)

    private fun importBase(
        file: InputStream,
        sheetName: String? = null,
        sheetIdx: Int? = null,
    ): ExcelImportResult<T> {
        val successList = mutableListOf<T>()
        val errors = mutableListOf<ExcelImportCellError>()
        val listener = listenerProvider.provide(successList, errors)

        EasyExcel.read(file, clazz, listener).run {
            if (sheetIdx != null) {
                this.sheet(sheetIdx)
            } else {
                this.sheet(sheetName)
            }
        }.doRead()

        val errorFile = if (errors.isNotEmpty()) {
            errorWriter.writeError(successList, errors, file)
        } else null

        if (errors.isEmpty()) {
            successHandler.handle(successList)
        }

        return ExcelImportResult(successList, errors, errorFile)

    }

    companion object {
        inline fun <reified T : Any> create(
            successHandler: ExcelImportSuccessHandler<T> = DefaultExcelImportSuccessHandler(),
            validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
            errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(T::class.java),
            listenerProvider: ExcelImportListenerProvider<T> = ExcelImportListenerProvider { successList, errors ->
                DefaultReadRowListener(validator, successList, errors)
            },
        ) = ExcelImport(
            clazz = T::class.java,
            successHandler = successHandler,
            validator = validator,
            errorWriter = errorWriter,
            listenerProvider = listenerProvider
        )

        fun <T : Any> create(
            clazz: Class<T>,
            successHandler: ExcelImportSuccessHandler<T> = DefaultExcelImportSuccessHandler(),
            validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator(),
            errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(clazz),
            listenerProvider: ExcelImportListenerProvider<T> = ExcelImportListenerProvider { successList, errors ->
                DefaultReadRowListener(validator, successList, errors)
            },
        ): ExcelImport<T> {
            return ExcelImport(
                clazz = clazz,
                validator = validator,
                successHandler = successHandler,
                errorWriter = errorWriter,
                listenerProvider = listenerProvider,
            )
        }

        fun <T : Any> builder(clazz: Class<T>): Builder<T> {
            return Builder(clazz)
        }
    }

    class Builder<T : Any>(
        private val clazz: Class<T>,
    ) {
        private var validator: ExcelImportRowValidator<T> = DefaultExcelImportValidator()
        private var successHandler: ExcelImportSuccessHandler<T> = DefaultExcelImportSuccessHandler()
        private var errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(clazz)
        private var listenerProvider: ExcelImportListenerProvider<T> =
            ExcelImportListenerProvider { successList, errors ->
                DefaultReadRowListener(validator, successList, errors)
            }


        fun validator(validator: ExcelImportRowValidator<T>) = apply { this.validator = validator }

        fun successHandler(handler: ExcelImportSuccessHandler<T>) = apply { this.successHandler = handler }

        fun errorWriter(errorWriter: ExcelImportErrorFileWriter<T>) = apply { this.errorWriter = errorWriter }

        fun readListener(provider: ExcelImportListenerProvider<T>) = apply { this.listenerProvider = provider }


        fun build(): ExcelImport<T> {
            return create(
                clazz = clazz,
                validator = validator,
                successHandler = successHandler,
                errorWriter = errorWriter,
                listenerProvider = listenerProvider
            )
        }
    }


}