package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

@Entity
@Table(name = "his_exam_nursing_detail")
data class ExamNursingDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examNursingId: Long? = null,
    var date: LocalDateTime? = null,
    var nursingId: Long? = null,
    var note: String? = null,
    var result: String? = null
) : BaseEntity() {
}