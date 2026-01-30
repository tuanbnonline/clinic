package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "fee_detail")
class HmsFeeDetail(

    var feeId: UUID? = null,
    var deptOrderId: UUID? = null,
    var empOrderId: UUID? = null,
    var registerOrderNumber: String? = null,
    var feeItemId: UUID? = null,
    var isCombo: Boolean = false,
    var comboId: UUID? = null,
    var feeItemPriceType: UUID? = null,
    var feeCurrencyId: UUID? = null,
    var feeCurrencyExcRate: BigDecimal? = null,
    var quantity: Int? = null,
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
    var isCancel: Boolean = false,
    var feeRefDoc: UUID? = null,
    var usageStatus: Int? = null,
    var docRef: UUID? = null,
) : HmsFee()
