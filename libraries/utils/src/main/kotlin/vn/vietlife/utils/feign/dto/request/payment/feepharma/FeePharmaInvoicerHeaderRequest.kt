package vn.vietlife.utils.feign.dto.request.payment.feepharma

import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.pharma.StorageExportStatus
import vn.vietlife.utils.feign.dto.request.payment.InvoiceHeaderFeignRequest
import java.math.BigDecimal
import java.util.*


data class FeePharmaInvoicerHeaderRequest(
    val invoiceHeader: InvoiceHeaderFeignRequest,
    val details: List<FeePharmaDetailFeignRequest> = emptyList(),
    val feeId: UUID,
    val isIssueInvoice: Boolean = false,
) {}

data class FeePharmaDetailFeignRequest(
    var id: UUID? = null,
    var siteId: UUID? = null,
    var feeId: UUID? = null,
    var deptOrderId: UUID? = null,
    var empOrderId: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaCode: String,
    var pharmaName: String,
    var unitId: UUID? = null,
    var unit: String? = null,
    var feeItemPriceType: UUID? = null,
    var feeCurrencyId: UUID? = null,
    var feeCurrencyExcRate: Double? = null,
    var quantity: Double = 0.0,
    var paymentContent: UUID? = null,
    var feePriceBase: BigDecimal? = null,
    var feePriceSub: BigDecimal? = null,
    var feePriceSubCash: BigDecimal? = null,
    var feePriceCash: BigDecimal? = null,
    var feeTotalRevenue: BigDecimal? = null,
    var feeDiscount: BigDecimal? = null,
    var feeTotalAmount: BigDecimal? = null,
    var feeInsuranceAmount: BigDecimal? = null,
    var feeTotalPaid: BigDecimal? = null,
    var feePaid: BigDecimal? = null,
    var feeOutstandingAmount: BigDecimal? = null,
    var feeRefDoc: UUID? = null,
    var storageStatus: StorageExportStatus? = null,
    var status: FeeStatus? = null,
) {

}
