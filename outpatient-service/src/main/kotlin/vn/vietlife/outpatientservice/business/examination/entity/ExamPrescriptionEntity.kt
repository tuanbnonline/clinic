package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ExamPrescriptionStatusEnumType
import vn.vietlife.core.config.enum.ExamPrescriptionTypeEnumType
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionRequest
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "exam_prescription")
data class ExamPrescriptionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var code: String? = null,
    var doctorId: UUID? = null,
    @Type(ExamPrescriptionTypeEnumType::class)
    @Column(columnDefinition = "hms.exam_prescription_type")
    var type: ExamPrescriptionType? = null,
    var storageId: UUID? = null,
    var note: String? = null,
    @Type(ExamPrescriptionStatusEnumType::class)
    @Column(columnDefinition = "hms.exam_prescription_status")
    var status: ExamPrescriptionStatus? = null,
    var prescriptionDate: LocalDateTime? = null,
) : BaseEntity() {
    constructor(conclusionPrescription: ExamPrescriptionRequest, id: UUID?, examId: UUID?, code: String?) : this(
        id = id,
        examId = examId,
        code = code,
        storageId = conclusionPrescription.storageId,
        note = conclusionPrescription.note,
        status = conclusionPrescription.status,
        prescriptionDate = LocalDateTime.now()
    )

    constructor(consumablePrescription: ExamPrescriptionConsumableRequest, examId: UUID?, code: String?) : this(
        examId = examId,
        code = code,
        storageId = consumablePrescription.storageId,
        status = consumablePrescription.status,
        prescriptionDate = LocalDateTime.now()
    )
}