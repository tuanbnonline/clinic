package vn.vietlife.customerservice.business.surveyanswer.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.surveyanswer.dto.projection.SurveyAnswerProjection
import vn.vietlife.customerservice.business.surveyanswer.entity.SurveyAnswer
import java.util.*

interface SurveyAnswerRepository : JpaRepository<SurveyAnswer, UUID> {

    @Query(
        """
        select 
            sa.survey_response_id as surveyResponseId,
            sa.question_id as questionId,
            sq.content as questionContent,
            sq.question_type as questionType,
            sa.option_id as optionId,
            so.label as label,
            so.content as content,
            sa.custom_text as customText
        from hms.survey_answer sa
            left join system.sys_survey_question sq on sa.question_id = sq.id 
            left join system.sys_survey_option so on sa.option_id = so.id
        where sa.survey_response_id = :responseId and sa.is_deleted = false
    """, nativeQuery = true
    )
    fun findByResponseId(responseId: UUID): List<SurveyAnswerProjection>

    fun findBySurveyResponseId(surveyResponseId: UUID): List<SurveyAnswer>
}