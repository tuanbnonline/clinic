package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.SurveyQuestionResponseDTO
import vn.vietlife.adminservice.business.category.entity.SurveyQuestion
import java.util.*

interface SurveyQuestionRepository : ICategoryRepository<SurveyQuestion> {

    @Query(
        """
        SELECT c
        FROM SurveyQuestion c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SurveyQuestion>


//    @Query(
//        """
//        SELECT new vn.vietlife.adminservice.business.category.dto.response.ActiveIngredientDTO(ag)
//        FROM ActiveIngredient ag
//        WHERE (COALESCE(:#{#search.code}, NULL) IS NULL OR ag.code = :#{#search.code})
//        AND (COALESCE(:#{#search.name}, NULL) IS NULL OR LOWER(ag.name) ILIKE LOWER(CONCAT('%', :#{#search.name}, '%')))
//    """
//    )
//    fun search(search: SearchActiveIngredientRequestDTO, pageable: Pageable): Page<ActiveIngredientDTO>


    @Query(
        """SELECT new vn.vietlife.adminservice.business.category.dto.response.SurveyQuestionResponseDTO(s)
         FROM SurveyQuestion s
        WHERE s.surveyId = :surveyId AND s.isDeleted = false AND s.isActive = true
        ORDER BY s.orderNum
        """
    )
    fun findBySurveyIdAndIsDeletedFalseAndIsActiveTrueOrderByOrderNumAsc(surveyId: UUID): List<SurveyQuestionResponseDTO>


    fun deleteBySurveyId(surveyId: UUID): Long
}