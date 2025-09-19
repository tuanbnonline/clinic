package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.paraclinicalservice.business.dto.request.SurgeryReportRequest
import vn.vietlife.paraclinicalservice.business.service.SurgeryReportService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/surgery-report")
class SurgeryReportController(
    private val surgeryReportService: SurgeryReportService,
) {

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse = BaseResponse(surgeryReportService.getByIdDetail(id))

    @GetMapping("detail")
    fun getByServiceResultProcedureId(@RequestParam serviceResultProcedureId: UUID): BaseResponse = BaseResponse(
        surgeryReportService.getByServiceResultProcedureId(serviceResultProcedureId)
    )

    @PostMapping
    fun createSurgeryReport(@ModelAttribute request: SurgeryReportRequest): BaseResponse =
        BaseResponse(surgeryReportService.createSurgeryReport(request))

    @PutMapping("/{id}")
    fun updateSurgeryReport(@PathVariable id: UUID, @ModelAttribute request: SurgeryReportRequest): BaseResponse =
        BaseResponse(surgeryReportService.updateSurgeryReport(id, request))
}