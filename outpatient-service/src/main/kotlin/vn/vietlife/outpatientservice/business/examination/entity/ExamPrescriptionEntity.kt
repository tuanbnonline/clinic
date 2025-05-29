package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.request.ConclusionPrescriptionRequest
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_prescription")
data class ExamPrescriptionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examId: Long? = null,
    var code: String? = null,
    var pharmaType: Long? = null,
    var storageId: Long? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
) : BaseEntity() {
    constructor(conclusionPrescription: ConclusionPrescriptionRequest, id: Long?, examId: Long?, code: String?) : this(
        id = id,
        examId = examId,
        code = code,
        pharmaType = conclusionPrescription.pharmaType,
        storageId = conclusionPrescription.storageId,
        note = conclusionPrescription.note,
        status = conclusionPrescription.status,
    )
}