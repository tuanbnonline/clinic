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
    var status: VoucherStatus? = null,
    var valid: Long? = null,
    var isActive: Boolean? = null,
    var discountPercent: Double? = null,

    var services: List<VoucherServicesResponse> = emptyList()

) : Serializable {
    constructor(voucher: Voucher) : this(
        id = voucher.id,
        type = voucher.type,
        code = voucher.code,
        name = voucher.name,
        valid = voucher.valid,
        status = voucher.status,
        isActive = voucher.isActive,
        discountPercent = voucher.discountPercent,
    )

    constructor(typeName: Long?, code: String?, name: String?) : this() {
        this.type = typeName
        this.code = code
        this.name = name
    }
}