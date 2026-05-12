package vn.vietlife.customerservice.business.saleline.dto.projection

import java.util.UUID

interface SaleLineProjection {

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

    fun getIsActive(): Boolean?
    fun getSaleLineTypeId(): UUID?
    fun getSaleLineLevelId(): UUID?
}