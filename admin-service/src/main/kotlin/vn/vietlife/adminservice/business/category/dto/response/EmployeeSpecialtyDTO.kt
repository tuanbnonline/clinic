package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty}
 */
data class EmployeeSpecialtyDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var employeeId: Long? = null,
    var employeeName: String? = null,
    var specialtyId: Long? = null,
    var specialtyName: String? = null,
) : Serializable {
    constructor(c: EmployeeSpecialty, employeeName: String?, specialtyName: String) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        employeeId = c.employeeId,
        employeeName = employeeName,
        specialtyId = c.specialtyId,
        specialtyName = specialtyName,
    ) {
    }
}