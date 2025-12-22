package vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class PayPresRequest(
    var psdIds: List<UUID>,

    var isIssueInvoice: Boolean = false,

    var patientId: UUID? = null,

    var patientPay: BigDecimal? = null,
    var feePaymentTotal: BigDecimal? = null,
    var feePaymentVat: BigDecimal? = null,
    var feeDiscount: BigDecimal? = null,
    var feePayment: BigDecimal? = null,
    var feePaymentEmp: UUID? = null,
    var description: String? = null,
    var feePaymentMethodId: UUID? = null,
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
