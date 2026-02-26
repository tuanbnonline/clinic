package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.examination.service.ExamPrescriptionService
import vn.vietlife.utils.feign.dto.request.outpatient.ExamPrescriptionFeignRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/exam-prescription")
class ExamPrescriptionController(
    private val examPrescriptionService: ExamPrescriptionService,
) {

    @GetMapping("/search-detail")
    fun searchDetail(@RequestParam patientId: UUID, @RequestParam storageId: UUID) =
        BaseResponse(examPrescriptionService.searchDetail(patientId, storageId))

    @PostMapping("/by-register-service")
    fun createExamPresByRegisterService(@RequestBody request: ExamPrescriptionFeignRequest) =
        BaseResponse(examPrescriptionService.createExamPresByRegisterService(request))

    @PostMapping("cancel")
    fun cancelExamPrescriptions(@RequestBody examPrescriptionIds: List<UUID>) =
        BaseResponse(examPrescriptionService.cancelExamPrescription(examPrescriptionIds))

    @GetMapping("/by-code/details")
    fun getDetailByCode(presCode:String) = BaseResponse(
        examPrescriptionService.getDetailByCode(presCode)
    )
}