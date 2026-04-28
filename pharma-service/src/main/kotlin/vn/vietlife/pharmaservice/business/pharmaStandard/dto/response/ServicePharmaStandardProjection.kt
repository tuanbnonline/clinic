package vn.vietlife.pharmaservice.business.pharmaStandard.dto.response

import vn.vietlife.core.constant.Scope
import java.time.LocalDateTime
import java.util.*

interface ServicePharmaStandardProjection {
    fun getCode(): String?
    fun getName(): String?
    fun getScope(): Scope?
    fun getServiceId(): UUID?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getIsActive(): Boolean?

    fun getId(): UUID?
    fun getServicePharmaStandardId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getQuantity(): Double?
    fun getNote(): String?

}