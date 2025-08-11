package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "hms_fee_expense")
class HmsFeeExpense(
    var code: String? = null,
    var type: TypeExpense? = null,
    var reasonId: UUID? = null,
    var total: BigDecimal? = null,
    var receivedId: UUID? = null,
    var receivedName: String? = null,
    var employee: UUID? = null,
    var date: LocalDate? = null,
    var note: String? = null
) : HmsFee() {
}

enum class TypeExpense {
    PATIENT,         // chi cho bệnh nhân
    INTERNAL,          // chi cho nội bộ
    OTHER     // Khác
}

