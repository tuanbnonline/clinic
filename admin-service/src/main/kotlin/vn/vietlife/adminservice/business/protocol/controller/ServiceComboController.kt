package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import vn.vietlife.adminservice.business.protocol.service.ServiceComboService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-combo")
internal class ServiceComboController(
    private val serviceComboService: ServiceComboService,
) {
    @GetMapping("/search")
    fun search(
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(serviceComboService.search(searchModel, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long) = BaseResponse(serviceComboService.getById(id))

    @GetMapping("/by-protocol")
    fun getBySpecialty(protocolId: Long) = BaseResponse(serviceComboService.getByProtocol(protocolId))

    @PostMapping
    fun createServiceCombo(@RequestBody entity: ServiceCombo): BaseResponse {
        return BaseResponse(serviceComboService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateServiceCombo(@PathVariable id: Long, @RequestBody entity: ServiceCombo): BaseResponse {
        return BaseResponse(serviceComboService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteServiceCombo(@PathVariable id: Long): BaseResponse {
        return BaseResponse(serviceComboService.deleteById(id))
    }
}
