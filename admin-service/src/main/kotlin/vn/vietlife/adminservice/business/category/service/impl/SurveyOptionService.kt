package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SurveyOptionRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyOptionResponseDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.SurveyOption
import vn.vietlife.adminservice.business.category.repository.SurveyOptionRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class SurveyOptionService(
    override val repository: SurveyOptionRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<SurveyOption>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.SURVEY_OPTION

    fun saveOptions(questionId: Long, options: List<SurveyOptionRequestDTO>?): List<SurveyOption>? {
        repository.deleteByQuestionId(questionId)
        return options?.map {
            SurveyOption(
                id = null,
                questionId = questionId,
                label = it.label,
                content = it.content,
                isCustom = it.isCustom,
            )
        }?.let {
            repository.saveAll(it)
        }
    }

    fun getOptions(questionId: Long): List<SurveyOptionResponseDTO>? {
        return repository.findByQuestionIdAndIsActiveTrueAndIsDeletedFalseOrderByOrderNumAsc(questionId)
    }

}