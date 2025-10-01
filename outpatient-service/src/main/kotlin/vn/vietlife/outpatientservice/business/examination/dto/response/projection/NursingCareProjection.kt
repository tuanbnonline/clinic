package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.time.LocalDate
import java.util.*

interface NursingCareProjection {
    fun getNursingId(): UUID?
    fun getRegisterId(): UUID?
    fun getRegisterCode(): String?
    fun getExamId(): UUID?
    fun getExamCode(): String?
    fun getPatientId(): UUID?
    fun getPatientName(): String?
    fun getGenderName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getPhoneNumber(): String?
    fun getTargetName(): String?
    fun getServiceName(): String?
    fun getIcd(): String?
    fun getDoctorId(): UUID?
    fun getDoctorName(): String?
    fun getNursingLevel(): String?
    fun getExamDate(): LocalDate?
    fun getNote(): String?
    fun getNursingStatus(): String?
}
