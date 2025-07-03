package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "hms_fee_detail")
class HmsFeeDetail(

    var feeId: Long? = null,
    var deptOrderId: Long? = null,
    var empOrderId: Long? = null,
    var registerOrderNumber: String? = null,
    var feeItemId: Long? = null,
    var isCombo: Boolean = false,
    var comboId: Long? = null,
    var feeItemPriceType: Long? = null,
    var feeCurrencyId: Long? = null,
    var feeCurrencyExcRate: BigDecimal? = null,
    var quantity: Int? = null,
    var paymentContent: Long? = null,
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
    var feeStatus: Int? = null,
    var feeRefDoc: Long? = null,
    var usageStatus: Int? = null
) : HmsFee() {
}
