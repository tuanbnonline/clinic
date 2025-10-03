package vn.vietlife.reportservice.payment.dto

import java.math.BigDecimal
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