package vn.vietlife.customerservice.mobile.business.appointment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.customerservice.mobile.business.appointment.dto.request.CreateAppointmentRequest
import vn.vietlife.customerservice.mobile.business.appointment.service.MobileAppointmentService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/mobile/v1/appointment")
class MobileAppointmentController(
    val mobileAppointmentService: MobileAppointmentService,
) {
    @GetMapping("")
    fun search(pageable: Pageable) =
        BaseResponse(mobileAppointmentService.search(pageable))

    @PostMapping("")
    fun create(@RequestBody createAppointmentRequest: CreateAppointmentRequest) =
        BaseResponse(mobileAppointmentService.create(createAppointmentRequest))

}