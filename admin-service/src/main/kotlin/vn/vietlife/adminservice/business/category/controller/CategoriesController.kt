package vn.vietlife.adminservice.business.category.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryServiceFactory
import vn.vietlife.core.config.Action
import vn.vietlife.core.config.Permission
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/common/category/{categoryName}")
class CategoriesController(
    private val factory: ACategoryServiceFactory,
) {

    @GetMapping("/search")
    fun search(
        @PathVariable categoryName: CategoryType,
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(factory.getService(categoryName).searchCommon(searchModel, pageable))


    @GetMapping
    fun getAll(@PathVariable categoryName: CategoryType) = BaseResponse(factory.getService(categoryName).findAll())


    @GetMapping("/active")
    fun getAllActive(@PathVariable categoryName: CategoryType) =
        BaseResponse(factory.getService(categoryName).findAllActive())

    @PostMapping("/active-ids")
    fun getAllActiveIdIn(@PathVariable categoryName: CategoryType, @RequestBody categoryIds: List<UUID>) =
        BaseResponse(factory.getService(categoryName).findAllActiveIdIn(categoryIds))


    @GetMapping("/{id}")
    fun getById(@PathVariable categoryName: CategoryType, @PathVariable id: UUID) =
        BaseResponse(factory.getService(categoryName).findById(id))


    @GetMapping("/category-code/{code}")
    fun getByCode(@PathVariable categoryName: CategoryType, @PathVariable code: String) =
        BaseResponse(factory.getService(categoryName).findByCode(code))


    @PostMapping
    @Permission(Action.ADD)
    fun create(@PathVariable categoryName: CategoryType, @RequestBody categoryDTO: Map<String, Any>) = BaseResponse(
        factory.getService(categoryName)
            .create(categoryName, categoryDTO)
    )


    @PutMapping("/{id}")
    @Permission(Action.EDIT)
    fun update(
        @PathVariable categoryName: CategoryType,
        @PathVariable id: UUID,
        @RequestBody categoryDTO: Map<String, Any>
    ) = BaseResponse(
        factory.getService(categoryName)
            .update(categoryName, id, categoryDTO)
    )


    @DeleteMapping("/{id}")
    @Permission(Action.DELETE)
    fun delete(@PathVariable categoryName: CategoryType, @PathVariable id: UUID) =
        BaseResponse(factory.getService(categoryName).deleteById(id))


    @GetMapping("/export")
    fun export(
        @PathVariable categoryName: CategoryType,
        searchModel: SearchModel,
        response: HttpServletResponse
    ) {
        factory.getService(categoryName).export(response, searchModel)
    }

    @GetMapping("/export/excel")
    fun exportExcel(
        @PathVariable categoryName: CategoryType,
        searchModel: SearchModel,
        response: HttpServletResponse
    ) {
        factory.getService(categoryName)
            .exportJdbcStreamingCommon(searchModel, response)
    }

}
