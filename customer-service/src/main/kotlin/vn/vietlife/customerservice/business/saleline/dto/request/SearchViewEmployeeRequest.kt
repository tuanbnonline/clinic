package vn.vietlife.customerservice.business.saleline.dto.request

import java.util.UUID

data class SearchViewEmployeeRequest(
    val departmentId: UUID? = null,
    val employeeFullName: String? = null,
)