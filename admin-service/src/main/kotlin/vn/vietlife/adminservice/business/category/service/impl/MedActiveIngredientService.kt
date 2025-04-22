package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchMedActiveIngredient
import vn.vietlife.adminservice.business.category.dto.response.MedActiveIngredientDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient
import vn.vietlife.adminservice.business.category.repository.MedActiveIngredientRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MedActiveIngredientService(
    override val repository: MedActiveIngredientRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<MedActiveIngredient>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.MED_ACTIVE_INGREDIENT


    fun search(searchModel: SearchMedActiveIngredient, pageable: Pageable): Page<MedActiveIngredientDTO> {
        return repository.search(searchModel, pageable)
    }

    override fun deleteById(id: Long): Long {
        repository.deleteById(id)
        return id
    }
}