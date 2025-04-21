package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO
import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient

interface MedActiveIngredientRepository : ICategoryRepository<MedActiveIngredient> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO(c,'active',m.name)
        from MedActiveIngredient c
            left join Medicine m on m.id = c.medicineId and m.isDeleted = false and m.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MedActiveIngredientDTO>

}