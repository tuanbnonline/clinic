package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

@Entity
@Table(name = "hms_fee")
class Fee(

    val feeType: String? = null,
    val feeNumber: String? = null,
    val pid: String? = null,
    val registerId: Long? = null,
    val registerNum: String? = null,
    val registerType: String? = null,
    val feeDate: LocalDate? = null,
    val feeTime: LocalTime? = null,
    val feeDept: String? = null,
    val feeEmp: String? = null,
    val feeRefundDate: LocalDate? = null,
    val feeRefundTime: LocalTime? = null,
    val feeRefundEmp: String? = null,
    val feeRefund: BigDecimal? = null,
    val feePaymentDate: LocalDate? = null,
    val feePaymentTime: LocalTime? = null,
    val feePaymentDept: Long? = null,
    val feePaymentEmp: Long? = null,
    val feePaymentTotal: BigDecimal? = null,
    val feePaymentVAT: BigDecimal? = null,
    val feePayment: BigDecimal? = null,
    val feePaymentMethodId: Long? = null,
    val feePaymentCurrency: Long? = null,
    val feePaymentExcRate: BigDecimal? = null,
    val feeStatus: Int = 0,
    val isCancel: Boolean = false,
    val isRefund: Boolean = false,
    val fee_idx: Long? = null,
    val is_VAT: Int = 0,
    val vat_series: String? = null,
    val vat_number: Long? = null,
    val vat_tax: Long? = null,
    val vat_name: String? = null,
    val vat_address: String? = null,
    val vat_date: LocalDate? = null,
    val vat_time: LocalTime? = null,
    val vat_emp: String? = null,
    val register_type_id: Long? = null,
    val fee_ref_document: String? = null,
    val customer_card_id: Long? = null,
    val voucher_id: Long? = null,
    val fee_discount: BigDecimal? = null,
    val is_insurance: Boolean = false,
    val fee_ins_payment: BigDecimal? = null,
    val fee_vn_ins_pay: BigDecimal? = null,
    val fee_cash: BigDecimal? = null,
    val outstanding_amount: BigDecimal? = null,
    val shift_id: Long? = null,
    val is_membercard: Boolean = false,
    val is_voucher: Boolean = false,
    val description: String? = null,
) : HmsFee() {
}