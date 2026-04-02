package vn.vietlife.adminservice.mobile.business.servicecombo.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.GetMapping
import vn.vietlife.adminservice.mobile.business.servicecombo.service.MobileServiceComboService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/mobile/v1/service-combo")
class MobileServiceComboController(
    val mobileServiceComboService: MobileServiceComboService,
) {
    @GetMapping("")
    fun search(pageable: Pageable) =
        BaseResponse(mobileServiceComboService.search(pageable))

}