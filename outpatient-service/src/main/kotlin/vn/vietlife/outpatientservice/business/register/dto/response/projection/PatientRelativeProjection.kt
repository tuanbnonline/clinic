package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.time.LocalDate
import java.util.*

interface PatientRelativeProjection {
    fun getId(): UUID?
    fun getSite(): UUID?
    fun getPatientId(): UUID?
    fun getRelation(): UUID?
    fun getRelationName(): String?
    fun getFullName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getYearOfBirth(): Long?
    fun getGender(): UUID?
    fun getGenderName(): String?
    fun getAge(): Long?
    fun getPhoneNumber(): String?
    fun getFullAddress(): String?
    fun getWorkPlace(): String?
    fun getWorkPlaceAddress(): String?
}