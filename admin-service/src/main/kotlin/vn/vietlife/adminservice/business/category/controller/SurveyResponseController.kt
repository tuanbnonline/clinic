package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
}