package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PatientResourceEnumType
import vn.vietlife.core.constant.outpatient.PatientResource
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "patient")
@EntityListeners(HasSiteIdEntityListener::class)
data class PatientEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var site: UUID? = null,
    var code: String? = null,
    @Type(PatientResourceEnumType::class)
    @Column(columnDefinition = "hms.patient_resource")
    var resource: PatientResource? = null,
    var fullName: String? = null,
    var fullNameEn: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var gender: UUID? = null,
    var monthOld: Int? = null,
    var phoneNumber: String? = null,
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


    var email: String? = null,
    var provinceId: UUID? = null,
    var districtId: UUID? = null,
    var wardId: UUID? = null,
    var address: String? = null,
    //Tu day se phan tach thanh province - district - ward
    var addressId: UUID? = null,
    var fullAddress: String? = null,
    var workPlace: String? = null,
    var workPlaceAddress: String? = null,
    var nationalId: UUID? = null,
    var ethnicId: UUID? = null,
    var careerId: UUID? = null,
    var religionId: UUID? = null,
    var bloodGroup: UUID? = null,
    var rhId: UUID? = null,
    var isDeath: Boolean = false,
    var isBlackList: Boolean = false,
    var dateOfFirst: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    override var siteId: UUID? = null,
) : BaseEntity(), HasSiteIdEntity {
    constructor(dto: RegisterRequest) : this(
        id = dto.administrativeInfo.id,
        fullName = dto.administrativeInfo.fullName,
        dateOfBirth = dto.administrativeInfo.dateOfBirth,
        yearOfBirth = dto.administrativeInfo.yearOfBirth ?: dto.administrativeInfo.dateOfBirth?.year,
        monthOld = dto.administrativeInfo.monthOld,
        gender = dto.administrativeInfo.gender,
        phoneNumber = dto.administrativeInfo.phoneNumber,

        idNum = dto.additionalInfo?.idNum,
        idIssueDate = dto.additionalInfo?.idIssueDate,
        idIssueBy = dto.additionalInfo?.idIssueBy,
        idExpiredDate = dto.additionalInfo?.idExpiredDate,

        passportNumber = dto.additionalInfo?.passportNumber,
        passportIssueDate = dto.additionalInfo?.passportIssueDate,
        passportIssueBy = dto.additionalInfo?.passportIssueBy,
        passportExpiredDate = dto.additionalInfo?.passportExpiredDate,

        otherDocumentNumber = dto.additionalInfo?.otherDocumentNumber,
        otherDocumentIssueDate = dto.additionalInfo?.otherDocumentIssueDate,
        otherDocumentIssueBy = dto.additionalInfo?.otherDocumentIssueBy,
        otherDocumentExpiredDate = dto.additionalInfo?.otherDocumentExpiredDate,


        email = dto.administrativeInfo.email,
        address = dto.administrativeInfo.address,
        addressId = dto.administrativeInfo.addressId,
        workPlaceAddress = dto.additionalInfo?.workPlaceAddress,
        nationalId = dto.administrativeInfo.nationalId,
        ethnicId = dto.additionalInfo?.ethnicId,
        careerId = dto.additionalInfo?.careerId,
        religionId = dto.additionalInfo?.religionId,
        idDocType = dto.additionalInfo?.idDocType
    )
}