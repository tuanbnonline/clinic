package vn.vietlife.customerservice.business.appointment.dto.response

import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail}
 */
data class AppointmentDetailDTO(
    var id: UUID? = null,
    var appointmentId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceTypeName: String? = null,
    var serviceTypeCode: String? = null,
    var serviceTypeId: UUID? = null,
    var empService: UUID? = null,
    var empServiceName: String? = null,
    var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) : Serializable {
    constructor(apm: AppointmentDetail) : this(
        id = apm.id,
        appointmentId = apm.appointmentId,
        serviceGroupId = apm.serviceGroupId,
        serviceId = apm.serviceId,
        empService = apm.empService,
        isDeleted = apm.isDeleted,
        isActive = apm.isActive,
    )
}