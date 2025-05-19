package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.service.impl.ServiceService
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import vn.vietlife.adminservice.business.protocol.service.ServiceTemplateDetailService
import vn.vietlife.adminservice.business.protocol.service.ServiceTemplateService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-template")
internal class ServiceTemplateController(
    private val serviceService: ServiceService,
    private val serviceTemplateService: ServiceTemplateService,
    private val serviceTemplateDetailService: ServiceTemplateDetailService
) {
    @GetMapping("/search")
    fun search(
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(serviceTemplateService.searchCommon(searchModel, pageable))

    @GetMapping("/{serviceTemplateId}")
    fun getById(@PathVariable serviceTemplateId: Long) = BaseResponse(serviceTemplateService.getById(serviceTemplateId))

    @GetMapping("/by-protocol")
    fun getBySpecialty(protocolId: Long) = BaseResponse(serviceTemplateService.getByProtocol(protocolId))

    @PostMapping
    fun createServiceTemplate(@RequestBody entity: ServiceTemplate): BaseResponse {
        return BaseResponse(serviceTemplateService.create(entity))
    }

    @PutMapping("/{serviceTemplateId}")
    fun updateServiceTemplate(
        @PathVariable serviceTemplateId: Long,
        @RequestBody entity: ServiceTemplate
    ): BaseResponse {
        return BaseResponse(serviceTemplateService.update(serviceTemplateId, entity))
    }

    @DeleteMapping("/{serviceTemplateId}")
    fun deleteServiceTemplate(@PathVariable serviceTemplateId: Long): BaseResponse {
        return BaseResponse(serviceTemplateService.deleteById(serviceTemplateId))
    }

    @GetMapping("/{serviceTemplateId}/details")
    fun getDetails(@PathVariable serviceTemplateId: Long) =
        BaseResponse(serviceTemplateDetailService.getByTemplate(serviceTemplateId))

    @PostMapping("/{serviceTemplateId}/details")
    fun saveDetails(
        @PathVariable serviceTemplateId: Long,
        @RequestBody serviceTemplateDetails: List<ServiceTemplateDetail>
    ) =
        BaseResponse(serviceTemplateDetailService.saveDetails(serviceTemplateId, serviceTemplateDetails))

    @GetMapping("/{serviceTemplateId}/prescribed")
    fun getPrescribedServices(@PathVariable serviceTemplateId: Long, priceTypeId: Long) =
        BaseResponse(serviceTemplateDetailService.getPrescribedService(serviceTemplateId, priceTypeId))
}
