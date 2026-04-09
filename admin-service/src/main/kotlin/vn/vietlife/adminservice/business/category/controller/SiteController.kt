package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.SiteService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/site")
class SiteController(
    private val siteService: SiteService
) {

    @GetMapping("/get-site-pacs-code")
    fun getSitePacsCodeBySiteId(@RequestParam siteId: UUID) =
        BaseResponse(siteService.getSitePacsCodeBySiteId(siteId))

    @GetMapping("/by-user")
    fun getSitesByUserId() = BaseResponse(
        siteService.getSitesByUserId()
    )
}