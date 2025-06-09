package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.ResponseLinkToCustomerRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyResponseRequest
import vn.vietlife.adminservice.business.category.dto.request.SurveyAnswerRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SurveyResponseRequestDTO
import vn.vietlife.adminservice.business.category.entity.SurveyResponse
import vn.vietlife.adminservice.business.category.service.impl.SurveyResponseService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/survey-responses")
class SurveyResponseController(
    private val surveyResponseService: SurveyResponseService
) {

    @PostMapping
    fun createResponse(@RequestBody surveyResponse: SurveyResponseRequestDTO): BaseResponse {
        return BaseResponse(surveyResponseService.saveResponse(surveyResponse))
    }

    @PostMapping("/{surveyResponseId}/answers")
    fun saveResponseAnswers(
        @PathVariable surveyResponseId: Long,
        @RequestBody answers: List<SurveyAnswerRequestDTO>
    ): BaseResponse {
        return BaseResponse(surveyResponseService.saveResponseAnswers(surveyResponseId, answers))
    }

    @GetMapping
    fun searchSurveyResponses(search: SearchSurveyResponseRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(surveyResponseService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getSurveyResponseById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(surveyResponseService.getByIdDetail(id))
    }

    @PutMapping("/{id}/confirm")
    fun confirm(@PathVariable id: Long): BaseResponse {
        return BaseResponse(surveyResponseService.confirm(id))
    }

    @PostMapping("/link-to-customer")
    fun linkToCustomer(@RequestBody request: ResponseLinkToCustomerRequest): BaseResponse {
        return BaseResponse(surveyResponseService.linkToCustomer(request))
    }

    @GetMapping("/patient")
    fun getByPatient(patientId: Long) = BaseResponse(surveyResponseService.getByPatient(patientId))

    @GetMapping("/un-confirmed")
    fun getByUnconfirmed() = BaseResponse(surveyResponseService.getByUnconfirmed())

    @GetMapping("/register-exam-patient")
    fun getByRegisterExamPatient(registerId: Long, examId: Long, patientId: Long) =
        BaseResponse(surveyResponseService.getByRegisterExamPatient(registerId, examId, patientId))

    @PostMapping("/{surveyResponseId}/examination")
    fun saveExamSurveyResponse(@PathVariable surveyResponseId: Long, @RequestBody surveyResponse: SurveyResponse) =
        BaseResponse(surveyResponseService.saveExamSurveyResponse(surveyResponseId, surveyResponse))
}