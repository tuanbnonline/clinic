package vn.vietlife.customerservice.business.saleline.dto.projection

import java.util.UUID

interface ListSaleLineProjection {

    fun getId(): UUID?

    fun getEmployeeId(): UUID?

    fun getSaleLineType(): String?

    fun getSaleLineLevel(): String?

    fun getEmployeeCode(): String?

    fun getEmployeeFullName(): String?

    fun getPositionName(): String?

    fun getDepartmentName(): String?

    fun getManagerFullName(): String?

    fun getActiveStatus(): String?
}