package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "exam_prescription_manual")
data class ExamPrescriptionManualEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var doctorId: UUID? = null,
    var note: String? = null,
    var prescriptionTime: LocalDateTime? = null,
) : BaseEntity() {
    constructor(examId: UUID?, doctorId: UUID?) : this(
        examId = examId,
        doctorId = doctorId,
        prescriptionTime = LocalDateTime.now()
    )
}