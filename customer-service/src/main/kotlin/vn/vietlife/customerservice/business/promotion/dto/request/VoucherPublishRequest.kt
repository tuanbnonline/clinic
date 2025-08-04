package vn.vietlife.customerservice.business.promotion.dto.request

import java.time.LocalDate

data class VoucherPublishRequest(
    var voucherId: Long,
    var docNum: String? = null,
    var issuedDate: LocalDate? = null,
    var quantity: Long,
)


