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
    var administrativeInfo: AdministrativeInformation,
    @field:Valid
    var additionalInfo: AdditionalInformation? = null,
    @field:Valid
    var relativeInfo: RelativeInformation? = null,
    @field:Valid
    var registerInfo: RegisterInformation? = null,
    @field:Valid
    var registerServiceInfo: RegisterServiceInformation? = null,
    @field:Valid
    var registerPoliciesInfo: RegisterPoliciesInformation? = null,

    var appointmentId: Long? = null,

    ) : Serializable {
}

data class AdministrativeInformation(
    var id: Long? = null,
    var avatar: MultipartFile? = null,
    var avatarPath: String? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var monthOld: Int? = null,
    var yearOfBirth: Int? = null,
    var gender: Long? = null,
    @field:TelecomCodeConstraint
    var phoneNumber: String? = null,
    //Địa chỉ số nhà
    var address: String? = null,
    var addressId: Long? = null,
    var fullAddress: String? = null,
    @field:Email
    var email: String? = null,
    var nationalId: Long? = null,
)

data class AdditionalInformation(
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
)

data class RelativeInformation(
    var id: Long? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var gender: Long? = null,
    var relation: Long? = null,
    var phoneNumber: String? = null,
    var workPlaceAddress: String? = null,
    var fullAddress: String? = null,
)

data class RegisterInformation(
    var registerDate: LocalDateTime? = null,
    var registerType: Long? = null,
    var requestType: Long? = null,
    var resourceVisit: Long? = null,
    var resourceUser: Long? = null,
    var isInsurance: Boolean? = null,
    var insId: Long? = null,
    var customerType: Long? = null,
    var noFees: Boolean? = null,
    var reason: String? = null,
    var registerNote: String? = null,
    var prioritize: Boolean? = null,
    var priorityType: Long? = null,
    val groupPatient: Long? = null,
    val isExam: Boolean? = null,
)

data class RegisterServiceInformation(
    var serviceId: Long? = null,
    var deptService: Long? = null,
    var priceTypeId: Long? = null,
    var price: BigDecimal? = null,
    var unit: Long? = null,
    var isCombo: Boolean? = null,
)

data class RegisterPoliciesInformation(
    var promotions: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var vouchers: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var memberCards: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var combos: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var pricePolicies: MutableList<RegisterPolicyRequest> = mutableListOf(),
)
