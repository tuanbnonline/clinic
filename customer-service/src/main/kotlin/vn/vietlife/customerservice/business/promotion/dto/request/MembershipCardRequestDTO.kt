package vn.vietlife.customerservice.business.promotion.dto.request

import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.util.*

data class MembershipCardRequestDTO(
    @field:NotNull
    var code: String,
    var name: String? = null,
    var type: UUID? = null,
    var minRevenue: BigDecimal? = null,
    var minVisit: Int? = null,
    var discountPercent: Double? = null,
    var duration: Int? = null,
    var note: String? = null,
    @field:NotNull
    var isActive: Boolean? = true,
    var services: List<MembershipCardServiceRequestDTO> = emptyList(),
)

data class MembershipCardServiceRequestDTO(
    var serviceId: UUID? = null,
)

