package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.PharmaTypeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class PharmaTypeService(
    override val repository: PharmaTypeRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<PharmaType>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_TYPE

    override fun validateCreate(entity: PharmaType): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}