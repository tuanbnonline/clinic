package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import java.time.LocalDate
import java.util.*

interface RegisterServiceInfo {
    var registerServiceId: UUID?
    var serviceId: UUID?
    var serviceCode: String?
    var serviceName: String?
    var resultHeaderStatus: String?
    var resultHeaderId: String?
    var resultHeaderCode: String?
    var serviceGroupId: UUID?
    var serviceGroupCode: String?
    var departmentId: UUID?
    var departmentName: String?
    var signedAt: LocalDate?
}
