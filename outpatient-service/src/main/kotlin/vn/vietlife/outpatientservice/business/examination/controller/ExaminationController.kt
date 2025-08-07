package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.examination.dto.request.AdditionalSpecialtyRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamConclusionRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamSurveyDTO
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolDetail
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuideline
import vn.vietlife.outpatientservice.business.examination.service.*
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.outpatientservice.business.register.service.RegisterService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.payload.FeignResponse

@RestController
@RequestMapping("/api/v1/examination")
class ExaminationController(
    private val registerService: RegisterService,
    private val registerServiceService: RegisterServiceService,
    private val examService: ExamService,
    private val examOverviewService: ExamOverviewService,
    private val examConclusionService: ExamConclusionService,
    private val examConsumableService: ExamConsumableService,
    private val examProtocolService: ExamProtocolService,
    private val examNursingService: ExamNursingService,
    private val adminClient: AdminClient,
    private val examProtocolGuidelineService: ExamProtocolGuidelineService,
    private val examinationService: ExaminationService,
    private val registerOrderService: RegisterOrderService,
) {

    @GetMapping("/search")
    fun search() = BaseResponse(examService.search())

    @GetMapping("/register/code")
    fun getByCode(registerCode: String) = BaseResponse(registerService.findOutpatientVisitByCode(registerCode))

    @PostMapping("/{examId}/survey")
    fun saveSurvey(@PathVariable examId: Long, @RequestBody examSurvey: ExamSurveyDTO): FeignResponse<Nothing> {
        val examSurveyResponse = adminClient.saveExamSurveyResponse(
            examSurvey.surveyResponseId,
            mapOf(
                "examId" to examId,
                "registerId" to examSurvey.registerId,
                "patientId" to examSurvey.patientId,
            )
        )
        if (examSurveyResponse.status == HttpStatus.OK.value()) {
            adminClient.saveSurveyResponseAnswers(examSurvey.surveyResponseId, examSurvey.answers.map {
                mapOf(
                    "customText" to it.customText,
                    "optionId" to it.optionId,
                    "questionId" to it.questionId,
                )
            })
        }
        return examSurveyResponse
    }

    @GetMapping("/{examId}/survey")
    fun getSurvey(@PathVariable examId: Long, registerId: Long, patientId: Long) =
        adminClient.getSurveyByRegisterExamPatient(registerId, examId, patientId)

    @GetMapping("/{examId}/overview")
    fun getOverview(@PathVariable examId: Long) = BaseResponse(examOverviewService.findByExam(examId))

    @PostMapping("/{examId}/overview")
    fun saveOverview(@PathVariable examId: Long, @RequestBody examOverview: ExamOverviewResponse) =
        BaseResponse(examOverviewService.saveOverview(examId, examOverview))

    @GetMapping("/{examId}/conclusion")
    fun getConclusion(@PathVariable examId: Long) = BaseResponse(examConclusionService.findByExam(examId))

    @PostMapping("/{examId}/conclusion")
    fun saveConclusion(
        @PathVariable examId: Long,
        @RequestBody examConclusionRequest: ExamConclusionRequest
    ) = BaseResponse(examConclusionService.saveConclusion(examId, examConclusionRequest))

    @GetMapping("/{examId}/consumables")
    fun getConsumables(@PathVariable examId: Long, pageable: Pageable) =
        BaseResponse(examConsumableService.findByExam(examId, pageable))

    @PostMapping("/{examId}/consumables")
    fun saveConsumable(
        @PathVariable examId: Long,
        @RequestBody examConsumableRequest: List<ExamPrescriptionConsumableRequest>
    ) = BaseResponse(examConsumableService.saveExamPrescriptionConsumable(examId, examConsumableRequest))

    @DeleteMapping("/{examId}/consumables/{consumableDetailId}")
    fun deleteConsumable(
        @PathVariable examId: Long, @PathVariable consumableDetailId: Long,
    ) = BaseResponse(examConsumableService.deleteExamPrescriptionConsumable(examId, consumableDetailId))

    @GetMapping("/{examId}/protocol/{protocolId}")
    fun getProtocolDetail(@PathVariable examId: Long, @PathVariable protocolId: Long) =
        BaseResponse(examProtocolService.getExamProtocolDetails(examId, protocolId))

    @PostMapping("/{examId}/protocol/{protocolId}")
    fun saveProtocolDetail(
        @PathVariable examId: Long,
        @PathVariable protocolId: Long,
        @RequestBody examProtocolDetails: List<ExamProtocolDetail>
    ) = BaseResponse(examProtocolService.saveExamProtocolDetails(examId, protocolId, examProtocolDetails))

    @GetMapping("/{examId}/guideline/{protocolId}")
    fun getProtocolGuideline(@PathVariable examId: Long, @PathVariable protocolId: Long) =
        BaseResponse(examProtocolGuidelineService.getExamProtocolGuideline(examId, protocolId))

    @PostMapping("/{examId}/guideline/{protocolId}")
    fun saveProtocolGuideline(
        @PathVariable examId: Long,
        @PathVariable protocolId: Long,
        @RequestBody examProtocolGuideline: ExamProtocolGuideline
    ) = BaseResponse(examProtocolGuidelineService.saveExamProtocolGuideline(examId, protocolId, examProtocolGuideline))

    @PostMapping("/{examId}/prescribed")
    fun savePrescribedServices(
        registerId: Long,
        @PathVariable examId: Long,
        @RequestBody prescribedServices: List<PrescribedService>
    ) = BaseResponse(registerServiceService.savePrescribedServices(registerId, examId, prescribedServices))

    @GetMapping("/{examId}/prescribed")
    fun getPrescribedServices(registerId: Long, @PathVariable examId: Long) =
        BaseResponse(registerServiceService.getPrescribedServices(registerId, examId))

    @GetMapping("/{examId}/nursing")
    fun getNursing(@PathVariable examId: Long) = BaseResponse(examNursingService.getExamNursing(examId))

    @PostMapping("/{examId}/nursing")
    fun saveNursing(
        @PathVariable examId: Long,
        registerId: Long,
        @RequestBody examNursingResponse: ExamNursingResponse
    ) = BaseResponse(examNursingService.saveNursing(registerId, examId, examNursingResponse))

    @GetMapping("/{registerId}/register-orders-histories")
    fun getRegisterOrders(@PathVariable registerId: Long) =
        BaseResponse(registerOrderService.getRegisterOrderHistories(registerId))

    @GetMapping("/{patientId}/medicine-histories")
    fun getPrescriptionHistories(@PathVariable patientId: Long) =
        BaseResponse(examinationService.getPrescriptionHistories(patientId))

    @GetMapping("/{registerId}/fee-histories")
    fun getFeeHistories(@PathVariable registerId: Long) =
        BaseResponse(registerService.getFeeHistories(registerId))

    @GetMapping("/{patientId}/exam-histories")
    fun getExamHistories(@PathVariable patientId: Long) =
        BaseResponse(examService.getExamHistories(patientId))

    @PostMapping("/{registerId}/additional-specialities/{examId}")
    fun saveAdditionalSpecialties(
        @PathVariable registerId: Long,
        @PathVariable examId: Long,
        @RequestBody additionalSpecialty: List<AdditionalSpecialtyRequest>
    ) = BaseResponse(examinationService.saveAdditionalSpecialties(registerId, examId, additionalSpecialty))

    @PostMapping("/{examId}/switch-department")
    fun switchDepartment(
        @PathVariable examId: Long,
        @RequestBody department: Map<String, Any>
    ) = BaseResponse(examService.switchExamDepartment(examId, (department["departmentId"] as? Number)?.toLong()!!))
}