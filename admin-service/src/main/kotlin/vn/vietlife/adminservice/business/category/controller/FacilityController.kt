package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.FacilityService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/facility")
class FacilityController(
    private val facilityService: FacilityService,
) {
    @GetMapping("by-doctor")
    fun getByDoctor(doctorId: UUID) = BaseResponse(facilityService.getByDoctor(doctorId))

    @GetMapping("by-cooperate")
    fun getCooperate() = BaseResponse(facilityService.getCooperate())

    @GetMapping("search")
    fun search(keyword: String) = BaseResponse(facilityService.search(keyword))
}