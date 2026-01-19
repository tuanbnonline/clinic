package vn.vietlife.customerservice.business.promotion.dto.request

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import vn.vietlife.core.constant.customer.VoucherDiscountType
import java.math.BigDecimal
import java.util.*

data class VoucherRequest(
    var type: UUID? = null,
    var code: String,
    var name: String? = null,

    var valid: Long? = null,
    @field:Min(0, message = "Phần trăm giảm giá không được âm")
    @field:Max(100, message = "Phần trăm giảm giá không được vượt quá 100")
    var discountPercent: Double? = null,
    @field:DecimalMin("0", message = "Số tiền giảm giá không được âm")
    var discountAmount: BigDecimal? = null,
    var services: List<VoucherServiceRequest> = emptyList(),

    var discountType: VoucherDiscountType? = null,
)

data class VoucherServiceRequest(
    var serviceId: UUID? = null,
    @field:Min(0, message = "Phần trăm giảm giá không được âm")
    @field:Max(100, message = "Phần trăm giảm giá không được vượt quá 100")
    var discountPercent: BigDecimal? = null,
    @field:DecimalMin("0", message = "Số tiền giảm giá không được âm")
    var discountAmount: BigDecimal? = null,
)

