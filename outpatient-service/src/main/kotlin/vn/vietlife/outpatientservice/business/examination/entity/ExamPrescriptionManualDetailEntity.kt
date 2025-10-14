package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "exam_prescription_manual_detail")
data class ExamPrescriptionManualDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var prescriptionManualId: UUID? = null,
    var pharmaName: String? = null,
    var frequencyQuantity: Int? = null,
    var dosageFrequencyId: UUID? = null,
    var qtyPerDosage: Int? = null,
    var unitUse: UUID? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: UUID? = null,
    var guideUseText: String? = null,
    var note: String? = null,
) : BaseEntity() {

}