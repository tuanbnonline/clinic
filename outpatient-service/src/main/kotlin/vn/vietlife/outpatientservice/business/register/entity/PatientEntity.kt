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
    var monthOld: Int? = null,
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
        id = dto.administrativeInfo.id,
        fullName = dto.administrativeInfo.fullName,
        dateOfBirth = dto.administrativeInfo.dateOfBirth,
        yearOfBirth = dto.administrativeInfo.yearOfBirth,
        monthOld = dto.administrativeInfo.monthOld,
        gender = dto.administrativeInfo.gender,
        phoneNumber = dto.administrativeInfo.phoneNumber,
        idNum = dto.additionalInfo?.idNum,
        idIssueDate = dto.additionalInfo?.idIssueDate,
        idIssueBy = dto.additionalInfo?.idIssueBy,
        idExpiredDate = dto.additionalInfo?.idExpiredDate,
        passportNumber = dto.additionalInfo?.passportNumber,
        otherDocumentNumber = dto.additionalInfo?.otherDocumentNumber,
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