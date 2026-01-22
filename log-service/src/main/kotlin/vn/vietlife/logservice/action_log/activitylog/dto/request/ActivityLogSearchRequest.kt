package vn.vietlife.logservice.action_log.activitylog.dto.request

import java.time.LocalDate

data class ActivityLogSearchRequest(
    var userName: String? = null,
    var actionName: String? = null,
    var startTimeFrom: LocalDate? = null,
    var startTimeTo: LocalDate? = null,
)