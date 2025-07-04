package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

interface PharmaTemplateProjection {
    fun getId(): Long?
    fun getProtocolId(): Long?
    fun getType(): Long?
    fun getPharmaType(): Long?
    fun getCode(): String?
    fun getName(): String?
    fun getIsPrivate(): Boolean?
    fun getScope(): Long?
    fun getOwnerId(): Long?
    fun getOwnerName(): String?
    fun getSpecialityId(): Long?
    fun getSpecialityName(): String?
    fun getNote(): String?
    fun getCreatedBy(): String?
    fun getCreatedAt(): String?
}