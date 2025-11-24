package vn.vietlife.customerservice.business.surveyanswer.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.surveyanswer.dto.projection.SurveyAnswerProjection
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SurveyAnswerRequestDTO
import vn.vietlife.customerservice.business.surveyanswer.entity.SurveyAnswer
import vn.vietlife.customerservice.business.surveyanswer.repository.SurveyAnswerRepository
import java.util.*

@Service
@Transactional
class SurveyAnswerService(
    private val repository: SurveyAnswerRepository,
) {

    fun saveAnswers(responseId: UUID, answers: List<SurveyAnswerRequestDTO>): MutableList<SurveyAnswer> {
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

    fun getAnswerByResponseId(responseId: UUID): List<SurveyAnswerProjection> {
        return repository.findByResponseId(responseId)
    }
}