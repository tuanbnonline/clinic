package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "patient")
data class PatientEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var site: UUID? = null,
    var code: String? = null,
    var resource: Int? = null,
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
    var otherDocumentNumber: String? = null,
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