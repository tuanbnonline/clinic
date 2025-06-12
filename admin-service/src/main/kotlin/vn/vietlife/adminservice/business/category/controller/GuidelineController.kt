package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.GuidelineService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/guidelines")
class GuidelineController(
    private val guidelineService: GuidelineService
) {
    @GetMapping("/by-protocol")
    fun getByProtocol(protocolId: Long) = BaseResponse(guidelineService.findByProtocol(protocolId))
}