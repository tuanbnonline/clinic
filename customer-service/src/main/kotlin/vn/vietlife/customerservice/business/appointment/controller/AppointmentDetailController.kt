package vn.vietlife.customerservice.business.appointment.controller

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.appointment.service.AppointmentDetailService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX

@RestController
@RequestMapping("$ENDPOINT_PREFIX/appointment-details")
class AppointmentDetailController(
    private val appointmentDetailService: AppointmentDetailService
) {
//    @PostMapping
//    fun createDetail(@RequestBody request: AppointmentRequestDetailDTO): BaseResponse {
//        return BaseResponse(appointmentDetailService.create(request))
//    }
}