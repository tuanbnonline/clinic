package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.PromotionProgram
import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.PromotionProgram}
 */
data class PromotionProgramDTO(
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
    var hasCloseMember: Boolean? = false
) : Serializable {
    constructor(e: PromotionProgram) : this(
        e.id,
        e.typeId,
        e.code,
        e.name,
        e.siteId,
        e.effectiveDate,
        e.expireDate,
        e.maxUsage,
        e.onlyVoucher,
        e.onlyMembershipcard,
        e.employeeId,
        e.budget,
        e.description,
        e.isActive,
        e.isDeleted,
    )
}