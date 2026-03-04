package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseRequest
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeExpenseSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeExpense
import vn.vietlife.paymentservice.business.payment.repository.FeeExpenseRepository
import vn.vietlife.utils.jpa.JpaUtils
import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.PageRequest
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.core.constant.payment.FeeTypeExpense
import vn.vietlife.paymentservice.business.payment.dto.response.ExportFeeExpenseResponseDTO
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import java.sql.ResultSet
import java.util.*

@Service
class FeeExpenseService(
    private val feeExpenseRepository: FeeExpenseRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val jdbcStreamingService: JdbcStreamingService,
    ) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun saveFeeExpense(dto: FeeExpenseRequest?): HmsFeeExpense {
        try {
//            val siteCode = "PE.AA"
            val siteCode = "PE." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
            val tableName = "fee_expense"
            val codeRender = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val hmsFeeExpense = HmsFeeExpense().apply {
                id = null
                siteId = requestUtils.getSiteId()
                code = codeRender
                modelMapper.map(dto, this)
            }
            feeExpenseRepository.save(hmsFeeExpense)

            return hmsFeeExpense
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu chi khác: ", e)
            throw e
        }
    }

    fun search(search: FeeExpenseSearchModel, pageable: Pageable): Page<FeeExpenseSearchDataModel> {
        return feeExpenseRepository.search(search, pageable)
    }

    fun exportJdbcStreaming(
        response: HttpServletResponse,
        searchModel: FeeExpenseSearchModel
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            feeExpenseRepository.search(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "payment-expenses-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/payment-expenses-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()

            val sql = feeExpenseRepository.buildExportSqlFeeExpense(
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
                    mapper = { index, rs -> mapToExportFeeExpenseResponseDTO(index, rs) }
                ) { dto ->
                    ctx.fillRows(listOf(dto))
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportFeeExpenseResponseDTO(
        index: Int,
        rs: ResultSet
    ): ExportFeeExpenseResponseDTO {

        val total = rs.getBigDecimal("total")
        val date = rs.getDate("date")?.toLocalDate()

        val type = rs.getString("type")?.let {
            runCatching { FeeTypeExpense.valueOf(it) }.getOrNull()
        }

        return ExportFeeExpenseResponseDTO(

            index = index,

            id = rs.getObject("id", UUID::class.java),
            code = rs.getString("code"),
            receivedName = rs.getString("receivedName"),
            note = rs.getString("note"),

            total = total,
            totalString = NumberFormatUtil.formatNumber(total),

            reasonId = rs.getObject("reasonId", UUID::class.java),
            reasonName = rs.getString("reasonName"),

            type = type,
            typeString = getFeeTypeDisplayName(type?.name),

            employee = rs.getString("employee"),

            date = date,
            dateString = DateFormatUtil.formatLocalDate(date)
        )
    }

    fun getFeeTypeDisplayName(feeType: String?): String? {
        return when (feeType) {
            "PATIENT" -> "Chi cho bệnh nhân"
            "INTERNAL" -> "Chi cho nội bộ"
            "OTHER" -> "Khác"
            else -> "Khác"
        }
    }
}