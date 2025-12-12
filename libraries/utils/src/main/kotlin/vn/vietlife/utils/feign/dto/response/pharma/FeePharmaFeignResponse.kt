package vn.vietlife.utils.feign.dto.response.pharma

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

interface IFee{
    var id: UUID?
    var siteId: UUID?
    var feeType: String?
    var feeNumber: String?
    var pid: UUID?
    var registerId: UUID?
    var registerNum: String?
    var feeDate: LocalDate?
    var feeTime: LocalTime?
    var feeDept: UUID?
    var feeEmp: UUID?
    var feeRefundDate: LocalDate?
    var feeRefundTime: LocalTime?
    var feeRefundEmp: UUID?
    var feeRefund: BigDecimal?
    var feePaymentDate: LocalDate?
    var feePaymentTime: LocalTime?
    var feePaymentDept: UUID?
    var feePaymentEmp: UUID?
    var feePaymentTotal: BigDecimal?
    var feePaymentVat: BigDecimal?
    var feePayment: BigDecimal?
    var feePaymentMethodId: UUID?
    var feePaymentCurrency: UUID?
    var feePaymentExcRate: Double?
    var feeStatus: Int?
    var isCancel: Boolean?
    var isRefund: Boolean?
    var feeIdx: Int?
    var isVat: Boolean?
    var vatSeries: String?
    var vatNumber: String?
    var vatTax: String?
    var vatName: String?
    var vatAddress: String?
    var vatDate: LocalDate?
    var vatTime: LocalTime?
    var vatEmp: UUID?
    var registerTypeId: UUID?
    var feeRefDocument: UUID?
    var customerCardId: UUID?
    var voucherId: UUID?
    var feeDiscountId: UUID?
    var feeDiscount: BigDecimal?
    var isInsurance: Boolean?
    var feeInsPayment: BigDecimal?
    var feeVnInsPay: BigDecimal?
    var patientPay: BigDecimal?
    var patientLeftover: BigDecimal?
    var feeCash: BigDecimal?
    var outstandingAmount: BigDecimal?
    var shiftId: UUID?
    var isMembercard: Boolean?
    var isVoucher: Boolean?
    var description: UUID?
    var isActive: Boolean?
    var isDeleted: Boolean?
}


data class FeePharmaFeignResponse(
    override var id: UUID? = null,
    override var siteId: UUID? = null,
    override var feeType: String? = null,
    override var feeNumber: String? = null,
    override var pid: UUID? = null,
    override var registerId: UUID? = null,
    override var registerNum: String? = null,
    override var feeDate: LocalDate? = null,
    override var feeTime: LocalTime? = null,
    override var feeDept: UUID? = null,
    override var feeEmp: UUID? = null,
    override var feeRefundDate: LocalDate? = null,
    override var feeRefundTime: LocalTime? = null,
    override var feeRefundEmp: UUID? = null,
    override var feeRefund: BigDecimal? = null,
    override var feePaymentDate: LocalDate? = null,
    override var feePaymentTime: LocalTime? = null,
    override var feePaymentDept: UUID? = null,
    override var feePaymentEmp: UUID? = null,
    override var feePaymentTotal: BigDecimal? = null,
    override var feePaymentVat: BigDecimal? = null,
    override var feePayment: BigDecimal? = null,
    override var feePaymentMethodId: UUID? = null,
    override var feePaymentCurrency: UUID? = null,
    override var feePaymentExcRate: Double? = 1.0,
    override var feeStatus: Int? = null,
    override var isCancel: Boolean? = false,
    override var isRefund: Boolean? = false,
    override var feeIdx: Int? = null,
    override var isVat: Boolean? = false,
    override var vatSeries: String? = null,
    override var vatNumber: String? = null,
    override var vatTax: String? = null,
    override var vatName: String? = null,
    override var vatAddress: String? = null,
    override var vatDate: LocalDate? = null,
    override var vatTime: LocalTime? = null,
    override var vatEmp: UUID? = null,
    override var registerTypeId: UUID? = null,
    override var feeRefDocument: UUID? = null,
    override var customerCardId: UUID? = null,
    override var voucherId: UUID? = null,
    override var feeDiscountId: UUID? = null,
    override var feeDiscount: BigDecimal? = null,
    override var isInsurance: Boolean? = null,
    override var feeInsPayment: BigDecimal? = null,
    override var feeVnInsPay: BigDecimal? = null,
    override var patientPay: BigDecimal? = null,
    override var patientLeftover: BigDecimal? = null,
    override var feeCash: BigDecimal? = null,
    override var outstandingAmount: BigDecimal? = null,
    override var shiftId: UUID? = null,
    override var isMembercard: Boolean? = null,
    override var isVoucher: Boolean? = null,
    override var description: UUID? = null,
    override var isActive: Boolean? = true,
    override var isDeleted: Boolean? = false,
):IFee {
}