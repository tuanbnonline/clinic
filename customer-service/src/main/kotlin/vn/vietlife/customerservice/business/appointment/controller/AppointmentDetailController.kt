package vn.vietlife.customerservice.business.appointment.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDetailDTO
import vn.vietlife.customerservice.business.appointment.service.AppointmentDetailService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/appointment-details")
class AppointmentDetailController(
    private val appointmentDetailService: AppointmentDetailService
) {
    @PostMapping
    fun createDetail(@RequestBody request: AppointmentRequestDetailDTO): BaseResponse {
        return BaseResponse(appointmentDetailService.create(request))
    }
}