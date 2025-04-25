package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import vn.vietlife.adminservice.business.protocol.service.ServiceComboDetailService
import vn.vietlife.adminservice.business.protocol.service.ServiceComboService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-combo")
internal class ServiceComboController(
    private val serviceComboService: ServiceComboService,
    private val serviceComboDetailService: ServiceComboDetailService
) {
    @GetMapping("/search")
    fun search(
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(serviceComboService.searchCommon(searchModel, pageable))

    @GetMapping("/{comboId}")
    fun getById(@PathVariable comboId: Long) = BaseResponse(serviceComboService.getById(comboId))

    @GetMapping("/by-protocol")
    fun getBySpecialty(protocolId: Long) = BaseResponse(serviceComboService.getByProtocol(protocolId))

    @PostMapping
    fun createServiceCombo(@RequestBody entity: ServiceCombo): BaseResponse {
        return BaseResponse(serviceComboService.create(entity))
    }

    @PutMapping("/{comboId}")
    fun updateServiceCombo(@PathVariable comboId: Long, @RequestBody entity: ServiceCombo): BaseResponse {
        return BaseResponse(serviceComboService.update(comboId, entity))
    }

    @DeleteMapping("/{comboId}")
    fun deleteServiceCombo(@PathVariable comboId: Long): BaseResponse {
        return BaseResponse(serviceComboService.deleteById(comboId))
    }

    @GetMapping("/{comboId}/details")
    fun getCombos(@PathVariable comboId: Long) = BaseResponse(serviceComboDetailService.getByCombo(comboId))
}
