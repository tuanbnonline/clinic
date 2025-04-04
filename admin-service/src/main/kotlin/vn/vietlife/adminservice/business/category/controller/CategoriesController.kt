package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.adminservice.business.category.service.ACategoryServiceFactory
import vn.vietlife.adminservice.business.common.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/category/{categoryName}")
class CategoriesController(
    private val factory: ACategoryServiceFactory,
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
    fun getAll(@PathVariable categoryName: CategoryType): List<ICategory> {
        return factory.getService(categoryName).findAll()
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable categoryName: CategoryType, @PathVariable id: Long): ICategory? {
        return factory.getService(categoryName).findById(id)
    }

    @PostMapping
    fun create(@PathVariable categoryName: CategoryType, @RequestBody categoryDTO: Map<String, Any>): ICategory {
        return factory.getService(categoryName)
            .create(categoryName, categoryDTO)
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable categoryName: CategoryType,
        @PathVariable id: Long,
        @RequestBody categoryDTO: Map<String, Any>
    ): ICategory {
        return factory.getService(categoryName)
            .update(categoryName, id, categoryDTO)
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable categoryName: CategoryType, @PathVariable id: Long) {
        factory.getService(categoryName).deleteById(id)
    }
}
