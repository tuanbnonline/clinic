package vn.vietlife.utils.feign.dto.response.feign

import java.time.LocalDateTime
import java.util.*

data class VoucherSerialFeignResponse(
    var id: UUID? = null,
    var used: Boolean? = false,
    var customerId: UUID? = null,
    var refDoc: UUID? = null,
    var date: LocalDateTime? = null,
) {
}