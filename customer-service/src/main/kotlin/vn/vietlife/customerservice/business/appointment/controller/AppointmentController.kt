package vn.vietlife.customerservice.business.appointment.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.appointment.dto.request.AppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.dto.request.CountAppointmentDTO
import vn.vietlife.customerservice.business.appointment.dto.request.SearchAppointmentRequestDTO
import vn.vietlife.customerservice.business.appointment.service.AppointmentService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/appointments")
class AppointmentController(
    private val appointmentService: AppointmentService,
) {

    @PostMapping
    fun createAppointment(@RequestBody request: AppointmentRequestDTO) =
        BaseResponse(appointmentService.createAppointment(request))

    @PutMapping("/{id}")
    fun updateAppointment(@PathVariable id: UUID, @RequestBody request: AppointmentRequestDTO) =
        BaseResponse(appointmentService.updateAppointment(id, request))

    @GetMapping
    fun searchAppointments(search: SearchAppointmentRequestDTO, pageable: Pageable) =
        BaseResponse(appointmentService.search(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(appointmentService.getById(id))

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID) = BaseResponse(appointmentService.deleteById(id))

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(appointmentService.getByIdMoreDetail(id))

    @PutMapping("/{id}/confirm")
    fun confirmAppointment(@PathVariable id: UUID) = BaseResponse(appointmentService.confirmAppointment(id))

    @PutMapping("/{id}/cancel")
    fun cancelAppointment(@PathVariable id: UUID) = BaseResponse(appointmentService.cancelAppointment(id))

    @PostMapping("/{id}/assign-register-and-complete")
    fun assignRegisterToAppointment(@PathVariable id: UUID, @RequestParam registerId: UUID) =
        BaseResponse(appointmentService.assignRegisterToAppointmentAndComplete(id, registerId))

    @GetMapping("/patient-histories")
    fun getAppointmentByPatientId(@RequestParam patientId: UUID, pageable: Pageable) =
        BaseResponse(appointmentService.getAllAppointmentByPatientId(patientId, pageable))

    @GetMapping("/export/template")
    fun downloadImportTemplate(
        searchModel: SearchAppointmentRequestDTO,
        response: HttpServletResponse
    ) {
        appointmentService.downloadImportTemplate(searchModel, response)
    }

    @GetMapping("/count-by-time-appointment")
    fun countAppointmentCheckingTimeAppointment(
        request: CountAppointmentDTO
    ) = BaseResponse(data = appointmentService.countAppointmentCheckingTimeAppointment(request))

}