package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SurveyConfigRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyConfigResponseDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Survey
import vn.vietlife.adminservice.business.category.entity.SurveyQuestion
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.SurveyRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class SurveyService(
    override val repository: SurveyRepository,
    objectMapper: ObjectMapper,
    private val surveyQuestionService: SurveyQuestionService,
) : ACategoryService<Survey>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.SURVEY

    fun search(search: SearchSurveyRequestDTO, pageable: Pageable): Page<SurveyDTO> {
        return repository.search(search, pageable)
    }

    override fun validateCreate(entity: Survey): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun saveConfig(config: SurveyConfigRequestDTO): List<SurveyQuestion> {
        return surveyQuestionService.saveQuestions(config.surveyId, config.questions)
    }

    fun getConfigById(id: UUID): SurveyConfigResponseDTO {
        val survey = findById(id)
        return SurveyConfigResponseDTO(
            surveyId = id,
            questions = surveyQuestionService.getQuestions(id),
            surveyName = survey.name,
        )
    }

    override fun deleteById(id: UUID): UUID {
        return super.deleteById(id)
    }
}