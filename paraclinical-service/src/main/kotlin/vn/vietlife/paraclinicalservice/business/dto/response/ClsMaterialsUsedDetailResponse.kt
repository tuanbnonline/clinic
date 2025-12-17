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
    var items: List<ClsMaterialsUsedItemsProjection>? = mutableListOf(),
)

interface ClsMaterialsUsedItemsProjection {
    var id: UUID?
    var clsMaterialId: UUID?
    var pharmaId: UUID?
    var pharmaName: String?
    var pharmaCode: String?
    var unit: UUID?
    var unitName: String?
    var quantityBase: Double?
    var quantity: Double?
    var batchNumber: String?
    var expireDate: LocalDate?
    var pricePurchase: BigDecimal?
    var priceCost: BigDecimal?
    var guide: String?
    var note: String?
    var docRef: UUID?
    var noFee: Boolean?

    var storageOrderId: String?
    var storageOrderName: String?
    var storageOutId: String?
    var storageOutName: String?

}
