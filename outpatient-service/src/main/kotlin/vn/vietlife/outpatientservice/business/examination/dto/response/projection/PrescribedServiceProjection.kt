package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.util.*

interface PrescribedServiceProjection {
    var registerOrderId: UUID
    var registerServiceId: UUID?
    var serviceId: UUID?
    var serviceCode: String?
    var serviceName: String?
    var serviceGroupId: UUID?
    var priceTypeId: UUID?
    var price: Double?
    var quantity: Int?
    var departmentId: UUID?
    var departmentName: String?
    var departmentIds: List<UUID>?
}