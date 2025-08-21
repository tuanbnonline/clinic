package vn.vietlife.customerservice.business.promotion.dto.response

import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices}
 */
data class MembershipCardServicesResponse(
    var id: UUID? = null,
    var membershipId: UUID? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupName: String? = null,
) :
    Serializable {
}