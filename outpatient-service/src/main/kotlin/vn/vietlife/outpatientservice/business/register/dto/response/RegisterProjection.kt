package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate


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
    fun getCreatedBy(): String? = null
}
