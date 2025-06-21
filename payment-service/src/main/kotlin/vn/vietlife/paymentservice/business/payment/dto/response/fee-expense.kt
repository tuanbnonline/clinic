package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal

interface FeeExpenseSearchDataModel {
    var customerName: String?
    var note: String?
    var total: BigDecimal?
    var reasonId: Long?
    var type: Long?
    var employee: String?
}