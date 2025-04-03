package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.repository.EmployeeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class EmployeeService(
    repository: EmployeeRepository,
    objectMapper: ObjectMapper
) : ACategoryService<Employee>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE
}
