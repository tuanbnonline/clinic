package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.QuestionTypeEnumType
import vn.vietlife.core.constant.admin.QuestionType
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "SURVEY_QUESTION", name = "Câu hỏi khảo sát")
@Entity
@Table(schema = "system", name = "sys_survey_question")
class SurveyQuestion(
    var surveyId: UUID? = null,
    var content: String? = null,
    @Type(QuestionTypeEnumType::class)
    @Column(columnDefinition = "system.question_type")
    var questionType: QuestionType? = null,
    var isMultiple: Boolean? = false,
    var required: Boolean? = false,
    var allowCustom: Boolean? = false,
    id: UUID? = null,
) : ACategory(id = id), ICategoryCanDelete {

}
