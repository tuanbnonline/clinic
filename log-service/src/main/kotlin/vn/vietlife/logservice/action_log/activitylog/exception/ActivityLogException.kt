package vn.vietlife.logservice.action_log.activitylog.exception

import vn.vietlife.logservice.entity.ActionLog
import vn.vietlife.utils.exception.AppException
import java.util.UUID

open class ActivityLogException(code: String, message: String, data: Any?, clazz: Class<*> = ActionLog::class.java) :
    AppException(code, message, data, clazz)

class ActivityLogNotFoundException(id: UUID): ActivityLogException(
    code = "ACTIVITY_LOG_NOT_FOUND",
    message = "ActivityLog not found with id = $id",
    data = mapOf("id" to id)
)
