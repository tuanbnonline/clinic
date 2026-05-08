package vn.vietlife.adminservice.business.category.dto.request

import java.util.UUID

data class SearchListEmployeeSaleLineRequest(

    var employeeIds: List<UUID> = emptyList(),
    var departmentId: UUID? = null,
    var employeeFullName: String? = null,
)