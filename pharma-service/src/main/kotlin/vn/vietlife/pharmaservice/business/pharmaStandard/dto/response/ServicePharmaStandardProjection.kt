package vn.vietlife.pharmaservice.business.pharmaStandard.dto.response

import java.time.LocalDateTime
import java.util.*

interface ServicePharmaStandardProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getScope(): Int?
    fun getServiceId(): UUID?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getIsActive(): Boolean?

}