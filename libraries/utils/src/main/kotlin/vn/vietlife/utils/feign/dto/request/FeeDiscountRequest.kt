package vn.vietlife.utils.feign.dto.request

import vn.vietlife.core.constant.payment.DiscountReasonCode
import java.math.BigDecimal
import java.util.*

class FeeDiscountRequest(
    val discountDTO: DiscountRequest?,
    val lstServiceDTO: List<DiscountServiceRequest>?,
)

data class DiscountRequest(
    val discountReason: UUID?,
    val discountType: Int?,
    val discountMethod: Int?,
    val discountAmount: BigDecimal?,
    val description: String?,
    val patientId: UUID?,
    val registerId: UUID?,
    val discountRef: UUID?,
    val discountRefNo: String?,
    val discountReasonCode: DiscountReasonCode?,
)

data class DiscountServiceRequest(
    var registerServiceId: UUID,
    var discountAmount: BigDecimal = BigDecimal.ZERO,
    var intoMoney: BigDecimal = BigDecimal.ZERO,
    var realRevenue: BigDecimal = BigDecimal.ZERO,
)