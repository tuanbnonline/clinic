package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryServiceFactory
import vn.vietlife.core.config.I18n
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/category/{categoryName}")
class CategoriesController(
    private val factory: ACategoryServiceFactory,
    private val i18n: I18n,
) {

    @GetMapping("/search")
    fun search(
        @PathVariable categoryName: CategoryType,
        @RequestParam searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ): BaseResponse {
        return BaseResponse(factory.getService(categoryName).search(searchModel, pageable))
    }

    @GetMapping
    fun getAll(@PathVariable categoryName: CategoryType): BaseResponse {
        return BaseResponse(factory.getService(categoryName).findAll())
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable categoryName: CategoryType, @PathVariable id: Long): BaseResponse {
        return BaseResponse(factory.getService(categoryName).findById(id))
    }

    @PostMapping
    fun create(@PathVariable categoryName: CategoryType, @RequestBody categoryDTO: Map<String, Any>): BaseResponse {
        return BaseResponse(
            factory.getService(categoryName)
                .create(categoryName, categoryDTO)
        )
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable categoryName: CategoryType,
        @PathVariable id: Long,
        @RequestBody categoryDTO: Map<String, Any>
    ): BaseResponse {
        return BaseResponse(
            factory.getService(categoryName)
                .update(categoryName, id, categoryDTO)
        )
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable categoryName: CategoryType, @PathVariable id: Long): BaseResponse {
        return BaseResponse(factory.getService(categoryName).deleteById(id))
    }
}
