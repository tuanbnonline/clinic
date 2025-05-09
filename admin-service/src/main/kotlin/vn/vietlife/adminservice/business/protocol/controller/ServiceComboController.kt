package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.service.impl.ServiceService
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.service.ServiceComboDetailService
import vn.vietlife.adminservice.business.protocol.service.ServiceComboService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-combo")
internal class ServiceComboController(
    private val serviceService: ServiceService,
    private val serviceComboService: ServiceComboService,
    private val serviceComboDetailService: ServiceComboDetailService
) {
    @GetMapping("/search")
    fun search(
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(serviceComboService.searchCommon(searchModel, pageable))

    @GetMapping("/{serviceComboId}")
    fun getById(@PathVariable serviceComboId: Long) = BaseResponse(serviceComboService.getById(serviceComboId))

    @GetMapping("/by-protocol")
    fun getByProtocol(protocolId: Long) = BaseResponse(serviceComboService.getByProtocol(protocolId))

    @PostMapping
    fun createServiceCombo(@RequestBody entity: ServiceCombo): BaseResponse {
        return BaseResponse(serviceComboService.create(entity))
    }

    @PutMapping("/{serviceComboId}")
    fun updateServiceCombo(@PathVariable serviceComboId: Long, @RequestBody entity: ServiceCombo): BaseResponse {
        return BaseResponse(serviceComboService.update(serviceComboId, entity))
    }

    @DeleteMapping("/{serviceComboId}")
    fun deleteServiceCombo(@PathVariable serviceComboId: Long): BaseResponse {
        return BaseResponse(serviceComboService.deleteById(serviceComboId))
    }

    @GetMapping("/{serviceComboId}/details")
    fun getDetails(@PathVariable serviceComboId: Long) =
        BaseResponse(serviceComboDetailService.getByCombo(serviceComboId))

    @GetMapping("/{serviceComboId}/price")
    fun getServicesPrice(@PathVariable serviceComboId: Long) =
        BaseResponse(serviceService.getServicesPriceByCombo(serviceComboId))

    @PostMapping("/{serviceComboId}/details")
    fun saveDetails(@PathVariable serviceComboId: Long, @RequestBody serviceComboDetails: List<ServiceComboDetail>) =
        BaseResponse(serviceComboDetailService.saveDetails(serviceComboId, serviceComboDetails))

    @GetMapping("/{serviceComboId}/prescribed")
    fun getPrescribedServices(@PathVariable serviceComboId: Long) =
        BaseResponse(serviceComboDetailService.getPrescribedService(serviceComboId))
}
