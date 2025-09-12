package vn.vietlife.utils.feign.dto.response.customer

import java.time.LocalDate
import java.util.*

data class MembershipCardSerialFeignResponse(
    var id: UUID? = null,
    var serial: String? = null,
    var membershipId: UUID? = null,
    var membershipPublishId: UUID? = null,
    var customerName: String? = null,
    var customerCode: String? = null,
    var customerPhone: String? = null,
    var issueDate: LocalDate? = null,
    var docNum: String? = null,
    var version: Int? = null,
)
