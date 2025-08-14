package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.math.BigDecimal
import java.util.*

class StorageStockBookingRequestDTO(
    var storageId: UUID,
    var pharmaId: UUID,
    var bookingValue: Double,
    var unitId: UUID? = null,
    var priceSell: BigDecimal? = null,
    var discountValue: BigDecimal? = null,
    var discountRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var vatRate: Double? = null,
    var requestQuantity: String? = null,
    var quantity: String? = null,
    var reasonDiscount: UUID? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var routeId: UUID? = null,
    var dosageFrequencyId: UUID? = null,
    var qtyPerDosage: Double? = null,
    var note: String? = null,
    var guideUserText: String? = null,
    var psdId: String? = null,
) {
}