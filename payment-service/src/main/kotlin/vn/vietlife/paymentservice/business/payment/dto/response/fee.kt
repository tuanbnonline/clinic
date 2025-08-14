package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

interface FeeResponse {
    val feeId: UUID?
    val feeNumber: String?
}

interface FeeDetailResponse {
    val feeDetailId: UUID?
    val feeId: UUID?
    val serviceName: String?
    val serviceId: UUID?
    val intoMoney: BigDecimal?
}

interface FeeResponseSearchDataModel {
    val customerCode: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: String?
    val patientId: UUID?
    val transactionDate: LocalDate?
    val transactionType: String?
    val amount: BigDecimal?
    val profileCode: String?
    val employeeName: String?
}

interface RegisterCompletePaymentSearchDataModel {
    val feeNumber: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: String?
    val gender: UUID?
    val feePaymentTotal: BigDecimal?
    val feeDate: LocalDate?
    val feeType: UUID?
    val feeStatus: Long?
    val feeEmp: UUID?
}

interface PaymentHistoriesProjection {
    fun getId(): UUID?
    fun getSiteId(): UUID?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?

    fun getFeeType(): Short?
    fun getFeeNumber(): String?
    fun getPid(): UUID?
    fun getRegisterId(): UUID?
    fun getRegisterNum(): String?
    fun getRegisterType(): UUID?
    fun getFeeDate(): LocalDate?
    fun getFeeTime(): LocalDateTime?
    fun getFeeDept(): UUID?
    fun getFeeEmp(): UUID?
    fun getFeeRefundDate(): LocalDate?
    fun getFeeRefundTime(): LocalDateTime?
    fun getFeeRefundEmp(): UUID?
    fun getFeeRefund(): BigDecimal?
    fun getFeePaymentDate(): LocalDate?
    fun getFeePaymentTime(): LocalDateTime?
    fun getFeePaymentDept(): UUID?
    fun getFeePaymentEmp(): UUID?
    fun getFeePaymentTotal(): BigDecimal?
    fun getFeePaymentVAT(): BigDecimal?
    fun getFeePayment(): BigDecimal?
    fun getFeePaymentMethodId(): UUID?
    fun getFeePaymentCurrency(): UUID?
    fun getFeePaymentExcRate(): BigDecimal?
    fun getFeeStatus(): Int?
    fun getIsCancel(): Boolean?
    fun getIsRefund(): Boolean?
    fun getFeeIdx(): Long?
    fun getIsVAT(): Boolean
    fun getVatSeries(): String?
    fun getVatNumber(): String?
    fun getVatTax(): String?
    fun getVatName(): String?
    fun getVatAddress(): String?
    fun getVatDate(): LocalDate?
    fun getVatTime(): LocalDateTime?
    fun getVatEmp(): UUID?
    fun getRegisterTypeId(): UUID?
    fun getFeeRefDocument(): String?
    fun getCustomerCardId(): UUID?
    fun getVoucherId(): UUID?
    fun getFeeDiscountId(): UUID?
    fun getFeeDiscount(): BigDecimal?
    fun getIsInsurance(): Boolean
    fun getFeeInsPayment(): BigDecimal?
    fun getFeeVnInsPay(): BigDecimal?
    fun getFeeCash(): BigDecimal?
    fun getOutstandingAmount(): BigDecimal?
    fun getShiftId(): UUID?
    fun getIsMembercard(): Boolean?
    fun getIsVoucher(): Boolean?
    fun getDescription(): String?
}

interface PaymentDetailHistoriesProject {
    fun getId(): UUID?
    fun getSiteId(): UUID?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?

    //For fee
    fun getFeeId(): UUID?
    fun getFeeNumber(): String?
    fun getFeePaymentDate(): LocalDate?
    fun getFeePaymentTime(): LocalTime?
    fun getFeePayment(): BigDecimal?
    fun getFeeType(): Short?
    fun getVatNumber(): String?

    //
    fun getDeptOrderId(): UUID?
    fun getEmpOrderId(): UUID?
    fun getRegisterOrderNumber(): String?
    fun getFeeItemId(): UUID?
    fun getFeeItemName(): String?
    fun getIsCombo(): Boolean
    fun getComboId(): UUID?
    fun getFeeItemPriceType(): UUID?
    fun getFeeCurrencyId(): UUID?
    fun getFeeCurrencyExcRate(): BigDecimal?
    fun getQuantity(): Int?
    fun getPaymentContent(): String?
    fun getFeePriceBase(): BigDecimal?
    fun getFeePriceSub(): BigDecimal?
    fun getFeePriceSubCash(): BigDecimal?
    fun getFeePriceCash(): BigDecimal?
    fun getFeeTotalRevenue(): BigDecimal?
    fun getFeeDiscount(): BigDecimal?
    fun getFeeTotalAmount(): BigDecimal?
    fun getFeeInsuranceAmount(): BigDecimal?
    fun getFeeTotalPaid(): BigDecimal?
    fun getFeePaid(): BigDecimal?
    fun getFeeOutstandingAmount(): BigDecimal?
    fun getFeeStatus(): Int?
    fun getFeeRefDoc(): UUID?
    fun getUsageStatus(): Int?
    fun getSiteName(): String?
    fun getEmpOrderName(): String?
}

interface RegisterResponse {
    var id: UUID?
    var siteId: UUID?
    var code: String?
    var patientId: UUID?
    var registerType: UUID?
    var requestType: UUID?
}

interface FeeDiscountRes {
    var discountNo: String?
    var discountReason: Int?
    var discountRef: UUID?
    var discountRefNo: String?

}