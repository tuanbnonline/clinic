package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "his_patient")
data class PatientEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var site: Long? = null,
    var code: String? = null,
    var resource: Int? = null,
    var fullName: String? = null,
    var fullNameEn: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var gender: Long? = null,
    var phoneNumber: String? = null,
    var idDocType: Long? = null,
    var idNum: String? = null,
    var idIssueDate: LocalDate? = null,
    var idIssueBy: String? = null,
    var idExpiredDate: LocalDate? = null,
    var passportNumber: String? = null,
    var otherDocumentNumber: String? = null,
    var email: String? = null,
    var provinceId: Long? = null,
    var districtId: Long? = null,
    var wardId: Long? = null,
    var address: String? = null,
    //Tu day se phan tach thanh province - district - ward
    var addressId: Long? = null,
    var fullAddress: String? = null,
    var workPlace: String? = null,
    var workPlaceAddress: String? = null,
    var nationalId: Long? = null,
    var ethnicId: Long? = null,
    var careerId: Long? = null,
    var religionId: Long? = null,
    var bloodGroup: Long? = null,
    var rhId: Long? = null,
    var isDeath: Boolean = false,
    var isBlackList: Boolean = false,
    var dateOfFirst: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
    constructor(dto: RegisterRequest) : this(
        id = dto.primary.id,
        fullName = dto.primary.fullName,
        dateOfBirth = dto.primary.dateOfBirth,
        yearOfBirth = dto.primary.dateOfBirth?.year,
        gender = dto.primary.gender,
        phoneNumber = dto.primary.phoneNumber,
        idNum = dto.moreInfo?.idNum,
        idIssueDate = dto.moreInfo?.idIssueDate,
        idIssueBy = dto.moreInfo?.idIssueBy,
        idExpiredDate = dto.moreInfo?.idExpiredDate,
        passportNumber = dto.moreInfo?.passportNumber,
        otherDocumentNumber = dto.moreInfo?.otherDocumentNumber,
        email = dto.primary.email,
        address = dto.primary.address,
        addressId = dto.primary.addressId,
        workPlaceAddress = dto.moreInfo?.workPlaceAddress,
        nationalId = dto.primary.nationalId,
        ethnicId = dto.moreInfo?.ethnicId,
        careerId = dto.moreInfo?.careerId,
        religionId = dto.moreInfo?.religionId,
        idDocType = dto.moreInfo?.idDocType
    )
}