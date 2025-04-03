package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ServiceDept
import vn.vietlife.adminservice.business.category.repository.ServiceDeptRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class ServiceDeptService(
    repository: ServiceDeptRepository,
    objectMapper: ObjectMapper
) : ACategoryService<ServiceDept>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_DEPT
}
