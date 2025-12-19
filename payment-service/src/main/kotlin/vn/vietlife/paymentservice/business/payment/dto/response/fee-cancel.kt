package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface FeeCancelResponse {
    var feeCancelId: UUID?
    var cancelDetailId: UUID?
    var employeeFee: String?
    var feeNumber: String?
    var feeCancelTime: LocalDate?
    var cancelNo: String?
    var employeeCancel: String?
    var feeCancel: BigDecimal?
    var feeCancelReason: UUID?
    var serviceName: String?
    var note: String?
}

interface CancelReturn {
    var id: UUID?
    var cancelNo: String?
    var typeCancel: UUID?
    var feeCancel: BigDecimal?
}