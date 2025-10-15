package vn.vietlife.importer.jxls.reader

import jakarta.validation.ConstraintViolation
import jakarta.validation.Valid
import jakarta.validation.Validation
import jakarta.validation.Validator
import org.apache.commons.beanutils.converters.BigDecimalConverter
import org.apache.commons.beanutils.converters.BooleanConverter
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.openxml4j.exceptions.InvalidFormatException
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.jxls.reader.*
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import org.springframework.web.multipart.MultipartFile
import org.xml.sax.SAXException
import vn.vietlife.importer.converters.InstantConverter
import vn.vietlife.importer.converters.LocalDateConverter
import vn.vietlife.importer.converters.LocalDateTimeConverter
import vn.vietlife.importer.converters.YearConverter
import vn.vietlife.importer.function_interface.ImportExcelFuncForEntity
import vn.vietlife.importer.function_interface.ImportExcelFuncForListEntity
import vn.vietlife.importer.function_interface.SetScalarValueForEntity
import vn.vietlife.importer.function_interface.SetScalarValueForListEntity
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Year
import java.util.*

class ExcelImporter(
) {
    companion object {
        private val validator: Validator = Validation.buildDefaultValidatorFactory().validator


        //Doc file excel tra ve ReadImportResponse
        @Throws(IOException::class, InvalidFormatException::class, SAXException::class)
        fun <T> importExcel(
            excel: InputStream?,
            template: String,
            model: Map<String, Any?>?,
            returnObject: T,
        ): ReadImportResponse<T> {
            val resource: Resource = ClassPathResource("xml-import-config/$template")
            val inXml = resource.inputStream
            val readStatus: XLSReadStatus = importExcel(inXml, excel, model)
            return ReadImportResponse(returnObject, readStatus, model)
        }

        @Throws(IOException::class, InvalidFormatException::class, SAXException::class)
        fun <T> validateImportFileForListEntity(
            file: MultipartFile, func: ImportExcelFuncForListEntity<T>,
            mapHeader: Map<String, HeaderNameCoordinates?>, headerRow: Int, offset: Int, fileName: String?,
            setFunc: SetScalarValueForListEntity<T>, enumType: Enum<*>?,
            sheetIdx: Int,
        ): ExcelImportResponse<List<T>> {
//        val isValidForm = validateFileFormat(file, headerRow, fileName, sheetIdx)
//        if (!isValidForm) {
//            val byteArr = file.bytes
//            WorkbookFactory.create(ByteArrayInputStream(byteArr)).use { workbook ->
//                val output = ByteArrayOutputStream()
//                ErrorImportResponse.setTopRightCellErrorMessage(workbook, headerRow, sheetIdx)
//                workbook.write(output)
//                return ExcelImportResponse(
//                    false, null, output.toByteArray()
//                )
//            }
//        }
            val result: ReadImportResponse<List<T>> = func.importExcelFunc(file)
            result.model
            setFunc.setScalarValueForListEntity(result, enumType)
            val dataErrors: List<Set<ConstraintViolation<T>>> = validateDataForListEntity(result.model)
            var errors: List<ErrorImportResponse> =
                (result.readStatus.readMessages as List<XLSReadMessage>)
                    .map { e: XLSReadMessage -> ErrorImportResponse(e.message, e.exception) }
            errors = errors.filter { e: ErrorImportResponse -> e.message != null }
            val readOk =
                errors.isEmpty() && dataErrors.all { obj: Set<ConstraintViolation<T>> -> obj.isEmpty() }
            file.inputStream.use { inputStream ->
                ByteArrayOutputStream().use { output ->
                    if (readOk) {
                        setFunc.applyValueForListEntity(result.model, enumType)
                        return ExcelImportResponse(
                            true,
                            result,
                            inputStream.readAllBytes()
                        )
                    }
                    val fileType = Objects.requireNonNull(file.originalFilename)
                        ?.substring(file.originalFilename!!.lastIndexOf(".") + 1)
                    val workbook = if (fileType == "xls") HSSFWorkbook(inputStream) else XSSFWorkbook(inputStream)
                    val sheet = workbook.getSheetAt(sheetIdx)
                    ErrorImportResponse.setAllCellImportErrorMessage(errors, sheet, mapHeader)
                    ErrorImportResponse.setAllCellDataErrorMessage(dataErrors, sheet, headerRow, mapHeader, offset)
                    workbook.write(output)
                    return ExcelImportResponse(
                        false,
                        result,
                        output.toByteArray()
                    )
                }
            }
        }


        @Throws(IOException::class, InvalidFormatException::class, SAXException::class)
        fun <T> validateImportFileForEntity(
            file: MultipartFile, func: ImportExcelFuncForEntity<T>,
            mapHeader: Map<String, HeaderNameCoordinates?>, headerRow: Int, offset: Int,
            setFunc: SetScalarValueForEntity<T>?, enumType: Enum<*>?,
            sheetIdx: Int,
        ): ExcelImportResponse<T> {
            val result: ReadImportResponse<T> = func.importExcelFunc(file)
            val dataErrors: List<Set<ConstraintViolation<T?>>> =
                mutableListOf(validateDataForEntity(result.model))
            var errors: List<ErrorImportResponse> =
                (result.readStatus.readMessages as List<XLSReadMessage>).map { e: XLSReadMessage ->
                    ErrorImportResponse(
                        e.message,
                        e.exception
                    )
                }
            errors = errors.filter { e: ErrorImportResponse -> e.message != null }
            val readOk =
                errors.isEmpty() == true && dataErrors.all { obj: Set<ConstraintViolation<T?>> -> obj.isEmpty() }
            file.inputStream.use { inputStream ->
                ByteArrayOutputStream().use { output ->
                    if (readOk) {
                        return ExcelImportResponse(
                            true,
                            result,
                            inputStream.readAllBytes()
                        )
                    }
                    val fileType = Objects.requireNonNull(file.originalFilename)
                        ?.substring(file.originalFilename!!.lastIndexOf(".") + 1)
                    val workbook = if (fileType == "xls") HSSFWorkbook(inputStream) else XSSFWorkbook(inputStream)
                    val sheet = workbook.getSheetAt(sheetIdx)
                    ErrorImportResponse.setAllCellImportErrorMessage(errors, sheet, mapHeader)
                    ErrorImportResponse.setAllCellDataErrorMessage(dataErrors, sheet, headerRow, mapHeader, offset)
                    workbook.write(output)
                    return ExcelImportResponse(
                        false,
                        result,
                        output.toByteArray()
                    )
                }
            }
        }

//    @Throws(IOException::class)
//    private fun validateFileFormat(file: MultipartFile, headerRow: Int, fileName: String?, sheetIdx: Int): Boolean {
//        if (fileName == null) return true
//        val byteArr = file.bytes
//        WorkbookFactory.create(ByteArrayInputStream(byteArr)).use { workbook ->
//            val sheet = workbook.getSheetAt(sheetIdx)
//            var isMatchTemplate = true
//            val resource: Resource = ClassPathResource("jxls/$fileName")
//            XSSFWorkbook(FileInputStream(resource.file)).use { workbookTemplate ->
//                val sheetTemplate: Sheet = workbookTemplate.getSheetAt(sheetIdx)
//                if (!ExcelHelpers.rowsAreEqual(sheetTemplate.getRow(headerRow), sheet.getRow(headerRow))) {
//                    isMatchTemplate = false
//                }
//            }
//            return isMatchTemplate
//        }
//    }

        fun <T> validateDataForListEntity(model: List<T>?): List<Set<ConstraintViolation<T>>> {
            return model?.map { e: T -> validator.validate(e) } ?: emptyList()
        }

        fun <T> validateDataForEntity(@Valid model: T): Set<ConstraintViolation<T>> {
            return validator.validate(model)
        }

        @Throws(IOException::class, SAXException::class, InvalidFormatException::class)
        fun importExcel(inputXml: InputStream?, inputXls: InputStream?, model: Map<String, Any?>?): XLSReadStatus {
            ReaderConfig.getInstance().isSkipErrors = true
            val mainReader = ReaderBuilder.buildFromXML(inputXml)

            mainReader.convertUtilsBeanProvider.convertUtilsBean.register(DateConverter(), Date::class.java)
            mainReader.convertUtilsBeanProvider.convertUtilsBean.register(InstantConverter(), Instant::class.java)
            mainReader.convertUtilsBeanProvider.convertUtilsBean.register(LocalDateConverter(), LocalDate::class.java)
            mainReader.convertUtilsBeanProvider.convertUtilsBean.register(
                LocalDateTimeConverter(),
                LocalDateTime::class.java
            )
            mainReader.convertUtilsBeanProvider.convertUtilsBean.register(BooleanConverter(), Boolean::class.java)
            mainReader.convertUtilsBeanProvider.convertUtilsBean.register(BigDecimalConverter(), BigDecimal::class.java)
            mainReader.convertUtilsBeanProvider.convertUtilsBean.register(YearConverter(), Year::class.java)

            return mainReader.read(inputXls, model)
        }
    }

}