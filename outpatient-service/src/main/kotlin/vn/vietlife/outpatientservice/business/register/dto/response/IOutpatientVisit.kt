package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface IOutpatientVisit {
    val registerId: UUID?
    val registerCode: String?
    val examNumber: String?
    val patientId: UUID?
    val pid: String?
    val fullName: String?
    val genderId: UUID?
    val genderName: String?
    val phoneNumber: String?
    val address: String?
    val dateOfBirth: LocalDate?
    val age: Int?
    val citizenId: String?
    val priority: Boolean?
    val priorityId: UUID?
    val priorityName: String?
    val diagnosis: String?
    val treatmentPlan: String?
    val examinationStatus: String?
    val serviceId: UUID?
    val serviceName: String?
    val doctorId: UUID?
    val doctorName: String?
    val createdAt: LocalDateTime?
    val registerType: UUID?
    val registerTypeName: String?
    val priceType: UUID?
    val examId: UUID?
    fun getIsAppointment(): Boolean?
    val resourceVisitId: UUID?
    val resourceVisitName: String?
    val resourceUserId: UUID?
    val resourceUserName: String?
    val feeStatus: String?
    val serviceStatus: String?
    val registerStatus: String?
    val emergency: Boolean?
}