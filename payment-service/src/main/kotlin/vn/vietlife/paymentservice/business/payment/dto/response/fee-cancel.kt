package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate

interface FeeCancelResponse {
    var cancelDetailId: Long?
    var employeeFee: String?
    var feeNumber: String?
    var feeCancelTime: LocalDate?
    var cancelNo: String?
    var employeeCancel: String?
    var feeCancel: BigDecimal?
    var feeCancelReason: Long?
    var serviceName: String?
    var note: String?
}