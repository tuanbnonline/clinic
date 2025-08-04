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
    objectMapper: ObjectMapper,
) : ACategoryService<Storage>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.STORAGE

    override fun validateCreate(entity: Storage): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun patchStorage(storageId: Long, body: Storage): Storage {
        //TODO: check code unique here

        return findById(storageId).apply {
            code = body.code
            name = body.name
            departmentId = body.departmentId
            storageType = body.storageType
            areaId = body.areaId
            scope = body.scope
            description = body.description
            isActive = body.isActive
            parentId = body.parentId
        }.run {
            repository.save(this)
        }
    }
}
