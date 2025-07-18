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

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(appointmentService.deleteById(id))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: Long): BaseResponse {
        return BaseResponse(appointmentService.getByIdMoreDetail(id))
    }

    @PutMapping("/{id}/confirm")
    fun confirmAppointment(@PathVariable id: Long): BaseResponse {
        return BaseResponse(appointmentService.confirmAppointment(id))
    }

    @PutMapping("/{id}/cancel")
    fun cancelAppointment(@PathVariable id: Long): BaseResponse {
        return BaseResponse(appointmentService.cancelAppointment(id))
    }

    @PostMapping("/{id}/assign-register-and-complete")
    fun assignRegisterToAppointment(@PathVariable id: Long, @RequestParam registerId: Long): BaseResponse {
        return BaseResponse(appointmentService.assignRegisterToAppointmentAndComplete(id, registerId))
    }

    @GetMapping("/patient-histories")
    fun getAppointmentByPatientId(@RequestParam patientId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(appointmentService.getAllAppointmentByPatientId(patientId, pageable))
    }

}