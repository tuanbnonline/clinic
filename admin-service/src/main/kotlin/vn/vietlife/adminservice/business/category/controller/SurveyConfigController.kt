package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SurveyConfigRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.SurveyService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/surveys-config")
class SurveyConfigController(
    private val surveyService: SurveyService
) {
    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(surveyService.getConfigById(id))
    }

    @PostMapping
    fun createSurvey(@RequestBody config: SurveyConfigRequestDTO): BaseResponse {
        return BaseResponse(surveyService.saveConfig(config))
    }

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(surveyService.deleteById(id))
    }
}