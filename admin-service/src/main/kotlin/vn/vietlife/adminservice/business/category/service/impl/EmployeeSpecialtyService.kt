package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty
import vn.vietlife.adminservice.business.category.repository.EmployeeSpecialtyRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class EmployeeSpecialtyService(
    repository: EmployeeSpecialtyRepository,
    objectMapper: ObjectMapper
) : ACategoryService<EmployeeSpecialty>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE_SPECIALTY
}
