package vn.vietlife.outpatientservice.business.examination.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.examination.dto.request.*
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamSurveyDTO
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionManualDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuidelineEntity
import vn.vietlife.outpatientservice.business.examination.service.*
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.service.PatientService
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.outpatientservice.business.register.service.RegisterService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.feign.common.CustomerClient
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.string.toUuidOrNull
import java.util.*

@RestController
@RequestMapping("/api/v1/examination")
class ExaminationController(
    private val registerService: RegisterService,
    private val registerServiceService: RegisterServiceService,
    private val examService: ExamService,
    private val examOverviewService: ExamOverviewService,
    private val examConclusionService: ExamConclusionService,
    private val examPrescriptionManualService: ExamPrescriptionManualService,
    private val examConsumableService: ExamConsumableService,
    private val examProtocolService: ExamProtocolService,
    private val examNursingService: ExamNursingService,
    private val customerClient: CustomerClient,
    private val examProtocolGuidelineService: ExamProtocolGuidelineService,
    private val examinationService: ExaminationService,
    private val registerOrderService: RegisterOrderService,
    private val patientService: PatientService,
) {
    @GetMapping("/search")
    fun search(examinationSearch: ExaminationSearch, pageable: Pageable) =
        BaseResponse(examService.search(examinationSearch, pageable))

    @GetMapping("/register/code")
    fun getByRegisterCode(registerCode: String) = BaseResponse(registerService.findOutpatientVisitByCode(registerCode))

    @PutMapping("/{examId}/doctor")
    fun assignDoctor(@PathVariable examId: UUID) = BaseResponse(examService.assignDoctor(examId))

    @PostMapping("/{examId}/survey")
    fun saveSurvey(
        @PathVariable examId: UUID,
        @RequestBody examSurvey: ExamSurveyDTO,
    ): BaseResponse<Map<String, Any?>> {
        val exam = examService.findById(examId)
        if (exam.hasSurvey != examSurvey.hasSurvey) {
            exam.hasSurvey = examSurvey.hasSurvey
            examService.saveExam(exam)
        }
        var examSurveyResponse: Map<String, Any?>? = mapOf()

        if (examSurvey.hasSurvey) {
            if (examSurvey.surveyResponseId == null) {
                val patient = patientService.findById(examSurvey.patientId)
                val savedSurveyResponse = customerClient.saveSurveyResponseAnswers(
                    mapOf(
                        "surveyId" to examSurvey.surveyId,
                        "customerName" to patient.fullName,
                        "phoneNumber" to patient.phoneNumber,
                        "answers" to examSurvey.answers.map {
                            mapOf(
                                "customText" to it.customText,
                                "optionId" to it.optionId,
                                "questionId" to it.questionId,
                            )
                        }
                    ))

                if (savedSurveyResponse.status == 200) {
                    val savedExamSurveyResponse = customerClient.saveExamSurveyResponse(
                        (savedSurveyResponse.data?.get("id") as String).toUuidOrNull(),
                        examSurvey.hasSurvey,
                        mapOf(
                            "examId" to examId,
                            "registerId" to examSurvey.registerId,
                            "patientId" to examSurvey.patientId
                        )
                    )
                    if (savedExamSurveyResponse.status == 200) {
                        examSurveyResponse = savedExamSurveyResponse.data!!
                    }
                }
            } else {
                val savedExamSurveyResponse = customerClient.saveExamSurveyResponse(
                    examSurvey.surveyResponseId,
                    examSurvey.hasSurvey,
                    mapOf(
                        "examId" to examId,
                        "registerId" to examSurvey.registerId,
                        "patientId" to examSurvey.patientId
                    )
                )
                if (savedExamSurveyResponse.status == 200) {
                    examSurveyResponse = savedExamSurveyResponse.data!!
                    customerClient.saveSurveyResponseAnswers(examSurvey.surveyResponseId, examSurvey.answers.map {
                        mapOf(
                            "customText" to it.customText,
                            "optionId" to it.optionId,
                            "questionId" to it.questionId,
                        )
                    })
                }
            }
        } else {
            val savedExamSurveyResponse = customerClient.saveExamSurveyResponse(
                null,
                examSurvey.hasSurvey,
                mapOf(
                    "examId" to examId,
                    "registerId" to examSurvey.registerId,
                    "patientId" to examSurvey.patientId
                )
            )
            if (savedExamSurveyResponse.status == 200) {
                examSurveyResponse = savedExamSurveyResponse.data
            }
        }

        return BaseResponse(examSurveyResponse)
    }

    @GetMapping("/{examId}/survey")
    fun getSurvey(@PathVariable examId: UUID, registerId: UUID, patientId: UUID) =
        customerClient.getSurveyByRegisterExamPatient(registerId, examId, patientId)

    @GetMapping("/{examId}/overview")
    fun getOverview(@PathVariable examId: UUID) = BaseResponse(examOverviewService.findByExam(examId))

    @PostMapping("/{examId}/overview")
    fun saveOverview(@PathVariable examId: UUID, @RequestBody examOverview: ExamOverviewResponse) =
        BaseResponse(examOverviewService.saveOverview(examId, examOverview))

    @GetMapping("/{examId}/conclusion")
    fun getConclusion(@PathVariable examId: UUID) = BaseResponse(examConclusionService.findByExam(examId))

    @PostMapping("/{examId}/conclusion")
    fun saveConclusion(
        @PathVariable examId: UUID,
        @RequestBody examConclusionRequest: ExamConclusionRequest,
    ) = BaseResponse(examConclusionService.saveConclusion(examId, examConclusionRequest))

    @GetMapping("/{examId}/prescription-manual/details")
    fun getPrescriptionManualDetails(@PathVariable examId: UUID) =
        BaseResponse(examPrescriptionManualService.findPrescriptionManualDetailByExamId(examId))

    @PostMapping("/{examId}/prescription-manual/details")
    fun savePrescriptionManualDetail(
        @PathVariable examId: UUID,
        @RequestBody examPrescriptionManualDetailEntity: ExamPrescriptionManualDetailEntity,
    ) = BaseResponse(
        examPrescriptionManualService.savePrescriptionManualDetail(
            examId,
            examPrescriptionManualDetailEntity
        )
    )

    @DeleteMapping("/{examId}/prescription-manual/details/{examPrescriptionDetailId}")
    fun deletePrescriptionManualDetail(
        @PathVariable examId: UUID,
        @PathVariable examPrescriptionDetailId: UUID,
    ) = BaseResponse(examPrescriptionManualService.deletePrescriptionManualDetail(examPrescriptionDetailId))

    @GetMapping("/{examId}/consumables")
    fun getConsumables(@PathVariable examId: UUID, pageable: Pageable) =
        BaseResponse(examConsumableService.findByExam(examId, pageable))

    @PostMapping("/{examId}/consumables")
    fun saveConsumable(
        @PathVariable examId: UUID,
        @RequestBody examConsumableRequest: List<ExamPrescriptionConsumableRequest>,
    ) = BaseResponse(examConsumableService.saveExamPrescriptionConsumable(examId, examConsumableRequest))

    @DeleteMapping("/{examId}/consumables/{consumableDetailId}")
    fun deleteConsumable(
        @PathVariable examId: UUID, @PathVariable consumableDetailId: UUID,
    ) = BaseResponse(examConsumableService.deleteExamPrescriptionConsumable(examId, consumableDetailId))

    @GetMapping("/{examId}/protocol/{protocolId}")
    fun getProtocolDetail(@PathVariable examId: UUID, @PathVariable protocolId: UUID) =
        BaseResponse(examProtocolService.getExamProtocolDetails(examId, protocolId))

    @PostMapping("/{examId}/protocol/{protocolId}")
    fun saveProtocolDetail(
        @PathVariable examId: UUID,
        @PathVariable protocolId: UUID,
        @RequestBody examProtocolDetails: List<ExamProtocolDetailEntity>,
    ) = BaseResponse(examProtocolService.saveExamProtocolDetails(examId, protocolId, examProtocolDetails))

    @GetMapping("/{examId}/guideline/{protocolId}")
    fun getProtocolGuideline(@PathVariable examId: UUID, @PathVariable protocolId: UUID) =
        BaseResponse(examProtocolGuidelineService.getExamProtocolGuideline(examId, protocolId))

    @PostMapping("/{examId}/guideline/{protocolId}")
    fun saveProtocolGuideline(
        @PathVariable examId: UUID,
        @PathVariable protocolId: UUID,
        @RequestBody examProtocolGuideline: ExamProtocolGuidelineEntity,
    ) = BaseResponse(examProtocolGuidelineService.saveExamProtocolGuideline(examId, protocolId, examProtocolGuideline))

    @PostMapping("/{examId}/prescribed")
    fun savePrescribedServices(
        registerId: UUID,
        @PathVariable examId: UUID,
        @RequestBody prescribedServices: List<PrescribedService>,
    ) = BaseResponse(registerServiceService.savePrescribedServices(registerId, examId, prescribedServices))

    @GetMapping("/{examId}/prescribed")
    fun getPrescribedServices(registerId: UUID, @PathVariable examId: UUID) =
        BaseResponse(registerServiceService.getPrescribedServices(registerId, examId))

    @GetMapping("/{examId}/register-order-test")
    fun getTestRegisterOrders(registerId: UUID, @PathVariable examId: UUID) =
        BaseResponse(registerOrderService.getTestRegisterOrders(registerId, examId))

    @GetMapping("/{examId}/nursing")
    fun getNursing(@PathVariable examId: UUID) = BaseResponse(examNursingService.getExamNursing(examId))

    @PostMapping("/{examId}/nursing")
    fun saveNursing(
        @PathVariable examId: UUID,
        registerId: UUID,
        @RequestBody examNursingResponse: ExamNursingResponse,
    ) = BaseResponse(examNursingService.saveNursing(registerId, examId, examNursingResponse))

    @GetMapping("/{registerId}/register-orders-histories")
    fun getRegisterOrders(@PathVariable registerId: UUID) =
        BaseResponse(registerOrderService.getRegisterOrderHistories(registerId))

    @GetMapping("/{patientId}/medicine-histories")
    fun getPrescriptionHistories(@PathVariable patientId: UUID) =
        BaseResponse(examinationService.getPrescriptionHistories(patientId))

    @GetMapping("/by-register/medicine-histories")
    fun getPrescriptionHistoriesByRegister(searchModel: PrescriptionHistoriesByRegisterSearch, pageable: Pageable) =
        BaseResponse(examinationService.getPrescriptionHistoriesByRegister(searchModel, pageable))

    @GetMapping("/{registerId}/fee-histories")
    fun getFeeHistories(@PathVariable registerId: UUID) =
        BaseResponse(registerService.getFeeHistories(registerId))

    @GetMapping("/{patientId}/exam-histories")
    fun getExamHistories(@PathVariable patientId: UUID) =
        BaseResponse(examService.getExamHistories(patientId))

    @PostMapping("/{registerId}/additional-specialities/{examId}")
    fun saveAdditionalSpecialties(
        @PathVariable registerId: UUID,
        @PathVariable examId: UUID,
        @RequestBody additionalSpecialty: List<AdditionalSpecialtyRequest>,
    ) = BaseResponse(examinationService.saveAdditionalSpecialties(registerId, examId, additionalSpecialty))

    @PostMapping("/{examId}/switch-department")
    fun switchDepartment(
        @PathVariable examId: UUID,
        @RequestBody department: Map<String, Any>,
    ) = BaseResponse(
        examService.switchExamDepartment(
            examId,
            (department["departmentId"] as? String)?.toUuidOrNull()!!
        )
    )

    @PatchMapping("/{examId}/cancel")
    fun cancelExam(
        @PathVariable examId: UUID,
        cancelReason: String,
    ) = BaseResponse(examService.cancelExam(examId, cancelReason))

    @GetMapping("/export")
    fun export(examinationSearch: ExaminationSearch,
               response: HttpServletResponse
    ) = examService.exportJdbcStreaming(examinationSearch, response)

    @GetMapping("/by-register/medicine-histories/export")
    fun exportMedicalHistoryLookupPrescription(searchModel: PrescriptionHistoriesByRegisterSearch, response: HttpServletResponse) =
        examinationService.exportJdbcStreaming(searchModel, response)
}