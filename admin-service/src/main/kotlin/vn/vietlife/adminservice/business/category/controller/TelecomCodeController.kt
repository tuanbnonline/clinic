package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.validator.commons.telecomCode.TelecomCodeService

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/telecom-codes")
class TelecomCodeController(
    private val telecomCodeService: TelecomCodeService,
) {
    @GetMapping
    fun getAllTelecomCode() = BaseResponse(telecomCodeService.getAllTelecomCodes())
}