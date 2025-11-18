package vn.vietlife.pharmaservice.business.pharmaStandard.dto.response

import vn.vietlife.core.constant.Scope
import java.time.LocalDateTime
import java.util.*

interface ServicePharmaStandardDetailProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getScope(): Scope?
    fun getServiceId(): UUID?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getIsActive(): Boolean?

}