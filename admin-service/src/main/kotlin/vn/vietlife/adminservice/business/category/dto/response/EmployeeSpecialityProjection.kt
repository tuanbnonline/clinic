package vn.vietlife.adminservice.business.category.dto.response

import java.util.UUID

interface EmployeeSpecialityProjection {
    fun getId(): UUID?
    fun getEmployeeId(): UUID?
    fun getSpecialityId(): UUID?
    fun getSpecialityName(): String?
}