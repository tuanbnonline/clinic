package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.util.*

interface RegisterStandaloneServiceProjection {
    val patientId: UUID?
    val pid: String?
    val registerId: UUID?
    val registerCode: String?
    val registerType: UUID?
    val fullName: String?
    val dateOfBirth: String?
    val genderId: UUID?
    val genderName: String?
    val phoneNumber: String?
    val address: String?
    val resourceVisitId: UUID?
    val resourceVisitName: String?
    val resourceUserId: UUID?
    val resourceUserName: String?
    val registerDate: String?
}