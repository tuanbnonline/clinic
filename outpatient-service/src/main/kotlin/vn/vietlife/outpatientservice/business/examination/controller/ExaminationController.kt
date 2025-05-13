package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewDTO
import vn.vietlife.outpatientservice.business.examination.service.ExamOverviewService
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/examination")
class ExaminationController(
    private val registerServiceService: RegisterServiceService,
    private val examService: ExamService,
    private val examOverviewService: ExamOverviewService
) {

    @GetMapping("/search")
    fun search(): BaseResponse {
        return BaseResponse(examService.search())
    }

    @GetMapping("/register/code")
    fun getByCode(registerCode: String): BaseResponse {
        return BaseResponse(registerServiceService.findByCode(registerCode))
    }

    @GetMapping("/overview")
    fun getOverview(examId: Long): BaseResponse {
        return BaseResponse(examOverviewService.findByExam(examId))
    }

    @PostMapping("/overview")
    fun saveOverview(examId: Long, @RequestBody examOverview: ExamOverviewDTO): BaseResponse {
        return BaseResponse(examOverviewService.saveOverview(examId, examOverview))
    }

    @PostMapping("/prescribed")
    fun savePrescribedService(@RequestBody prescribedServices: List<PrescribedService>): BaseResponse {
        return BaseResponse(registerServiceService.saveRegisterService(prescribedServices))
    }

}