package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime

data class ProgramWithPolicyResponse(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var typeId: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var siteId: Long? = null,
    var effectiveDate: LocalDateTime? = null,
    var expireDate: LocalDateTime? = null,
    var maxUsage: Long? = null,
    var onlyVoucher: Boolean? = null,
    var onlyMembershipcard: Boolean? = null,
    var employeeId: Long? = null,
    var budget: BigDecimal? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,

    var policies: List<ProgramPoliciesResponse>? = null,
)
