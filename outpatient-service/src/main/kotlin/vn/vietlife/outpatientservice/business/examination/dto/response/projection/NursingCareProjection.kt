package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.time.LocalDate

interface NursingCareProjection {
    fun getNursingId(): Long?
    fun getRegisterId(): Long?
    fun getRegisterCode(): String?
    fun getExamId(): Long?
    fun getExamCode(): String?
    fun getPatientId(): Long?
    fun getPatientName(): String?
    fun getGenderName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getPhoneNumber(): String?
    fun getTargetName(): String?
    fun getServiceName(): String?
    fun getIcd(): String?
    fun getDoctorId(): Long?
    fun getDoctorName(): String?
    fun getNursingLevel(): Int?
    fun getExamDate(): LocalDate?
    fun getNote(): String?
    fun getNursingStatus(): String?
}
