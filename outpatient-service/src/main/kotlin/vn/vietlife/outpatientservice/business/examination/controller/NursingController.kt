package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.examination.service.ExamNursingService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/nursing")
class NursingController(
    private val examNursingService: ExamNursingService,
) {
    @GetMapping("/{nursingId}")
    fun getNursing(@PathVariable nursingId: Long) = BaseResponse(examNursingService.getNursing(nursingId))

    @GetMapping("/{nursingId}/register-exam-patient")
    fun getRegisterExamPatient(@PathVariable nursingId: Long) =
        BaseResponse(examNursingService.getRegisterExamPatientByNursing(nursingId))

    @PatchMapping("/{examNursingId}/complete")
    fun completeNursing(registerId: Long, examId: Long, @PathVariable examNursingId: Long) =
        BaseResponse(examNursingService.completeNursing(registerId, examId, examNursingId))
}