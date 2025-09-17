package vn.vietlife.utils.feign.dto.response

import vn.vietlife.core.constant.outpatient.PatientResource
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class PatientFeignResponse(
    var id: UUID? = null,
    var site: UUID? = null,
    var code: String? = null,
    var resource: PatientResource? = null,
    var fullName: String? = null,
    var fullNameEn: String? = null,
    var dateOfBirth: LocalDate? = null,
    var yearOfBirth: Int? = null,
    var gender: UUID? = null,
    var phoneNumber: String? = null,
    var idNum: String? = null,
    var idIssueDate: LocalDate? = null,
    var idIssueBy: String? = null,
    var idExpiredDate: LocalDate? = null,
    var passportNumber: String? = null,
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
}