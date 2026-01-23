package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryServiceFactory
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/wop/common/category/{categoryName}")
class InternalCategoriesController(
    private val factory: ACategoryServiceFactory,
) {
    @PostMapping
    fun create(@PathVariable categoryName: CategoryType, @RequestBody categoryDTO: Map<String, Any>) = BaseResponse(
        factory.getService(categoryName)
            .create(categoryName, categoryDTO)
    )
}
