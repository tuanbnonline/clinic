package vn.vietlife.reportservice.paraclinical.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.paraclinical.service.LabTestResultReportService
import vn.vietlife.reportservice.paraclinical.service.ServiceResultReportService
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

    @PostMapping("/function-test/register/{registerId}")
    fun getResultFunctionTestByRegisterId(@PathVariable registerId: UUID) =
        serviceResultReportService.exportPdfResultFunctionTestsByRegisterId(registerId)
            .toPdfResponse("ThamDoChucNang")

    @PostMapping("/radiology/{resultRadiologyId}")
    fun getResultRadiology(@PathVariable resultRadiologyId: UUID) =
        serviceResultReportService.exportPdfResultRadiology(resultRadiologyId).toPdfResponse("ChanDoanHinhAnh")

    @PostMapping("/radiology/register/{registerId}")
    fun getResultRadiologyByRegisterId(@PathVariable registerId: UUID) =
        serviceResultReportService.exportPdfResultRadiologyByRegisterId(registerId).toPdfResponse("ChanDoanHinhAnh")

    //PHIEU IN MIEN DICH, NUOC TIEU, HUYET HOC, SINH HOA, DI NGUYEN
    @PostMapping("/lab/{resultHeaderId}")
    fun findTestResultByResultHeaderId(@PathVariable resultHeaderId: UUID): Any? {
        return labTestResultReportService.exportPdfTestResultByResultHeaderId(resultHeaderId)
    }

    @PostMapping("/lab/register/{registerId}")
    fun findTestResultByRegisterId(@PathVariable registerId: UUID) =
        labTestResultReportService.exportPdfRoutineTestResultByRegisterId(registerId)
}