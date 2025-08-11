package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ExamPrescriptionStatusEnumType
import vn.vietlife.core.config.enum.ExamPrescriptionTypeEnumType
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.ExamPrescriptionType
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
    @Type(ExamPrescriptionTypeEnumType::class)
    @Column(columnDefinition = "exam_prescription_type")
    var type: ExamPrescriptionType? = null,
    var storageId: Long? = null,
    var note: String? = null,
    @Type(ExamPrescriptionStatusEnumType::class)
    @Column(columnDefinition = "exam_prescription_status")
    var status: ExamPrescriptionStatus? = null,
    var prescriptionDate: LocalDateTime? = null,
) : BaseEntity() {
    constructor(conclusionPrescription: ExamPrescriptionRequest, id: Long?, examId: Long?, code: String?) : this(
        id = id,
        examId = examId,
        code = code,
        storageId = conclusionPrescription.storageId,
        note = conclusionPrescription.note,
        status = conclusionPrescription.status,
        prescriptionDate = LocalDateTime.now()
    )

    constructor(consumablePrescription: ExamPrescriptionConsumableRequest, examId: Long?, code: String?) : this(
        examId = examId,
        code = code,
        storageId = consumablePrescription.storageId,
        status = consumablePrescription.status,
        prescriptionDate = LocalDateTime.now()
    )
}