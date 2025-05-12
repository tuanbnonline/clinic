package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate

interface PresPatientSearchProjection {
    fun getPID(): Long?
    fun getFullName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getFullAddress(): String?
    fun getPhoneNumber(): String?
    fun getPresId(): Long?
    fun getPresCode(): String?
    fun getPresDoctorId(): Long?
    fun getPresDoctorName(): String?

}