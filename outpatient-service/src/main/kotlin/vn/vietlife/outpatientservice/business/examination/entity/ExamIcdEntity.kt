package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_icd")
data class ExamIcdEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examId: Long? = null,
    var type: ExamIcdType? = null,
    var isPrimary: Boolean? = null,
    var icdId: Long? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
) : BaseEntity() {
}