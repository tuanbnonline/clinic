package vn.vietlife.paraclinicalservice.lab.material_use

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.paraclinicalservice.lab.material_use.dto.request.SearchServiceUnregisteredMaterialUsedRequest
import vn.vietlife.paraclinicalservice.lab.material_use.dto.request.TestMaterialUsedRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/material-used")
@RestController
class TestMaterialUsedController(
    private val testMaterialUsedService: TestMaterialUsedService,
) {

    @PostMapping
    fun createMaterialUsed(@RequestBody request: TestMaterialUsedRequest) =
        BaseResponse(testMaterialUsedService.createMaterialUsed(request))

    @GetMapping("/services")
    fun getServiceUnregisteredMaterialUsed(search: SearchServiceUnregisteredMaterialUsedRequest, pageable: Pageable) =
        BaseResponse(testMaterialUsedService.getServiceUnregisteredMaterialUsed(search, pageable))

    @GetMapping("/test-results")
    fun getTestResultMaterialUsed(search: SearchServiceUnregisteredMaterialUsedRequest) = BaseResponse(
        testMaterialUsedService.getTestResultMaterialUsed(search)
    )

    @GetMapping("/test-results/{serviceResultHeaderId}")
    fun getMaterialUsedByServiceResultHeader(@PathVariable serviceResultHeaderId: UUID) = BaseResponse(
        testMaterialUsedService.getMaterialUsedByServiceResultHeader(serviceResultHeaderId)
    )

}