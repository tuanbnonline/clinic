package vn.vietlife.adminservice.business.category.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDate
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface SearchEmployeeProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getOrderNum(): Int?

    fun getFullName(): String?

    fun getGenderId(): UUID?
    fun getGenderName(): String?

    fun getDateOfBirth(): LocalDate?

    fun getSiteId(): UUID?
    fun getSiteName(): String?

    fun getDepartmentId(): UUID?
    fun getDepartmentName(): String?

    fun getPositionId(): UUID?
    fun getPositionName(): String?

    fun getProTitleId(): UUID?
    fun getProTitleName(): String?

    fun getEducationLevelId(): UUID?
    fun getEducationLevelName(): String?

    fun getPhone(): String?
    fun getEmailPersonal(): String?
    fun getEmailWork(): String?

    fun getDateOfWork(): LocalDate?
    fun getEndDateOfWork(): LocalDate?

    fun getHrGroupId(): UUID?
    fun getHrGroupName(): String?

    fun getHrStatusId(): UUID?
    fun getHrStatusName(): String?
}