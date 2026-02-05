package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.ServiceParameterTypeDataRequest
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import vn.vietlife.adminservice.business.category.service.impl.ServiceParameterService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-parameters")
class ServiceParameterController(
    private val serviceParameterService: ServiceParameterService
) {
    @GetMapping("/search")
    fun findAllByServiceIdIn(@RequestParam serviceIds: Collection<UUID>, pageable: Pageable) =
        BaseResponse(serviceParameterService.findAllByServiceIdIn(serviceIds, pageable))

//    @GetMapping
//    fun findAllByServiceIdOrderByOrderNumLastNull(@RequestParam serviceId: UUID, pageable: Pageable) =
//        BaseResponse(serviceParameterService.findAllByServiceIdOrderByOrderNumLastNull(serviceId, pageable))

    @PostMapping("/type-data")
    fun getAllTypeDataByUnnestParameterIdAndServiceIdIn(
        @RequestBody param: ServiceParameterTypeDataRequest
    ) = BaseResponse(serviceParameterService.getAllTypeDataByUnnestParameterIdAndServiceIdIn(param))

    @GetMapping
    fun getAllById(@RequestParam ids: List<UUID>) =
        BaseResponse(serviceParameterService.getAllById(ids))


    @GetMapping("/{id}")
    fun findById(@PathVariable id: UUID) = BaseResponse(serviceParameterService.getById(id))

    @PostMapping
    fun createOrUpdate(@RequestBody param: ClsServiceParameter) =
        BaseResponse(serviceParameterService.createOrUpdate(param))

    @DeleteMapping
    fun softDeleteAllByIds(@RequestParam ids: List<UUID>) =
        BaseResponse(serviceParameterService.softDeleteAllByIds(ids))
}