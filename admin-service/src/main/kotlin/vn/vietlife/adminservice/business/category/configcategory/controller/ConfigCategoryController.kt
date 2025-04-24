package vn.vietlife.adminservice.business.category.configcategory.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.configcategory.entity.ConfigCategory
import vn.vietlife.adminservice.business.category.configcategory.service.ConfigCategoryService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/config-category")
class ConfigCategoryController(
    private val configCategoryService: ConfigCategoryService
) {

    @GetMapping
    fun findAllMenu(): BaseResponse {
        return BaseResponse(configCategoryService.findAllMenu())
    }

    @GetMapping("/{code}")
    fun findByCode(@PathVariable code: String): BaseResponse {
        return BaseResponse(configCategoryService.findByCode(code))
    }

    @PostMapping
    fun create(@RequestBody configCategory: ConfigCategory): BaseResponse {
        return BaseResponse(configCategoryService.create(configCategory))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody configCategory: ConfigCategory): BaseResponse {
        return BaseResponse(configCategoryService.update(id, configCategory))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): BaseResponse {
        return BaseResponse(configCategoryService.delete(id))
    }
}