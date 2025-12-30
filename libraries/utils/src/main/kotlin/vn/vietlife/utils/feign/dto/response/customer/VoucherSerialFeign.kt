package vn.vietlife.utils.feign.dto.response.customer

import vn.vietlife.core.constant.customer.VoucherSerialStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class VoucherSerialEntityFeignResponse(
    var id: UUID? = null,
    var voucherId: UUID? = null,
    var voucherPublishId: UUID? = null,
    var serial: String? = null,
    var used: Boolean? = false,
    var validFrom: LocalDate? = null,
    var validTo: LocalDate? = null,
    var customerId: UUID? = null,
    var refDoc: UUID? = null,
    var date: LocalDateTime? = null,
    var status: VoucherSerialStatus? = null,
)