package vn.vietlife.log_util

import vn.vietlife.utils.RequestMetadata
import java.time.Instant
import java.util.UUID

class AuditLogDTO {
    var timestamp: Instant? = null
    var serviceName: String? = null
    var traceId: UUID? = null
    var userId: UUID? = null
    var siteId: UUID? = null
    var metadata: String? = null
    var source: String? = null
    var resource: String? = null
    var request: String? = null
    var response: String? = null
    var errorMessage: String? = null
    var startTime: Long? = null
    var endTime: Long? = null
}