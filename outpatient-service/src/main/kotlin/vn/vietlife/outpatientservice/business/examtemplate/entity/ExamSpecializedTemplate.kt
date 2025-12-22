package vn.vietlife.outpatientservice.business.examtemplate.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_specialized_template")
class ExamSpecializedTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var protocolConfigId: UUID? = null,
    var data: Boolean? = null,
    var textNote: String? = null,
    var examTemplateId: UUID? = null,
) {
}