package vn.vietlife.outpatientservice.business.examination.dto.response

interface PrescribedServiceProjection {
    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?
    var serviceGroupId: Long?
    var priceTypeId: Long?
    var price: Double?
    var quantity: Int?
}