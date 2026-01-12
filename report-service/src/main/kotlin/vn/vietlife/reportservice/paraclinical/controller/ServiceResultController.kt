package vn.vietlife.reportservice.paraclinical.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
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

    @PostMapping("/radiology/{resultRadiologyId}")
    fun getResultRadiology(@PathVariable resultRadiologyId: UUID) =
        serviceResultReportService.exportPdfResultRadiology(resultRadiologyId).toPdfResponse("ChanDoanHinhAnh")

    @PostMapping("/lab/{resultHeaderId}")
    fun findTestResultByResultHeaderId(@PathVariable resultHeaderId: UUID): Any? {
        return labTestResultReportService.exportPdfTestResultByResultHeaderId(resultHeaderId)
    }

    @PostMapping("{registerId}/lab/routine")
    fun findRoutineTestResultByRegisterId(@PathVariable registerId: UUID): Any? {
        return labTestResultReportService.exportPdfRoutineTestResultRegisterId(registerId)
    }

    @PostMapping("/lab/{resultHeaderId}/routine")
    fun findRoutineTestResultInTestId(@PathVariable resultHeaderId: UUID, @RequestBody testIds: List<UUID>): Any? {
        return labTestResultReportService.exportPdfRoutineTestResultInTestId(resultHeaderId, testIds)
    }

    @PostMapping("/lab/register/{registerId}")
    fun findTestResultByRegisterId(@PathVariable registerId: UUID) =
        labTestResultReportService.exportPdfTestResultByRegisterId(registerId)
}