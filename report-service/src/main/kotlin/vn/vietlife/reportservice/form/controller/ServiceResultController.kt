package vn.vietlife.reportservice.form.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.service.ServiceResultReportService

@RestController
@RequestMapping("/api/v1/service-result")
class ServiceResultController(
    private val serviceResultReportService: ServiceResultReportService,
) {
    @GetMapping("/function-test")
    fun getResultFunctionTest(): ResponseEntity<ByteArray> {
        return serviceResultReportService.exportPdfResultFunctionTest().toPdfResponse("function-test")
    }

    @GetMapping("/radiology")
    fun getResultRadiology(): ResponseEntity<ByteArray> {
        return serviceResultReportService.exportPdfResultRadiology().toPdfResponse("function-test")
    }
}