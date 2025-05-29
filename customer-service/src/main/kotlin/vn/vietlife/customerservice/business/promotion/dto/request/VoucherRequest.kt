package vn.vietlife.customerservice.business.promotion.dto.request

import vn.vietlife.customerservice.business.promotion.entity.VoucherStatus
import java.time.LocalDateTime

data class VoucherRequest(
    var type: Long? = null,
    var code: String,
    var name: String? = null,
    var quantity: Int? = null,
    var validFrom: LocalDateTime? = null,
    var validTo: LocalDateTime? = null,
    var usageLimit: Long? = null,
    var status: VoucherStatus? = null,
    var isActive: Boolean? = null,
    var discountPercent: Double? = null,
    var services: List<VoucherServiceRequest> = emptyList(),

    )

data class VoucherServiceRequest(
    var serviceId: Long? = null,
)

