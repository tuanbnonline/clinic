package vn.vietlife.adminservice.business.category.config_ui.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.config_ui.entity.ConfigUI
import vn.vietlife.adminservice.business.category.config_ui.service.ConfigUIService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/config-category")
class ConfigUIController(
    private val configUIService: ConfigUIService
) {

    @GetMapping
    fun findAllMenu(): BaseResponse {
        return BaseResponse(configUIService.findAllMenu())
    }

    @GetMapping("/{code}")
    fun findByCode(@PathVariable code: String): BaseResponse {
        return BaseResponse(configUIService.findByCode(code))
    }

    @PostMapping
    fun create(@RequestBody configUI: ConfigUI): BaseResponse {
        return BaseResponse(configUIService.create(configUI))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody configUI: ConfigUI): BaseResponse {
        return BaseResponse(configUIService.update(id, configUI))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): BaseResponse {
        return BaseResponse(configUIService.delete(id))
    }
}