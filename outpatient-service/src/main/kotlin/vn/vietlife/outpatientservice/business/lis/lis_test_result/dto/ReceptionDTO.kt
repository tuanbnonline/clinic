package vn.vietlife.outpatientservice.business.lis.lis_test_result.dto

import java.time.LocalDateTime
import java.util.*


interface PrescribedServiceReceptionResponse {
    val sid: String?
    val serviceId: UUID?
    val serviceCode: String?
    val serviceName: String?
    val registerOrderNumber: String?
}

class SpecimenReceptionRequest(
    val collectedBy: UUID
)

interface SpecimenReceptionResponse {
    var sid: String?
    var pid: String?
    var registerCode: String?
    var patientName: String?
    var gender: String?
    var yearOfBirth: Int?
    var phoneNumber: String?
    var fullAddress: String?
    var diagnosis: String?

    var deptBy: String?
    var deptName: String?

    var orderBy: UUID?
    var orderName: String?
    var orderAt: LocalDateTime?

    var collectedBy: UUID?
    var collectedName: String?
    var collectedAt: LocalDateTime?
}
