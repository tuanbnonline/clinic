package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceDept
import vn.vietlife.adminservice.business.category.repository.ServiceDeptRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class ServiceDeptService(
    repository: ServiceDeptRepository,
    objectMapper: ObjectMapper,
    private val serviceDeptRepository: ServiceDeptRepository,
) : ACategoryService<ServiceDept>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_DEPT

    fun findAllDeletedFalse() = serviceDeptRepository.findAllByDeletedFalse()

    fun deleteByDept(deptId: UUID) = serviceDeptRepository.deleteAllByDeptId(deptId)

    fun saveServiceDepts(serviceDepts: List<ServiceDept>) = serviceDeptRepository.saveAll(serviceDepts)

    @Transactional
    fun save(deptId: UUID, serviceDepts: List<ServiceDept>): MutableList<ServiceDept> {
        deleteByDept(deptId)
        return saveServiceDepts(serviceDepts)
    }
}
