package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.SurveyOptionResponseDTO
import vn.vietlife.adminservice.business.category.entity.SurveyOption
import java.util.*

interface SurveyOptionRepository : ICategoryHasCodeRepository<SurveyOption> {

    @Query(
        """
        select c
        from SurveyOption c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SurveyOption>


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
        """select new vn.vietlife.adminservice.business.category.dto.response.SurveyOptionResponseDTO(s)
            from SurveyOption s
            where s.questionId = :questionId and s.isActive = true and s.isDeleted = false
            order by s.orderNum
        """
    )
    fun findByQuestionIdAndIsActiveTrueAndIsDeletedFalseOrderByOrderNumAsc(questionId: UUID): List<SurveyOptionResponseDTO>


    fun deleteByQuestionId(questionId: UUID): Long
}