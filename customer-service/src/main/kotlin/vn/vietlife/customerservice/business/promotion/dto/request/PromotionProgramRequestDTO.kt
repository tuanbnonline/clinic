package vn.vietlife.customerservice.business.promotion.dto.request

import java.math.BigDecimal
import java.time.LocalDateTime

data class PromotionProgramRequestDTO(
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
)
