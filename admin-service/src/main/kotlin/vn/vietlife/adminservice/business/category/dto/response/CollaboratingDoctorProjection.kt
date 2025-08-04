package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDate

interface CollaboratingDoctorProjection {
    fun getEmployeeId(): Long?
    fun getEmployeeCode(): String?
    fun getEmployeeName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getGenderId(): Long?
    fun getGenderName(): String?
    fun getDepartmentId(): Long?
    fun getDepartmentName(): String?
    fun getSiteId(): Long?
    fun getSiteName(): String?
    fun getPhone(): String?
    fun getEmail(): String?
    fun getDateOfWork(): LocalDate?
    fun getEndDateOfWork(): LocalDate?
    fun getSaleId(): Long?
    fun getSaleName(): String?
}