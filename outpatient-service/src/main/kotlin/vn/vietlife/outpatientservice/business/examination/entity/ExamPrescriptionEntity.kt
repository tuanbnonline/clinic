package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionRequest
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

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
    var prescriptionDate: LocalDateTime? = null,
) : BaseEntity() {
    constructor(conclusionPrescription: ExamPrescriptionRequest, id: Long?, examId: Long?, code: String?) : this(
        id = id,
        examId = examId,
        code = code,
        pharmaType = conclusionPrescription.pharmaType,
        storageId = conclusionPrescription.storageId,
        note = conclusionPrescription.note,
        status = conclusionPrescription.status,
        prescriptionDate = LocalDateTime.now()
    )

    constructor(consumablePrescription: ExamPrescriptionConsumableRequest, examId: Long?, code: String?) : this(
        examId = examId,
        code = code,
        pharmaType = consumablePrescription.pharmaType,
        storageId = consumablePrescription.storageId,
        status = consumablePrescription.status,
        prescriptionDate = LocalDateTime.now()
    )
}