package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import vn.vietlife.adminservice.business.protocol.service.ProtocolService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/protocol")
internal class ProtocolController(
    private val protocolService: ProtocolService
) {
    @GetMapping("/search")
    fun search(
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(protocolService.search(searchModel, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long) = BaseResponse(protocolService.getById(id))

    @GetMapping("/active")
    fun getAllActive() = BaseResponse(protocolService.getAllActive())

    @GetMapping("/by-specialty")
    fun getBySpecialty(specialtyId: Long) = BaseResponse(protocolService.getBySpecialty(specialtyId))

    @GetMapping("/by-type")
    fun getByType(typeId: Long) = BaseResponse(protocolService.getByType(typeId))

    @PostMapping
    fun createProtocol(@RequestBody entity: Protocol): BaseResponse {
        return BaseResponse(protocolService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateProtocol(@PathVariable id: Long, @RequestBody entity: Protocol): BaseResponse {
        return BaseResponse(protocolService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteProtocol(@PathVariable id: Long): BaseResponse {
        return BaseResponse(protocolService.deleteById(id))
    }
}
