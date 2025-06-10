package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaClass
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.PharmaClassRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class PharmaClassService(
    override val repository: PharmaClassRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<PharmaClass>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_CLASS

    override fun validateCreate(entity: PharmaClass): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}