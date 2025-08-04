package vn.vietlife.customerservice.business.promotion.dto.request

data class VoucherRequest(
    var type: Long? = null,
    var code: String,
    var name: String? = null,

    //Số ngày hiệu lực (tính theo ngày))
    var valid: Long? = null,
    var discountPercent: Double? = null,
    var services: List<VoucherServiceRequest> = emptyList(),
) {
}

data class VoucherServiceRequest(
    var serviceId: Long? = null,
)

