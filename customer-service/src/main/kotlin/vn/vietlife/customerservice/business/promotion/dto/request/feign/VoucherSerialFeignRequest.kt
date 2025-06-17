package vn.vietlife.customerservice.business.promotion.dto.request.feign

import java.time.LocalDateTime

data class VoucherSerialFeignRequest(
    var id: Long?,
    var used: Boolean? = false,
    var customerId: Long? = null,
    var refDoc: Long? = null,
    var date: LocalDateTime? = null,
) {
}