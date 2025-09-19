package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.util.*

interface ServiceTestProjection {
    val serviceId: UUID?
    val serviceCode: String?
    val serviceName: String?
}