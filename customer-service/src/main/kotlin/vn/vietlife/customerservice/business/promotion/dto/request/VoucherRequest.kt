package vn.vietlife.customerservice.business.promotion.dto.request

import vn.vietlife.customerservice.business.promotion.entity.VoucherStatus
import java.time.LocalDateTime

data class VoucherRequest(
    var type: Long? = null,
    var code: String,
    var name: String? = null,
    var quantity: Int? = null,

    var usageLimit: Long? = null,
    var status: VoucherStatus? = null,
    var isActive: Boolean? = null,
    var monthDuration: Long? = null,
    var discountPercent: Double? = null,
    var note: String? = null,
    var services: List<VoucherServiceRequest> = emptyList(),
) {
    val validFrom: LocalDateTime?
        get() = LocalDateTime.now()
    val validTo: LocalDateTime?
        get() = if (monthDuration != null) validFrom?.plusMonths(monthDuration!!) else null
}

data class VoucherServiceRequest(
    var serviceId: Long? = null,
)

