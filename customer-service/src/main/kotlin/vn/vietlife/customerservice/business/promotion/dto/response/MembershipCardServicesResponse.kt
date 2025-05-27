package vn.vietlife.customerservice.business.promotion.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices}
 */
data class MembershipCardServicesResponse(
    var id: Long? = null,
    var memcardCode: String? = null,
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupName: String? = null,
) :
    Serializable {
}