package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.protocol.service.ProtocolConfigService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/protocol-config")
internal class ProtocolConfigController(
    private val protocolConfigService: ProtocolConfigService
) {
    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long) = BaseResponse(protocolConfigService.getById(id))

    @GetMapping("/by-protocol")
    fun getByProtocol(protocolId: Long) = BaseResponse(protocolConfigService.getByProtocol(protocolId))
}
