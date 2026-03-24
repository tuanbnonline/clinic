package vn.vietlife.paraclinicalservice.lab.history.service

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.paraclinicalservice.lab.history.HistoryTestResultRepository
import vn.vietlife.paraclinicalservice.lab.history.TestResultHistorySearchRegister
import vn.vietlife.paraclinicalservice.lab.history.dto.response.ExportHistoryTestResultDTO
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.HttpResponseUtil
import java.sql.ResultSet

@Service
@Transactional
class HistoryTestResultService(
    private val historyTestResultRepository: HistoryTestResultRepository,
    private val jdbcStreamingService: JdbcStreamingService
) {

    fun exportJdbcStreaming(
        searchModel: TestResultHistorySearchRegister,
        response: HttpServletResponse
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            historyTestResultRepository.getHistoryByRegisterId(
                searchModel.registerId,
                searchModel.searchKeyword,
                PageRequest.of(page, size))
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/medical-history-lookup-lab-test-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "medical-history-lookup-lab-test-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportHistoryTestResultDTO>()

            val sql = historyTestResultRepository.buildExportSql(
                searchModel.registerId,
                searchModel.searchKeyword,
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
                    mapper = { index, rs -> mapToExportHistoryTestResultDTO(index, rs) }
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

    private fun mapToExportHistoryTestResultDTO(
        index: Int,
        rs: ResultSet
    ): ExportHistoryTestResultDTO {

        val orderAt = rs.getTimestamp("orderAt")
        val signedAt = rs.getTimestamp("signedAt")
        val serviceResultStatus = rs.getString("serviceResultStatus")
        val feeStatus = rs.getString("feeStatus")

        return ExportHistoryTestResultDTO(

            index = index,

            registerOrderNumber = rs.getString("registerOrderNumber"),
            serviceName = rs.getString("serviceName"),
            parameterName = rs.getString("parameterName"),
            orderAt = orderAt?.toLocalDateTime(),
            orderAtString = DateFormatUtil.formatDateTimeString(orderAt, "dd/MM/yyyy HH:mm"),
            signedAt = signedAt?.toLocalDateTime(),
            signedAtString = DateFormatUtil.formatDateTimeString(signedAt, "dd/MM/yyyy HH:mm"),
            resultValue = rs.getString("resultValue"),
            referenceRange = rs.getString("referenceRange"),
            unit = rs.getString("unit"),
        )
    }

}