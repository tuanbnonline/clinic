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
import java.util.*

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

    var appointmentId: UUID? = null,

    ) : Serializable {
    data class MoreInfo(
        //Bo sung
        var idDocType: UUID? = null,
        var passportNumber: String? = null,
        var idNum: String? = null,

        var idIssueDate: LocalDate? = null,
        var idIssueBy: String? = null,
        var idExpiredDate: LocalDate? = null,

        var ethnicId: UUID? = null,
        var religionId: UUID? = null,
        var careerId: UUID? = null,
        var workPlaceAddress: String? = null,
        val otherDocumentNumber: String? = null,


        //Register
        var registerDate: LocalDateTime? = null,
        var registerType: UUID? = null,
        var requestType: UUID? = null,
        var resourceVisit: UUID? = null,
        var resourceUser: UUID? = null,
        var isInsurance: Boolean? = null,
        var insId: UUID? = null,
        var customerType: UUID? = null,


        //Relative prefix:rel
        var relId: UUID? = null,
        var relFullName: String? = null,
        var relDateOfBirth: LocalDate? = null,
        var relGender: UUID? = null,
        var relRelation: UUID? = null,
        var relPhoneNumber: String? = null,
        var relWorkPlaceAddress: String? = null,
        var relFullAddress: String? = null,

        //Service
        var reason: String? = null,
        var registerNote: String? = null,
        var serviceId: UUID? = null,
        var deptServiceId: UUID? = null,
        var prioritize: Boolean? = null,
        var priorityType: UUID? = null,
        var noFees: Boolean? = null,
        var priceTypeId: UUID? = null,
        var price: BigDecimal? = null,
        var unit: UUID? = null,
    ) {
    }

    data class Primary(
        var id: UUID? = null,

        var avatar: MultipartFile? = null,
        var avatarPath: String? = null,
        var fullName: String? = null,
        var dateOfBirth: LocalDate? = null,
        var gender: UUID? = null,
        @field:TelecomCodeConstraint
        var phoneNumber: String? = null,
        var address: String? = null,
        var addressId: UUID? = null,
        @field:Email
        var email: String? = null,
        var nationalId: UUID? = null,
    )
}

