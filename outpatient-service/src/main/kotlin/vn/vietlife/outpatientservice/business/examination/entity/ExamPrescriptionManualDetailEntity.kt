package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_prescription_manual_detail")
data class ExamPrescriptionManualDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var prescriptionManualId: UUID? = null,
    var pharmaName: String? = null,
//    var frequencyQuantity: Int? = null,
    var morningDosageFrequencyId: UUID? = null,
    var morningQtyPerDosage: Int? = null,
    var noonDosageFrequencyId: UUID? = null,
    var noonQtyPerDosage: Int? = null,
    var eveningDosageFrequencyId: UUID? = null,
    var eveningQtyPerDosage: Int? = null,
    var unitUse: UUID? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: UUID? = null,
    var guideUseText: String? = null,
    @Column(length = 1000)
    var note: String? = null,
) : BaseEntity() {

}