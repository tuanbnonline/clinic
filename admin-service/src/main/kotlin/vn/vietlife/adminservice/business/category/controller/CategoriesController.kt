package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.adminservice.business.category.service.ACategoryServiceFactory

@RestController
@RequestMapping("/api/v1/{categoryName}")
class CategoriesController(
    private val factory: ACategoryServiceFactory,
) {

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

//    @DeleteMapping("/{id}")
//    fun delete(@PathVariable categoryName: CategoryType, @PathVariable id: Long) {
//        val entityClass = getEntityClass(entityName)
//        genericService.deleteById(entityName, id)
//    }
}
