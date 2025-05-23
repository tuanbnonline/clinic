package vn.vietlife.customerservice.business.appointment.dto.response

import vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.customerservice.business.appointment.entity.AppointmentDetail}
 */
data class AppointmentDetailDTO(
    var id: Long? = null,
    var appointmentId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var empService: Long? = null,
    var isDeleted: Boolean? = false,
    var isActive: Boolean? = true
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