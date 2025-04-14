package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.time.Instant
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Employee}
 */
data class EmployeeDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var fullName: String? = null,
    var genderId: Long? = null,
    var genderName: Long? = null,
    var dateOfBirth: Instant? = null,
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
    var dateOfWork: Instant? = null,
    var hrGroupId: Long? = null,
    var hrGroupName: String? = null,
    var hrStatusId: Long? = null,
    var hrStatusName: String? = null,
) : Serializable