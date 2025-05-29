package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO
import vn.vietlife.adminservice.business.category.entity.Survey
import vn.vietlife.adminservice.business.category.service.impl.SurveyService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/surveys")
class SurveyController(
    private val surveyService: SurveyService
) {

    @GetMapping("/search")
    fun search(search: SearchSurveyRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(surveyService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(surveyService.findById(id))
    }

    @PostMapping
    fun createSurvey(@RequestBody survey: Survey): BaseResponse {
        return BaseResponse(surveyService.create(survey))
    }

    @PutMapping("/{id}")
    fun updateSurvey(@PathVariable id: Long, @RequestBody survey: Survey): BaseResponse {
        return BaseResponse(surveyService.update(id, survey))
    }

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(surveyService.deleteById(id))
    }

    @GetMapping("/active")
    fun getAllActive() = BaseResponse(surveyService.findAllActive())
}