package vn.vietlife.adminservice.business.category.service.impl

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SurveyAnswerRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyAnswerResponse
import vn.vietlife.adminservice.business.category.entity.SurveyAnswer
import vn.vietlife.adminservice.business.category.repository.SurveyAnswerRepository

@Service
@Transactional
class SurveyAnswerService(
    private val repository: SurveyAnswerRepository,
) {

    fun saveAnswers(responseId: Long, answers: List<SurveyAnswerRequestDTO>): MutableList<SurveyAnswer> {
        val surveyAnswers = repository.findBySurveyResponseId(responseId)
        repository.deleteAll(surveyAnswers)

        return repository.saveAll(
            answers.flatMap { ans ->
                if (ans.optionId == null) {
                    listOf(
                        SurveyAnswer(
                            surveyResponseId = responseId,
                            questionId = ans.questionId,
                            customText = ans.customText,
                        )
                    )
                } else {
                    ans.optionId!!.filterNotNull().map { opt ->
                        SurveyAnswer(
                            surveyResponseId = responseId,
                            questionId = ans.questionId,
                            optionId = opt,
                            customText = ans.customText,
                        )
                    }
                }
            }
        )
    }

    fun getAnswerByResponseId(responseId: Long): List<SurveyAnswerResponse> {
        return repository.findByResponseId(responseId)
    }
}