package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyDTO
import vn.vietlife.adminservice.business.category.entity.Survey

interface SurveyRepository : ICategoryHasCodeRepository<Survey> {

    @Query(
        """
        SELECT c
        FROM Survey c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<Survey>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.SurveyDTO(
            c,st.name
        )
        FROM Survey c
            LEFT JOIN SurveyType st ON c.surveyTypeId = st.id AND st.isDeleted = false AND st.isActive = true
        WHERE c.isDeleted = false
        AND (COALESCE(:#{#search.keyword}, NULL) IS NULL 
            OR (FUNCTION('unaccent', c.code) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%')))
            OR (FUNCTION('unaccent', c.name) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%')))
        )
        AND (COALESCE(:#{#search.isActive}, NULL) IS NULL OR c.isActive = :#{#search.isActive})
    """
    )
    fun search(search: SearchSurveyRequestDTO, pageable: Pageable): Page<SurveyDTO>

    fun findByIsActiveTrueAndIsDeletedFalse(): List<Survey>
}