package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "his_exam_overview_reason")
data class ExamOverviewReasonEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var reasonId: UUID? = null,
) : BaseEntity() {
}