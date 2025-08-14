package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDate
import java.util.*

interface CollaboratingDoctorProjection {
    fun getEmployeeId(): UUID?
    fun getEmployeeCode(): String?
    fun getEmployeeName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getGenderId(): UUID?
    fun getGenderName(): String?
    fun getDepartmentId(): UUID?
    fun getDepartmentName(): String?
    fun getSiteId(): UUID?
    fun getSiteName(): String?
    fun getPhone(): String?
    fun getEmail(): String?
    fun getDateOfWork(): LocalDate?
    fun getEndDateOfWork(): LocalDate?
    fun getSaleId(): UUID?
    fun getSaleName(): String?
}