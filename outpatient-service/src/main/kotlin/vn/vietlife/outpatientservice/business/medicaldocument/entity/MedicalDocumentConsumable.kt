package vn.vietlife.outpatientservice.business.medicaldocument.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "medical_document_consumable")
data class MedicalDocumentConsumable(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID?,
    val medicalDocumentId: UUID,
    val registerId: UUID,
    val prescriptionId: UUID,
    val consumableId: UUID,
    val quantity: Int?,
    val unitId: UUID?,
    var guide: String?,
    var stockDocumentId: UUID?,
) {

}