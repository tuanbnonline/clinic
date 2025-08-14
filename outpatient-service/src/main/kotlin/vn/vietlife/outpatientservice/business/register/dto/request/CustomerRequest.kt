package vn.vietlife.outpatientservice.business.register.dto.request

import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate
import java.util.*

data class CustomerRequest(
    var site: UUID? = null,

    var avatar: MultipartFile? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var gender: UUID? = null,
    var phoneNumber: String? = null,
    var address: String? = null,
    var addressId: UUID? = null,
    var email: String? = null,
    var nationalId: UUID? = null,


    //Bo sung
    var passportNumber: String? = null,
    var idNum: String? = null,

    var idIssueDate: LocalDate? = null,
    var idIssueBy: String? = null,
    var idExpiredDate: String? = null,

    var ethnicId: UUID? = null,
    var religionId: UUID? = null,
    var careerId: UUID? = null,
    var workPlaceAddress: String? = null,


    //Nguoi than
    var relFullName: String? = null,
    var relDateOfBirth: LocalDate? = null,
    var relGender: UUID? = null,
    var relRelation: UUID? = null,
    var relPhoneNumber: String? = null,
    var relWorkPlaceAddress: String? = null,
    var relWorkPlace: String? = null,
    var relFullAddress: String? = null,

    var registerPolicy: List<*> = emptyList<String>(),

    )
