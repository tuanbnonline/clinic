package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.CategorySearchModel
import vn.vietlife.adminservice.business.category.service.impl.CategoryService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/category")
class CategoryController(
    private val categoryService: CategoryService
) {

    @GetMapping("/search")
    fun search(searchModel: CategorySearchModel, pageable: Pageable = Pageable.unpaged()) =
        BaseResponse(categoryService.searchDetail(searchModel, pageable))


    @GetMapping("/active")
    fun findAllActiveByGroupCode(groupCode: String) = BaseResponse(categoryService.findAllActiveByGroupCode(groupCode))

    @GetMapping("/active-by-group-id")
    fun findAllActiveByGroupId(groupId: UUID) = BaseResponse(categoryService.findAllActiveByGroupId(groupId))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(categoryService.getById(id))

    @GetMapping("/code/{code}")
    fun getByCode(@PathVariable code: String) = BaseResponse(categoryService.getByCode(code))

    @GetMapping("/active/by-parent")
    fun findByNameAndParentId(groupCode: String, parentId: UUID) = BaseResponse(categoryService.findByNameAndParentId(groupCode, parentId))

    @GetMapping("/group-code/{groupCode}")
    fun getListByGroupCode(@PathVariable groupCode: String) = BaseResponse(categoryService.getListByGroupCode(groupCode))
}