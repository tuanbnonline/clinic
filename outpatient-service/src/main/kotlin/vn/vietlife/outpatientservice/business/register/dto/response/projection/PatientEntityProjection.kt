package vn.vietlife.outpatientservice.business.register.dto.response.projection

import vn.vietlife.core.constant.outpatient.PatientResource
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface PatientEntityProjection {
    fun getId(): UUID?
    fun getSite(): UUID?
    fun getCode(): String?
    fun getResource(): PatientResource?
    fun getFullName(): String?
    fun getFullNameEn(): String?
    fun getDateOfBirth(): LocalDate?
    fun getYearOfBirth(): Int?
    fun getGender(): UUID?
    fun getGenderName(): String?
    fun getPhoneNumber(): String?
    fun getIdDocType(): UUID?
    fun getIdNum(): String?
    fun getIdIssueDate(): LocalDate?
    fun getIdIssueBy(): String?
    fun getIdExpiredDate(): LocalDate?
    fun getPassportNumber(): String?
    fun getOtherDocumentNumber(): String?
    fun getEmail(): String?
    fun getProvinceId(): UUID?
    fun getDistrictId(): UUID?
    fun getWardId(): UUID?
    fun getAddress(): String?

    //Tu day se phan tach thanh province - district - ward
    fun getAddressId(): UUID?
    fun getFullAddress(): String?
    fun getWorkPlace(): String?
    fun getWorkPlaceAddress(): String?
    fun getNationalId(): UUID?
    fun getEthnicId(): UUID?
    fun getCareerId(): UUID?
    fun getReligionId(): UUID?
    fun getBloodGroup(): UUID?
    fun getRhId(): UUID?
    fun getIsDeath(): Boolean
    fun getIsBlackList(): Boolean
    fun getDateOfFirst(): LocalDateTime?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
}