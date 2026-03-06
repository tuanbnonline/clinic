package vn.vietlife.paymentservice.business.payment.dto.request.fee

import jakarta.validation.constraints.DecimalMin
import java.math.BigDecimal
import java.util.*

data class FeeModel(
    @field:DecimalMin("0", message = "Tổng thanh toán không được âm")
    val totalPayment: BigDecimal?,
    @field:DecimalMin("0", message = "Số tiền ứng trước không được âm")
    val advance: BigDecimal?,
    val isCombo: Boolean = false,
    val serviceComboCustomerId: UUID?,
    @field:DecimalMin("0", message = "Số tiền giảm giá không được âm")
    val discount: BigDecimal?,
    @field:DecimalMin("0", message = "Số tiền cần thanh toán không được âm")
    val moneyPay: BigDecimal?,
    val isInsurance: Boolean = false,
    val warrantyCompany: UUID?,
    @field:DecimalMin("0", message = "Số tiền bệnh nhân thanh toán không được âm")
    val patientPay: BigDecimal?,
    @field:DecimalMin("0", message = "Số tiền còn lại không được âm")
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
    @field:DecimalMin("0", message = "Số tiền bệnh nhân đưa không được âm")
    val patientPaymentAmount: BigDecimal?,
    @field:DecimalMin("0", message = "Số tiền thừa không được âm")
    val patientLeftover: BigDecimal?,
    val feePaymentDept: UUID?,
    @field:DecimalMin("0", message = "Giá gốc không được âm")
    val priceBase: BigDecimal?,
    @field:DecimalMin("0", message = "Số tiền bảo hiểm thanh toán không được âm")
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
    val paymentTransactionId: UUID?,
)

data class FeeMethodModel(
    val feeMethodId: UUID?,
    @field:DecimalMin("0", message = "Số tiền cho phương thức thanh toán không được âm")
    val amountForPaymentMethod: BigDecimal?,
)