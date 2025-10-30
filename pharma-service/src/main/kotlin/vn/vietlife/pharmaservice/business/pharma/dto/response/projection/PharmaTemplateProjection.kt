package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.pharma.PharmaTemplateType
import java.util.*

interface PharmaTemplateProjection {
    fun getId(): UUID?
    fun getProtocolId(): UUID?
    fun getType(): PharmaTemplateType?
    fun getPharmaType(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getIsPrivate(): Boolean?
    fun getScope(): Scope?
    fun getOwnerId(): UUID?
    fun getOwnerName(): String?
    fun getSpecialityId(): UUID?
    fun getSpecialityName(): String?
    fun getNote(): String?
    fun getCreatedBy(): String?
    fun getCreatedAt(): String?
}