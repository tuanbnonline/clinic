package vn.vietlife.outpatientservice.business.cls.lis_test_result

import java.time.LocalDateTime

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

    var orderBy: Long?
    var orderName: String?
    var orderAt: LocalDateTime?

    var collectedBy: Long?
    var collectedName: String?
    var collectedAt: LocalDateTime?
}
