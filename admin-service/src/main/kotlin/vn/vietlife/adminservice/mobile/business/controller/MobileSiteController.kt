package vn.vietlife.adminservice.mobile.business.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.mobile.business.dto.request.SearchSiteRequest
import vn.vietlife.adminservice.mobile.business.service.MobileSiteService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/mobile/v1/site")
class MobileSiteController(
    val siteService: MobileSiteService,
) {
    @GetMapping("")
    fun search(searchSiteRequest: SearchSiteRequest, pageable: Pageable) =
        BaseResponse(siteService.search(searchSiteRequest, pageable))

}