package vn.vietlife.outpatientservice.business.register.dto.request

import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.RegisterStatus
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterEntityProjection
import vn.vietlife.outpatientservice.business.register.entity.PatientInsuranceEntity
import vn.vietlife.outpatientservice.business.register.validator.registerbaby.RegisterBabyConstraint
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import vn.vietlife.utils.validator.commons.telecomCode.TelecomCodeConstraint
import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * DTO for {@link vn.vietlife.registerservice.business.register.entity.Register}
 */
@RegisterBabyConstraint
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
    var registerServiceInfo: List<RegisterServiceInformation>? = null,
    @field:Valid
    var registerPoliciesInfo: RegisterPoliciesInformation? = null,

    var appointmentId: UUID? = null,
    var deptId: UUID? = null,
) : Serializable

data class AdministrativeInformation(
    var id: UUID? = null,
    var code: String? = null,
    var avatar: MultipartFile? = null,
    var avatarAttachment: AttachmentFeignResponse? = null,
    @field:NotBlank(message = "Họ tên không được để trống")
    var fullName: String? = null,
    @field:NotNull(message = "Ngày sinh không được để trống")
    var dateOfBirth: LocalDate? = null,
    var monthOld: Int? = null,
    var yearOfBirth: Int? = null,
    @field:NotNull
    var gender: UUID? = null,
    @field:TelecomCodeConstraint
    @field:NotNull
    var phoneNumber: String? = null,
    //Địa chỉ số nhà
    var address: String? = null,
    @field:NotNull
    var addressId: UUID? = null,
    @field:NotNull
    var fullAddress: String? = null,
    @field:Email
    var email: String? = null,
    var nationalId: UUID? = null,

    ) {
    fun fromRegister(register: RegisterEntityProjection): AdministrativeInformation {
        return this.apply {
            address = register.getAddressDetail()
            addressId = register.getAddressId()
            fullAddress = register.getFullAddress()
            monthOld = register.getMonthOld()?.toInt()
        }
    }
}

data class AdditionalInformation(
    var idDocType: UUID? = null,

    var idNum: String? = null,
    var idIssueDate: LocalDate? = null,
    var idIssueBy: String? = null,
    var idExpiredDate: LocalDate? = null,

    var passportNumber: String? = null,
    var passportIssueDate: LocalDate? = null,
    var passportIssueBy: String? = null,
    var passportExpiredDate: LocalDate? = null,

    var otherDocumentNumber: String? = null,
    var otherDocumentIssueDate: LocalDate? = null,
    var otherDocumentIssueBy: String? = null,
    var otherDocumentExpiredDate: LocalDate? = null,

    var ethnicId: UUID? = null,
    var religionId: UUID? = null,
    var careerId: UUID? = null,
    var workPlaceAddress: String? = null,
)

data class RelativeInformation(
    var id: UUID? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var gender: UUID? = null,
    var relation: UUID? = null,
    @field:TelecomCodeConstraint
    var phoneNumber: String? = null,
    var workPlaceAddress: String? = null,
    var fullAddress: String? = null,
)

data class RegisterInformation(
    var code: String? = null,
    var age: Int? = null,
    var registerDate: LocalDateTime? = null,
    var registerType: UUID? = null,
    var requestType: UUID? = null,
    var resourceVisit: UUID? = null,
    var resourceUser: UUID? = null,
    var isInsurance: Boolean? = null,
    var insId: UUID? = null,
    var customerType: UUID? = null,
    var noFees: Boolean? = null,
    var reason: UUID? = null,
    var reasonName: String? = null,
    var registerNote: String? = null,
    var prioritize: Boolean? = null,
    var priorityType: UUID? = null,
    val groupPatient: UUID? = null,
    val isExam: Boolean? = null,
    var personalDocType: UUID? = null,
    var personalDocNumber: String? = null,
    var personalDocDateStart: LocalDate? = null,
    var personalDocDateEnd: LocalDate? = null,
    var personalDocIssuedBy: String? = null,
    var relativeId: UUID? = null,
    var docTypeCode: String? = null,
    var diagnosis: String? = null,
    var resourceCooperate: UUID? = null,
    var insuranceInfo: PatientInsuranceInformation? = PatientInsuranceInformation(),
    var visitType: UUID? = null,
    var status: RegisterStatus? = null,
    var internalSiteId: UUID? = null,
    var internalDoctorId: UUID? = null,

    var emergency: Boolean = false,
)


data class RegisterServiceInformation(
    var id: UUID? = null,
    @field:NotNull
    var serviceId: UUID? = null,
    var serviceName: String? = null,
    @field:NotNull
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
    var serviceGroupName: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeCode: String? = null,
    var serviceTypeName: String? = null,
    var deptService: UUID? = null,
    var deptServiceName: String? = null,
    var deptType: UUID? = null,
    var deptTypeName: String? = null,
    var priceTypeId: UUID? = null,
    var priceTypeName: String? = null,
    @field:NotNull
    @field:Min(0)
    var price: BigDecimal? = null,
    var quantity: Double? = null,
    //Id gia trong bang gia
    var priceId: UUID? = null,
    var unit: UUID? = null,
    var isCombo: Boolean? = null,
    var comboId: UUID? = null,
    var comboPrice: Double? = null,
    var isPrimaryExamination: Boolean? = null,
    var userService: UUID? = null,
    var userServiceName: String? = null,
    var userOrder: UUID? = null,
    var deptOrder: UUID? = null,
    var additionalFee: BigDecimal? = null,
    var isFilm: Boolean? = false,
    var examId: UUID? = null,
    var registerOrderId: UUID? = null,
    var isDeleted: Boolean? = false,
    var allowCancel: Boolean? = false,
    var requestCancel: Boolean? = false,
)

data class RegisterPoliciesInformation(
    var promotions: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var vouchers: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var memberCards: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var combos: MutableList<RegisterPolicyRequest> = mutableListOf(),
    var pricePolicies: MutableList<RegisterPolicyRequest> = mutableListOf(),
)

data class PatientInsuranceInformation(
    var id: UUID? = null,
    var brand: UUID? = null,
    var number: String? = null,
    var expiredDate: LocalDate? = null,
    var coverageLimit: Double? = null,
) {
    fun toPatientInsurance(): PatientInsuranceEntity {
        return PatientInsuranceEntity(
            id = this.id,
            brand = this.brand,
            number = this.number,
            expiredDate = this.expiredDate,
            coverageLimit = this.coverageLimit,
        )
    }
}
