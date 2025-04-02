package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.*
import vn.vietlife.adminservice.business.category.repository.EmployeeSpecialtyRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class EmployeeSpecialtyService(repository: EmployeeSpecialtyRepository) : ACategoryService<EmployeeSpecialty>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE_SPECIALTY
}
