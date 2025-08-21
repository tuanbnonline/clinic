package vn.vietlife.utils.feign.dto.response.feign

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class VoucherHistoryFeign(
    var voucherId: UUID? = null,
    var serial: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var date: LocalDate? = null,
    var paymentId: UUID? = null,
    var total: BigDecimal? = null,
    var payment: BigDecimal? = null,
    var discount: BigDecimal? = null,
) {
}

data class MembershipHistoryFeign(
    var membershipCardId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var date: LocalDate? = null,
    var paymentId: UUID? = null,
    var total: BigDecimal? = null,
    var payment: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var point:  Int? = null,
    var level:  Int? = null,
) {
}