package vn.vietlife.adminservice.business.category.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO
import vn.vietlife.adminservice.business.category.entity.Survey
import vn.vietlife.adminservice.business.category.service.impl.SurveyService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/surveys")
class SurveyController(
    private val surveyService: SurveyService
) {

    @GetMapping("/search")
    fun search(search: SearchSurveyRequestDTO, pageable: Pageable) =
        BaseResponse(surveyService.search(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(surveyService.findById(id))

    @PostMapping
    fun createSurvey(@RequestBody survey: Survey) = BaseResponse(surveyService.create(survey))

    @PutMapping("/{id}")
    fun updateSurvey(@PathVariable id: UUID, @RequestBody survey: Survey) =
        BaseResponse(surveyService.update(id, survey))

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID) = BaseResponse(surveyService.deleteById(id))

    @GetMapping("/export")
    fun export(search: SearchSurveyRequestDTO, response: HttpServletResponse) = surveyService.exportJdbcStreaming(search, response)
}