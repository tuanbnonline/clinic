package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.CategorySearchModel
import vn.vietlife.adminservice.business.category.service.impl.CategoryService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/category")
class CategoryController(
    private val categoryService: CategoryService
) {

    @GetMapping("/search")
    fun search(searchModel: CategorySearchModel, pageable: Pageable = Pageable.unpaged()): BaseResponse {
        return BaseResponse(categoryService.searchDetail(searchModel, pageable))
    }

    @GetMapping("/active")
    fun findAllActiveByGroupCode(groupCode: String) = BaseResponse(categoryService.findAllActiveByGroupCode(groupCode))
}