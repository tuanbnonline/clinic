package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Department
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.DepartmentRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class DepartmentService(
    repository: DepartmentRepository,
    objectMapper: ObjectMapper,
    private val departmentRepository: DepartmentRepository
) : ACategoryService<Department>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.DEPARTMENT

    fun getBySite(siteId: Long) = departmentRepository.findBySite(siteId)
    fun getByParent(parentId: Long) = departmentRepository.findByParent(parentId)
    override fun validateCreate(entity: Department): Boolean {
        if (departmentRepository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}
