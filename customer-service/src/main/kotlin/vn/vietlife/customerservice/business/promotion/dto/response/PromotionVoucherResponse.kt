package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.PromotionVoucher
import java.util.*

data class PromotionVoucherResponse(
    var id: UUID? = null,
    var programId: UUID? = null,
    var voucherId: UUID? = null,
    var voucherName: String? = null,
) {
    constructor(voucher: PromotionVoucher, voucherName: String?) : this(
        id = voucher.id,
        programId = voucher.programId,
        voucherId = voucher.voucherId,
        voucherName = voucherName,
    )
}
