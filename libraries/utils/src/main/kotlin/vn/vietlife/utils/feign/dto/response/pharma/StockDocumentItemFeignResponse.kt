package vn.vietlife.utils.feign.dto.response.pharma

import vn.vietlife.core.constant.pharma.StockDocumentDetailStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockDocumentItemFeignResponse(
    var id: UUID? = null,
    var psdId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: UUID? = null,
    var requestQuantity: Double? = null,
    var quantity: Double? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var priceTypeId: UUID? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var totalCostValue: BigDecimal? = null,
    var status: StockDocumentDetailStatus? = null,
    var pharmaResourceId: UUID? = null,
    var docRef: UUID? = null,
    var expireDate: LocalDate? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var totalPayment: BigDecimal? = null,
    var stockAmount: Double? = null,
    var reason: UUID? = null,
    var docReceiptId: UUID? = null,
    var docReceiptDate: LocalDate? = null,
    var presDetailId: UUID? = null,
    //Số lượng bán trước khi bệnh nhân không lấy thuốc
    var preQuantity: Double? = null,

    //Số lượng được duyệt
    var approvedQuantity: Double? = null,

    var reasonDiscountRef: UUID? = null,
    var discountTier: Int? = null,
)
