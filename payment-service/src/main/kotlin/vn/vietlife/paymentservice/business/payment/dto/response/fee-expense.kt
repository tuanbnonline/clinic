package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface FeeExpenseSearchDataModel {
    var id: UUID?
    var code: String?
    var receivedName: String?
    var note: String?
    var total: BigDecimal?
    var reasonId: UUID?
    var type: Long?
    var employee: String?
    var date: LocalDate?
}