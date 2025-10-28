package vn.vietlife.reportservice.paraclinical.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.paraclinical.service.LabTestResultReportService
import vn.vietlife.reportservice.paraclinical.service.ServiceResultReportService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/print/service-result")
class ServiceResultController(
    private val serviceResultReportService: ServiceResultReportService,
    val labTestResultReportService: LabTestResultReportService
) {
    @PostMapping("/function-test/{resultFunctionTestId}")
    fun getResultFunctionTest(@PathVariable resultFunctionTestId: UUID) =
        serviceResultReportService.exportPdfResultFunctionTest(resultFunctionTestId)
            .toPdfResponse("ThamDoChucNang")

    @PostMapping("/radiology/{resultRadiologyId}")
    fun getResultRadiology(@PathVariable resultRadiologyId: UUID): ResponseEntity<ByteArray> {
        return serviceResultReportService.exportPdfResultRadiology(resultRadiologyId).toPdfResponse("ChanDoanHinhAnh")
    }

    //PHIEU IN MIEN DICH, NUOC TIEU, HUYET HOC, SINH HOA
    @GetMapping("/routine/{resultHeaderId}/print")
    fun findTestResultByResultHeaderId(@PathVariable resultHeaderId: UUID): Any? {
        return BaseResponse(labTestResultReportService.findRoutineTestResultByResultHeaderId(resultHeaderId))
    }
    fun getResultRadiology(@PathVariable resultRadiologyId: UUID) =
        serviceResultReportService.exportPdfResultRadiology(resultRadiologyId).toPdfResponse("ChanDoanHinhAnh")
}