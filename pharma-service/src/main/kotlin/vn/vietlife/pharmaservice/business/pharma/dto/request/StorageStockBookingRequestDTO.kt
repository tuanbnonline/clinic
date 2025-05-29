package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.math.BigDecimal

class StorageStockBookingRequestDTO(
    var storageId: Long,
    var pharmaId: Long,
    var bookingValue: Double,
    var unitId: Long? = null,
    var priceSell: BigDecimal? = null,
    var discountValue: BigDecimal? = null,
    var discountRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var vatRate: Double? = null,
    var requestQuantity: String? = null,
    var quantity: String? = null,
    var reasonDiscount: Long? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var routeId: Long? = null,
    var dosageFrequencyId: Long? = null,
    var qtyPerDosage: Double? = null,
    var note: String? = null,
    var guideUserText: String? = null,
    var psdId: String? = null,
) {
}