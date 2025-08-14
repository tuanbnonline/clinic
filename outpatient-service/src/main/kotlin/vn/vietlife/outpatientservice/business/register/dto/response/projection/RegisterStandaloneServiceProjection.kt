package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.util.*

interface RegisterStandaloneServiceProjection {
    fun getPatientId(): UUID?
    fun getPid(): String?
    fun getRegisterId(): UUID?
    fun getRegisterCode(): String?
    fun getRegisterType(): UUID?
    fun getFullName(): String?
    fun getDateOfBirth(): String?
    fun getGenderId(): UUID?
    fun getGenderName(): String?
    fun getPhoneNumber(): String?
    fun getAddress(): String?
    fun getResourceVisitId(): UUID?
    fun getResourceVisitName(): String?
    fun getResourceUserId(): UUID?
    fun getResourceUserName(): String?
    fun getRegisterDate(): String?
}