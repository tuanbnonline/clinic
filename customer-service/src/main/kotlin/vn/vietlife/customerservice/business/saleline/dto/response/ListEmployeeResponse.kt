package vn.vietlife.customerservice.business.saleline.dto.response

import java.util.UUID

data class ListEmployeeResponse(
    var id: UUID? = null,
    var employeeId: UUID? = null,
    var employeeCode: String? = null,
    var employeeFullName: String? = null,
    var positionName: String? = null,
    var departmentName: String? = null,
)