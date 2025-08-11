package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "his_exam_icd")
data class ExamIcdEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var type: ExamIcdType? = null,
    var isPrimary: Boolean? = null,
    var icdId: UUID? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
) : BaseEntity() {
}