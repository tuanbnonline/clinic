package vn.vietlife.paymentservice.business.payment.service

import FeeCashOtherRequest
import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.constant.payment.FeeCashOtherType
import vn.vietlife.paymentservice.business.payment.dto.request.cashother.FeeCashOtherSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.ExportFeeIncomeResponseDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeCashOtherSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCashOther
import vn.vietlife.paymentservice.business.payment.repository.FeeCashOtherRepository
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import vn.vietlife.utils.jpa.JpaUtils
import java.sql.ResultSet
import java.util.*

@Service
class FeeCashOtherService(
    private val feeCashOtherRepository: FeeCashOtherRepository,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val jdbcStreamingService: JdbcStreamingService,

    ) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun saveFeeCashOther(dto: FeeCashOtherRequest?): HmsFeeCashOther {
        try {
//            val siteCode = "PO.AA"
            val siteCode = "PO." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
            val tableName = "fee_cash_other"
            val codeRender = hmsFeeGenerateSeqService.generateCodeByTableName(siteCode, tableName)
            val feeCashOther = HmsFeeCashOther().apply {
                id = null
                code = codeRender
                siteId = requestUtils.getSiteId()
                modelMapper.map(dto, this)
            }
            feeCashOtherRepository.save(feeCashOther)

            return feeCashOther
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu chi khác: ", e)
            throw e
        }
    }

    fun search(search: FeeCashOtherSearchModel, pageable: Pageable): Page<FeeCashOtherSearchDataModel> {
        return feeCashOtherRepository.search(search, pageable)
    }

    fun exportJdbcStreaming(
        response: HttpServletResponse,
        searchModel: FeeCashOtherSearchModel
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            feeCashOtherRepository.search(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "payment-income-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/payment-income-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()

            val sql = feeCashOtherRepository.buildExportSqlFeeIncome(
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
                    mapper = { index, rs -> mapToExportFeeIncomeResponseDTO(index, rs) }
                ) { dto ->
                    ctx.fillRows(listOf(dto))
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportFeeIncomeResponseDTO(
        index: Int,
        rs: ResultSet
    ): ExportFeeIncomeResponseDTO {

        val total = rs.getBigDecimal("total")
        val date = rs.getDate("date")?.toLocalDate()

        val type = rs.getString("type")?.let {
            runCatching { FeeCashOtherType.valueOf(it) }.getOrNull()
        }

        return ExportFeeIncomeResponseDTO(

            index = index,

            id = rs.getObject("id", UUID::class.java),

            code = rs.getString("code"),

            payerName = rs.getString("payerName"),

            note = rs.getString("note"),

            total = total,
            totalString = NumberFormatUtil.formatNumber(total),

            reasonId = rs.getObject("reasonId", UUID::class.java),
            reasonName = rs.getString("reasonName"),

            type = type,
            typeString = getFeeCashOtherTypeDisplayName(type?.name),

            feeMethod = rs.getObject("feeMethod", UUID::class.java),

            employee = rs.getString("employee"),

            date = date,
            dateString = DateFormatUtil.formatLocalDate(date)
        )
    }

    fun getFeeCashOtherTypeDisplayName(feeType: String?): String? {
        return when (feeType) {
            "PATIENT" -> "Thu từ bệnh nhân"
            "INTERNAL" -> "Thu từ nội bộ"
            "OTHER" -> "Khác"
            else -> "Khác"
        }
    }
}