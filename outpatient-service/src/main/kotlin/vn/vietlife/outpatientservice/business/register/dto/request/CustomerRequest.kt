package vn.vietlife.outpatientservice.business.register.dto.request

import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate

data class CustomerRequest(
    var site: Long? = null,

    var avatar: MultipartFile? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var gender: Long? = null,
    var phoneNumber: String? = null,
    var address: String? = null,
    var addressId: Long? = null,
    var email: String? = null,
    var nationalId: Long? = null,


    //Bo sung
    var passportNumber: String? = null,
    var idNum: String? = null,

    var idIssueDate: LocalDate? = null,
    var idIssueBy: String? = null,
    var idExpiredDate: String? = null,

    var ethnicId: Long? = null,
    var religionId: Long? = null,
    var careerId: Long? = null,
    var workPlaceAddress: String? = null,


    //Nguoi than
    var relFullName: String? = null,
    var relDateOfBirth: LocalDate? = null,
    var relGender: Long? = null,
    var relRelation: Long? = null,
    var relPhoneNumber: String? = null,
    var relWorkPlaceAddress: String? = null,
    var relWorkPlace: String? = null,
    var relFullAddress: String? = null,

    var registerPolicy: List<*> = emptyList<String>(),

)
