package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ActiveIngredientDTO
import vn.vietlife.adminservice.business.category.entity.ActiveIngredient

interface ActiveIngredientRepository : ICategoryRepository<ActiveIngredient> {

    @Query(
        """
        select c from ActiveIngredient c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ActiveIngredientDTO>

}