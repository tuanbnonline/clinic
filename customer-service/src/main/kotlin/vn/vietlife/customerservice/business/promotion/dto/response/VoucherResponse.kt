package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.Voucher
import vn.vietlife.customerservice.business.promotion.entity.VoucherStatus
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.Voucher}
 */
data class VoucherResponse(
    var createdAt: LocalDateTime? = null,
    var createdBy: Long? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var id: Long? = null,
    var type: Long? = null,
    var typeName: String? = null,
    var code: String? = null,
    var name: String? = null,
    var quantity: Int? = null,
    var monthDuration: Long? = null,
    var validFrom: LocalDateTime? = null,
    var validTo: LocalDateTime? = null,
    var usageLimit: Long? = null,
    var status: VoucherStatus? = null,
    var isActive: Boolean? = null,
    var note: String? = null,
    var discountPercent: Double? = null,

    var services: List<VoucherServicesResponse> = emptyList()

) : Serializable {
    constructor(voucher: Voucher) : this(
        createdAt = voucher.createdAt,
        createdBy = voucher.createdBy,
        lastUpdatedAt = voucher.lastUpdatedAt,
        lastUpdatedBy = voucher.lastUpdatedBy,
        type = voucher.type,
        code = voucher.code,
        name = voucher.name,
        quantity = voucher.quantity,
        validFrom = voucher.validFrom,
        validTo = voucher.validTo,
        usageLimit = voucher.usageLimit,
        status = voucher.status,
    )

    constructor(typeName: Long?, code: String?, name: String?) : this() {
        this.type = typeName
        this.code = code
        this.name = name
    }
}