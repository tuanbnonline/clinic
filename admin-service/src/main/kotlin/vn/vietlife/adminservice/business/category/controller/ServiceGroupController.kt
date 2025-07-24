package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.service.impl.ServiceGroupService
import vn.vietlife.adminservice.business.category.service.impl.ServiceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-groups")
class ServiceGroupController(
    private val serviceGroupService: ServiceGroupService
) {

    @GetMapping("/search")
    fun search(
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ): BaseResponse {
        return BaseResponse(serviceGroupService.searchCommon(searchModel, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(serviceGroupService.findById(id))
    }

}