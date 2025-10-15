package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.util.*

interface PrescriptionManualDetailProjection {
    val id: UUID?
    val prescriptionManualId: UUID?
    val pharmaName: String?
    val frequencyQuantity: Int?
    val dosageFrequencyId: UUID?
    val qtyPerDosage: Int?
    val unitUse: UUID?
    val unitUseName: String?
    val duringDay: Int?
    val totalQty: Long?
    val routeId: UUID?
    val guideUseText: String?
    val note: String?
}