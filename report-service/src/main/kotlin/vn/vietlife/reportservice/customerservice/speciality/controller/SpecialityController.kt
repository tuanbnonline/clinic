package vn.vietlife.reportservice.customerservice.speciality.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerservice.speciality.service.SpecialityService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/customer-service/speciality")
class SpecialityController(val specialityService: SpecialityService) {

    @GetMapping("/export")
    fun export(response: HttpServletResponse) {
        specialityService.export(response)
    }

    @GetMapping()
    fun searchSpeciality(pageable: Pageable) = BaseResponse(specialityService.searchSpeciality(pageable))
}