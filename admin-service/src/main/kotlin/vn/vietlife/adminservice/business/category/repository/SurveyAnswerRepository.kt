package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.SurveyAnswerResponse
import vn.vietlife.adminservice.business.category.entity.SurveyAnswer
import java.util.*

interface SurveyAnswerRepository : JpaRepository<SurveyAnswer, UUID> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SurveyAnswerResponse(sa,sq,so)
        from SurveyAnswer sa
            left join SurveyQuestion sq on sa.questionId = sq.id 
            left join SurveyOption so on sa.optionId = so.id
        where sa.surveyResponseId = :responseId and sa.isDeleted = false
    """
    )
    fun findByResponseId(responseId: UUID): List<SurveyAnswerResponse>

    fun findBySurveyResponseId(surveyResponseId: UUID): List<SurveyAnswer>
}