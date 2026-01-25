package vn.vietlife.logservice.action_log.activitylog.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.logservice.action_log.activitylog.dto.request.ActivityLogSearchRequest
import vn.vietlife.logservice.action_log.activitylog.dto.response.ActivityLogMapper
import vn.vietlife.logservice.action_log.activitylog.dto.response.ActivityLogResponseDTO
import vn.vietlife.logservice.action_log.activitylog.dto.response.ListActivityLogResponseDTO
import vn.vietlife.logservice.action_log.activitylog.repository.ActivityLogRepository
import vn.vietlife.logservice.action_log.activitylog.exception.ActivityLogNotFoundException
import vn.vietlife.logservice.action_log.activitylog.enums.ActionType
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.EasyExcelUtil.setLocalDate
import vn.vietlife.utils.EasyExcelUtil.setLocalDateTime
import java.io.FileNotFoundException
import java.time.LocalDate
import java.util.UUID

@Service
class ActivityLogService(
    val activityLogRepository: ActivityLogRepository,
) {

    fun searchActivityLog(
        searchModel: ActivityLogSearchRequest,
        pageable: Pageable
    ): Page<ListActivityLogResponseDTO> {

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

        return activityLogRepository.searchActivityLog(finalSearchModel, pageable)
    }

    fun getActivityLogById(id: UUID): ActivityLogResponseDTO {
        val projection = activityLogRepository.getActivityLogById(id)
            ?: throw ActivityLogNotFoundException(id)

        return ActivityLogMapper.from(projection)
    }

    fun exportActivityLogStream(searchParam: ActivityLogSearchRequest): ByteArray {

        val templateStream = this::class.java.getResourceAsStream("/actionlog/activitylog/activity-log-template.xlsx")
            ?: throw FileNotFoundException("Không tìm thấy activity-log-template trong resources")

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

            val iterator = activityLogRepository
                .streamAllActivityLog(searchParam)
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
