package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.ResponseLinkToCustomerRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyResponseRequest
import vn.vietlife.adminservice.business.category.dto.request.SurveyResponseRequestDTO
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
}