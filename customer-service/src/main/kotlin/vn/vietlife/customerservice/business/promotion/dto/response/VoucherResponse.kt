package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.core.constant.customer.VoucherDiscountType
import vn.vietlife.core.constant.customer.VoucherStatus
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import java.io.Serializable
import java.math.BigDecimal
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.promotion.entity.Voucher}
 */
data class VoucherResponse(
    var id: UUID? = null,
    var type: UUID? = null,
    var typeName: String? = null,
    var code: String? = null,
    var name: String? = null,
    var status: VoucherStatus? = null,
    var valid: Long? = null,
    var isActive: Boolean? = null,
    var discountPercent: Double? = null,
    var discountAmount: BigDecimal? = null,
    var discountType: VoucherDiscountType? = null,

    var services: List<VoucherServicesResponse> = emptyList(),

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
        discountAmount = voucher.discountAmount,
    )

    constructor(typeName: UUID?, code: String?, name: String?) : this() {
        this.type = typeName
        this.code = code
        this.name = name
    }
}