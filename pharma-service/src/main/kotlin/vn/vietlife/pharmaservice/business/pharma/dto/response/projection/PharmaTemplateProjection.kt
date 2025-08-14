package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface PharmaTemplateProjection {
    fun getId(): UUID?
    fun getProtocolId(): UUID?
    fun getType(): Long?
    fun getPharmaType(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getIsPrivate(): Boolean?
    fun getScope(): Long?
    fun getOwnerId(): UUID?
    fun getOwnerName(): String?
    fun getSpecialityId(): UUID?
    fun getSpecialityName(): String?
    fun getNote(): String?
    fun getCreatedBy(): String?
    fun getCreatedAt(): String?
}