package vn.vietlife.logservice.audit_log.auditlog.service

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.logservice.audit_log.auditlog.dto.request.AuditLogSearchRequest
import vn.vietlife.logservice.audit_log.auditlog.dto.response.AuditLogMapper
import vn.vietlife.logservice.audit_log.auditlog.dto.response.AuditLogResponseDTO
import vn.vietlife.logservice.audit_log.auditlog.dto.response.AuditLogListResponseDTO
import vn.vietlife.logservice.audit_log.auditlog.enums.ActionType
import vn.vietlife.logservice.audit_log.auditlog.repository.AuditLogRepository
import vn.vietlife.logservice.audit_log.auditlog.exception.AuditLogNotFoundException
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.EasyExcelUtil.setLocalDate
import vn.vietlife.utils.EasyExcelUtil.setLocalDateTime
import java.io.FileNotFoundException
import java.time.LocalDate
import java.util.UUID

@Service("auditLogServiceV2")
class AuditLogService(

    @Qualifier("auditLogRepositoryV2")
    val auditLogRepository: AuditLogRepository,
) {

    fun searchAuditLog(
        searchModel: AuditLogSearchRequest,
        pageable: Pageable
    ): Page<AuditLogListResponseDTO> {

        val today = LocalDate.now()

        val from = searchModel.startTimeFrom
        val to = searchModel.startTimeTo

        val finalFrom: LocalDate
        val finalTo: LocalDate

        when {
            from != null && to != null -> {
                val maxTo = from.plusDays(3)
                finalFrom = from
                finalTo = if (to.isAfter(maxTo)) maxTo else to
            }

            from != null -> {
                finalFrom = from
                finalTo = from.plusDays(3)
            }

            to != null -> {
                finalTo = to
                finalFrom = to.minusDays(3)
            }

            else -> {
                finalTo = today
                finalFrom = today.minusDays(3)
            }
        }

        val finalSearchModel = searchModel.copy(
            startTimeFrom = finalFrom,
            startTimeTo = finalTo
        )

        return auditLogRepository.searchAuditLog(finalSearchModel, pageable)
    }


    fun getAuditLogById(id: UUID): AuditLogResponseDTO {
        val projection = auditLogRepository.getAuditLogById(id)
            ?: throw AuditLogNotFoundException(id)

        return AuditLogMapper.from(projection)
    }

    fun exportAuditLogStream(searchParam: AuditLogSearchRequest): ByteArray {

        val templateStream = this::class.java
            .getResourceAsStream("/actionlog/auditlog/audit-log-template.xlsx")
            ?: throw FileNotFoundException("Không tìm thấy audit-log-template")

        return EasyExcelUtil.writeExcelWithTemplate(
            templateStream = templateStream,
            sheetName = "Sheet1"
        ) { sheet ->

            sheet.getRow(1)?.apply {
                getCell(2)?.setCellValue(searchParam.userName ?: "")
                setLocalDate(5, searchParam.startTimeFrom, 2)
            }

            sheet.getRow(2)?.apply {
                getCell(2)?.setCellValue(
                    ActionType.getLabel(searchParam.actionName ?: "")
                )
                setLocalDate(5, searchParam.startTimeTo, 2)
            }

            val iterator = auditLogRepository
                .streamAllAuditLog(searchParam)
                .iterator()

            var index = 1

            EasyExcelUtil.renderFixedColumnsStream(
                sheet = sheet,
                dataIterator = iterator,
                startRowIndex = 5
            ) { row, dto ->

                row.createCell(0).setCellValue(index++.toDouble())
                row.createCell(1).setCellValue(dto.userName ?: "")
                row.createCell(2).setCellValue(dto.actionName ?: "")
                row.setLocalDateTime(3, dto.startTime, 2)
                row.setLocalDateTime(4, dto.endTime, 2)
                row.createCell(5).setCellValue(dto.serviceName ?: "")
                row.createCell(6).setCellValue(dto.siteName ?: "")
                row.createCell(7).setCellValue(dto.errorMessage ?: "")
                row.createCell(8).setCellValue(dto.ipAddress ?: "")

                val statusCell = row.createCell(9)
                dto.status?.let { statusCell.setCellValue(it.toDouble()) }
                    ?: statusCell.setCellValue("")
            }
        }
    }

}
