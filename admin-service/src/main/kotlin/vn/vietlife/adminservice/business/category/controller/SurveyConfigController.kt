package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SurveyConfigRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.SurveyService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/surveys-config")
class SurveyConfigController(
    private val surveyService: SurveyService
) {
    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(surveyService.getConfigById(id))
    }

    @PostMapping
    fun createSurvey(@RequestBody config: SurveyConfigRequestDTO): BaseResponse {
        return BaseResponse(surveyService.saveConfig(config))
    }

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(surveyService.deleteById(id))
    }
}