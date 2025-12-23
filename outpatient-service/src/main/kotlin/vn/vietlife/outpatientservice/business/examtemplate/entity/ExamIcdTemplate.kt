package vn.vietlife.outpatientservice.business.examtemplate.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ExamIcdTypeEnumType
import vn.vietlife.core.constant.outpatient.ExamIcdType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_icd_template")
class ExamIcdTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examOverviewTemplateId: UUID? = null,
    @Type(ExamIcdTypeEnumType::class)
    @Column(columnDefinition = "hms.exam_icd_type")
    var type: ExamIcdType? = null,
    var isPrimary: Boolean? = null,
    var icdId: UUID? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
) : BaseEntity()