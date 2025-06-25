package vn.vietlife.outpatientservice.business.register.dto.response.projection

interface RegisterStandaloneServiceProjection {
    fun getPid(): String?
    fun getRegisterCode(): String?
    fun getFullName(): String?
    fun getDateOfBirth(): String?
    fun getGenderId(): Long?
    fun getGenderName(): String?
    fun getPhoneNumber(): String?
    fun getAddress(): String?
    fun getResourceVisitId(): Long?
    fun getResourceVisitName(): String?
    fun getResourceUserId(): Long?
    fun getResourceUserName(): String?
    fun getRegisterDate(): String?
}