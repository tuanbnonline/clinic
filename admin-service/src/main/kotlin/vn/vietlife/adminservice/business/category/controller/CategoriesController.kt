package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryServiceFactory
import vn.vietlife.sercurity.Action
import vn.vietlife.sercurity.Permission
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/common/category/{categoryName}")
class CategoriesController(
    private val factory: ACategoryServiceFactory,
) {

    @GetMapping("/search")
    @Permission
    fun search(
        @PathVariable categoryName: CategoryType,
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ): BaseResponse {
        return BaseResponse(factory.getService(categoryName).searchCommon(searchModel, pageable))
    }

    @GetMapping
    fun getAll(@PathVariable categoryName: CategoryType): BaseResponse {
        return BaseResponse(factory.getService(categoryName).findAll())
    }

    @GetMapping("/active")
    fun getAllActive(@PathVariable categoryName: CategoryType): BaseResponse {
        return BaseResponse(factory.getService(categoryName).findAllActive())
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable categoryName: CategoryType, @PathVariable id: UUID): BaseResponse {
        return BaseResponse(factory.getService(categoryName).findById(id))
    }

    @GetMapping("/category-code/{code}")
    fun getByCode(@PathVariable categoryName: CategoryType, @PathVariable code: String): BaseResponse {
        return BaseResponse(factory.getService(categoryName).findByCode(code))
    }

    @PostMapping
    @Permission(Action.ADD)
    fun create(@PathVariable categoryName: CategoryType, @RequestBody categoryDTO: Map<String, Any>): BaseResponse {
        return BaseResponse(
            factory.getService(categoryName)
                .create(categoryName, categoryDTO)
        )
    }

    @PutMapping("/{id}")
    @Permission(Action.EDIT)
    fun update(
        @PathVariable categoryName: CategoryType,
        @PathVariable id: UUID,
        @RequestBody categoryDTO: Map<String, Any>
    ): BaseResponse {
        return BaseResponse(
            factory.getService(categoryName)
                .update(categoryName, id, categoryDTO)
        )
    }

    @DeleteMapping("/{id}")
    @Permission(Action.DELETE)
    fun delete(@PathVariable categoryName: CategoryType, @PathVariable id: UUID): BaseResponse {
        return BaseResponse(factory.getService(categoryName).deleteById(id))
    }
}
