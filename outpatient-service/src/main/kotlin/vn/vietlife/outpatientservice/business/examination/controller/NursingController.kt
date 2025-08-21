package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.examination.service.ExamNursingService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/nursing")
class NursingController(
    private val examNursingService: ExamNursingService,
) {
    @GetMapping("/{nursingId}")
    fun getNursing(@PathVariable nursingId: UUID) = BaseResponse(examNursingService.getNursing(nursingId))

    @GetMapping("/{nursingId}/register-exam-patient")
    fun getRegisterExamPatient(@PathVariable nursingId: UUID) =
        BaseResponse(examNursingService.getRegisterExamPatientByNursing(nursingId))

    @PatchMapping("/{examNursingId}/complete")
    fun completeNursing(registerId: UUID, examId: UUID, @PathVariable examNursingId: UUID) =
        BaseResponse(examNursingService.completeNursing(registerId, examId, examNursingId))
}