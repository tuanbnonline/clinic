package vn.vietlife.paymentservice.business.payment.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import vn.vietlife.core.constant.payment.FeeType
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*
import java.util.Collections.emptyList

interface FeeResponse {
    val feeId: UUID?
    val feeNumber: String?
    val registerId: UUID?
    val serviceComboCustomerId: UUID?
    val feePaymentTotal: BigDecimal?
    val feeDiscount: BigDecimal?
    val registerCode: String?
    val patientName: String?
}

interface FeeDetailResponse {
    val feeDetailId: UUID?
    val feeId: UUID?
    val serviceName: String?
    val serviceId: UUID?
    val intoMoney: BigDecimal?
    val feeItemId: UUID?
    val price: BigDecimal?
    val quantity: Long?
    val feeTotalAmount: BigDecimal?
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
    val yearOfBirth: Long?
    val dateOfBirth: String?
    val gender: String?
    val feePaymentTotal: BigDecimal?
    val feeDate: LocalDate?
    val feeType: FeeType?
    val feeStatus: String?
    val feeEmp: String?
    val feeId: UUID?
    val registerId: UUID?
    val serviceComboCustomerId: UUID?
    val vat: Boolean?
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
    fun getServiceName(): String?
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

@JsonInclude(JsonInclude.Include.NON_NULL)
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
    fun getFeeType(): String?
    fun getVatNumber(): String?

    //
    fun getDeptOrderId(): UUID?
    fun getEmpOrderId(): UUID?
    fun getRegisterOrderNumber(): String?
    fun getFeeItemId(): UUID?
    fun getFeeItemName(): String?
    fun getIsCombo(): Boolean?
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
    var discountReason: UUID?
    var discountRef: UUID?
    var discountRefNo: String?
    var discountReasonCode: String?
}

interface DataExportPaymentSlip {
    var feeId: UUID?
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
    var feeId: UUID?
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
    var patientPay: BigDecimal?
    var patientLeftover: BigDecimal?
    var feeDate: LocalDate?
}

interface FeeDetailExportResInterface {
    var serviceGroupId: UUID?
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
    var feeId: UUID? = null,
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
    var feePaymentTotal: BigDecimal? = null,
    var feePayment: BigDecimal? = null,
    var patientPay: BigDecimal? = null,
    var patientLeftover: BigDecimal? = null,
    var feeDate: LocalDate?  = null,
)

data class FeeDetailExportGroupRes(
    var serviceGroupId: UUID? = null,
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

interface DiscountItem {
    var id: UUID
    var code: String
    var discountAmount: BigDecimal
}