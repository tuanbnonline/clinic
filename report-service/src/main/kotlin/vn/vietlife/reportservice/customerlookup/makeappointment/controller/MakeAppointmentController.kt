package vn.vietlife.reportservice.customerlookup.makeappointment.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerlookup.makeappointment.dto.request.MakeAppointmentSearchRequest
import vn.vietlife.reportservice.customerlookup.makeappointment.service.MakeAppointmentService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/customer/lookup/make-appointment")
class MakeAppointmentController(val makeAppointmentService: MakeAppointmentService) {

    @GetMapping()
    fun makeAppointmentSearch(searchModel: MakeAppointmentSearchRequest, pageable: Pageable) =
        BaseResponse(makeAppointmentService.makeAppointmentSearch(searchModel.normalize(), pageable))

    @GetMapping("/export")
    fun makeAppointmentExport(
        searchModel: MakeAppointmentSearchRequest,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(makeAppointmentService.makeAppointmentExport(searchModel.normalize())))
    }
}