package vn.vietlife.customerservice.business.saleline.dto.response

import java.util.UUID

data class ListSaleLineResponse(
    var id: UUID? = null,
    var employeeId: UUID? = null,
    var saleLineType: String? = null,
    var saleLineLevel: String? = null,
    var employeeCode: String? = null,
    var employeeFullName: String? = null,
    var positionName: String? = null,
    var departmentName: String? = null,
    var managerFullName: String? = null,
    var activeStatus: String? = null,
    var isActive: Boolean? = null,
    var saleLineTypeId: UUID? = null,
    var saleLineLevelId: UUID? = null,
)