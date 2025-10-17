package vn.vietlife.importer.jxls.reader.sample

import org.apache.poi.openxml4j.exceptions.InvalidFormatException
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.multipart.MultipartFile
import org.xml.sax.SAXException
import vn.vietlife.importer.function_interface.SetScalarValueForEntity
import vn.vietlife.importer.function_interface.SetScalarValueForListEntity
import vn.vietlife.importer.jxls.reader.ExcelImportResponse
import vn.vietlife.importer.jxls.reader.ExcelImporter
import vn.vietlife.importer.jxls.reader.ReadImportResponse
import java.io.IOException
import java.util.*

@Service
class Sample : SetScalarValueForEntity<Any>, SetScalarValueForListEntity<Any> {
    private final val headerRowKey: String = "headerRow"
    private final val offsetKey: String = "offset"

    fun importDomesticAgreement(@ModelAttribute file: MultipartFile): ResponseEntity<Any> {
        val result = importExcel(file)
        if (result is ByteArray) {
            val fileType = Objects.requireNonNull(file.originalFilename)?.substring(
                file.originalFilename!!.lastIndexOf(".")
            )
            val files = result as ByteArray
            return ResponseEntity.badRequest()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.name + fileType)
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
            { excel: MultipartFile -> this.importAgreementExtent(excel) },
            ImportDomesticAgreementConstants.AGREEMENT_EXTENT_HEADER,
            ImportDomesticAgreementConstants.AGREEMENT_EXTENT_IMPORT[headerRowKey] as Int,
            ImportDomesticAgreementConstants.AGREEMENT_EXTENT_IMPORT[offsetKey] as Int,
            null,
            this,
            AgreementComponent.AGREEMENT_EXTENT,
            5
        )
    }

    @Throws(IOException::class, InvalidFormatException::class, SAXException::class)
    private fun importAgreementExtent(excel: MultipartFile): ReadImportResponse<List<Any>> {
        val model: MutableMap<String, Any> = HashMap()
        val listAgreementExtentDTO: List<Any> = ArrayList()
        model["agreementExtents"] = listAgreementExtentDTO
        return ExcelImporter.importExcel(
            excel.inputStream,
            "domestic/agreement/agreement-extent.xml",
            model,
            listAgreementExtentDTO
        )
    }


    override fun setScalarValueForEntity(result: ReadImportResponse<Any>, enumType: Enum<*>?) {
        TODO("Not yet implemented")
    }

    override fun setScalarValueForListEntity(result: ReadImportResponse<List<Any>>, enumType: Enum<*>?) {
        TODO("Not yet implemented")
    }

}