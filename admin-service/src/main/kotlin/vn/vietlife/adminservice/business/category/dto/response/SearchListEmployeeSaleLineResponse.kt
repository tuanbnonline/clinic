package vn.vietlife.adminservice.business.category.dto.response

import java.util.UUID

data class SearchListEmployeeSaleLineResponse(
    var id: UUID? = null,
    var employeeCode: String? = null,
    var employeeFullName: String? = null,
    var positionName: String? = null,
    var departmentName: String? = null,
)