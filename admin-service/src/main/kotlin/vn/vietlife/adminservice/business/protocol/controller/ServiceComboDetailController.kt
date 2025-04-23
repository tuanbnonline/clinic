package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.protocol.service.ServiceComboDetailService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-combo-detail")
internal class ServiceComboDetailController(
    private val serviceComboDetailService: ServiceComboDetailService
) {
    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long) = BaseResponse(serviceComboDetailService.getById(id))

    @GetMapping("/by-combo")
    fun getByCombo(comboId: Long) = BaseResponse(serviceComboDetailService.getByCombo(comboId))
}
