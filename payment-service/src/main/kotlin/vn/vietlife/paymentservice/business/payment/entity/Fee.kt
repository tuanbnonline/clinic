package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.FeeTypeEnumType
import vn.vietlife.core.constant.payment.FeeType
import vn.vietlife.sercurity.resource.ResourceDef
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "FEE", name = "Phiếu thu viện phí")
@Entity
@Table(schema = "hms", name = "fee")
class Fee(
    @Type(FeeTypeEnumType::class)
    @Column(columnDefinition = "hms.fee_type")
    var feeType: FeeType? = null,
    var feeNumber: String? = null,
    var pid: UUID? = null,
    var registerId: UUID? = null,
    var registerNum: String? = null,
    var registerType: UUID? = null,
    var feeDate: LocalDate? = null,
    var feeTime: LocalDateTime? = null,
    var feeDept: UUID? = null,
    var feeEmp: UUID? = null,
    var feeRefundDate: LocalDate? = null,
    var feeRefundTime: LocalDateTime? = null,
    var feeRefundEmp: UUID? = null,
    var feeRefund: BigDecimal? = null,
    var feePaymentDate: LocalDate? = null,
    var feePaymentTime: LocalDateTime? = null,
    var feePaymentDept: UUID? = null,
    var feePaymentEmp: UUID? = null,
    var feePaymentTotal: BigDecimal? = null,
    var feePaymentVAT: BigDecimal? = null,
    var feePayment: BigDecimal? = null,
    var feePaymentMethodId: UUID? = null,
    var feePaymentCurrency: UUID? = null,
    var feePaymentExcRate: BigDecimal? = null,
    var feeStatus: Int? = null,
    var isCancel: Boolean = false,
    var isRefund: Boolean = false,
    var feeIdx: Long? = null,
    var isVAT: Boolean = false,
    var vatSeries: String? = null,
    var vatNumber: String? = null,
    var vatTax: String? = null,
    var vatName: String? = null,
    var vatAddress: String? = null,
    var vatDate: LocalDate? = null,
    var vatTime: LocalDateTime? = null,
    var vatEmp: UUID? = null,
    var registerTypeId: UUID? = null,
    var feeRefDocument: String? = null,
    var serviceComboCustomerId: UUID? = null,
    var customerCardId: UUID? = null,
    var voucherId: UUID? = null,
    var feeDiscountId: UUID? = null,
    var feeDiscount: BigDecimal? = null,
    var isInsurance: Boolean = false,
    var feeInsPayment: BigDecimal? = null,
    var feeVnInsPay: BigDecimal? = null,
    var feeCash: BigDecimal? = null,
    var outstandingAmount: BigDecimal? = null,
    var shiftId: UUID? = null,
    var isMembercard: Boolean = false,
    var isVoucher: Boolean = false,
    var description: String? = null,
    var patientPay: BigDecimal? = null,
    var patientLeftover: BigDecimal? = null,
    var paymentContent: String? = null,
) : HmsFee()
