package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceStructureRequest
import vn.vietlife.adminservice.business.category.service.ServicePriceStructureService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*


@RestController
@RequestMapping("/api/v1/service-price-structure")
class ServicePriceStructureController(
    private val servicePriceStructureService: ServicePriceStructureService,
) {
    @PostMapping
    fun saveServicePriceStructure(@RequestBody servicePriceStructureRequest: ServicePriceStructureRequest) =
        BaseResponse(servicePriceStructureService.saveServicePriceStructures(servicePriceStructureRequest))

    @GetMapping
    fun getDetailServicePriceStructure(@RequestParam cspId: UUID) = BaseResponse(
        servicePriceStructureService.getServicePriceStructure(cspId)
    )

}