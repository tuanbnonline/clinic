package vn.vietlife.utils.feign.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class ServiceComboCustomerFeignResponse(
    var id: UUID? = null,
    var siteId: UUID? = null,
    var comboId: UUID? = null,
    var customerId: UUID? = null,
    var contractNumber: String? = null,
    var contractTime: LocalDateTime? = null,
    var activeTime: LocalDateTime? = null,
    var expireTime: LocalDateTime? = null,
    var priceBase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var employeeId: UUID? = null,
//    var paymentStatus: PaymentStatus? = PaymentStatus.UNPAID,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)
