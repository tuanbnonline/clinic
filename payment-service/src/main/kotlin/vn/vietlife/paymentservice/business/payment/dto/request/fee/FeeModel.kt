package vn.vietlife.paymentservice.business.payment.dto.request.fee

import java.math.BigDecimal
import java.util.*
import kotlin.collections.List

data class FeeModel(
    val totalPayment: BigDecimal?,
    val advance: BigDecimal?,
    val isCombo: Boolean = false,
    val serviceComboCustomerId: UUID?,
    val discount: BigDecimal?,
    val moneyPay: BigDecimal?,
    val isInsurance: Boolean = false,
    val warrantyCompany: UUID?,
    val patientPay: BigDecimal?,
    val remaining: BigDecimal?,
    val paymentMethodId: UUID?,
    val paymentMethodIds: List<UUID>?,
    val paymentMethodName: String?,
    val discountId: UUID?,
    val patientId: UUID?,
    val registerId: UUID?,
    val discountType: Int?,
    val revenueType: String?,
    val comboId: UUID?,
    val patientPaymentAmount: BigDecimal?,
    val patientLeftover: BigDecimal?,
    val feePaymentDept: UUID?,
    val priceBase: BigDecimal?,
    val feeInsPayment: BigDecimal?,
    val serviceInsuranceId: UUID?,
    val isIssueInvoice: Boolean = false,
    val buyerTaxCode: String?,
    val buyerAddress: String?,
    val buyerName: String?,
    val buyerEmail: String?,
    val buyerBank: String?,
    val buyerBankAccount: String?,
    val buyerPhone: String?,
    val buyerCitizenIdNumber: String?,
    val invoiceSeriesSymbol: String?,
    val lstFeeMethodModel: List<FeeMethodModel>?,
)

data class FeeMethodModel(
    val feeMethodId: UUID?,
    val amountForPaymentMethod: BigDecimal?,
)