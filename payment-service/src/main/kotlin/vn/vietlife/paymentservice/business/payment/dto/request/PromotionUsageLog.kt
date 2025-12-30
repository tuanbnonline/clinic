package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class PromotionUsageLogRequest(
    var id: UUID? = null,
    var promotionId: UUID? = null,
    var customerId: UUID? = null,
    var refId: UUID? = null,
    var invoiceId: UUID? = null,
    var invoiceValue: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var date: LocalDateTime? = null,
    var voucherSerial: String? = null,
    var membershipSerial: String? = null
)