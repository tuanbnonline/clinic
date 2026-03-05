package vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres

import jakarta.validation.constraints.DecimalMin
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class PayPresRequest(
    var psdIds: List<UUID>,

    var isIssueInvoice: Boolean = false,

    var patientId: UUID? = null,

    @field:DecimalMin("0", message = "Số tiền bệnh nhân thanh toán không được âm")
    var patientPay: BigDecimal? = null,
    @field:DecimalMin("0", message = "Tổng tiền thanh toán không được âm")
    var feePaymentTotal: BigDecimal? = null,
    @field:DecimalMin("0", message = "Tiền VAT không được âm")
    var feePaymentVat: BigDecimal? = null,
    @field:DecimalMin("0", message = "Số tiền giảm giá không được âm")
    var feeDiscount: BigDecimal? = null,
    @field:DecimalMin("0", message = "Số tiền thanh toán không được âm")
    var feePayment: BigDecimal? = null,
    var feePaymentEmp: UUID? = null,
    var description: String? = null,
    var feePaymentMethodId: List<UUID>? = null,
    @field:DecimalMin("0", message = "Số tiền thừa không được âm")
    var patientLeftover: BigDecimal? = null,

    var feeDate: LocalDate? = null,

    //Cho xuat hoa don
    var buyerTaxCode: String? = null,
    var buyerAddress: String? = null,
    var buyerEmail: String? = null,
    var buyerName: String? = null,
    var buyerBank: String? = null,
    var buyerBankAccount: String? = null,
    var buyerPhone: String? = null,
    var buyerCitizenIdNumber: String? = null,
    //Quyển biên lai
    var seriesId: UUID? = null,
)
