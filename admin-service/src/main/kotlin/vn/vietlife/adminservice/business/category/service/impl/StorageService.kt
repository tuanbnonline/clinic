package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.DepartmentStorageRepository
import vn.vietlife.adminservice.business.category.repository.StorageRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.DepartmentStorageType

@Service
class StorageService(
    override val repository: StorageRepository,
    objectMapper: ObjectMapper,
    private val departmentStorageRepository: DepartmentStorageRepository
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

    fun getBySite(siteId: Long) = repository.findBySite(siteId)

    fun getBySiteAndDepartmentAndType(siteId: Long, departmentId: Long, type: DepartmentStorageType) =
        departmentStorageRepository.findBySiteAndDepartmentAndType(siteId, departmentId, type)

    fun getDefaultDepartmentStorage(siteId: Long, departmentId: Long, type: DepartmentStorageType) =
        departmentStorageRepository.findDefaultDepartmentStorage(siteId, departmentId, type)
}
