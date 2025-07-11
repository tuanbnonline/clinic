package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime


interface RegisterProjection {

    fun getId(): Long?

    fun getPatientCode(): String? = null
    fun getRegisterCode(): String? = null
    fun getFullName(): String? = null
    fun getGender(): String? = null
    fun getDateOfBirth(): LocalDate? = null
    fun getRegisterDate(): LocalDate? = null
    fun getAddress(): String? = null
    fun getFullAddress(): String? = null
    fun getCreatedBy(): Long? = null
    fun getCreatedByName(): String? = null
    fun getCreatedAt(): LocalDateTime? = null
    fun getPhoneNumber(): String? = null
    fun getRequestType(): Long? = null
    fun getRequestTypeName(): String? = null
    fun getDoctorId(): Long? = null
    fun getDoctorName(): String? = null
    fun getDeptId(): Long? = null
    fun getDeptName(): String? = null
    fun getRegisterNote(): String? = null
    fun getIsUnpaid(): Boolean? = null
}
