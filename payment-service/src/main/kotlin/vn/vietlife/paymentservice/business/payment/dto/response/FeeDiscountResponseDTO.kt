package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime

interface FeeDiscountResponseDTO {
    var patientDiscountDetailId: String?
    var discountReason: Long?
    var discountRefNo: Long?
    var discountMethod: Long?
    var discountTotal: BigDecimal?
    var discountType: Long?
    var costBefore: BigDecimal?
    var description: String?
    var employeeId: Long?
    var feeReturnTime: LocalDateTime?
}