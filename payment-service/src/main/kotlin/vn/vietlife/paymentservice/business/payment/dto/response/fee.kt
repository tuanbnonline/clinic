package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Collections.emptyList

interface FeeResponse {
    val feeId: Long?
    val feeNumber: String?
}

interface FeeDetailResponse {
    val feeDetailId: Long?
    val feeId: Long?
    val serviceName: String?
    val serviceId: Long?
    val intoMoney: BigDecimal?
}

interface FeeResponseSearchDataModel {
    val customerCode: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: String?
    val patientId: Long?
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
    val gender: Long?
    val feePaymentTotal: BigDecimal?
    val feeDate: LocalDate?
    val feeType: Long?
    val feeStatus: Long?
    val feeEmp: Long?
}

interface PaymentHistoriesProjection {
    fun getId(): Long?
    fun getSiteId(): Long?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?

    fun getFeeType(): Short?
    fun getFeeNumber(): String?
    fun getPid(): Long?
    fun getRegisterId(): Long?
    fun getRegisterNum(): String?
    fun getRegisterType(): Long?
    fun getFeeDate(): LocalDate?
    fun getFeeTime(): LocalDateTime?
    fun getFeeDept(): Long?
    fun getFeeEmp(): Long?
    fun getFeeRefundDate(): LocalDate?
    fun getFeeRefundTime(): LocalDateTime?
    fun getFeeRefundEmp(): Long?
    fun getFeeRefund(): BigDecimal?
    fun getFeePaymentDate(): LocalDate?
    fun getFeePaymentTime(): LocalDateTime?
    fun getFeePaymentDept(): Long?
    fun getFeePaymentEmp(): Long?
    fun getFeePaymentTotal(): BigDecimal?
    fun getFeePaymentVAT(): BigDecimal?
    fun getFeePayment(): BigDecimal?
    fun getFeePaymentMethodId(): Long?
    fun getFeePaymentCurrency(): Long?
    fun getFeePaymentExcRate(): BigDecimal?
    fun getFeeStatus(): Int?
    fun getIsCancel(): Boolean?
    fun getIsRefund(): Boolean?
    fun getFeeIdx(): Long?
    fun getIsVAT(): Boolean
    fun getVatSeries(): String?
    fun getVatNumber(): Long?
    fun getVatTax(): Long?
    fun getVatName(): String?
    fun getVatAddress(): String?
    fun getVatDate(): LocalDate?
    fun getVatTime(): LocalDateTime?
    fun getVatEmp(): Long?
    fun getRegisterTypeId(): Long?
    fun getFeeRefDocument(): String?
    fun getCustomerCardId(): Long?
    fun getVoucherId(): Long?
    fun getFeeDiscountId(): Long?
    fun getFeeDiscount(): BigDecimal?
    fun getIsInsurance(): Boolean
    fun getFeeInsPayment(): BigDecimal?
    fun getFeeVnInsPay(): BigDecimal?
    fun getFeeCash(): BigDecimal?
    fun getOutstandingAmount(): BigDecimal?
    fun getShiftId(): Long?
    fun getIsMembercard(): Boolean?
    fun getIsVoucher(): Boolean?
    fun getDescription(): String?
}

interface PaymentDetailHistoriesProject {
    fun getId(): Long?
    fun getSiteId(): Long?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?

    //For fee
    fun getFeeId(): Long?
    fun getFeeNumber(): String?
    fun getFeePaymentDate(): LocalDate?
    fun getFeePaymentTime(): LocalTime?
    fun getFeePayment(): BigDecimal?
    fun getFeeType(): Short?
    fun getVatNumber(): Long?

    //
    fun getDeptOrderId(): Long?
    fun getEmpOrderId(): Long?
    fun getRegisterOrderNumber(): String?
    fun getFeeItemId(): Long?
    fun getFeeItemName(): String?
    fun getIsCombo(): Boolean
    fun getComboId(): Long?
    fun getFeeItemPriceType(): Long?
    fun getFeeCurrencyId(): Long?
    fun getFeeCurrencyExcRate(): BigDecimal?
    fun getQuantity(): Int?
    fun getPaymentContent(): Long?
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
    fun getFeeRefDoc(): Long?
    fun getUsageStatus(): Int?
    fun getSiteName(): String?
    fun getEmpOrderName(): String?
}

interface RegisterResponse {
    var id: Long?
    var siteId: Long?
    var code: String?
    var patientId: Long?
    var registerType: Long?
    var requestType: Long?
}

interface FeeDiscountRes {
    var discountNo: String?
    var discountReason: Int?
    var discountRef: Long?
    var discountRefNo: String?

}

interface DataExportPaymentSlip {
    var feeId: Long?
    var feeNumber: String?
    var patientCode: String?
    var registerCode: String?
    var customerName: String?
    var gender: String?
    var age: String?
    var fullAddress: String?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
    var feePaymentTotal: BigDecimal?
    var feePayment: BigDecimal?
}

interface PaymentGeneralExportDataInterface {
    var feeNumber: String?
    var feeId: Long?
    var patientCode: String?
    var registerCode: String?
    var customerName: String?
    var gender: String?
    var age: String?
    var fullAddress: String?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
    var feePaymentTotal: String?
    var feePayment: String?
    var patientPay: String?
    var patientLeftover: String?
}

interface FeeDetailExportResInterface {
    var serviceGroupId: Long?
    var serviceGroupName: String?
    var serviceName: String?
    var price: BigDecimal?
    var quantity: Int?
    var intoMoney: BigDecimal?
    var stt: Int?
    var note: String?
}

data class FeeDetailExportRes(
    var serviceGroupId: Long? = null,
    var serviceGroupName: String? = null,
    var serviceName: String? = null,
    var price: BigDecimal? = null,
    var quantity: Int? = null,
)

data class FeeDetailExportResponse(
    var sName: String? = null,
    var pri: BigDecimal? = null,
    var tity: Int? = null,
    var money: BigDecimal? = null,
    var stt: Int? = null,
    var note: String? = null,
)

data class PaymentGeneralExportData(
    var feeNumber: String? = null,
    var feeId: Long? = null,
    var patientCode: String? = null,
    var registerCode: String? = null,
    var customerName: String? = null,
    var gender: String? = null,
    var age: String? = null,
    var fullAddress: String? = null,
    var siteName: String? = null,
    var siteAddress: String? = null,
    var sitePhone: String? = null,
    var siteEmail: String? = null,
    var siteFax: String? = null,
    var feePaymentTotal: String? = null,
    var feePayment: String? = null,
    var patientPay: String? = null,
    var patientLeftover: String? = null,
    var feeDate: LocalDate
)

data class FeeDetailExportGroupRes(
    var serviceGroupId: Long? = null,
    var serviceGroupName: String? = null,
    var details: List<FeeDetailExportResponse> = emptyList(),
)

data class InvoiceExport(
    var paymentGeneralExportData: PaymentGeneralExportData? = null,
    var feeDetailExportGroupRes: List<FeeDetailExportGroupRes>? = null,
)

data class TableRowData(
    val stt: String,
    val sName: String,
    val pri: String,
    val tity: String,
    val money: String,
    val note: String,
    val isGroupHeader: Boolean = false
)