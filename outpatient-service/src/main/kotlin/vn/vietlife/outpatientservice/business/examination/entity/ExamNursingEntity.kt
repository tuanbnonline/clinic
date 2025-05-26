package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_nursing")
data class ExamNursingEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var doctorId: Long? = null,
    var level: Int? = null,
    var note: String? = null,
) : BaseEntity() {
}