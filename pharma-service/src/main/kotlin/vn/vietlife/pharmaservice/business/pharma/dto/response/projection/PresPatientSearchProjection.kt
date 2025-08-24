package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate
import java.util.*

interface PresPatientSearchProjection {
    fun getPID(): UUID?
    fun getFullName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getFullAddress(): String?
    fun getPhoneNumber(): String?
    fun getPresId(): UUID?
    fun getPresCode(): String?
    fun getPresDoctorId(): UUID?
    fun getPresDoctorName(): String?

}