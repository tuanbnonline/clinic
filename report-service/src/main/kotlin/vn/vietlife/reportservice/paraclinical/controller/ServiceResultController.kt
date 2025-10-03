package vn.vietlife.reportservice.paraclinical.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.paraclinical.service.ServiceResultReportService
import java.util.*

@RestController
@RequestMapping("/api/v1/print/service-result")
class ServiceResultController(
    private val serviceResultReportService: ServiceResultReportService,
) {
    @PostMapping("/function-test/{resultHeaderId}")
    fun getResultFunctionTest(@PathVariable resultHeaderId: UUID): ResponseEntity<ByteArray> {
        return serviceResultReportService.exportPdfResultFunctionTest().toPdfResponse("function-test")
    }

    @PostMapping("/radiology/{resultRadiologyId}")
    fun getResultRadiology(@PathVariable resultRadiologyId: UUID): ResponseEntity<ByteArray> {
        return serviceResultReportService.exportPdfResultRadiology(resultRadiologyId).toPdfResponse("function-test")
    }
}