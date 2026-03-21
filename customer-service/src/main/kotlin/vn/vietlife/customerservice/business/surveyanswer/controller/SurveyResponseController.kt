package vn.vietlife.customerservice.business.surveyanswer.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.surveyanswer.dto.request.ResponseLinkToCustomerRequest
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SearchSurveyResponseRequest
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SurveyAnswerRequestDTO
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SurveyResponseRequestDTO
import vn.vietlife.customerservice.business.surveyanswer.entity.SurveyResponse
import vn.vietlife.customerservice.business.surveyanswer.service.SurveyResponseService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/survey-responses")
class SurveyResponseController(
    private val surveyResponseService: SurveyResponseService,
) {

    @PostMapping
    fun createResponse(@RequestBody surveyResponse: SurveyResponseRequestDTO) =
        BaseResponse(surveyResponseService.saveResponse(surveyResponse))

    @PostMapping("/{surveyResponseId}/answers")
    fun saveResponseAnswers(
        @PathVariable surveyResponseId: UUID,
        @RequestBody answers: List<SurveyAnswerRequestDTO>,
    ) = BaseResponse(surveyResponseService.saveResponseAnswers(surveyResponseId, answers))

    @GetMapping
    fun searchSurveyResponses(search: SearchSurveyResponseRequest, pageable: Pageable) =
        BaseResponse(surveyResponseService.search(search, pageable))


    @GetMapping("/{id}")
    fun getSurveyResponseById(@PathVariable id: UUID) = BaseResponse(surveyResponseService.getByIdDetail(id))

    @PutMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) = BaseResponse(surveyResponseService.confirm(id))

    @PostMapping("/link-to-customer")
    fun linkToCustomer(@ModelAttribute request: ResponseLinkToCustomerRequest) =
        BaseResponse(surveyResponseService.linkToCustomer(request))

    @GetMapping("/patient")
    fun getByPatient(patientId: UUID) = BaseResponse(surveyResponseService.getByPatient(patientId))

    @GetMapping("/un-confirmed")
    fun getByUnconfirmed(examId: UUID, patientId: UUID) =
        BaseResponse(surveyResponseService.getByUnconfirmed(examId, patientId))

    @GetMapping("/register-exam-patient")
    fun getByRegisterExamPatient(registerId: UUID, examId: UUID, patientId: UUID) =
        BaseResponse(surveyResponseService.getByRegisterExamPatient(registerId, examId, patientId))

    @PostMapping("/examination")
    fun saveExamSurveyResponse(
        surveyResponseId: UUID?,
        hasSurvey: Boolean,
        @RequestBody surveyResponse: SurveyResponse,
    ) =
        BaseResponse(surveyResponseService.saveExamSurveyResponse(surveyResponseId, hasSurvey, surveyResponse))

    @GetMapping("/exists-by-survey-id")
    fun existsBySurveyIdAndIsDeletedFalse(surveyId: UUID) = BaseResponse(
        surveyResponseService.existsBySurveyIdAndIsDeletedFalse(surveyId)
    )

    @GetMapping("/export")
    fun export(search: SearchSurveyResponseRequest, response: HttpServletResponse)
        = surveyResponseService.exportJdbcStreaming(search, response)
}