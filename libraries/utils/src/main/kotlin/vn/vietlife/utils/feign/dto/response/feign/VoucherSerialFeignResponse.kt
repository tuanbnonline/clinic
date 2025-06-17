package vn.vietlife.utils.feign.dto.response.feign

import java.time.LocalDateTime

data class VoucherSerialFeignResponse(
    var id: Long? = null,
    var used: Boolean? = false,
    var customerId: Long? = null,
    var refDoc: Long? = null,
    var date: LocalDateTime? = null,
) {
}