package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.*
import vn.vietlife.adminservice.business.category.repository.EmployeeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class EmployeeService(repository: EmployeeRepository) : ACategoryService<Employee>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE
}
