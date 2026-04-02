package vn.vietlife.adminservice.mobile.business.site.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.mobile.business.site.service.MobileSiteService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/mobile/v1/site")
class MobileSiteController(
    val siteService: MobileSiteService,
) {
    @GetMapping("")
    fun search(pageable: Pageable) =
        BaseResponse(siteService.search(pageable))

}