package vn.vietlife.customerservice.business.appointment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.request.SearchAppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.service.AppointmentService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/appointments")
class AppointmentController(
    private val appointmentService: AppointmentService,
) {

    @PostMapping
    fun createAppointment(@RequestBody request: AppointmentRequestDTO): BaseResponse {
        return BaseResponse(appointmentService.createAppointment(request))
    }

    @PutMapping("/{id}")
    fun updateAppointment(@PathVariable id: Long, @RequestBody request: AppointmentRequestDTO): BaseResponse {
        return BaseResponse(appointmentService.updateAppointment(id, request))
    }

    @GetMapping
    fun searchAppointments(search: SearchAppointmentRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(appointmentService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(appointmentService.getById(id))
    }


}