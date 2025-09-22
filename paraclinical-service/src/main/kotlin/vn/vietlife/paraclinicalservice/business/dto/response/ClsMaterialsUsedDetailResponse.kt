package vn.vietlife.paraclinicalservice.business.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class ClsMaterialsUsedDetailResponse(
    var id: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var resultHeaderId: UUID? = null,
    var servicesId: UUID? = null,
    var stockDocument: UUID? = null,
    var storageOrderId: UUID? = null,
    var storageOutId: UUID? = null,
    var items: MutableList<ClsMaterialsUsedItemsResponse>? = mutableListOf(),
)

data class ClsMaterialsUsedItemsResponse(
    var id: UUID? = null,
    var clsMaterialId: UUID? = null,
    var pharmaId: UUID? = null,
    var unit: UUID? = null,
    var quantityBase: Double? = null,
    var quantity: Double? = null,
    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var guide: String? = null,
    var note: String? = null,
    var docRef: UUID? = null,
    var noFee: Boolean? = null,
)