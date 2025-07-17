package vn.vietlife.outpatientservice.business.register.dto.request

import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.validator.commons.telecomCode.TelecomCodeConstraint
import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.registerservice.business.register.entity.Register}
 */
data class RegisterRequest(
    //Hanh chinh
    @field:Valid
    @field:NotNull
    var primary: Primary,
    @field:Valid
    var moreInfo: MoreInfo? = null,

    var promotions: List<RegisterPolicyRequest> = emptyList(),
    var vouchers: List<RegisterPolicyRequest> = emptyList(),
    var memberCards: List<RegisterPolicyRequest> = emptyList(),
    var combos: List<RegisterPolicyRequest> = emptyList(),
    var pricePolicies: List<RegisterPolicyRequest> = emptyList(),

    var appointmentId: Long? = null,

    ) : Serializable {
    data class MoreInfo(
        //Bo sung
        var idDocType: Long? = null,
        var passportNumber: String? = null,
        var idNum: String? = null,

        var idIssueDate: LocalDate? = null,
        var idIssueBy: String? = null,
        var idExpiredDate: LocalDate? = null,

        var ethnicId: Long? = null,
        var religionId: Long? = null,
        var careerId: Long? = null,
        var workPlaceAddress: String? = null,
        val otherDocumentNumber: String? = null,


        //Register
        var registerDate: LocalDateTime? = null,
        var registerType: Long? = null,
        var requestType: Long? = null,
        var resourceVisit: Long? = null,
        var resourceUser: Long? = null,
        var isInsurance: Boolean? = null,
        var insId: Long? = null,
        var customerType: Long? = null,


        //Relative prefix:rel
        var relId: Long? = null,
        var relFullName: String? = null,
        var relDateOfBirth: LocalDate? = null,
        var relGender: Long? = null,
        var relRelation: Long? = null,
        var relPhoneNumber: String? = null,
        var relWorkPlaceAddress: String? = null,
        var relFullAddress: String? = null,

        //Service
        var reason: String? = null,
        var registerNote: String? = null,
        var serviceId: Long? = null,
        var deptServiceId: Long? = null,
        var prioritize: Boolean? = null,
        var priorityType: Long? = null,
        var noFees: Boolean? = null,
        var priceTypeId: Long? = null,
        var price: BigDecimal? = null,
        var unit: Long? = null,
    ) {
    }

    data class Primary(
        var id: Long? = null,

        var avatar: MultipartFile? = null,
        var avatarPath: String? = null,
        var fullName: String? = null,
        var dateOfBirth: LocalDate? = null,
        var gender: Long? = null,
        @field:TelecomCodeConstraint
        var phoneNumber: String? = null,
        var address: String? = null,
        var addressId: Long? = null,
        @field:Email
        var email: String? = null,
        var nationalId: Long? = null,
    )
}

