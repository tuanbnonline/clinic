package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.SurveyAnswerResponse
import vn.vietlife.adminservice.business.category.entity.SurveyAnswer
import java.util.*

interface SurveyAnswerRepository : JpaRepository<SurveyAnswer, UUID> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.SurveyAnswerResponse(sa,sq,so)
        FROM SurveyAnswer sa
            LEFT JOIN SurveyQuestion sq ON sa.questionId = sq.id 
            LEFT JOIN SurveyOption so ON sa.optionId = so.id
        WHERE sa.surveyResponseId = :responseId AND sa.isDeleted = false
    """
    )
    fun findByResponseId(responseId: UUID): List<SurveyAnswerResponse>

    fun findBySurveyResponseId(surveyResponseId: UUID): List<SurveyAnswer>
}