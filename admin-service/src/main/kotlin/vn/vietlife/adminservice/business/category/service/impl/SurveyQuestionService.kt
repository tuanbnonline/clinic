package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.SurveyQuestion
import vn.vietlife.adminservice.business.category.repository.SurveyQuestionRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class SurveyQuestionService(
    override val repository: SurveyQuestionRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<SurveyQuestion>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.SURVEY_OPTION


}