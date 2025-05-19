package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

interface IOutpatientVisit {
    val registerId: Long?
    val registerCode: String?
    val patientId: Long?
    val pid: String?
    val fullName: String?
    val genderId: Long?
    val genderName: String?
    val phoneNumber: String?
    val address: String?
    val dateOfBirth: LocalDate?
    val yearOfBirth: Int?
    val citizenId: String?
    val priority: Boolean?
    val priorityId: Long?
    val priorityName: String?
    val diagnosis: String?
    val treatmentPlanId: Long?
    val treatmentPlanName: String?
    val examinationStatus: Int?
    val serviceId: Long?
    val serviceName: String?
    val doctorId: Long?
    val doctorName: String?
    val createdAt: LocalDateTime?
    val registerType: Long?
}