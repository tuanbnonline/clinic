package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Employee
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Employee}
 */
data class EmployeeDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var fullName: String? = null,
    var genderId: Long? = null,
    var genderName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var siteId: Long? = null,
    var siteName: String? = null,
    var departmentId: Long? = null,
    var departmentName: String? = null,
    var positionId: Long? = null,
    var positionName: String? = null,
    var educationLevelId: Long? = null,
    var educationLevelName: String? = null,
    var phone: String? = null,
    var emailPersonal: String? = null,
    var dateOfWork: LocalDate? = null,
    var hrGroupId: Long? = null,
    var hrGroupName: String? = null,
    var hrStatusId: Long? = null,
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
        hrStatusName: String?
    ) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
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
    ) {
    }
}