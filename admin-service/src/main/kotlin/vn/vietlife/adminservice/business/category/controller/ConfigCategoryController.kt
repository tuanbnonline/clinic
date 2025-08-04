package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.entity.ConfigCategory
import vn.vietlife.adminservice.business.category.service.ConfigCategoryService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/config-category")
class ConfigCategoryController(
    private val configCategoryService: ConfigCategoryService
) {
    @GetMapping("/search")
    fun search(
        code: String, label: String, pageable: Pageable
    ) = BaseResponse(configCategoryService.search(code, label, pageable))

    @GetMapping
    fun findAllMenus() = BaseResponse(configCategoryService.findAllMenus())

    @GetMapping("/active")
    fun findAllActiveMenus() = BaseResponse(configCategoryService.findAllActiveMenu())

    @GetMapping("/{code}")
    fun findByCode(@PathVariable code: String) = BaseResponse(configCategoryService.findByCode(code))

    @PostMapping
    fun create(@RequestBody configCategory: ConfigCategory) = BaseResponse(configCategoryService.create(configCategory))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody configCategory: ConfigCategory) =
        BaseResponse(configCategoryService.update(id, configCategory))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) = BaseResponse(configCategoryService.delete(id))

    @PatchMapping("/{id}")
    fun toggleStatus(@PathVariable id: Long) = BaseResponse(configCategoryService.toggleStatus(id))
}