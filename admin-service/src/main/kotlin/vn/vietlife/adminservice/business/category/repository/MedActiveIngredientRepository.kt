package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchMedActiveIngredientRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO
import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient
import java.util.*

interface MedActiveIngredientRepository : ICategoryRepository<MedActiveIngredient> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO(c,'active',m.name)
        from MedActiveIngredient c
            left join Pharma m on m.id = c.medicineId and m.isDeleted = false and m.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MedActiveIngredientDTO>


    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO(
                mai,m,ai
        )
        from MedActiveIngredient mai
            join Pharma m on mai.medicineId = m.id and m.isDeleted = false and m.isActive = true and mai.medicineId = :#{#search.medicineId}
            left join ActiveIngredient ai on mai.activeIngredient = ai.id and ai.isDeleted = false and ai.isActive = true
        order by mai.major desc 
    """
    )
    fun search(search: SearchMedActiveIngredientRequestDTO, pageable: Pageable): Page<MedActiveIngredientDTO>
    fun existsByMedicineIdAndActiveIngredient(medicineId: UUID, activeIngredient: UUID): Boolean

}