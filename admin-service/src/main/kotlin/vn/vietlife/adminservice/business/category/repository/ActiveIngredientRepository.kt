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
        SELECT c
        FROM ActiveIngredient c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ActiveIngredient>


    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ActiveIngredientDTO(ag)
        FROM ActiveIngredient ag
        WHERE (COALESCE(:#{#search.code}, NULL) IS NULL OR ag.code = :#{#search.code})
        AND (COALESCE(:#{#search.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', ag.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.name}, '%')))
    """
    )
    fun search(search: SearchActiveIngredientRequestDTO, pageable: Pageable): Page<ActiveIngredientDTO>

}