package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchMedActiveIngredientRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO
import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient

interface MedActiveIngredientRepository : ICategoryRepository<MedActiveIngredient> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO(c,'active',m.name)
        FROM MedActiveIngredient c
            LEFT JOIN Pharma m ON m.id = c.medicineId AND m.isDeleted = false AND m.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MedActiveIngredientDTO>


    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO(
                mai,m,ai
        )
        FROM MedActiveIngredient mai
            JOIN Pharma m ON mai.medicineId = m.id AND m.isDeleted = false AND m.isActive = true AND mai.medicineId = :#{#search.medicineId}
            LEFT JOIN ActiveIngredient ai ON mai.activeIngredient = ai.id AND ai.isDeleted = false AND ai.isActive = true
    """
    )
    fun search(search: SearchMedActiveIngredientRequestDTO, pageable: Pageable): Page<MedActiveIngredientDTO>

}