package vn.vietlife.outpatientservice.business.import

import org.springframework.stereotype.Component
import vn.vietlife.easyimporter.*

@Component
class ExcelImportFactory(
) {
    fun <T : Any> create(
        clazz: Class<T>,
        successHandler: ExcelImportSuccessHandler<T>,
        validator: ExcelImportRowValidator<T> = AnnotationRowValidator(),
        errorWriter: ExcelImportErrorFileWriter<T> = DefaultExcelImportErrorFileWriter(clazz),
    ): ExcelImport<T> {
        return ExcelImport(
            clazz = clazz,
            validator = validator,
            successHandler = successHandler,
            errorWriter = errorWriter,
        )
    }
}