package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "hms_fee_expense")
class HmsFeeExpense(
    var code: String? = null,
    var type: TypeExpense? = null,
    var reasonId: Long? = null,
    var total: BigDecimal? = null,
    var receivedId: Long? = null,
    var receivedName: String? = null,
    var employee: Long? = null,
    var date: LocalDateTime? = null,
    var note: String? = null
) : HmsFee() {
}

enum class TypeExpense {
    PATIENT,         // chi cho bệnh nhân
    INTERNAL,          // chi cho nội bộ
    OTHER     // Khác
}

