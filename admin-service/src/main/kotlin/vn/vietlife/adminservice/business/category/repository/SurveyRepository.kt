package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SurveyDTO
import vn.vietlife.adminservice.business.category.entity.Survey

interface SurveyRepository : ICategoryHasCodeRepository<Survey>, SurveyRepositoryCustom {

    @Query(
        """
        select c
        from Survey c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<Survey>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SurveyDTO(
            c,st.name,e.fullName
        )
        from Survey c
            left join SurveyType st on c.surveyTypeId = st.id and st.isDeleted = false and st.isActive = true
            left join Employee e on e.id = c.empCreatedId and e.isDeleted = false and e.isActive = true
        where c.isDeleted = false
        and (coalesce(:#{#search.keyword},null) is null 
            or (lower(c.code) like concat('%',lower(:#{#search.keyword}),'%'))
            or (lower(c.name) like concat('%',lower(:#{#search.keyword}),'%'))
        )
        and (coalesce(:#{#search.isActive},null) is null or c.isActive = :#{#search.isActive})
    """
    )
    fun search(search: SearchSurveyRequestDTO, pageable: Pageable): Page<SurveyDTO>

    fun findByIsActiveTrueAndIsDeletedFalse(): List<Survey>
}