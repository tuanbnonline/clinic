package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.paraclinicalservice.business.dto.request.ClsMaterialUsedRequest
import vn.vietlife.paraclinicalservice.business.service.ClsMaterialsUsedService
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.feign.dto.request.paraclinical.ClsMaterialUsedFeignRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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

    @GetMapping
    fun getClsMaterialUsedByRegisterServiceId(@RequestParam registerServiceId: UUID) = BaseResponse(
        materialsUsedService.getClsMaterialUsedByRegisterServiceId(registerServiceId)
    )
}