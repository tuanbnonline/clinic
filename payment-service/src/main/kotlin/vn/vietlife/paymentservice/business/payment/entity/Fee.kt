package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

@Entity
@Table(name = "hms_fee")
class Fee(

    var feeType: String? = null,
    var feeNumber: String? = null,
    var pid: String? = null,
    var registerId: Long? = null,
    var registerNum: String? = null,
    var registerType: String? = null,
    var feeDate: LocalDate? = null,
    var feeTime: LocalTime? = null,
    var feeDept: String? = null,
    var feeEmp: String? = null,
    var feeRefundDate: LocalDate? = null,
    var feeRefundTime: LocalTime? = null,
    var feeRefundEmp: String? = null,
    var feeRefund: BigDecimal? = null,
    var feePaymentDate: LocalDate? = null,
    var feePaymentTime: LocalTime? = null,
    var feePaymentDept: Long? = null,
    var feePaymentEmp: Long? = null,
    var feePaymentTotal: BigDecimal? = null,
    var feePaymentVAT: BigDecimal? = null,
    var feePayment: BigDecimal? = null,
    var feePaymentMethodId: Long? = null,
    var feePaymentCurrency: Long? = null,
    var feePaymentExcRate: BigDecimal? = null,
    var feeStatus: Int = 0,
    var isCancel: Boolean = false,
    var isRefund: Boolean = false,
    var fee_idx: Long? = null,
    var is_VAT: Int = 0,
    var vat_series: String? = null,
    var vat_number: Long? = null,
    var vat_tax: Long? = null,
    var vat_name: String? = null,
    var vat_address: String? = null,
    var vat_date: LocalDate? = null,
    var vat_time: LocalTime? = null,
    var vat_emp: String? = null,
    var register_type_id: Long? = null,
    var fee_ref_document: String? = null,
    var customer_card_id: Long? = null,
    var voucher_id: Long? = null,
    var fee_discount: BigDecimal? = null,
    var is_insurance: Boolean = false,
    var fee_ins_payment: BigDecimal? = null,
    var fee_vn_ins_pay: BigDecimal? = null,
    var fee_cash: BigDecimal? = null,
    var outstanding_amount: BigDecimal? = null,
    var shift_id: Long? = null,
    var is_membercard: Boolean = false,
    var is_voucher: Boolean = false,
    var description: String? = null,
) : HmsFee() {
}