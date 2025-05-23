package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_prescription_detail")
data class ExamPrescriptionDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examId: Long? = null,
    var prescriptionId: Long? = null,
    var priceType: Long? = null,
    var itemId: Long? = null,
    var dosageFrequencyId: Long? = null,
    var qtyPerDosage: Int? = null,
    var unitUse: Long? = null,
    var unitSell: Long? = null,
    var duringDay: Long? = null,
    var totalQty: Long? = null,
    var routeId: Long? = null,
    var guideUseText: String? = null,
    var note: String? = null,
) : BaseEntity() {
}