package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.util.*

interface RegisterOrderTestProjection {
    val registerOrderId: UUID?
    val registerOrderNumber: String?
    val serviceGroupId: UUID?
    val serviceGroupCode: String?
    val serviceGroupName: String?
    val serviceTypeId: UUID?
    val serviceTypeCode: String?
    val serviceTypeName: String?
    val registerOrderStatus: String?
    val resultHeaderStatus: String?
    val resultHeaderId: UUID?
}