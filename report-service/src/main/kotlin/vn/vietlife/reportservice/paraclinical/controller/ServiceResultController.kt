package vn.vietlife.reportservice.paraclinical.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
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

    @PostMapping("/function-test/result-header/{resultHeaderId}")
    fun getResultFunctionTestByResultHeader(@PathVariable resultHeaderId: UUID) =
        serviceResultReportService.exportPdfResultFunctionTestByResultHeaderId(resultHeaderId)
            .toPdfResponse("ThamDoChucNang")


    @PostMapping("/function-test/register/{registerId}")
    fun getResultFunctionTestByRegisterId(@PathVariable registerId: UUID) =
        serviceResultReportService.exportPdfResultFunctionTestsByRegisterId(registerId)
            .toPdfResponse("ThamDoChucNang")


    @PostMapping("/radiology/{resultRadiologyId}")
    fun getResultRadiology(@PathVariable resultRadiologyId: UUID) =
        serviceResultReportService.exportPdfResultRadiology(resultRadiologyId).toPdfResponse("ChanDoanHinhAnh")

    @PostMapping("/radiology/result-header/{resultHeaderId}")
    fun getResultRadiologyByResultHeader(@PathVariable resultHeaderId: UUID) =
        serviceResultReportService.exportPdfResultRadiologyByResultHeader(resultHeaderId)
            .toPdfResponse("ChanDoanHinhAnh")


    @PostMapping("/radiology/register/{registerId}")
    fun getResultRadiologyByRegisterId(@PathVariable registerId: UUID) =
        serviceResultReportService.exportPdfResultRadiologyByRegisterId(registerId).toPdfResponse("ChanDoanHinhAnh")

//    @PostMapping("/lab/{resultHeaderId}")
//    fun findTestResultByResultHeaderId(@PathVariable resultHeaderId: UUID): Any? {
//        return labTestResultReportService.exportPdfTestResultByResultHeaderId(resultHeaderId)
//    }

    @PostMapping("/lab/{resultHeaderId}/{resultHeaderStatus}")
    fun findTestResultByResultHeaderId(@PathVariable resultHeaderId: UUID, @PathVariable resultHeaderStatus: ClsServiceResultHeaderStatus): Any? {
        return labTestResultReportService.exportPdfTestResultByResultHeaderId(resultHeaderId, resultHeaderStatus)
    }

//    @PostMapping("{registerId}/lab/routine")
//    fun findRoutineTestResultByRegisterId(@PathVariable registerId: UUID): Any? {
//        return labTestResultReportService.exportPdfRoutineTestResultRegisterId(registerId)
//    }
//
//    @PostMapping("/lab/{resultHeaderId}/routine")
//    fun findRoutineTestResultInTestId(@PathVariable resultHeaderId: UUID, @RequestBody testIds: List<UUID>): Any? {
//        return labTestResultReportService.exportPdfRoutineTestResultInTestId(resultHeaderId, testIds)
//    }
//
//    @PostMapping("/lab/register/{registerId}")
//    fun findTestResultByRegisterId(@PathVariable registerId: UUID) =
//        labTestResultReportService.exportPdfTestResultByRegisterId(registerId)

    @PostMapping("{registerId}/lab/routine/{resultHeaderStatus}")
    fun findRoutineTestResultByRegisterId(@PathVariable registerId: UUID, @PathVariable resultHeaderStatus: ClsServiceResultHeaderStatus): Any? {
        return labTestResultReportService.exportPdfRoutineTestResultRegisterId(registerId, resultHeaderStatus)
    }

    @PostMapping("/lab/{resultHeaderId}/routine/{resultHeaderStatus}")
    fun findRoutineTestResultInTestId(@PathVariable resultHeaderId: UUID, @RequestBody testIds: List<UUID>, @PathVariable resultHeaderStatus: ClsServiceResultHeaderStatus): Any? {
        return labTestResultReportService.exportPdfRoutineTestResultInTestId(resultHeaderId, testIds, resultHeaderStatus)
    }

    @PostMapping("/lab/register/{registerId}/{resultHeaderStatus}")
    fun findTestResultByRegisterId(@PathVariable registerId: UUID, @PathVariable resultHeaderStatus: ClsServiceResultHeaderStatus) =
        labTestResultReportService.exportPdfTestResultByRegisterId(registerId, resultHeaderStatus)
}