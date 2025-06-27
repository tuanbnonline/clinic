package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.StorageRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class StorageService(
    override val repository: StorageRepository,
    private val storageUserService: StorageUserService,
    private val storageNormService: StorageNormService,
    objectMapper: ObjectMapper
) : ACategoryService<Storage>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.STORAGE

    override fun validateCreate(entity: Storage): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}
