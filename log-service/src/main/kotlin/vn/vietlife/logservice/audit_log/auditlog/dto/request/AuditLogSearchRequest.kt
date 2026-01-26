package vn.vietlife.logservice.audit_log.auditlog.dto.request

import java.time.LocalDate

data class AuditLogSearchRequest(
    var userName: String? = null,
    var actionName: String? = null,
    var startTimeFrom: LocalDate? = null,
    var startTimeTo: LocalDate? = null,
)