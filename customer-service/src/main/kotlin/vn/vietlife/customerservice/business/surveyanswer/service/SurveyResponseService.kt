package vn.vietlife.customerservice.business.surveyanswer.service

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.customerservice.business.surveyanswer.dto.projection.SurveyResponseProjection
import vn.vietlife.customerservice.business.surveyanswer.dto.request.ResponseLinkToCustomerRequest
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SearchSurveyResponseRequest
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SurveyAnswerRequestDTO
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SurveyResponseRequestDTO
import vn.vietlife.customerservice.business.surveyanswer.dto.response.ExportSurveyResponseDTO
import vn.vietlife.customerservice.business.surveyanswer.dto.response.SurveyResponseDetailsResponse
import vn.vietlife.customerservice.business.surveyanswer.entity.SurveyResponse
import vn.vietlife.customerservice.business.surveyanswer.exception.SurveyResponseBadRequestException
import vn.vietlife.customerservice.business.surveyanswer.exception.SurveyResponseNotFoundException
import vn.vietlife.customerservice.business.surveyanswer.repository.SurveyResponseRepository
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.HttpResponseUtil
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.request.outpatient.CustomerFeignRequest
import java.sql.ResultSet
import java.time.LocalDateTime
import java.util.*

@Service
@Transactional
class SurveyResponseService(
    private val repository: SurveyResponseRepository,
    private val surveyAnswerService: SurveyAnswerService,
    private val outpatientClient: OutpatientClient,
    private val requestUtils: RequestUtils,
    private val objectMapper: ObjectMapper,
    private val jdbcStreamingService: JdbcStreamingService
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
        return response
    }

    fun saveResponseAnswers(surveyResponseId: UUID, answers: List<SurveyAnswerRequestDTO>) =
        surveyAnswerService.saveAnswers(surveyResponseId, answers)

    fun search(search: SearchSurveyResponseRequest, pageable: Pageable): Page<SurveyResponseProjection> {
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
            isConfirmed = response.getIsConfirmed(),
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
        return getById(request.surveyResponseId!!).apply {
            val response = outpatientClient.createCustomer(
                objectMapper.writeValueAsString(
                    CustomerFeignRequest(
                        request.customerRequest!!
                    )
                ),
                request.customerRequest?.administrativeInfo?.avatar
            )
            if (response.status == HttpStatus.OK.value()) {
                patientId = response.data?.id!!
            }
            patientId = patientId ?: request.customerId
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

    fun existsBySurveyIdAndIsDeletedFalse(surveyId: UUID) = repository.existsBySurveyIdAndIsDeletedFalse(surveyId)

    fun exportJdbcStreaming(
        searchModel: SearchSurveyResponseRequest,
        response: HttpServletResponse
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            search(searchModel, PageRequest.of(page, size))
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/survey-responses-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "survey-responses-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportSurveyResponseDTO>()

            val sql = repository.buildExportSql(
                searchModel,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportSurveyDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportSurveyDTO(
        index: Int,
        rs: ResultSet
    ): ExportSurveyResponseDTO {

        val submittedAt = rs.getTimestamp("submittedAt")
        val isConfirmed = rs.getBoolean("isConfirmed")

        return ExportSurveyResponseDTO(

            index = index,

            id = rs.getObject("id", UUID::class.java),
            surveyName = rs.getString("surveyName"),
            customerName = rs.getString("customerName"),
            phoneNumber = rs.getString("phoneNumber"),
            isConfirmed = isConfirmed,
            confirmedString = if (isConfirmed) "Đã xác nhận" else "Chưa xác nhận",
            orderNum = rs.getInt("orderNum"),
            submittedAt = submittedAt?.toLocalDateTime(),
            submittedAtString = DateFormatUtil.formatDateTimeString(submittedAt, "dd/MM/yyyy HH:mm"),
        )
    }

}