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
@Table(name = "exam_nursing_detail")
data class ExamNursingDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examNursingId: UUID? = null,
    var date: LocalDateTime? = null,
    var createdNursingAt: LocalDateTime? = null,
    var nursingId: UUID? = null,
    var note: String? = null,
    var result: String? = null,
) : BaseEntity()