//package vn.vietlife.outpatientservice.business.survey.entity
//
//import vn.vietlife.utils.audit.BaseEntity
//import java.util.*
//
////@Entity
////@Table(name = "sys_survey_question")
//class SurveyQuestionEntity(
//    var surveyId: UUID? = null,
//    var content: String? = null,
//    var questionType: QuestionType? = null,
//    var isMultiple: Boolean? = false,
//    var required: Boolean? = false,
//    var allowCustom: Boolean? = false,
//    id: UUID? = null,
//) : BaseEntity() {
//    enum class QuestionType {
//        SHORT_ANSWER,
//        PARAGRAPH,
//
//        MULTIPLE_CHOICE,
//        CHECKBOXES,
//        DROPDOWN,
//
//        DATE,
//        TIME,
//
//        LINEAR_SCALE,
//        MULTIPLE_CHOICE_GRID,
//        CHECKBOX_GRID,
//
//        FILE_UPLOAD,
//    }
//}
