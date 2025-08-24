package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.EmployeeProjection
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.exception.EmployeeNotFoundException
import vn.vietlife.adminservice.business.category.repository.EmployeeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class EmployeeService(
    override val repository: EmployeeRepository,

    objectMapper: ObjectMapper
) : ACategoryService<Employee>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE

    fun search(search: SearchEmployeeRequestDTO, pageable: Pageable): Page<EmployeeProjection> {
        return repository.search(search, pageable)
    }

    fun findByEmployeeId(employeeId: UUID) = repository.findByEmployeeId(employeeId) ?: throw EmployeeNotFoundException(
        "employeeNotFound",
        "Employee not found"
    )

    fun getCollaboratingDoctors(code: String, name: String, pageable: Pageable) =
        repository.findCollaboratingDoctors(code, name, pageable)
}
