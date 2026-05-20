package vn.vietlife.reportservice.payment.dto

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface DiscountPrintRes {
    var discountId: UUID?
    var discountNo: String?
    var customerCode: String?
    var registerCode: String?
    var customerName: String?
    var age: String?
    var gender: String?
    var fullAddress: String?
    var discountTotal: BigDecimal?
    var discountReason: String?
    var feeDiscountTime: LocalDateTime?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
    var createdBy: String?
}

interface FeeAdvancePrintRes {
    var feeAdvanceId: UUID?
    var advanceNo: String?
    var customerCode: String?
    var registerCode: String?
    var customerName: String?
    var age: String?
    var gender: String?
    var fullAddress: String?
    var feeAdvance: BigDecimal?
    var feeAdvanceReason: String?
    var feeAdvanceTime: LocalDateTime?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
    var createdBy: String?
}

interface FeePrintRes {
    var feeNumber: String?
    var feeId: UUID?
    var customerCode: String?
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
    var feeDiscount: BigDecimal?
    var preliminaryDiagnosis: String?
    var treatmentConclusion: String?
    var dateOfBirth: String?
    var phoneNumber: String?
    var registerDate: String?
    var feePrint: String?
}

interface FeeDetailPrintRes {
    var serviceGroupId: UUID?
    var serviceGroupName: String?
    var serviceName: String?
    var price: BigDecimal?
    var quantity: Int?
    var intoMoney: BigDecimal?
    var stt: Int?
    var note: String?
}

data class PrintFee(
    var registerId: UUID?,
    var serviceComboCustomerId: UUID?
) {}

interface FeeReturnPrintRes {
    var feeReturnId: UUID?
    var returnNo: String?
    var customerCode: String?
    var registerCode: String?
    var customerName: String?
    var age: String?
    var gender: String?
    var fullAddress: String?
    var feeReturn: BigDecimal?
    var feeReturnReason: String?
    var feeReturnTime: LocalDateTime?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
    var createdBy: String?
}
interface FeeCashOtherPrintRes {
    var feeCashOtherId: UUID?
    var serialNumber: String?
    var date: String?
    var bookNumber: String?
    var payerName: String?
    var code: String?
    var unit: String?
    var debt: String?
    var fullAddress: String?
    var co: String?
    var reason: String?
    var total: BigDecimal?
    var totalDoc: String?
    var attach: String?
    var manage: String?
    var chiefAccountant: String?
    var treasurer: String?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
}

interface FeeExpensePrintRes {
    var feeCashOtherId: UUID?
    var serialNumber: String?
    var date: String?
    var bookNumber: String?
    var receivedName: String?
    var code: String?
    var unit: String?
    var debt: String?
    var fullAddress: String?
    var co: String?
    var reason: String?
    var total: BigDecimal?
    var totalDoc: String?
    var attach: String?
    var manage: String?
    var chiefAccountant: String?
    var treasurer: String?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
}

interface BC01TongHopThuChiRes {
    var siteId: UUID?
    var date: String?
    var totalRevenue: BigDecimal?
    var totalExpense: BigDecimal?
}

interface BC011TongThuRes {
    var siteId: UUID?
    var feeDate: String?

    var feePaymentTotal: BigDecimal?
    var feeDiscount: BigDecimal?
    var feePayment: BigDecimal?
    var cashAmount: BigDecimal?
    var transferAmount: BigDecimal?
    var posAmount: BigDecimal?
    var insuranceAmount: BigDecimal?
}

interface BC012ChiTietPhieuThuRes {
    var siteId: UUID?
    var feeDate: String?
    var registerCode: String?
    var feeNumber: String?
    var billNumber: String?
    var patientName: String?
    var feePaymentMethod: String?
    var feePaymentTotal: BigDecimal?
    var feeDisCount: BigDecimal?
    var feeRefund: BigDecimal?
    var feePayment: BigDecimal?
    var feeInsPayment: BigDecimal?
    var discountReason: String?
    var otherDeptAmount: BigDecimal?
    var insuranceCompany: String?
    var bank: String?
    var feePaymentVAT: BigDecimal?
    var description: String?
    var feeEmp: String?
    var feePaymentEmp: String?
}

interface BC013TongChiRes {
    var siteId: UUID?
    var createDate: String?
    var amount: BigDecimal?
    var expenseAmount: BigDecimal?
    var returnAmount: BigDecimal?
}

interface BC014ChiTietPhieuChiRes {
    var siteId: UUID?
    var date: String?
    var createdAt: String?
    var code: String?
    var guestOrEmployeeCode: String?
    var customerName: String?
    var departmentCode: String?
    var fullAddress: String?
    var description: String?
    var amount: BigDecimal?
}

interface BC023DTChuaThucHienRes {
    var feeDate: String?
    var registerCode: String?
    var patientCode: String?
    var patientName: String?
    var phoneNumber: String?
    var gender: String?
    var dateOfBirth: String?
    var age: String?
    var fullAddress: String?
    var serviceGroupName: String?
    var serviceName: String?
    var quantity: Int?
    var feePriceBase: BigDecimal?
    var feeTotalRevenue: BigDecimal?
    var unrealizedRevenue: BigDecimal?
}

interface BCDoanhThuDVChiTietRes {
    var feeDate: String?
    var registerCode: String?
    var patientCode: String?
    var patientName: String?
    var feeNumber: String?
    var serviceGroupName: String?
    var serviceName: String?
    var quantity: Int?
    var feePriceBase: BigDecimal?
    var surcharge: BigDecimal?
    var insuranceAmount: BigDecimal?
    var feeTotalRevenue: BigDecimal?
    var feeTotalAmount: BigDecimal?
    var feeDiscount: BigDecimal?
    var deduction: BigDecimal?
    var reductionRate: BigDecimal?
    var discountReason: String?
    var discountRefNo: String?
    var feeTotalPaid: BigDecimal?
    var cashAmount: BigDecimal?
    var transferAmount: BigDecimal?
    var walletAmount: BigDecimal?
    var otherAmount: BigDecimal?
    var feePaymentMethod: String?
    var registerCodeFirst: String?
    var resourceVisit: String?
    var resourceUser: String?
    var specName: String?
    var saleName: String?
    var userOrder: String?
    var userService: String?
    var userAdditional: String?
    var contractNumber: String?
    var comboName: String?
    var description: String?
    var feeOutstandingAmount: BigDecimal?
    var insuranceName: String?
}

interface FeeDetailRes {
    var serviceGroupId: UUID?
    var serviceGroupName: String?
    var serviceName: String?
    var unit: String?
    var priceBase: BigDecimal?
    var quantity: Int?
    var feeTotalRevenue: BigDecimal?
}

data class PaymentWaitingRequestDTO(
    var customerCode: String?,
    var registerCode: String?,
    var customerName: String?,
    var acceptFromDate: LocalDate? = null,
    var acceptToDate: LocalDate? = null,
    var revenueType: String?,
    var requestType: UUID?,
)

interface PaymentWaitingResponse {
    val patientId: UUID?
    val customerCode: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: String?
    val requestType: String?
    val amountWaiting: BigDecimal?
    val receptionDate: String?
    val revenueType: String?
    val registerId: UUID?
    val serviceComboCustomerId: UUID?
    val siteId: UUID?
}

data class TransactionHistorySearchModel(
    val cashierShift: String? = null,
    val customerCode: String? = null,
    val registerCode: String? = null,
    val customerName: String? = null,
    val keywords: String? = null,
    val acceptFromDate: LocalDate? = null,
    val acceptToDate: LocalDate? = null,
    val registerTypeId: UUID? = null,
    val paymentMethodId: UUID? = null,
    val typeTransaction: String? = null,
    val voteNumber: String? = null,
    val employee: String? = null,
    val transactionFromDate: LocalDate? = null,
    val transactionToDate: LocalDate? = null,
)

interface FeeResponseSearchDataModel {
    val customerCode: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: String?
    val patientId: UUID?
    val transactionDate: String?
    val transactionType: String?
    val amount: BigDecimal?
    val profileCode: String?
    val employeeName: String?
}

data class ServiceInsuranceSearchModel(
    var registerCode: String?,
    var patientName: String?,
    var gender: UUID?,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var fromDatePayment: LocalDate? = null,
    var toDatePayment: LocalDate? = null,
)

interface ServiceInsuranceSearchDataModel {
    val serviceInsuranceId: UUID?
    val patientCode: String?
    val registerCode: String?
    val patientName: String?
    val yearOfBirth: String?
    val createdAt: String?
    val totalInsuranceAmount: BigDecimal?
    val registerId: UUID?
    val siteId: UUID?
    val employee: String?
    val feeType: String?
    val feeNumber: String?
}

data class FeeReturnSearchModel(
    var returnNo: String? = null,
    var shiftCode: String? = null,
    var employeeName: String? = null,
    var returnFromDate: LocalDate? = null,
    var returnToDate: LocalDate? = null,
    var customerCode: String? = null,
    var customerName: String? = null,
    var typeReturn: UUID? = null,
    var requestType: UUID? = null,
    var siteId: UUID? = null,
)

interface FeeReturnSearchDataModel {
    var feeReturnId: UUID?
    var customerName: String?
    var returnNo: String?
    var feeReturn: BigDecimal?
    var feeReturnReason: String?
    var typeReturn: String?
    var employee: String?
}

data class DiscountSearchModel(
    var discountNo: String? = null,
    var shiftCode: String? = null,
    var employeeName: String? = null,
    var discountFromDate: LocalDate? = null,
    var discountToDate: LocalDate? = null,
    var customerCode: String? = null,
    var customerName: String? = null,
    var discountMethod: Long? = null,
    var requestType: UUID? = null,
    var siteId: UUID? = null,
)

interface FeeDiscountSearchDataModel {
    var discountId: UUID?
    var customerName: String?
    var description: String?
    var discountTotal: BigDecimal?
    var discountReason: UUID?
    var discountReasonName: String?
    var discountType: Long?
    var discountMethod: String?
    var employee: String?
}

interface ServiceInsuranceDetailPrintRes {
    var serviceInsuranceDetailId: UUID?
    var registerId: UUID?
    var registerServiceId: UUID?
    var insuranceRate: BigDecimal?
    var insuranceAmount: BigDecimal?
    var serviceGroupId: UUID?
    var serviceGroupName: String?
    var serviceName: String?
    var price: BigDecimal?
    var quantity: Int?
    var intoMoney: BigDecimal?
}

interface InsuranceStatementPendingConfirm {
    var customerCode: String?
    var registerCode: String?
    var customerName: String?
    var gender: String?
    var age: String?
    var dateOfBirth: String?
    var phoneNumber: String?
    var fullAddress: String?
    var registerDate: String?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
    var totalMoney: BigDecimal?
    var diagnosis: String?
    var conclusion: String?
    var insuranceNumber: String?
    var insurance: String?
}

interface RegisterServicePendingInsurance {
    var serviceGroupId: UUID?
    var serviceGroupName: String?
    var serviceName: String?
    var unit: String?
    var price: BigDecimal?
    var quantity: Int?
    var intoMoney: BigDecimal?
    var insuranceAmount: BigDecimal?
    var patientAmount: BigDecimal?
}

interface ReportPromotionProgramDataModel {
    val feeDetailId: UUID?
    val registerDate: String?
    val registerCode: String?
    val patientCode: String?
    val patientName: String?
    val phoneNumber: String?
    val gender: String?
    val yearOfBirth: String?
    val age: String?
    val fullAddress: String?
    val groupServiceName: String?
    val serviceName: String?
    val quantity: Number?
    val feePriceBase: BigDecimal?
    val feeTotalRevenue: BigDecimal?
    val costAndAdditionalFee: BigDecimal?
    val feeDiscount: BigDecimal?
    val discountRate: BigDecimal?
    val discountReason: String?
    val discountRefNo: String?
    val feeTotalAmount: BigDecimal?
    val promotionProgramName: String?
}

interface ReportVoucherAggregateDataModel {
    val voucherId: UUID?
    val voucherCode: String?
    val voucherName: String?
    val promotionProgramName: String?
    val effectiveDate: String?
    val expireDate: String?
    val applicableObject: String?
    val description: String?
    val quantity: Int?
    val quantityCustomer: Int?
    val inventoryQuantity: Int?
}

interface ReportVoucherDetailDataModel {
    val registerCode: String?
    val patientCode: String?
    val patientName: String?
    val phoneNumber: String?
    val gender: String?
    val yearOfBirth: String?
    val age: String?
    val fullAddress: String?
    val totalVoucherAmount: BigDecimal?
    val voucherSerial: String?
}

interface FeeMethodProjection {
    var feeMethodId: UUID?
    var feeId: UUID?
    var amountForPaymentMethod: BigDecimal?
    var feeMethodName: String?
    var code: String?
    var groupCategoryCode: String?
}
