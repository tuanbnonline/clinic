package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class ProgramWithPolicyResponse(
    var id: UUID? = null,
    var typeId: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var siteId: UUID? = null,
    var effectiveDate: LocalDateTime? = null,
    var expireDate: LocalDateTime? = null,
    var maxUsage: Long? = null,
    var onlyVoucher: Boolean? = null,
    var onlyMembershipcard: Boolean? = null,
    var employeeId: UUID? = null,
    var budget: BigDecimal? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var policies: List<ProgramPoliciesResponse>? = null,
)
