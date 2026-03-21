package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class ExportRegisterDTO(

    var index: Int? = 0,
    var id: UUID? = null,

    var patientCode: String? = null,
    var registerCode: String? = null,
    var fullName: String? = null,

    var dateOfBirth: LocalDate? = null,
    var gender: String? = null,
    var phoneNumber: String? = null,

    var createdAt: LocalDateTime? = null,
    var registerDate: LocalDateTime? = null,

    var dateOfBirthString: String? = null,
    var createdAtString: String? = null,
    var registerDateString: String? = null,

    var address: String? = null,
    var fullAddress: String? = null,

    var requestType: UUID? = null,
    var requestTypeName: String? = null,

    var doctorId: UUID? = null,
    var doctorName: String? = null,

    var deptId: UUID? = null,
    var deptName: String? = null,

    var registerEmpId: UUID? = null,
    var registerEmpName: String? = null,

    var note: String? = null,

    var patientId: UUID? = null,

    var visitTypeName: String? = null
)
