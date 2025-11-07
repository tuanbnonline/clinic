package vn.vietlife.outpatientservice.business.examination.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.examination.dto.request.AdditionalSpecialtyRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.CancelExamRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamConclusionRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExaminationSearch
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamSurveyDTO
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionManualDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolDetail
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuideline
import vn.vietlife.outpatientservice.business.examination.service.ExamConclusionService
import vn.vietlife.outpatientservice.business.examination.service.ExamConsumableService
import vn.vietlife.outpatientservice.business.examination.service.ExamNursingService
import vn.vietlife.outpatientservice.business.examination.service.ExamOverviewService
import vn.vietlife.outpatientservice.business.examination.service.ExamPrescriptionManualService
import vn.vietlife.outpatientservice.business.examination.service.ExamProtocolGuidelineService
import vn.vietlife.outpatientservice.business.examination.service.ExamProtocolService
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.outpatientservice.business.examination.service.ExaminationService
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.service.PatientService
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.outpatientservice.business.register.service.RegisterService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.feign.AdminClient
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
    private val adminClient: AdminClient,
    private val examProtocolGuidelineService: ExamProtocolGuidelineService,
    private val examinationService: ExaminationService,
    private val registerOrderService: RegisterOrderService,
    private val patientService: PatientService,
) {

    @GetMapping("/search")
    fun search(examinationSearch: ExaminationSearch, pageable: Pageable) =
        BaseResponse(examService.search(examinationSearch, pageable))

    @GetMapping("/register/code")
    fun getByCode(registerCode: String) = BaseResponse(registerService.findOutpatientVisitByCode(registerCode))

    @PostMapping("/{examId}/survey")
    fun saveSurvey(
        @PathVariable examId: UUID,
        @RequestBody examSurvey: ExamSurveyDTO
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
                val savedSurveyResponse = adminClient.saveSurveyResponseAnswers(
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
                    val savedExamSurveyResponse = adminClient.saveExamSurveyResponse(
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
                val savedExamSurveyResponse = adminClient.saveExamSurveyResponse(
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
                    adminClient.saveSurveyResponseAnswers(examSurvey.surveyResponseId, examSurvey.answers.map {
                        mapOf(
                            "customText" to it.customText,
                            "optionId" to it.optionId,
                            "questionId" to it.questionId,
                        )
                    })
                }
            }
        } else {
            val savedExamSurveyResponse = adminClient.saveExamSurveyResponse(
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
        adminClient.getSurveyByRegisterExamPatient(registerId, examId, patientId)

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
        @RequestBody examConclusionRequest: ExamConclusionRequest
    ) = BaseResponse(examConclusionService.saveConclusion(examId, examConclusionRequest))

    @GetMapping("/{examId}/prescription-manual/details")
    fun getPrescriptionManualDetails(@PathVariable examId: UUID) =
        BaseResponse(examPrescriptionManualService.findPrescriptionManualDetailByExamId(examId))

    @PostMapping("/{examId}/prescription-manual/details")
    fun savePrescriptionManualDetail(
        @PathVariable examId: UUID,
        @RequestBody examPrescriptionManualDetailEntity: ExamPrescriptionManualDetailEntity
    ) = BaseResponse(
        examPrescriptionManualService.savePrescriptionManualDetail(
            examId,
            examPrescriptionManualDetailEntity
        )
    )

    @DeleteMapping("/{examId}/prescription-manual/details/{examPrescriptionDetailId}")
    fun deletePrescriptionManualDetail(
        @PathVariable examId: UUID,
        @PathVariable examPrescriptionDetailId: UUID
    ) = BaseResponse(examPrescriptionManualService.deletePrescriptionManualDetail(examPrescriptionDetailId))

    @GetMapping("/{examId}/consumables")
    fun getConsumables(@PathVariable examId: UUID, pageable: Pageable) =
        BaseResponse(examConsumableService.findByExam(examId, pageable))

    @PostMapping("/{examId}/consumables")
    fun saveConsumable(
        @PathVariable examId: UUID,
        @RequestBody examConsumableRequest: List<ExamPrescriptionConsumableRequest>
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
        @RequestBody examProtocolDetails: List<ExamProtocolDetail>
    ) = BaseResponse(examProtocolService.saveExamProtocolDetails(examId, protocolId, examProtocolDetails))

    @GetMapping("/{examId}/guideline/{protocolId}")
    fun getProtocolGuideline(@PathVariable examId: UUID, @PathVariable protocolId: UUID) =
        BaseResponse(examProtocolGuidelineService.getExamProtocolGuideline(examId, protocolId))

    @PostMapping("/{examId}/guideline/{protocolId}")
    fun saveProtocolGuideline(
        @PathVariable examId: UUID,
        @PathVariable protocolId: UUID,
        @RequestBody examProtocolGuideline: ExamProtocolGuideline
    ) = BaseResponse(examProtocolGuidelineService.saveExamProtocolGuideline(examId, protocolId, examProtocolGuideline))

    @PostMapping("/{examId}/prescribed")
    fun savePrescribedServices(
        registerId: UUID,
        @PathVariable examId: UUID,
        @RequestBody prescribedServices: List<PrescribedService>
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
        @RequestBody examNursingResponse: ExamNursingResponse
    ) = BaseResponse(examNursingService.saveNursing(registerId, examId, examNursingResponse))

    @GetMapping("/{registerId}/register-orders-histories")
    fun getRegisterOrders(@PathVariable registerId: UUID) =
        BaseResponse(registerOrderService.getRegisterOrderHistories(registerId))

    @GetMapping("/{patientId}/medicine-histories")
    fun getPrescriptionHistories(@PathVariable patientId: UUID) =
        BaseResponse(examinationService.getPrescriptionHistories(patientId))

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
        @RequestBody additionalSpecialty: List<AdditionalSpecialtyRequest>
    ) = BaseResponse(examinationService.saveAdditionalSpecialties(registerId, examId, additionalSpecialty))

    @PostMapping("/{examId}/switch-department")
    fun switchDepartment(
        @PathVariable examId: UUID,
        @RequestBody department: Map<String, Any>
    ) = BaseResponse(
        examService.switchExamDepartment(
            examId,
            (department["departmentId"] as? String)?.toUuidOrNull()!!
        )
    )

    @PatchMapping("/{examId}/cancel")
    fun cancelExam(
        @PathVariable examId: UUID,
        @RequestBody cancelExamRequest: CancelExamRequest
    ) = BaseResponse(examService.cancelExam(examId, cancelExamRequest))
}