package vn.vietlife.customerservice.business.promotion.dto.request

class SearchVoucherRequest(
    val voucherTypeId: Long? = null,
    val voucherCode: String? = null,
    var voucherName: String? = null,
)