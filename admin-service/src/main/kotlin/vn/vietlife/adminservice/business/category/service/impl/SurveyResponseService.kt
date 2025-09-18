package vn.vietlife.adminservice.business.category.service.impl

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.ResponseLinkToCustomerRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyResponseRequest
import vn.vietlife.adminservice.business.category.dto.request.SurveyAnswerRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SurveyResponseRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyResponseDetailsResponse
import vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse
import vn.vietlife.adminservice.business.category.entity.SurveyResponse
import vn.vietlife.adminservice.business.category.exception.SurveyResponseBadRequestException
import vn.vietlife.adminservice.business.category.exception.SurveyResponseNotFoundException
import vn.vietlife.adminservice.business.category.repository.SurveyResponseRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDateTime
import java.util.*

@Service
@Transactional
class SurveyResponseService(
    private val repository: SurveyResponseRepository,
    private val surveyAnswerService: SurveyAnswerService,
    private val outpatientClient: OutpatientClient,
    private val requestUtils: RequestUtils,
) {

    fun saveResponse(surveyResponse: SurveyResponseRequestDTO): SurveyResponse {
        val response = repository.save(
            SurveyResponse(
                surveyId = surveyResponse.surveyId,
                customerName = surveyResponse.customerName,
                phoneNumber = surveyResponse.phoneNumber,
                submittedAt = LocalDateTime.now(),
            )
        )
        saveResponseAnswers(response.id!!, surveyResponse.answers)
        return response;
    }

    fun saveResponseAnswers(surveyResponseId: UUID, answers: List<SurveyAnswerRequestDTO>) =
        surveyAnswerService.saveAnswers(surveyResponseId, answers)

    fun search(search: SearchSurveyResponseRequest, pageable: Pageable): Page<SurveyResponseResponse> {
        return repository.search(search, pageable)
    }

    fun getById(id: UUID): SurveyResponse {
        return repository.findById(id).orElseThrow {
            throw SurveyResponseNotFoundException(
                "notFound",
                "Survey response not found"
            )
        }
    }

    fun getByIdDetail(id: UUID): SurveyResponseDetailsResponse {
        val response = repository.findByIdAndIsActiveAndIsDeleted(id).orElseThrow {
            throw SurveyResponseNotFoundException(
                "notFound",
                "Survey response not found"
            )
        }
        val ansDetails = surveyAnswerService.getAnswerByResponseId(id)
        val customer = if (response.patientId != null) {
            outpatientClient.getById(response.patientId!!).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data
                } else null
            }
        } else null
        return SurveyResponseDetailsResponse(
            phoneNumber = response.phoneNumber,
            customerName = response.customerName,
            surveyId = response.surveyId,
            surveyName = response.surveyName,
            details = ansDetails,
            isConfirmed = response.isConfirmed,
            linkedCustomer = customer
        )
    }

    fun confirm(id: UUID): SurveyResponse {
        return getById(id).run {
            this.isConfirmed = true
            repository.save(this)
        }
    }

    fun linkToCustomer(request: ResponseLinkToCustomerRequest): SurveyResponse {
        return getById(request.surveyResponseId).apply {
            if (request.customerId == null) {
                val response = outpatientClient.createCustomer(
                    requestUtils.getHeaders(),
                    request.customerRequest!!
                )
                if (response.status == HttpStatus.OK.value()) {
                    patientId = response.data?.id!!
                }
            } else {
                patientId = request.customerId
            }
            repository.save(this)
        }
    }

    fun getByPatient(patientId: UUID) = repository.findByPatientId(patientId)

    fun getByUnconfirmed(examId: UUID, patientId: UUID) = repository.findByUnconfirmed(examId, patientId)

    fun getByRegisterExamPatient(registerId: UUID, examId: UUID, patientId: UUID) =
        repository.findByRegisterExamPatientId(registerId, examId, patientId)

    fun saveExamSurveyResponse(
        surveyResponseId: UUID?,
        hasSurvey: Boolean,
        surveyResponse: SurveyResponse,
    ): SurveyResponse? {
        if (surveyResponse.registerId == null || surveyResponse.examId == null || surveyResponse.patientId == null) {
            throw SurveyResponseBadRequestException(
                "examSurveyParamsInvalid",
                "Exam survey response params invalid"
            )
        }
        val existingSurveyResponse = repository.findByRegisterIdAndExamIdAndPatientId(
            surveyResponse.registerId!!,
            surveyResponse.examId!!,
            surveyResponse.patientId!!
        )
        if (existingSurveyResponse != null) {
            existingSurveyResponse.registerId = null
            existingSurveyResponse.examId = null
            existingSurveyResponse.patientId = if (hasSurvey) existingSurveyResponse.patientId else null
            existingSurveyResponse.isConfirmed = if (hasSurvey) existingSurveyResponse.isConfirmed else null
            existingSurveyResponse.submittedAt = if (hasSurvey) existingSurveyResponse.submittedAt else null
            repository.save(existingSurveyResponse)
        }

        return if (hasSurvey && surveyResponseId != null) getById(surveyResponseId).apply {
            registerId = surveyResponse.registerId
            examId = surveyResponse.examId
            patientId = surveyResponse.patientId
            isConfirmed = true
            if (submittedAt == null) {
                submittedAt = LocalDateTime.now()
            }
            repository.save(this)
        }
        else null
    }
}