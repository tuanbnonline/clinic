package vn.vietlife.outpatientservice.business.register.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDate
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface CustomerProjection {
    fun getSite(): String?


    fun getId(): UUID?

    fun getAvatarPath(): String?
    fun getFullName(): String?
    fun getCode(): String?
    fun getDateOfBirth(): LocalDate?
    fun getGender(): String?
    fun getGenderId(): UUID?
    fun getGenderName(): String?
    fun getPhoneNumber(): String?
    fun getAddress(): String?
    fun getFullAddress(): String?
    fun getAddressId(): UUID?
    fun getEmail(): String?
    fun getNationalId(): UUID?
    fun getNationalName(): String?
    fun getCreatedAt(): LocalDate?


    //Bo sung
    fun getPassportNumber(): String?
    fun getIdNum(): String?
    fun getIdDocType(): UUID?
    fun getIdDocTypeCode(): String?
    fun getIdDocTypeName(): String?

    fun getIdIssueDate(): LocalDate?
    fun getIdIssueBy(): String?
    fun getIdExpiredDate(): LocalDate?

    fun getEthnicId(): UUID?
    fun getEthnicName(): String?
    fun getReligionId(): UUID?
    fun getReligionName(): String?
    fun getCareerId(): UUID?
    fun getCareerName(): String?
    fun getWorkPlaceAddress(): String?
    fun getWorkPlace(): String?
    fun getRegisterDate(): LocalDate?
    fun getMembershipCardName(): String?
    fun getCityName(): String?
    fun getWardName(): String?


}