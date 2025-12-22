package vn.vietlife.customerservice.business.surveyanswer.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "survey_answer")
class SurveyAnswer(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var surveyResponseId: UUID? = null,
    var questionId: UUID? = null,
    var optionId: UUID? = null,
    var customText: String? = null,
    var isDeleted: Boolean? = false,
) : BaseEntity()