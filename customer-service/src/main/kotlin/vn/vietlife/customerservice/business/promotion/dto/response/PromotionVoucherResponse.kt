package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.PromotionVoucher

data class PromotionVoucherResponse(
    var id: Long? = null,
    var programId: Long? = null,
    var voucherCode: String? = null,
    var voucherName: String? = null,
) {
    constructor(voucher: PromotionVoucher, voucherName: String?) : this(
        id = voucher.id,
        programId = voucher.programId,
        voucherCode = voucher.voucherCode,
        voucherName = voucherName,
    )
}
