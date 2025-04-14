package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty}
 */
data class EmployeeSpecialtyDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var employeeId: Long? = null,
    var employeeName: Long? = null,
    var specialtyId: Long? = null,
    var specialtyName: Long? = null,
) : Serializable