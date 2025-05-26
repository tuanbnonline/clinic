package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.VoucherServices
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices}
 */
data class VoucherServicesResponse(
    var id: Long? = null,
    var voucherCode: String? = null,
    var serviceId: Long? = null,
    var serviceName: String? = null,
    var serviceGroupName: String? = null,
) :
    Serializable {
    constructor(c: VoucherServices, serviceName: String? = null, serviceGroupName: String? = null) :
            this(
                id = c.id, voucherCode = c.voucherCode, serviceId = c.serviceId,
                serviceName = serviceName, serviceGroupName = serviceGroupName
            )
}