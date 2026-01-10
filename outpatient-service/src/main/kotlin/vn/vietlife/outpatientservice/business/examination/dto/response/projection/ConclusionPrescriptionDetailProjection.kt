package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface ConclusionPrescriptionDetailProjection {
    var id: UUID?
    var prescriptionId: UUID?
    var priceType: UUID?
    var priceTypeName: String?
    var itemId: UUID?
    var itemCode: String?
    var itemName: String?
    var dosageFrequencyId: UUID?
    var qtyPerDosage: Int?
    var unitUse: UUID?
    var unitUseName: String?
    var unitSell: UUID?
    var duringDay: Int?
    var totalQty: Long?
    var routeId: UUID?
    var guideUseText: String?
    var note: String?

    var pharmaClass: UUID?
    var pharmaClassName: String?

    var morningDosageFrequencyId: UUID?
    var morningQtyPerDosage: Int?
    var noonDosageFrequencyId: UUID?
    var noonQtyPerDosage: Int?
    var eveningDosageFrequencyId: UUID?
    var eveningQtyPerDosage: Int?

    var batchNumber: String?
    var expireDate: Date?
    var docRef: UUID?
    var docDate: LocalDate?
    var priceCost: BigDecimal?
    var priceSell: BigDecimal?
    var pricePurchase: BigDecimal?

}