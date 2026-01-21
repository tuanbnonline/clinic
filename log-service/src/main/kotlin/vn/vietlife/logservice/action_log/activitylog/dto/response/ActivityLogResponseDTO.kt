package vn.vietlife.logservice.action_log.activitylog.dto.response

import java.time.LocalDateTime
import java.util.UUID

data class ActivityLogResponseDTO(
    val userName: String? = null,
    val actionName: String? = null,
    val startTime: LocalDateTime? = null,
    val endTime: LocalDateTime? = null,
    val serviceName: String? = null,
    val siteName: String? = null,
    val errorMessage: String? = null,
    val ipAddress: String? = null,
    val metadata: String? = null,
    val methodHash: String? = null,
    val request: String? = null,
    val resource: String? = null,
    val response: String? = null,
    val source: String? = null,
    val status: Int? = null,
    val timestamp: LocalDateTime? = null,
    val traceId: UUID? = null
)
