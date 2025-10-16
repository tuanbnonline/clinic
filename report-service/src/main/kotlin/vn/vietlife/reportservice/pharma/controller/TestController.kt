package vn.vietlife.reportservice.pharma.controller

import org.apache.poi.openxml4j.exceptions.InvalidFormatException
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import org.xml.sax.SAXException
import vn.vietlife.importer.function_interface.SetScalarValueForListEntity
import vn.vietlife.importer.jxls.reader.ExcelImportResponse
import vn.vietlife.importer.jxls.reader.ExcelImporter
import vn.vietlife.importer.jxls.reader.ReadImportResponse
import vn.vietlife.importer.jxls.reader.sample.AgreementComponent
import vn.vietlife.importer.jxls.reader.sample.FileType
import vn.vietlife.importer.jxls.reader.sample.ImportDomesticAgreementConstants
import java.io.ByteArrayInputStream
import java.io.IOException
import java.util.*

@RestController
@RequestMapping("test")
class TestController : SetScalarValueForListEntity<Any> {

    private final val headerRowKey: String = "headerRow"
    private final val offsetKey: String = "offset"

    @PostMapping()
    fun importDomesticAgreement(@ModelAttribute request: FileRequest): ResponseEntity<Any> {
        val result = importExcel(request.file)
        if (result is ByteArray) {
            val fileType = Objects.requireNonNull(request.file.originalFilename)?.substring(
                request.file.originalFilename!!.lastIndexOf(".")
            )
            val files = result as ByteArray
            return ResponseEntity.badRequest()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + request.file.name + fileType)
                .contentType(MediaType.parseMediaType(FileType.getMimeType(fileType)))
                .body(files)
        } else {
            return ResponseEntity.ok("OK")
        }
    }

    fun importExcel(file: MultipartFile): Any? {
        //Gia hạn hợp đồng
        //recheck extentType in excel file
        val agreementExtents = validateImportAgreementExtent(file)
        if (agreementExtents.status == true) {
            //Lưu vao db
//            val result: List<AreaReturnRuleDTO> =
//                areaReturnRules.getResult().getModel().stream().map { e -> e as AreaReturnRuleDTO }
//                    .collect(Collectors.toList<T>())
//            areaReturnRuleService.create(result, agreementId)
            return "OK"
        } else {
            //Nem ra exception voi file loi
            return agreementExtents.returnFile
        }
    }


    @Throws(IOException::class, InvalidFormatException::class, SAXException::class)
    private fun validateImportAgreementExtent(importFile: MultipartFile): ExcelImportResponse<List<Any>> {
        return ExcelImporter.validateImportFileForListEntity(
            importFile,
            { excel: MultipartFile -> this.importTest(excel) },
            ImportDomesticAgreementConstants.AGREEMENT_EXTENT_HEADER,
            ImportDomesticAgreementConstants.AGREEMENT_EXTENT_IMPORT[headerRowKey] as Int,
            ImportDomesticAgreementConstants.AGREEMENT_EXTENT_IMPORT[offsetKey] as Int,
            null,
            this,
            AgreementComponent.AGREEMENT_EXTENT,
            0
        )
    }

    @Throws(IOException::class, InvalidFormatException::class, SAXException::class)
    private fun importTest(excel: MultipartFile): ReadImportResponse<List<Any>> {
        val model = mutableMapOf<String, Any?>()
        val testDTOs: MutableList<TestDTO> = mutableListOf()
        model["testDTOs"] = testDTOs
        val bytes = excel.bytes
        val inputStream = ByteArrayInputStream(bytes)
        return ExcelImporter.importExcel(
            inputStream,
            "TestImport.xml",
            model,
            testDTOs
        )
    }

    override fun setScalarValueForListEntity(result: ReadImportResponse<List<Any>>, enumType: Enum<*>?) {
        println("OK")
    }

}

data class TestDTO(
    var field1: Int? = null,
    var field2: String? = null,
    var field3: String? = null,
    var field4: String? = null,
) {

}

data class FileRequest(
    var file: MultipartFile,
)