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
