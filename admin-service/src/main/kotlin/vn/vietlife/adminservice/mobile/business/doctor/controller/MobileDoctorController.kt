package vn.vietlife.adminservice.mobile.business.doctor.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.GetMapping
import vn.vietlife.adminservice.mobile.business.doctor.service.MobileDoctorService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/mobile/v1/doctor")
class MobileDoctorController(
    val mobileDoctorService: MobileDoctorService,
) {
    @GetMapping("")
    fun search(pageable: Pageable) =
        BaseResponse(mobileDoctorService.search(pageable))

}