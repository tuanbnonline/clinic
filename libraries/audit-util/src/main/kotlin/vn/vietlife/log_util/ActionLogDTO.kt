package vn.vietlife.log_util

import java.time.Instant
import java.util.*

class ActionLogDTO {
    var timestamp: Instant? = null
    var serviceName: String? = null
    var traceId: UUID? = null
    var userId: UUID? = null
    var siteId: UUID? = null
    var metadata: String? = null
    var source: String? = null
    var resource: String? = null
    var action: String? = null
    var ipAddress: String? = null
    var status: Int? = null
    var request: String? = null
    var response: String? = null
    var errorMessage: String? = null
    var startTime: Long? = null
    var endTime: Long? = null
}
