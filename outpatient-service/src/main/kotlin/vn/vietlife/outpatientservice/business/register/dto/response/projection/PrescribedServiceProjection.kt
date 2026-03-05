package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.util.*

interface PrescribedServiceProjection {
    val registerServiceId: UUID?
    val registerOrderId: UUID?
    val registerOrderNumber: String?
    val serviceCode: String?
    val serviceId: UUID?
    val serviceName: String?
    val serviceGroupId: UUID?
    val deptService: UUID?
    val separatePrint: Boolean?
    val feeStatus: String?
    val status: String?
    val requestCancel: Boolean?
    val allowCancel: Boolean?
}