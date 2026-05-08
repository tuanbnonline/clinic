package vn.vietlife.customerservice.business.saleline.dto.projection

import java.util.UUID

interface ListEmployeeProjection {

    fun getId(): UUID?

    fun getEmployeeId(): UUID?

    fun getEmployeeCode(): String?

    fun getEmployeeFullName(): String?

    fun getPositionName(): String?

    fun getDepartmentName(): String?
}