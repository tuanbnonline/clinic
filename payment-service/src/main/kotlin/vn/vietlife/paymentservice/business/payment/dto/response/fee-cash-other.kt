package vn.vietlife.paymentservice.business.payment.dto.response

import vn.vietlife.core.constant.payment.FeeCashOtherType
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface FeeCashOtherSearchDataModel {
    var id: UUID?
    var code: String?
    var payerName: String?
    var note: String?
    var total: BigDecimal?
    var reasonId: UUID?
    var type: FeeCashOtherType?
    var feeMethod: UUID?
    var employee: String?
    var date: LocalDate?
}