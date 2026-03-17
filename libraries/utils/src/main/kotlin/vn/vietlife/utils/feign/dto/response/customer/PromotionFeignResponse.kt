package vn.vietlife.utils.feign.dto.response.customer

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class PromotionFeignResponse(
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
    var isDeleted: Boolean? = false,
)

data class PromotionPharmaFeignResponse(
    var id: UUID? = null,
    var programId: UUID? = null,
    var pharmaGroupId: UUID? = null,
    var pharmaId: UUID? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,

    var pharmaGroupName: String? = null,
    var pharmaName: String? = null,
)

