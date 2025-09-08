package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchActiveIngredientRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ActiveIngredientDTO
import vn.vietlife.adminservice.business.category.entity.ActiveIngredient

interface ActiveIngredientRepository : ICategoryHasCodeRepository<ActiveIngredient> {
    @Query(
        """
        select c
        from ActiveIngredient c
        where c.isDeleted = false
        order by c.orderNum desc ,c.name asc
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ActiveIngredient>


    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ActiveIngredientDTO(ag)
        from ActiveIngredient ag
        where (coalesce(:#{#search.code},null) is null or ag.code = :#{#search.code})
        and (coalesce(:#{#search.name},null) is null or lower(ag.name) like concat('%',lower(:#{#search.name}),'%'))
    """
    )
    fun search(search: SearchActiveIngredientRequestDTO, pageable: Pageable): Page<ActiveIngredientDTO>

}