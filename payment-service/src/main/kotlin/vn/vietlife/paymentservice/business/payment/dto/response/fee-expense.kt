package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate

interface FeeExpenseSearchDataModel {
    var id: Long?
    var code: String?
    var receivedName: String?
    var note: String?
    var total: BigDecimal?
    var reasonId: Long?
    var type: Long?
    var employee: String?
    var date: LocalDate?
}