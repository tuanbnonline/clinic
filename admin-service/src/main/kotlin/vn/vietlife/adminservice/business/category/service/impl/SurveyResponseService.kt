package vn.vietlife.adminservice.business.category.service.impl

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyResponseRequest
import vn.vietlife.adminservice.business.category.dto.request.SurveyResponseRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyResponseDetailsResponse
import vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse
import vn.vietlife.adminservice.business.category.entity.SurveyResponse
import vn.vietlife.adminservice.business.category.exception.SurveyResponseNotFoundException
import vn.vietlife.adminservice.business.category.repository.SurveyResponseRepository

@Service
@Transactional
class SurveyResponseService(
    private val repository: SurveyResponseRepository,
    private val surveyAnswerService: SurveyAnswerService,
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

    fun search(search: SearchSurveyResponseRequest, pageable: Pageable): Page<SurveyResponseResponse> {
        return repository.search(search, pageable)
    }

    fun getById(id: Long): SurveyResponseDetailsResponse {
        val response = repository.findByIdAndIsActiveAndIsDeleted(id).orElseThrow {
            throw SurveyResponseNotFoundException(
                "notFound",
                "Survey response not found"
            )
        }
        val ansDetails = surveyAnswerService.getAnswerByResponseId(id)
        return SurveyResponseDetailsResponse(
            phoneNumber = response.phoneNumber,
            customerName = response.customerName,
            surveyId = response.surveyId,
            surveyName = response.surveyName,
            details = ansDetails,
            isConfirmed = response.isConfirmed
        )
    }

    fun confirm(id: Long): SurveyResponse {
        return repository.findById(id).orElseThrow {
            throw SurveyResponseNotFoundException(
                "notFound",
                "Survey response not found"
            )
        }.run {
            this.isConfirmed = true
            repository.save(this)
        }
    }

}