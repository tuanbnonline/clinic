package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchDepartmentRequest
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Department
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.repository.DepartmentRepository
import vn.vietlife.adminservice.business.category.repository.EmployeeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.core.constant.user.DeptType
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class DepartmentService(
    repository: DepartmentRepository,
    objectMapper: ObjectMapper,
    private val departmentRepository: DepartmentRepository,
    private val requestUtils: RequestUtils,
    private val employeeRepository: EmployeeRepository,
) : ACategoryService<Department>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.DEPARTMENT

    fun getBySite(siteId: UUID) = departmentRepository.findBySite(siteId)
    fun getByParent(parentId: UUID) = departmentRepository.findByParent(parentId)
    override fun validateCreate(entity: Department): Boolean {
        if (departmentRepository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun getByActiveSite() = departmentRepository.findByActiveSite()
    fun getSiteUserDepartment(siteId: UUID, userId: UUID) = departmentRepository.findSiteUserDepartment(siteId, userId)

    fun getServiceDepartmentBySiteUser() = departmentRepository.findServiceDepartmentBySiteUser(
        requestUtils.getSiteId()!!, requestUtils.getUserId()!!, UserStatus.ACTIVE,
        listOf(FixedCategoryCode.DEPARTMENT_TYPE_SERVICE_AREA.code, FixedCategoryCode.DEPARTMENT_TYPE_SERVICE_DEPARTMENT.code)
    )

    fun search(search: SearchDepartmentRequest, pageable: Pageable): Page<Department> {
        search.apply {
            siteId = requestUtils.getSiteId()
        }
        return departmentRepository.search(search, pageable)
    }

    //Tim kham benh va can lam sang
    fun findClinicalAndDiagnosticDept(): List<Department>? {
        return requestUtils.getSiteId()?.let {
            departmentRepository.searchDepartmentsByTypeCodesAndSiteId(
                listOf(DeptType.DT01.code, DeptType.DT02.code),
                it
            )
        }
    }

    override fun deleteById(id: UUID): UUID {
        departmentRepository.findByParent(id).run {
            if (isNotEmpty()) throw CategoryValidateException(
                "departmentHasChild",
                "Phòng ban chứa phòng ban con, không thể xóa"
            )
        }
        employeeRepository.existsByDepartmentIdAndIsActiveAndIsDeleted(id).run {
            if (this) throw CategoryValidateException(
                "departmentHasEmp",
                "Phòng ban chứa nhân viên, không thể xóa"
            )
        }
        return super.deleteById(id)

    }
}
 