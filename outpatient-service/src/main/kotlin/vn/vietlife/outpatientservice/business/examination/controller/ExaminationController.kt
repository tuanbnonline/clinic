package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamConclusionRequest
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewDTO
import vn.vietlife.outpatientservice.business.examination.service.ExamConclusionService
import vn.vietlife.outpatientservice.business.examination.service.ExamNursingService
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
    private val examConclusionService: ExamConclusionService,
    private val examNursingService: ExamNursingService
) {

    @GetMapping("/search")
    fun search(): BaseResponse {
        return BaseResponse(examService.search())
    }

    @GetMapping("/register/code")
    fun getByCode(registerCode: String): BaseResponse {
        return BaseResponse(registerService.findOutpatientVisitByCode(registerCode))
    }

    @GetMapping("/{examId}/overview")
    fun getOverview(@PathVariable examId: Long): BaseResponse {
        return BaseResponse(examOverviewService.findByExam(examId))
    }

    @PostMapping("/{examId}/overview")
    fun saveOverview(@PathVariable examId: Long, @RequestBody examOverview: ExamOverviewDTO): BaseResponse {
        return BaseResponse(examOverviewService.saveOverview(examId, examOverview))
    }

    @GetMapping("/{examId}/conclusion")
    fun getConclusion(@PathVariable examId: Long): BaseResponse {
        return BaseResponse(examConclusionService.findByExam(examId))
    }

    @PostMapping("/{examId}/conclusion")
    fun saveConclusion(
        @PathVariable examId: Long,
        @RequestBody examConclusionRequest: ExamConclusionRequest
    ): BaseResponse {
        return BaseResponse(examConclusionService.saveConclusion(examId, examConclusionRequest))
    }

    @PostMapping("/{examId}/prescribed")
    fun savePrescribedServices(
        registerId: Long,
        @PathVariable examId: Long,
        @RequestBody prescribedServices: List<PrescribedService>
    ): BaseResponse {
        return BaseResponse(registerServiceService.savePrescribedServices(registerId, examId, prescribedServices))
    }

    @GetMapping("/{examId}/prescribed")
    fun getPrescribedServices(registerId: Long, @PathVariable examId: Long): BaseResponse {
        return BaseResponse(registerServiceService.getPrescribedServices(registerId, examId))
    }

    @GetMapping("/{examId}/nursing")
    fun getNursing(@PathVariable examId: Long): BaseResponse {
        return BaseResponse(examNursingService.getNursing(examId))
    }

    @PostMapping("/{examId}/nursing")
    fun saveNursing(
        @PathVariable examId: Long,
        registerId: Long,
        @RequestBody examNursingResponse: ExamNursingResponse
    ): BaseResponse {
        return BaseResponse(examNursingService.saveNursing(registerId, examId, examNursingResponse))
    }
}