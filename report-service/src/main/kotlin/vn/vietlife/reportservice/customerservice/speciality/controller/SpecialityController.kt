package vn.vietlife.reportservice.customerservice.speciality.controller

import org.springframework.web.bind.annotation.GetMapping

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerservice.speciality.service.SpecialityService

@RestController
@RequestMapping("/api/v1/report/customer-service/speciality")
class SpecialityController(val specialityService: SpecialityService) {

    @GetMapping("/export")
    fun export(): ByteArray? {
        return specialityService.export()
    }
}