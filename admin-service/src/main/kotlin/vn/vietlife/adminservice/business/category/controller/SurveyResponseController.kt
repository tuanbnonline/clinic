package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.ResponseLinkToCustomerRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyResponseRequest
import vn.vietlife.adminservice.business.category.dto.request.SurveyAnswerRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SurveyResponseRequestDTO
import vn.vietlife.adminservice.business.category.entity.SurveyResponse
import vn.vietlife.adminservice.business.category.service.impl.SurveyResponseService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
        @PathVariable surveyResponseId: UUID,
        @RequestBody answers: List<SurveyAnswerRequestDTO>
    ): BaseResponse {
        return BaseResponse(surveyResponseService.saveResponseAnswers(surveyResponseId, answers))
    }

    @GetMapping
    fun searchSurveyResponses(search: SearchSurveyResponseRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(surveyResponseService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getSurveyResponseById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(surveyResponseService.getByIdDetail(id))
    }

    @PutMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(surveyResponseService.confirm(id))
    }

    @PostMapping("/link-to-customer")
    fun linkToCustomer(@RequestBody request: ResponseLinkToCustomerRequest): BaseResponse {
        return BaseResponse(surveyResponseService.linkToCustomer(request))
    }

    @GetMapping("/patient")
    fun getByPatient(patientId: UUID) = BaseResponse(surveyResponseService.getByPatient(patientId))

    @GetMapping("/un-confirmed")
    fun getByUnconfirmed() = BaseResponse(surveyResponseService.getByUnconfirmed())

    @GetMapping("/register-exam-patient")
    fun getByRegisterExamPatient(registerId: UUID, examId: UUID, patientId: UUID) =
        BaseResponse(surveyResponseService.getByRegisterExamPatient(registerId, examId, patientId))

    @PostMapping("/{surveyResponseId}/examination")
    fun saveExamSurveyResponse(@PathVariable surveyResponseId: UUID, @RequestBody surveyResponse: SurveyResponse) =
        BaseResponse(surveyResponseService.saveExamSurveyResponse(surveyResponseId, surveyResponse))
}