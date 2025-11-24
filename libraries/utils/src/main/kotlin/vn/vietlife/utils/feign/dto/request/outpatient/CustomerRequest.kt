package vn.vietlife.utils.feign.dto.request.outpatient

import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import vn.vietlife.utils.validator.commons.telecomCode.TelecomCodeConstraint
import java.time.LocalDate
import java.util.*

data class CustomerFeignRequest(
    //Hanh chinh
    @field:Valid
    @field:NotNull
    var administrativeInfo: AdministrativeInformationFeign = AdministrativeInformationFeign(),
    @field:Valid
    var additionalInfo: AdditionalInformation? = null,
    @field:Valid
    var relativeInfo: RelativeInformation? = null,
) {
    constructor(request: CustomerRequest) : this(
        administrativeInfo = request.administrativeInfo.toAdministrativeInformationFeign(),
        relativeInfo = request.relativeInfo,
        additionalInfo = request.additionalInfo,
    )
}


data class CustomerRequest(
    //Hanh chinh
    @field:Valid
    @field:NotNull
    var administrativeInfo: AdministrativeInformation,
    @field:Valid
    var additionalInfo: AdditionalInformation? = null,
    @field:Valid
    var relativeInfo: RelativeInformation? = null,
)

data class AdministrativeInformation(
    var id: UUID? = null,
    var avatar: MultipartFile? = null,
    var avatarAttachment: AttachmentFeignResponse? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var monthOld: Int? = null,
    var yearOfBirth: Int? = null,
    var gender: UUID? = null,
    @field:TelecomCodeConstraint
    var phoneNumber: String? = null,
    //Địa chỉ số nhà
    var address: String? = null,
    var addressId: UUID? = null,
    var fullAddress: String? = null,
    @field:Email
    var email: String? = null,
    var nationalId: UUID? = null,
) {
    fun toAdministrativeInformationFeign(): AdministrativeInformationFeign {
        return AdministrativeInformationFeign(
            id = this.id,
            avatarAttachment = this.avatarAttachment,
            fullName = this.fullName,
            dateOfBirth = this.dateOfBirth,
            monthOld = this.monthOld,
            yearOfBirth = this.yearOfBirth,
            gender = this.gender,
            phoneNumber = this.phoneNumber,
            address = this.address,
            addressId = this.addressId,
            fullAddress = this.fullAddress,
            email = this.email,
            nationalId = this.nationalId,
        )
    }
}

data class AdministrativeInformationFeign(
    var id: UUID? = null,
    var avatarAttachment: AttachmentFeignResponse? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var monthOld: Int? = null,
    var yearOfBirth: Int? = null,
    var gender: UUID? = null,
    @field:TelecomCodeConstraint
    var phoneNumber: String? = null,
    //Địa chỉ số nhà
    var address: String? = null,
    var addressId: UUID? = null,
    var fullAddress: String? = null,
    @field:Email
    var email: String? = null,
    var nationalId: UUID? = null,
)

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