package vn.vietlife.outpatientservice.business.import

import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.easyimporter.ExcelImportSuccessHandler
import vn.vietlife.easyimporter.core.ExcelImport

@RestController()
@RequestMapping("import/test")
class ControllerTest(
    private val successHandler: ExcelImportSuccessHandler<ImportTestDTO>,
) {
    @PostMapping
    fun importTest(@RequestPart file: MultipartFile): Any? {
        return ResponseEntity.ok()
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=import_error.xlsx"
            )
            .contentType(
                MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
            )
            .body(
                ExcelImport.builder(ImportTestDTO::class.java)
                    .successHandler(successHandler)
                    .build()
                    .import(file.bytes).errorFile
//                testImport.create(
//                    clazz = ImportTestDTO::class.java,
//                    successHandler = successHandler,
//
//                    ).import(file.bytes).errorFile
            )
    }
}