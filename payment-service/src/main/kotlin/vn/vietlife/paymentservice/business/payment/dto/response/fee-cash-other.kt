package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate

interface FeeCashOtherSearchDataModel {
    var id: Long?
    var code: String?
    var payerName: String?
    var note: String?
    var total: BigDecimal?
    var reasonId: Long?
    var type: Long?
    var feeMethod: Long?
    var employee: String?
    var date: LocalDate?
}