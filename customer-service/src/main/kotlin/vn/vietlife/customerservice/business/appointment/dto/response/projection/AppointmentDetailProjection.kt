package vn.vietlife.customerservice.business.appointment.dto.response.projection

import java.util.*

interface AppointmentDetailProjection {
    var id: UUID?
    var appointmentId: UUID?
    var serviceGroupId: UUID?
    var serviceGroupName: String?
    var serviceId: UUID?
    var serviceCode: String?
    var serviceName: String?
    var serviceTypeName: String?
    var serviceTypeCode: String?
    var serviceTypeId: UUID?
    var empService: UUID?
    var empServiceName: String?

}