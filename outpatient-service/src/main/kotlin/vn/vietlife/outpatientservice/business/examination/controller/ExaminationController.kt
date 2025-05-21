package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConclusionDTO
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewDTO
import vn.vietlife.outpatientservice.business.examination.service.ExamConclusionService
import vn.vietlife.outpatientservice.business.examination.service.ExamOverviewService
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.service.RegisterService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/examination")
class ExaminationController(
    private val registerService: RegisterService,
    private val registerServiceService: RegisterServiceService,
    private val examService: ExamService,
    private val examOverviewService: ExamOverviewService,
    private val examConclusionService: ExamConclusionService
) {

    @GetMapping("/search")
    fun search(): BaseResponse {
        return BaseResponse(examService.search())
    }

    @GetMapping("/register/code")
    fun getByCode(registerCode: String): BaseResponse {
        return BaseResponse(registerService.findOutpatientVisitByCode(registerCode))
    }

    @GetMapping("/overview")
    fun getOverview(examId: Long): BaseResponse {
        return BaseResponse(examOverviewService.findByExam(examId))
    }

    @PostMapping("/overview")
    fun saveOverview(examId: Long, @RequestBody examOverview: ExamOverviewDTO): BaseResponse {
        return BaseResponse(examOverviewService.saveOverview(examId, examOverview))
    }

    @GetMapping("/conclusion")
    fun getConclusion(examId: Long): BaseResponse {
        return BaseResponse(examConclusionService.findByExam(examId))
    }

    @PostMapping("/conclusion")
    fun saveConclusion(examId: Long, @RequestBody examConclusion: ExamConclusionDTO): BaseResponse {
        return BaseResponse(examConclusionService.saveConclusion(examId, examConclusion))
    }

    @PostMapping("/prescribed")
    fun savePrescribedServices(
        registerId: Long,
        examId: Long,
        @RequestBody prescribedServices: List<PrescribedService>
    ): BaseResponse {
        return BaseResponse(registerServiceService.savePrescribedServices(registerId, examId, prescribedServices))
    }

    @GetMapping("/prescribed")
    fun getPrescribedServices(registerId: Long, examId: Long): BaseResponse {
        return BaseResponse(registerServiceService.getPrescribedServices(registerId, examId))
    }

}