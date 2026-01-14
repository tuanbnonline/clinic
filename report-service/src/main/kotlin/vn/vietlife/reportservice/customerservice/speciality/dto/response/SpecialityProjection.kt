package vn.vietlife.reportservice.customerservice.speciality.dto.response

import java.time.LocalDate
import java.util.UUID

interface SpecialityProjection {
    fun getExamId(): UUID?
    fun getDayCreatedAt(): String?
    fun getMonthCreatedAt(): String?
    fun getYearCreatedAt(): String?
    fun getSiteName(): String?
    fun getFeeNumber(): String?
    fun getPatientFullName(): String?
    fun getPatientDateOfBirth(): LocalDate?
    fun getGenderCategoryName(): String?
    fun getPatientPhoneNumber(): String?
    fun getPatientFullAddress(): String?
    fun getServiceName(): String?
    fun getSpecialityServiceName(): String?
    fun getServiceComboName(): String?
    fun getDepartmentName(): String?
    fun getDoctorEmployeeName(): String?
    fun getNurseEmployeeName(): String?
    fun getResourceVisitName(): String?
    fun getDefinitiveDiagnosis(): String?
    fun getIcdGroupName(): String?
    fun getNano(): String?
    fun getCareCount(): Int?
    fun getDetailCount(): Int?
    fun getNurseLevelName(): String?
    fun getDayAppointmentDate(): String?
    fun getMonthAppointmentDate(): String?
    fun getYearAppointmentDate(): String?
    fun getDayExamNursingDetailDate(): String?
    fun getMonthExamNursingDetailDate(): String?
    fun getYearExamNursingDetailDate(): String?
    fun getExamNursingDetailEmployeeName(): String?
    fun getCareCountNote(): String?
    fun getCareCountResult(): String?
    fun getCareCountDetailNote(): String?
}