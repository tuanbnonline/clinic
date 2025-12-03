package vn.vietlife.customerservice.business.promotion.dto.request

import vn.vietlife.core.constant.customer.VoucherDiscountType
import java.math.BigDecimal
import java.util.*

data class VoucherRequest(
    var type: UUID? = null,
    var code: String,
    var name: String? = null,

    //Số ngày hiệu lực (tính theo ngày))
    var valid: Long? = null,
    var discountPercent: Double? = null,
    var discountAmount: Double? = null,
    var services: List<VoucherServiceRequest> = emptyList(),

    var discountType: VoucherDiscountType? = null,
)

data class VoucherServiceRequest(
    var serviceId: UUID? = null,
    var discountPercent: BigDecimal? = null,
    var discountAmount: BigDecimal? = null,
)

