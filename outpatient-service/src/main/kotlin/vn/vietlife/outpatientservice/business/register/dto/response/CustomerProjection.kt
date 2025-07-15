package vn.vietlife.outpatientservice.business.register.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDate

@JsonInclude(JsonInclude.Include.NON_NULL)
interface CustomerProjection {
    fun getSite(): String?


    fun getId(): Long?

    fun getAvatarPath(): String?
    fun getFullName(): String?
    fun getCode(): String?
    fun getDateOfBirth(): LocalDate?
    fun getGender(): String?
    fun getGenderName(): String?
    fun getPhoneNumber(): String?
    fun getAddress(): String?
    fun getFullAddress(): String?
    fun getAddressId(): Long?
    fun getEmail(): String?
    fun getNationalId(): Long?
    fun getNationalName(): String?
    fun getCreatedAt(): LocalDate?


    //Bo sung
    fun getPassportNumber(): String?
    fun getIdNum(): String?
    fun getIdDocType(): Long?
    fun getIdDocTypeCode(): String?
    fun getIdDocTypeName(): String?

    fun getIdIssueDate(): LocalDate?
    fun getIdIssueBy(): String?
    fun getIdExpiredDate(): LocalDate?

    fun getEthnicId(): Long?
    fun getEthnicName(): String?
    fun getReligionId(): Long?
    fun getReligionName(): String?
    fun getCareerId(): Long?
    fun getCareerName(): String?
    fun getWorkPlaceAddress(): String?
    fun getWorkPlace(): String?


}