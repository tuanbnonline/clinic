package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty
import vn.vietlife.adminservice.business.category.repository.EmployeeSpecialtyRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.CategoryGroupCode
import java.util.UUID

@Service
class EmployeeSpecialtyService(
    repository: EmployeeSpecialtyRepository,
    objectMapper: ObjectMapper,
    private val employeeSpecialtyRepository: EmployeeSpecialtyRepository,
) : ACategoryService<EmployeeSpecialty>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE_SPECIALTY

    override fun validateCreate(entity: EmployeeSpecialty): Boolean {
        return true
    }

    override fun validateUpdate(id: UUID, entity: EmployeeSpecialty): Boolean {
        return true
    }

    fun getEmployeeSpecialityByEmployeeId(employeeId: UUID) =
        employeeSpecialtyRepository.getEmployeeSpecialityByEmployeeId(employeeId, CategoryGroupCode.SPECIALITY.name)

}
