package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_nursing_detail")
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