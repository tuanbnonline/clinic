package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.service.impl.ServiceService
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.service.ServiceComboDetailService
import vn.vietlife.adminservice.business.protocol.service.ServiceComboService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
    fun getById(@PathVariable serviceComboId: UUID) = BaseResponse(serviceComboService.getById(serviceComboId))

    @GetMapping("/by-protocol")
    fun getByProtocol(protocolId: UUID) = BaseResponse(serviceComboService.getByProtocol(protocolId))

    @PostMapping
    fun createServiceCombo(@RequestBody entity: ServiceCombo): BaseResponse {
        return BaseResponse(serviceComboService.create(entity))
    }

    @PutMapping("/{serviceComboId}")
    fun updateServiceCombo(@PathVariable serviceComboId: UUID, @RequestBody entity: ServiceCombo): BaseResponse {
        return BaseResponse(serviceComboService.update(serviceComboId, entity))
    }

    @DeleteMapping("/{serviceComboId}")
    fun deleteServiceCombo(@PathVariable serviceComboId: UUID): BaseResponse {
        return BaseResponse(serviceComboService.deleteById(serviceComboId))
    }

    @GetMapping("/{serviceComboId}/details")
    fun getDetails(@PathVariable serviceComboId: UUID) =
        BaseResponse(serviceComboDetailService.getByCombo(serviceComboId))

    @GetMapping("/{serviceComboId}/price")
    fun getServicesPrice(@PathVariable serviceComboId: UUID) =
        BaseResponse(serviceService.getServicesPriceByCombo(serviceComboId))

    @PostMapping("/{serviceComboId}/details")
    fun saveDetails(@PathVariable serviceComboId: UUID, @RequestBody serviceComboDetails: List<ServiceComboDetail>) =
        BaseResponse(serviceComboDetailService.saveDetails(serviceComboId, serviceComboDetails))

    @GetMapping("/{serviceComboId}/prescribed")
    fun getPrescribedServices(@PathVariable serviceComboId: UUID) =
        BaseResponse(serviceComboDetailService.getPrescribedService(serviceComboId))
}
