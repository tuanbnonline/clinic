package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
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
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(surgeryReportService.getByIdDetail(id))

    @GetMapping("detail")
    fun getByServiceResultProcedureId(@RequestParam serviceResultProcedureId: UUID) = BaseResponse(
        surgeryReportService.getByServiceResultProcedureId(serviceResultProcedureId)
    )

    @PostMapping
    fun createSurgeryReport(@ModelAttribute request: SurgeryReportRequest) =
        BaseResponse(surgeryReportService.createSurgeryReport(request))

    @PutMapping("/{id}")
    fun updateSurgeryReport(@PathVariable id: UUID, @ModelAttribute request: SurgeryReportRequest) =
        BaseResponse(surgeryReportService.updateSurgeryReport(id, request))
}