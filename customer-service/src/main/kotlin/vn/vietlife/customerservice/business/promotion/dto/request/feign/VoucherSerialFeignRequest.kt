package vn.vietlife.customerservice.business.promotion.dto.request.feign

import java.time.LocalDateTime
import java.util.*

data class VoucherSerialFeignRequest(
    var id: UUID? = null,
    var used: Boolean? = false,
    var customerId: UUID? = null,
    var refDoc: String? = null,
    var date: LocalDateTime? = null,
    var serial: String? = null,
) {
}