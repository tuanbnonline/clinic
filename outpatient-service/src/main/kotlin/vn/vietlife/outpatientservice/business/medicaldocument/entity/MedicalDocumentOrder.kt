package vn.vietlife.outpatientservice.business.medicaldocument.entity

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "medical_document_service")
data class MedicalDocumentOrder(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID?,
    val medicalDocumentId: UUID,
    val registerId: UUID,
    val registerOrderId: UUID,
    val registerServiceId: UUID,
    val serviceHeaderResultId: UUID?,
    val resultAttachmentId: UUID?,
    val orderAt: LocalDateTime?,
    val orderBy: UUID?,
    val orderDepartment: UUID?,
    val resultDepartment: UUID?,
    val feeId: UUID?,
) {

}