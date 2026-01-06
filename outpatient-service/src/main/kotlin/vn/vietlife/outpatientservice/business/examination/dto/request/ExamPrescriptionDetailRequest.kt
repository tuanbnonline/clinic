package vn.vietlife.outpatientservice.business.examination.dto.request

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class ExamPrescriptionDetailRequest(
    var priceType: UUID? = null,
    var itemId: UUID? = null,
    var morningFrequencyQuantity: Int? = null,
    var morningDosageFrequencyId: UUID? = null,
    var morningQtyPerDosage: Int? = null,
    var noonFrequencyQuantity: Int? = null,
    var noonDosageFrequencyId: UUID? = null,
    var noonQtyPerDosage: Int? = null,
    var eveningFrequencyQuantity: Int? = null,
    var eveningDosageFrequencyId: UUID? = null,
    var eveningQtyPerDosage: Int? = null,
    var unitUse: UUID? = null,
    var unitSell: UUID? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: UUID? = null,
    var guideUseText: String? = null,
    var note: String? = null,

    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var price: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var pricePurchase: BigDecimal? = null,
    var totalAmount: BigDecimal? = null,
    var isFree: Boolean? = null,

    var docRef: UUID? = null,
    var docDate: LocalDate? = null,
) {
    fun tempKey() = "${itemId}_${batchNumber}_${totalQty}"
}
