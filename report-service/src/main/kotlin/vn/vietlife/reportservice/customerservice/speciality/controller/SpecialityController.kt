package vn.vietlife.reportservice.customerservice.speciality.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerservice.speciality.dto.response.request.SearchSpecialityRequest
import vn.vietlife.reportservice.customerservice.speciality.service.SpecialityService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/customer-service/speciality")
class SpecialityController(val specialityService: SpecialityService) {

    @GetMapping("/export")
    fun export(search: SearchSpecialityRequest, response: HttpServletResponse) {
        specialityService.export(search.normalize(), response)
    }

    @GetMapping()
    fun searchSpeciality(search: SearchSpecialityRequest ,pageable: Pageable)
    = BaseResponse(specialityService.searchSpeciality(search.normalize(), pageable))
}