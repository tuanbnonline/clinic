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
        select c
        from SurveyQuestion c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SurveyQuestion>


//    @Query(
//        """
//        select new vn.vietlife.adminservice.business.category.dto.response.ActiveIngredientDTO(ag)
//        from ActiveIngredient ag
//        where (coalesce(:#{#search.code},null) is null or ag.code = :#{#search.code})
//        and (coalesce(:#{#search.name},null) is null or lower(ag.name) like concat('%',lower(:#{#search.name}),'%'))
//    """
//    )
//    fun search(search: SearchActiveIngredientRequestDTO, pageable: Pageable): Page<ActiveIngredientDTO>


    @Query(
        """select new vn.vietlife.adminservice.business.category.dto.response.SurveyQuestionResponseDTO(s)
         from SurveyQuestion s
        where s.surveyId =:surveyId and s.isDeleted = false and s.isActive = true
        order by s.orderNum
        """
    )
    fun findBySurveyIdAndIsDeletedFalseAndIsActiveTrueOrderByOrderNumAsc(surveyId: UUID): List<SurveyQuestionResponseDTO>


    fun deleteBySurveyId(surveyId: UUID): Long
}