package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import vn.vietlife.adminservice.business.category.service.impl.ClsServiceParameterService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-parameters")
class ServiceParameterController(
    private val clsServiceParameterService: ClsServiceParameterService
) {
    @GetMapping("/search")
    fun findAllByServiceIdIn(@RequestParam serviceIds: Collection<UUID>) =
        BaseResponse(clsServiceParameterService.findAllByServiceIdIn(serviceIds))

    @GetMapping("/{id}")
    fun findById(@PathVariable id: UUID) =
        BaseResponse(clsServiceParameterService.findById(id))

    @PostMapping
    fun createOrUpdate(@RequestBody param: List<ClsServiceParameter>) =
        BaseResponse(clsServiceParameterService.createOrUpdate(param))

    @DeleteMapping
    fun softDeleteAllByIds(@RequestParam ids: List<UUID>) =
        BaseResponse(clsServiceParameterService.softDeleteAllByIds(ids))
}