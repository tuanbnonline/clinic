package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Survey
import vn.vietlife.adminservice.business.category.repository.SurveyRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class SurveyService(
    override val repository: SurveyRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Survey>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.SURVEY

    fun search(search: SearchSurveyRequestDTO, pageable: Pageable): Page<SurveyDTO> {
        return repository.search(search, pageable)
    }
}