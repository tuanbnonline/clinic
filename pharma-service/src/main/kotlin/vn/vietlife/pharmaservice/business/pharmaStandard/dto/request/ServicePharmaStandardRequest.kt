package vn.vietlife.pharmaservice.business.pharmaStandard.dto.request

import jakarta.validation.Valid
import vn.vietlife.core.constant.Scope
import java.util.*

data class ServicePharmaStandardRequest(
    @Valid
    var general: ServicePharmaStandardGeneralRequest? = null,
    @Valid
    var details: MutableList<ServicePharmaStandardDetailRequest> = mutableListOf(),

    )

data class ServicePharmaStandardGeneralRequest(
    var name: String? = null,
    var code: String? = null,
    var scope: Scope? = null,
    var serviceId: UUID? = null,
    var isActive: Boolean? = true,
    var note: String? = null,
)

data class ServicePharmaStandardDetailRequest(
    var id: UUID? = null,
    var pharmaId: UUID? = null,
    var quantity: Double? = null,
    var unitId: UUID? = null,
    var note: String? = null,
)

