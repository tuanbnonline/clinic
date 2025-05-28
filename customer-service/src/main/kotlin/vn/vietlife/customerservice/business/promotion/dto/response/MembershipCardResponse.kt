package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipCard}
 */
data class MembershipCardResponse(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var minRevenue: BigDecimal? = null,
    var minVisit: Int? = null,
    var discountPercent: Double? = null,
    var duration: Int? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var type: Long? = null,
    var typeName: String? = null,
    var services: List<MembershipCardServicesResponse> = emptyList()
) : Serializable {
    constructor(c: MembershipCard) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdatedBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        minRevenue = c.minRevenue,
        minVisit = c.minVisit,
        discountPercent = c.discountPercent,
        duration = c.duration,
        note = c.note,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
    )

    constructor(typeName: Long?, code: String?, name: String?) : this() {
        this.type = typeName
        this.code = code
        this.name = name
    }
}