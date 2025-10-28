package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.SurveyQuestionRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyQuestionResponseDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.SurveyQuestion
import vn.vietlife.adminservice.business.category.repository.SurveyQuestionRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.admin.QuestionType
import java.util.*

@Service
@Transactional
class SurveyQuestionService(
    override val repository: SurveyQuestionRepository,
    objectMapper: ObjectMapper,
    private val surveyOptionService: SurveyOptionService,
) : ACategoryService<SurveyQuestion>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.SURVEY_QUESTION

    fun saveQuestion(surveyId: UUID, question: SurveyQuestionRequestDTO): SurveyQuestion {
        return repository.save(
            SurveyQuestion(
                id = null,
                content = question.content,
                surveyId = surveyId,
                questionType = question.questionType,
                required = question.required,
                isMultiple = null,
                allowCustom = question.allowCustom,
            )
        ).also {
            surveyOptionService.saveOptions(it.id!!, question.options)
        }
    }

    fun saveQuestions(surveyId: UUID, questions: List<SurveyQuestionRequestDTO>): List<SurveyQuestion> {
        repository.deleteBySurveyId(surveyId)
        return questions.map {
            saveQuestion(surveyId, it)
        }
    }

    fun getQuestions(surveyId: UUID): List<SurveyQuestionResponseDTO> {
        return repository.findBySurveyIdAndIsDeletedFalseAndIsActiveTrueOrderByOrderNumAsc(surveyId)
            .map {
                if (it.questionType == QuestionType.CHECKBOXES || it.questionType == QuestionType.MULTIPLE_CHOICE) {
                    it.options = surveyOptionService.getOptions(questionId = it.id!!)
                }
                it
            }
    }

}