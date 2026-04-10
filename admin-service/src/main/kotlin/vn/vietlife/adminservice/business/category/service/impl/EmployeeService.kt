package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.EmployeeProjection
import vn.vietlife.adminservice.business.category.dto.response.SearchEmployeeProjection
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.exception.EmployeeNotFoundException
import vn.vietlife.adminservice.business.category.repository.EmployeeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class EmployeeService(
    override val repository: EmployeeRepository,
    private val requestUtils: RequestUtils,
    objectMapper: ObjectMapper,
    private val userService: UserService,
    ) : ACategoryService<Employee>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE

    fun search(search: SearchEmployeeRequestDTO, pageable: Pageable): Page<EmployeeProjection> {
        return repository.search(search, pageable)
    }

    fun findByEmployeeId(employeeId: UUID) = repository.findByEmployeeId(employeeId) ?: throw EmployeeNotFoundException(
        "employeeNotFound",
        "Không tìm thấy nhân viên"
    )

    fun getCollaboratingDoctors(code: String, name: String, pageable: Pageable) =
        repository.findCollaboratingDoctors(code, name, pageable)

    fun getCollaboratingDoctorsById(id: UUID) =
        repository.findCollaboratingDoctorDetailById(id) ?: throw EmployeeNotFoundException(
            "doctorColabNotFound",
            "Không tìm thấy bác sĩ hợp tác"
        )
    fun getEmployeeCollaboratingDoctor(search: SearchEmployeeRequestDTO, pageable: Pageable) =
        repository.getEmployeeCollaboratingDoctor(search, pageable)

    fun getDoctors() =
        repository.findDoctors(FixedCategoryCode.EMPLOYEE_DOCTOR_TITLE_CODE.code)

    fun getListUserToPacs() =
        repository.getListUserToPacs()

    fun getBySiteIdLogin(siteId: UUID): List<EmployeeProjection> {
        return repository.getBySiteIdLogin(siteId)
    }

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SearchEmployeeProjection> {
        val userId = requestUtils.getUserId()
        val siteId = requestUtils.getSiteId()
        //val isAdmin = userService.isCurrentUserAdmin()
        return repository.searchCommonCustom(userId, siteId, searchModel, pageable)
    }

}
