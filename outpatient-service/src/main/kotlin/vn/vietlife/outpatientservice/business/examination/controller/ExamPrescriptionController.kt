package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.examination.service.ExamPrescriptionService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/exam-pres")
class ExamPrescriptionController(
    private val examPrescriptionService: ExamPrescriptionService,
) {

    @GetMapping("/search-detail")
    fun searchDetail(@RequestParam patientId: UUID, @RequestParam storageId: UUID): BaseResponse {
        return BaseResponse(examPrescriptionService.searchDetail(patientId, storageId))
    }

}