package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SurveyConfigRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ExportSurveyDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyConfigResponseDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Survey
import vn.vietlife.adminservice.business.category.entity.SurveyQuestion
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.exception.SurveyInUseException
import vn.vietlife.adminservice.business.category.repository.SurveyRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.HttpResponseUtil
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.CustomerClient
import vn.vietlife.utils.jpa.JpaUtils
import java.sql.ResultSet
import java.util.*

@Service
class SurveyService(
    override val repository: SurveyRepository,
    objectMapper: ObjectMapper,
    private val surveyQuestionService: SurveyQuestionService,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val customerClient: CustomerClient,
    private val jdbcStreamingService: JdbcStreamingService
) : ACategoryService<Survey>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.SURVEY

    fun search(search: SearchSurveyRequestDTO, pageable: Pageable): Page<SurveyDTO> {
        return repository.search(search, pageable)
    }

    override fun create(entity: Survey): Survey {
        entity.apply {
            empCreatedId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
        }
        return super.create(entity)
    }


    override fun validateCreate(entity: Survey): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Mã danh mục bị trùng")
        }
        return true
    }

    fun saveConfig(config: SurveyConfigRequestDTO): List<SurveyQuestion> {
        //Ktra xem khao sat duoc su dung chua, neu roi thi khong cho save nua
        if (existsResponseBySurveyIdAndIsDeletedFalse(config.surveyId)) {
            throw SurveyInUseException("surveyInUse", "Không thể sửa cấu hình vì đã có người trả lời")
        }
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
        if (existsResponseBySurveyIdAndIsDeletedFalse(id)) {
            throw SurveyInUseException("surveyInUse", "Không thể xóa vì đã có người trả lời")
        }
        return super.deleteById(id)
    }

    private fun existsResponseBySurveyIdAndIsDeletedFalse(surveyId: UUID): Boolean {
        val res = customerClient.existsBySurveyIdAndIsDeletedFalse(surveyId)

        if (res.status != HttpStatus.OK.value()) {
            throw FeignException("feignError", "Lỗi gọi dịch vụ")
        }
        return res.data ?: false
    }

    fun exportJdbcStreaming(
        searchModel: SearchSurveyRequestDTO,
        response: HttpServletResponse
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            search(searchModel, PageRequest.of(page, size))
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/export-template/surveys-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "surveys-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportSurveyDTO>()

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
    ): ExportSurveyDTO {

        val createdAt = rs.getTimestamp("createdAt")
        val isActive = rs.getBoolean("isActive")

        return ExportSurveyDTO(

            index = index,

            id = rs.getObject("id", UUID::class.java),
            code = rs.getString("code"),
            name = rs.getString("name"),
            description = rs.getString("description"),

            isActive = isActive,
            activeString = if (isActive) "Hoạt động" else "Không hoạt động",

            orderNum = rs.getInt("orderNum"),

            surveyTypeId = rs.getObject("surveyTypeId", UUID::class.java),
            surveyTypeName = rs.getString("surveyTypeName"),

            createdAt = createdAt?.toLocalDateTime(),
            createdAtString = DateFormatUtil.formatDateTimeString(createdAt, "dd/MM/yyyy"),
            empCreatedId = rs.getObject("empCreatedId", UUID::class.java),
            empCreatedName = rs.getString("empCreatedName")
        )
    }

}

