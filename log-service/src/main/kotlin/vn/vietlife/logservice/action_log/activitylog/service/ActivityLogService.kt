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
import vn.vietlife.utils.EasyExcelUtil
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

        val from = searchModel.startTimeFrom
        val to = searchModel.startTimeTo
        val today = LocalDate.now()

        val finalSearchModel = when {
            from == null && to == null ->
                searchModel.copy(
                    startTimeFrom = today.minusDays(3),
                    startTimeTo = today
                )

            from != null && to == null ->
                searchModel.copy(
                    startTimeTo = from.plusDays(3)
                )

            from == null && to != null ->
                searchModel.copy(
                    startTimeFrom = to.minusDays(3)
                )

            else -> searchModel
        }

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

            val dataStream = activityLogRepository
                .streamAllActivityLog(searchParam)
                .iterator()

            EasyExcelUtil.renderFixedColumnsStream(
                sheet = sheet,
                dataIterator = dataStream,
                startRowIndex = 1
            ) { row, dto ->
                row.createCell(0).setCellValue(row.rowNum.toString())
                row.createCell(1).setCellValue(dto.userName ?: "")
                row.createCell(2).setCellValue(dto.actionName ?: "")
                row.setLocalDateTime(3, dto.startTime, 2)
                row.createCell(4).setCellValue(dto.serviceName ?: "")
                row.createCell(5).setCellValue(dto.siteName ?: "")
            }
        }
    }


}
