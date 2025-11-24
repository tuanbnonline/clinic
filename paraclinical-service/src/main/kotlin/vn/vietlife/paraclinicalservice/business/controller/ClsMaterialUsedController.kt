package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.business.dto.request.ClsMaterialUsedRequest
import vn.vietlife.paraclinicalservice.business.service.ClsMaterialsUsedService
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.feign.dto.request.paraclinical.ClsMaterialUsedFeignRequest
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/cls-materials-used")
class ClsMaterialUsedController(
    private val materialsUsedService: ClsMaterialsUsedService,
) {
    @PostMapping
    fun createMaterialUsed(@RequestBody request: ClsMaterialUsedRequest) =
        BaseResponse(materialsUsedService.createMaterialUsed(request))

    @PostMapping("create-by-register-service")
    fun createByRegisterService(@RequestBody request: ClsMaterialUsedFeignRequest) =
        BaseResponse(materialsUsedService.createByRegisterService(request))
}