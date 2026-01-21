package vn.vietlife.logservice.action_log.activitylog.dto.projection

import java.time.LocalDateTime
import java.util.UUID

interface ActivityLogProjection {
    fun getUserName(): String?
    fun getActionName(): String?
    fun getStartTime(): Long?
    fun getServiceName(): String?
    fun getSiteName(): String?
    fun getEndTime(): Long?
    fun getErrorMessage(): String?
    fun getIpAddress(): String?
    fun getMetadata(): String?
    fun getMethodHash(): String?
    fun getRequest(): String? //json
    fun getResource(): String?
    fun getResponse(): String? //json
    fun getSource(): String?
    fun getStatus(): Int?
    fun getTimestamp(): LocalDateTime?
    fun getTraceId(): UUID?
}