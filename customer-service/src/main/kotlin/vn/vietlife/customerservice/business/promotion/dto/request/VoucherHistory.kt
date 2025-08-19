package vn.vietlife.customerservice.business.promotion.dto.request

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class VoucherHistoryRequest(
    var voucherId: UUID? = null,
    var serial: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var date: LocalDate? = null,
    var paymentId: UUID? = null,
    var total: BigDecimal? = null,
    var payment: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var discountRefNo: String? = null,
) {
}