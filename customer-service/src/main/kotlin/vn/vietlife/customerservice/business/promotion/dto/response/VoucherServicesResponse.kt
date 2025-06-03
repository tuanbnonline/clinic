package vn.vietlife.customerservice.business.promotion.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices}
 */
data class VoucherServicesResponse(
    var id: Long? = null,
    var voucherCode: String? = null,
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupName: String? = null,
) :
    Serializable {

}