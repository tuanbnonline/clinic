package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.PatientRelativesEntity
import java.time.LocalDate
import java.util.*

data class CustomerResponse(
    var site: UUID? = null,

    var avatarPath: String? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var gender: UUID? = null,
    var phoneNumber: String? = null,
    var address: String? = null,
    var addressId: UUID? = null,
    var email: String? = null,
    var nationalId: UUID? = null,


    //Bo sung
    var passportNumber: String? = null,
    var idNum: String? = null,

    var idIssueDate: LocalDate? = null,
    var idIssueBy: String? = null,
    var idExpiredDate: LocalDate? = null,

    var ethnicId: UUID? = null,
    var religionId: UUID? = null,
    var careerId: UUID? = null,
    var workPlaceAddress: String? = null,


    //Nguoi than
    var relFullName: String? = null,
    var relDateOfBirth: LocalDate? = null,
    var relGender: UUID? = null,
    var relRelation: UUID? = null,
    var relPhoneNumber: String? = null,
    var relWorkPlaceAddress: String? = null,
    var relWorkPlace: String? = null,
    var relFullAddress: String? = null,
) {
    constructor(p: PatientEntity, pr: PatientRelativesEntity?) : this(
        site = p.site,
        fullName = p.fullName,
        dateOfBirth = p.dateOfBirth,
        gender = p.gender,
        phoneNumber = p.phoneNumber,
        address = p.address,
        addressId = p.addressId,
        email = p.email,
        nationalId = p.nationalId,

        passportNumber = p.passportNumber,
        idNum = p.idNum,
        idIssueDate = p.idIssueDate,
        idIssueBy = p.idIssueBy,
        idExpiredDate = p.idExpiredDate,
        ethnicId = p.ethnicId,
        religionId = p.religionId,
        careerId = p.careerId,
        workPlaceAddress = p.workPlaceAddress,
        relFullName = pr?.fullName,
        relDateOfBirth = pr?.dateOfBirth,
        relGender = pr?.gender,
        relRelation = pr?.relation,
        relPhoneNumber = pr?.phoneNumber,
        relWorkPlaceAddress = pr?.workPlaceAddress,
        relWorkPlace = pr?.workPlace,
        relFullAddress = pr?.fullAddress,
    )
}