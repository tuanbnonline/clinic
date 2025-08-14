package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_survey_question")
class SurveyQuestion(
    var surveyId: UUID? = null,
    var content: String? = null,
    var questionType: QuestionType? = null,
    var isMultiple: Boolean? = false,
    var required: Boolean? = false,
    var allowCustom: Boolean? = false,
    id: UUID? = null,
) : ACategory(id = id), ICategoryCanDelete {
    enum class QuestionType {
        SHORT_ANSWER,
        PARAGRAPH,

        MULTIPLE_CHOICE,
        CHECKBOXES,
        DROPDOWN,

        DATE,
        TIME,

        LINEAR_SCALE,
        MULTIPLE_CHOICE_GRID,
        CHECKBOX_GRID,

        FILE_UPLOAD,
    }
}
