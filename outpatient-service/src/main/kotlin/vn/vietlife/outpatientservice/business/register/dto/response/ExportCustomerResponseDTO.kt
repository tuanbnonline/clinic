package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.util.UUID

data class ExportCustomerResponseDTO(

    var index: Int? = 0,
    var site: String? = null,

    var id: UUID? = null,

    var avatarPath: String? = null,
    var fullName: String? = null,
    var code: String? = null,
    var dateOfBirth: LocalDate? = null,
    var dateOfBirthString: String? = null,
    var gender: String? = null,
    var genderId: UUID? = null,
    var genderName: String? = null,
    var phoneNumber: String? = null,
    var address: String? = null,
    var fullAddress: String? = null,
    var addressId: UUID? = null,
    var email: String? = null,
    var nationalId: UUID? = null,
    var nationalName: String? = null,
    var createdAt: LocalDate? = null,
    var createdAtString: String? = null,

    // Bổ sung
    var passportNumber: String? = null,
    var idNum: String? = null,
    var idDocType: UUID? = null,
    var idDocTypeCode: String? = null,
    var idDocTypeName: String? = null,

    var idIssueDate: LocalDate? = null,
    var idIssueBy: String? = null,
    var idExpiredDate: LocalDate? = null,

    var ethnicId: UUID? = null,
    var ethnicName: String? = null,
    var religionId: UUID? = null,
    var religionName: String? = null,
    var careerId: UUID? = null,
    var careerName: String? = null,
    var workPlaceAddress: String? = null,
    var workPlace: String? = null,
    var registerDate: LocalDate? = null,
    var registerDateString: String? = null,
    var membershipCardName: String? = null,
    var cityName: String? = null,
    var wardName: String? = null
)
