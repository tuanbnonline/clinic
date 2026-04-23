package vn.vietlife.outpatientservice.business.medicaldocument.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "medical_document_prescription")
data class MedicalDocumentPrescription(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID?,
    val medicalDocumentId: UUID,
    val registerId: UUID,
    val prescriptionId: UUID,
    val pharmaId: UUID,
    val quantity: Int?,
    val unitId: UUID?,
    val days: Int?,
    val totalQuantity: Int?,
    val routeId: UUID?,
    var morningDosageFrequencyId: UUID?,
    var morningQtyPerDosage: Int?,
    var noonDosageFrequencyId: UUID?,
    var noonQtyPerDosage: Int?,
    var eveningDosageFrequencyId: UUID?,
    var eveningQtyPerDosage: Int?,
    var guide: String?,
    var stockDocumentId: UUID?,
) {

}