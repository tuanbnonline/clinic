package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.dto.projection.VoucherServicesProjection
import java.io.Serializable
import java.math.BigDecimal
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
    var discountAmount: BigDecimal? = null,
    var discountPercent: BigDecimal? = null,
) : Serializable {
    constructor(projection: VoucherServicesProjection) : this(
        id = projection.getId(),
        voucherCode = projection.getVoucherCode(),
        serviceId = projection.getServiceId(),
        serviceCode = projection.getServiceCode(),
        serviceName = projection.getServiceName(),
        serviceGroupName = projection.getServiceGroupName(),
        discountAmount = projection.getDiscountAmount(),
        discountPercent = projection.getDiscountPercent(),
    )
}