package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchActiveIngredientRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ActiveIngredientDTO
import vn.vietlife.adminservice.business.category.entity.ActiveIngredient
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.ActiveIngredientRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ActiveIngredientService(
    override val repository: ActiveIngredientRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<ActiveIngredient>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.ACTIVE_INGREDIENT


    fun search(request: SearchActiveIngredientRequestDTO, pageable: Pageable): Page<ActiveIngredientDTO> {
        return repository.search(request, pageable)

    }

    override fun validateCreate(entity: ActiveIngredient): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}