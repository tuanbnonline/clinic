package vn.vietlife.customerservice.mobile.business.appointment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.mobile.business.appointment.dto.request.CreateAppointmentRequest
import vn.vietlife.customerservice.mobile.business.appointment.dto.request.SearchAppointmentRequest
import vn.vietlife.customerservice.mobile.business.appointment.service.MobileAppointmentService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/mobile/v1/appointment")
class MobileAppointmentController(
    val mobileAppointmentService: MobileAppointmentService,
) {
    @PostMapping("/search")
    fun search(@RequestBody request: SearchAppointmentRequest, pageable: Pageable) =
        BaseResponse(mobileAppointmentService.search(request, pageable))

    @PostMapping("")
    fun create(@RequestBody createAppointmentRequest: CreateAppointmentRequest) =
        BaseResponse(mobileAppointmentService.create(createAppointmentRequest))

}