package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*


interface RegisterProjection {

    fun getId(): UUID?

    fun getPatientCode(): String? = null
    fun getPatientId(): UUID? = null
    fun getRegisterCode(): String? = null
    fun getFullName(): String? = null
    fun getGender(): String? = null
    fun getDateOfBirth(): LocalDate? = null
    fun getRegisterDate(): LocalDateTime? = null
    fun getAddress(): String? = null
    fun getFullAddress(): String? = null
    fun getCreatedBy(): UUID? = null
    fun getCreatedByName(): String? = null
    fun getCreatedAt(): LocalDateTime? = null
    fun getPhoneNumber(): String? = null
    fun getRequestType(): UUID? = null
    fun getRequestTypeName(): String? = null
    fun getDoctorId(): UUID? = null
    fun getDoctorName(): String? = null
    fun getDeptId(): UUID? = null
    fun getDeptName(): String? = null
    fun getRegisterNote(): String? = null
    fun getIsUnpaid(): Boolean? = null
    fun getIsPaid(): Boolean? = null
    fun getRegisterEmpId(): UUID? = null
    fun getRegisterEmpName(): String? = null
    fun getVisitTypeName(): String? = null

    fun getEmergency(): Boolean? = null
}
