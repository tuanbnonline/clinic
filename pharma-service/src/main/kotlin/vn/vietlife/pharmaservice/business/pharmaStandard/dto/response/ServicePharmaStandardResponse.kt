package vn.vietlife.pharmaservice.business.pharmaStandard.dto.response

import vn.vietlife.core.constant.Scope
import java.util.*

data class ServicePharmaStandardResponse(
    var general: ServicePharmaStandardGeneralResponse = ServicePharmaStandardGeneralResponse(),
    var details: List<ServicePharmaStandardDetailResponse> = emptyList(),
)

data class ServicePharmaStandardGeneralResponse(
    var name: String? = null,
    var code: String? = null,
    var scope: Scope? = null,
    var serviceId: UUID? = null,
    var isActive: Boolean? = true,
    var note: String? = null,
)

interface ServicePharmaStandardDetailResponse {
    fun getId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getQuantity(): Double?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getNote(): String?
}

