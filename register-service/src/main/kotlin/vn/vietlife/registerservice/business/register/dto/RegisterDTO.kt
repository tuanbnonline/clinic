package vn.vietlife.registerservice.business.register.dto

import org.springframework.context.annotation.Primary
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.registerservice.business.register.entity.Register
import java.io.Serializable
import java.time.LocalDate

/**
 * DTO for {@link vn.vietlife.registerservice.business.register.entity.Register}
 */
data class RegisterDTO(
    //Register
    val registerDate: LocalDate? = null,
    val registerType: Register.Type = Register.Type.SERVICE,
    val requestType: Long? = null,
    val resourceVisit: Long? = null,
    val resourceUser: Long? = null,
    val isInsurance: Boolean? = null,
    val insId: Long? = null,

    //Hanh chinh
    val primary: Primary? = null,
//    val avatar: MultipartFile? = null,
//    val fullName: String? = null,
//    val dateOfBirth: LocalDate? = null,
//    val gender: Long? = null,
//    val phoneNumber: String? = null,
//    val address: String? = null,
//    val addressHC: String? = null,
//    val email: String? = null,
//    val nationalId: Long? = null,

    val moreInfo: MoreInfo? = null,


//    //Bo sung
//    val passportNumber: String? = null,
//    val idNum: String? = null,
//
//    val idIssueDate: LocalDate? = null,
//    val idIssueBy: String? = null,
//    val idExpiredDate: String? = null,
//
//    val ethnicId: Long? = null,
//    val religionId: Long? = null,
//    val careerId: Long? = null,
//    val workPlaceAddress: String? = null,

    //Relative prefix:rel
    val relFullName: String? = null,
    val relDateOfBirth: LocalDate? = null,
    val relGender: Long? = null,
    val relRelation: Long? = null,
    val relPhoneNumber: String? = null,
    val relWorkPlaceAddress: String? = null,
    val relFullAddress: String? = null,


    //Service
    val reason: String? = null,
    val registerNote: String? = null,
    val serviceId: Long? = null,
    val deptServiceId: Long? = null,
    val prioritize: Boolean? = null,
    val priorityType: Long? = null,
    val noFees: Boolean? = null,
) : Serializable {
    data class MoreInfo(
        val passportNumber: String? = null,
        val idNum: String? = null,

        val idIssueDate: LocalDate? = null,
        val idIssueBy: String? = null,
        val idExpiredDate: String? = null,

        val ethnicId: Long? = null,
        val religionId: Long? = null,
        val careerId: Long? = null,
        val workPlaceAddress: String? = null,
    )

    data class Primary(
        val avatar: MultipartFile? = null,
        val fullName: String? = null,
        val dateOfBirth: LocalDate? = null,
        val gender: Long? = null,
        val phoneNumber: String? = null,
        val address: String? = null,
        val addressHC: String? = null,
        val email: String? = null,
        val nationalId: Long? = null,
    )
}

