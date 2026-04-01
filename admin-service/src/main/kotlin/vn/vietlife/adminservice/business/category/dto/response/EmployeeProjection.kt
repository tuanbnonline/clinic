package vn.vietlife.adminservice.business.category.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDate
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface EmployeeProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getFullName(): String?
    fun getGenderId(): UUID?
    fun getDateOfBirth(): LocalDate?

    fun getSiteId(): UUID?
    fun getDepartmentId(): UUID?
    fun getPositionId(): UUID?
    fun getPositionName(): String?
    fun getEducationLevelId(): UUID?
    fun getPhone(): String?
    fun getEmailPersonal(): String?
    fun getDateOfWork(): LocalDate?
    fun getProTitleName(): String?

    fun getHrGroupId(): UUID?
    fun getHrStatusId(): UUID?

    fun getUserId(): UUID?
}