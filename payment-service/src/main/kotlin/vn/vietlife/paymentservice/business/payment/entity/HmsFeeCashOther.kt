package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "hms_fee_cash_other")
class HmsFeeCashOther(
    var code: String? = null,
    var type: Type? = null,
    var reasonId: UUID? = null,
    var total: BigDecimal? = null,
    var payerId: UUID? = null,
    var payerName: String? = null,
    var employee: UUID? = null,
    var date: LocalDate? = null,
    var feeMethod: UUID? = null,
    var note: String? = null
) : HmsFee() {
}

enum class Type {
    PATIENT,         // Thu từ bệnh nhân
    INTERNAL,          // Thu từ nội bộ
    OTHER     // Khác
}