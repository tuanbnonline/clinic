package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Department
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.entity.Site
import java.io.Serializable
import java.time.LocalDate
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Employee}
 */
data class EmployeeDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var fullName: String? = null,
    var genderId: UUID? = null,
    var genderName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var departmentId: UUID? = null,
    var departmentName: String? = null,
    var positionId: UUID? = null,
    var proTitleId: UUID? = null,
    var proTitleName: String? = null,
    var positionName: String? = null,
    var educationLevelId: UUID? = null,
    var educationLevelName: String? = null,
    var phone: String? = null,
    var emailPersonal: String? = null,
    var emailWork: String? = null,
    var dateOfWork: LocalDate? = null,
    var endDateOfWork: LocalDate? = null,
    var hrGroupId: UUID? = null,
    var hrGroupName: String? = null,
    var hrStatusId: UUID? = null,
    var hrStatusName: String? = null,
) : Serializable {
    constructor(
        c: Employee,
        genderName: String?,
        siteName: String?,
        departmentName: String?,
        positionName: String?,
        educationLevelName: String?,
        hrGroupName: String?,
        hrStatusName: String?,
        proTitleName: String?,
    ) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        fullName = c.fullName,
        genderId = c.genderId,
        genderName = genderName,
        dateOfBirth = c.dateOfBirth,
        siteId = c.siteId,
        siteName = siteName,
        departmentId = c.departmentId,
        departmentName = departmentName,
        positionId = c.positionId,
        positionName = positionName,
        educationLevelId = c.educationLevelId,
        educationLevelName = educationLevelName,
        phone = c.phone,
        emailPersonal = c.emailPersonal,
        dateOfWork = c.dateOfWork,
        hrGroupId = c.hrGroupId,
        hrGroupName = hrGroupName,
        hrStatusId = c.hrStatusId,
        hrStatusName = hrStatusName,
        proTitleId = c.proTitleId,
        proTitleName = proTitleName,
    ) {
    }

    constructor(
        employee: Employee,
        site: Site?,
        department: Department?,
        gender: Category?,
        position: Category?,
        educationLevel: Category?,
        hrGroup: Category?,
        hrStatus: Category?
    ) : this(
        id = employee.id,
        code = employee.code,
        name = employee.name,
        description = employee.description,
        isActive = employee.isActive,
        orderNum = employee.orderNum,
        fullName = employee.fullName,
        genderId = employee.genderId,
        genderName = gender?.name,
        dateOfBirth = employee.dateOfBirth,
        siteId = employee.siteId,
        siteName = site?.name,
        departmentId = employee.departmentId,
        departmentName = department?.name,
        positionId = employee.positionId,
        positionName = position?.name,
        educationLevelId = employee.educationLevelId,
        educationLevelName = educationLevel?.name,
        phone = employee.phone,
        emailPersonal = employee.emailPersonal,
        dateOfWork = employee.dateOfWork,
        hrGroupId = employee.hrGroupId,
        hrGroupName = hrGroup?.name,
        hrStatusId = employee.hrStatusId,
        hrStatusName = hrStatus?.name,
    ) {
    }
}