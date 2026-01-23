package vn.vietlife.logservice.audit_log.auditlog.exception

import vn.vietlife.logservice.entity.ActionLog
import vn.vietlife.utils.exception.AppException
import java.util.UUID

open class AuditLogException(code: String, message: String, data: Any?, clazz: Class<*> = ActionLog::class.java) :
    AppException(code, message, data, clazz)

class AuditLogNotFoundException(id: UUID): AuditLogException(
    code = "AUDIT_LOG_NOT_FOUND",
    message = "AuditLog not found with id = $id",
    data = mapOf("id" to id)
)

class AuditLogExportEmptyException(): AuditLogException(
    code = "AUDIT_LOG_EXPORT_EMPTY_EXCEPTION",
    message = "Không có dữ liệu",
    data = ""
)
