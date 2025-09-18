package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.util.*

interface RegisterOrderTestProjection {
    val registerOrderId: UUID?
    val registerOrderNumber: String?
    val serviceGroupId: UUID?
    val serviceGroupName: String?
    val status: String?
}