package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardStatus
import java.io.Serializable
import java.math.BigDecimal
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipCard}
 */
data class MembershipCardResponse(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var minRevenue: BigDecimal? = null,
    var minVisit: Int? = null,
    var discountPercent: Double? = null,
    var duration: Int? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var type: UUID? = null,
    var typeName: String? = null,
    var status: MembershipCardStatus? = null,
    var services: List<MembershipCardServicesResponse> = emptyList(),
) : Serializable {
    constructor(c: MembershipCard) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        minRevenue = c.minRevenue,
        minVisit = c.minVisit,
        discountPercent = c.discountPercent,
        duration = c.duration,
        note = c.note,
        isActive = c.isActive,
        type = c.type,
        status = c.status,
    )

    constructor(typeName: UUID?, code: String?, name: String?) : this() {
        this.type = typeName
        this.code = code
        this.name = name
    }
}