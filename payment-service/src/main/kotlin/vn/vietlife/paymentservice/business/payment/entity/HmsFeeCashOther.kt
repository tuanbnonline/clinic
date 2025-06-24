package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "hms_fee_cash_other")
class HmsFeeCashOther(
    var code: String? = null,
    var type: Type? = null,
    var reasonId: Long? = null,
    var total: BigDecimal? = null,
    var payerId: Long? = null,
    var payerName: String? = null,
    var employee: Long? = null,
    var date: LocalDate? = null,
    var feeMethod: Long? = null,
    var note: String? = null
) : HmsFee() {
}

enum class Type {
    PATIENT,         // Thu từ bệnh nhân
    INTERNAL,          // Thu từ nội bộ
    OTHER     // Khác
}