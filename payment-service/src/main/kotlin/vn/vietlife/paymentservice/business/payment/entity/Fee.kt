package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Entity
@Table(name = "hms_fee")
class Fee(

    var feeType: FeeType? = null,
    var feeNumber: String? = null,
    var pid: Long? = null,
    var registerId: Long? = null,
    var registerNum: String? = null,
    var registerType: Long? = null,
    var feeDate: LocalDate? = null,
    var feeTime: LocalDateTime? = null,
    var feeDept: Long? = null,
    var feeEmp: Long? = null,
    var feeRefundDate: LocalDate? = null,
    var feeRefundTime: LocalDateTime? = null,
    var feeRefundEmp: Long? = null,
    var feeRefund: BigDecimal? = null,
    var feePaymentDate: LocalDate? = null,
    var feePaymentTime: LocalDateTime? = null,
    var feePaymentDept: Long? = null,
    var feePaymentEmp: Long? = null,
    var feePaymentTotal: BigDecimal? = null,
    var feePaymentVAT: BigDecimal? = null,
    var feePayment: BigDecimal? = null,
    var feePaymentMethodId: Long? = null,
    var feePaymentCurrency: Long? = null,
    var feePaymentExcRate: BigDecimal? = null,
    var feeStatus: Int? = null,
    var isCancel: Boolean = false,
    var isRefund: Boolean = false,
    var feeIdx: Long? = null,
    var isVAT: Boolean = false,
    var vatSeries: String? = null,
    var vatNumber: Long? = null,
    var vatTax: Long? = null,
    var vatName: String? = null,
    var vatAddress: String? = null,
    var vatDate: LocalDate? = null,
    var vatTime: LocalDateTime? = null,
    var vatEmp: Long? = null,
    var registerTypeId: Long? = null,
    var feeRefDocument: String? = null,
    var customerCardId: Long? = null,
    var voucherId: Long? = null,
    var feeDiscountId: Long? = null,
    var feeDiscount: BigDecimal? = null,
    var isInsurance: Boolean = false,
    var feeInsPayment: BigDecimal? = null,
    var feeVnInsPay: BigDecimal? = null,
    var feeCash: BigDecimal? = null,
    var outstandingAmount: BigDecimal? = null,
    var shiftId: Long? = null,
    var isMembercard: Boolean = false,
    var isVoucher: Boolean = false,
    var description: String? = null,
    var patientPay: BigDecimal? = null,
    var patientLeftover: BigDecimal? = null,
    var paymentContent: String? = null,
) : HmsFee() {}

enum class FeeType {
    T,     // Thu phí chỉ định
    A,     // Tạm ứng
    H,     // Hoàn trả
    G,     // Thu gói
    P      // Thu thuốc
}