package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "surgery_materials_used")
class SurgeryMaterialsUsed(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var reportId: UUID? = null,
    var stockDocument: UUID? = null,
    var storageId: UUID? = null,
    var itemId: UUID? = null,
    var itemCode: String? = null,
    var unit: Long? = null,
    var quantity: Long? = null,
    var note: String? = null,
) {
}