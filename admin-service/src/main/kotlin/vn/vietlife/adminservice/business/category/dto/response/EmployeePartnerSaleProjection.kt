package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.core.constant.admin.EmployeePartnerSaleStatus
import java.time.LocalDate
import java.util.UUID

interface EmployeePartnerSaleProjection {

    fun getId(): UUID?
    fun getPartnerId(): UUID?
    fun getEmployeeId(): UUID?
    fun getStartDate(): LocalDate?
    fun getEndDate(): LocalDate?
    fun getFacilityId(): UUID?
    fun getStatus(): EmployeePartnerSaleStatus?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
}