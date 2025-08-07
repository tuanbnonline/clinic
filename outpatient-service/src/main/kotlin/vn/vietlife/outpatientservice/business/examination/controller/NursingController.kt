package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.examination.service.ExamNursingService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/nursing")
class NursingController(
    private val examNursingService: ExamNursingService,
) {
    @PatchMapping("/{examNursingId}/complete")
    fun completeNursing(registerId: Long, examId: Long, @PathVariable examNursingId: Long) =
        BaseResponse(examNursingService.completeNursing(registerId, examId, examNursingId))

}