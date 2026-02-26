package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.util.UUID

interface PrescribedServiceProjection {
    val registerServiceId: UUID?
    val registerOrderId: UUID?
    val registerOrderNumber: String?
    val serviceId: UUID?
    val serviceGroupId: UUID?
    val deptService: UUID?
    val separatePrint: Boolean?
}