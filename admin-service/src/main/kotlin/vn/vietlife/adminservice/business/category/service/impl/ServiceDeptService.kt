package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.ServiceGroupDeptSearchRequest
import vn.vietlife.adminservice.business.category.dto.ServiceGroupDeptSearchResponse
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceDept
import vn.vietlife.adminservice.business.category.repository.ServiceDeptRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class ServiceDeptService(
    repository: ServiceDeptRepository,
    objectMapper: ObjectMapper,
    private val serviceDeptRepository: ServiceDeptRepository,
    private val requestUtils: RequestUtils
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

    fun searchServiceGroupDept(searchModel: ServiceGroupDeptSearchRequest): List<ServiceGroupDeptSearchResponse> {
        return serviceDeptRepository.searchServiceGroupDept(searchModel)
    }

    fun getDepartmentByService(serviceId: UUID) = serviceDeptRepository.findDepartmentByService(requestUtils.getSiteId()!!, serviceId)

    fun getDepartmentTypeByService(serviceId: UUID) =
        serviceDeptRepository.findDepartmentTypeByService(
            requestUtils.getSiteId()!!, serviceId, FixedCategoryCode
                .DEPARTMENT_TYPE_SERVICE_DEPARTMENT.code
        )

    fun getDepartmentAndDescendantsByService(serviceId: UUID) =
        serviceDeptRepository.getDepartmentAndDescendantsByService(requestUtils.getSiteId()!!, serviceId)
}
