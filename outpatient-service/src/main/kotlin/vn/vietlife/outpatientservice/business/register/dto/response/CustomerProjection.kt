package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate

interface CustomerProjection {
    fun getSite(): String?


    fun getId(): Long?

    fun getAvatarPath(): String?
    fun getFullName(): String?
    fun getCode(): String?
    fun getDateOfBirth(): LocalDate?
    fun getGender(): String?
    fun getPhoneNumber(): String?
    fun getAddress(): String?
    fun getFullAddress(): String?
    fun getAddressId(): Long?
    fun getEmail(): String?
    fun getNationalId(): Long?
    fun getCreatedAt(): LocalDate?


    //Bo sung
    fun getPassportNumber(): String?
    fun getIdNum(): String?

    fun getIdIssueDate(): LocalDate?
    fun getIdIssueBy(): String?
    fun getIdExpiredDate(): LocalDate?

    fun getEthnicId(): Long?
    fun getReligionId(): Long?
    fun getCareerId(): Long?
    fun getWorkPlaceAddress(): String?


//    //Nguoi than
//    fun getRelFullName(): String?
//    fun getRelDateOfBirth(): LocalDate?
//    fun getRelGender(): Long?
//    fun getRelRelation(): Long?
//    fun getRelPhoneNumber(): String?
//    fun getRelWorkPlaceAddress(): String?
//    fun getRelWorkPlace(): String?
//    fun getRelFullAddress(): String?

}