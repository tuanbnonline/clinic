package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyResponseRequest
import vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse
import vn.vietlife.adminservice.business.category.entity.SurveyResponse
import java.util.*

interface SurveyResponseRepository : JpaRepository<SurveyResponse, Long> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse(sr,s.name)
        from SurveyResponse sr
            left join Survey s on s.id = sr.surveyId
        where (coalesce(:#{#search.keyword},null) is null or lower(s.name) like concat('%',lower(:#{#search.keyword}),'%') )
        and (coalesce(:#{#search.surveyName},null) is null or lower(s.name) like concat('%',lower(:#{#search.surveyName}),'%') )
        and (coalesce(:#{#search.customerName},null) is null or lower(sr.customerName) like concat('%',lower(:#{#search.customerName}),'%') )
        and (coalesce(:#{#search.phoneNumber},null) is null or lower(sr.phoneNumber) like concat('%',lower(:#{#search.phoneNumber}),'%') )
    """
    )
    fun search(search: SearchSurveyResponseRequest, pageable: Pageable): Page<SurveyResponseResponse>


    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SurveyResponseResponse(sr,s.name)
        from SurveyResponse sr
            left join Survey s on s.id = sr.surveyId
        where sr.id = :id and sr.isActive = :isActive and sr.isDeleted = :isDeleted
    """
    )
    fun findByIdAndIsActiveAndIsDeleted(
        @Param("id") id: Long,
        @Param("isActive") isActive: Boolean = true,
        @Param("isDeleted") isDeleted: Boolean = false,
    ): Optional<SurveyResponseResponse>
}