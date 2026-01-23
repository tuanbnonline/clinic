package vn.vietlife.logservice.action_log.activitylog.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.logservice.action_log.activitylog.dto.request.ActivityLogSearchRequest
import vn.vietlife.logservice.action_log.activitylog.service.ActivityLogService
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("/api/v1/action-log/activity-log")
class ActivityLogController(val activityLogService: ActivityLogService) {

    @GetMapping()
    fun searchActivityLog(searchModel: ActivityLogSearchRequest, pageable: Pageable) =
        BaseResponse(activityLogService.searchActivityLog(searchModel, pageable))

    @GetMapping("/{id}")
    fun getActivityLogById(@PathVariable id: UUID) = BaseResponse(activityLogService.getActivityLogById(id))


    @GetMapping("/export")
    fun export(searchModel: ActivityLogSearchRequest): ByteArray? {
        return activityLogService.exportActivityLogStream(searchModel)
    }
}