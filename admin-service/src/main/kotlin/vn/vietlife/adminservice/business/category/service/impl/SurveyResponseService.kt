package vn.vietlife.adminservice.business.category.service.impl

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SurveyResponseRequestDTO
import vn.vietlife.adminservice.business.category.entity.SurveyResponse
import vn.vietlife.adminservice.business.category.repository.SurveyResponseRepository

@Service
@Transactional
class SurveyResponseService(
    private val repository: SurveyResponseRepository,
    private val surveyAnswerService: SurveyAnswerService
) {

    fun saveResponse(surveyResponse: SurveyResponseRequestDTO): SurveyResponse {
        val response = repository.save(
            SurveyResponse(
                surveyId = surveyResponse.surveyId,
                customerName = surveyResponse.customerName,
                phoneNumber = surveyResponse.phoneNumber,
            )
        )
        surveyAnswerService.saveAnswers(response.id!!, surveyResponse.answers)
        return response;
    }

}