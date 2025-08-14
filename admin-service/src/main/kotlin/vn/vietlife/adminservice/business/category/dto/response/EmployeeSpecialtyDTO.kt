package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeeSpecialty}
 */
data class EmployeeSpecialtyDTO(
    var id: UUID? = null,
    var employeeId: UUID? = null,
    var employeeName: String? = null,
    var specialtyId: UUID? = null,
    var specialtyName: String? = null,
) : Serializable {
    constructor(c: EmployeeSpecialty, employeeName: String?, specialtyName: String) : this(
        id = c.id,
        employeeId = c.employeeId,
        employeeName = employeeName,
        specialtyId = c.specialtyId,
        specialtyName = specialtyName,
    ) {
    }
}