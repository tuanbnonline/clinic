package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDate

interface EmployeeProjection {
    fun getId(): Long?
    fun getFullName(): String?
    fun getGenderId(): Long?
    fun getDateOfBirth(): LocalDate?

    fun getSiteId(): Long?
    fun getDepartmentId(): Long?
    fun getPositionId(): Long?
    fun getEducationLevelId(): Long?
    fun getPhone(): String?
    fun getEmailPersonal(): String?
    fun getDateOfWork(): LocalDate?

    fun getHrGroupId(): Long?
    fun getHrStatusId(): Long?

    fun getUserId(): Long?
}