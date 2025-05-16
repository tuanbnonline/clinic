package vn.vietlife.customerservice.business.appointment.dto.request

data class AppointmentRequestDetailDTO(
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var empService: Long? = null,
)
