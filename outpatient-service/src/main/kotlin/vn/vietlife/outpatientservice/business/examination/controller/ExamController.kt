package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/exam")
class ExamController(
    private val examService: ExamService,
) {

    @GetMapping("/by-register-code")
    fun findByRegisterCode(registerCode: String): BaseResponse {
        return BaseResponse(examService.findByRegisterCode(registerCode))
    }
}