package vn.vietlife.outpatientservice.business.examination.dto.response.projecttion

interface PrescribedServiceProjection {
    var registerServiceId: Long?
    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?
    var serviceGroupId: Long?
    var priceTypeId: Long?
    var price: Double?
    var quantity: Int?
    var departmentId: Long?
    var departmentName: String?
    var departmentIds: List<Long>?
}