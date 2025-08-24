package vn.vietlife.customerservice.business.promotion.dto.response

import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices}
 */
data class VoucherServicesResponse(
    var id: UUID? = null,
    var voucherCode: String? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupName: String? = null,
) :
    Serializable {

}