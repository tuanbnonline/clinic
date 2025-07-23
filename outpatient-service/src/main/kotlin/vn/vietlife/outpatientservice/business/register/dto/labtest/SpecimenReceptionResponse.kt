package vn.vietlife.outpatientservice.business.register.dto.labtest

import java.time.LocalDateTime

interface SpecimenReceptionResponse {
    var sid: String?
    var pid: String?
    var registerCode: String?
    var patientName: String?
    var gender: String?
    var yearOfBirth: Int?
    var phoneNumber: String?
    var address: String?
    var diagnosis: String?
    var deptName: String?
    var orderName: String?
    var orderAt: LocalDateTime?
    var collectedName: String?
    var collectedAt: LocalDateTime?
}
