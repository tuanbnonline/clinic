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
@Table(name = "his_patient")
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