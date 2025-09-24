package vn.vietlife.adminservice.business.protocol.controller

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
import vn.vietlife.adminservice.business.category.service.impl.ServiceService
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import vn.vietlife.adminservice.business.protocol.service.ServiceTemplateDetailService
import vn.vietlife.adminservice.business.protocol.service.ServiceTemplateService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
    fun getById(@PathVariable serviceTemplateId: UUID) = BaseResponse(serviceTemplateService.getById(serviceTemplateId))

    @GetMapping("/by-protocol")
    fun getBySpecialty(protocolId: UUID) = BaseResponse(serviceTemplateService.getByProtocol(protocolId))

    @PostMapping
    fun createServiceTemplate(@RequestBody entity: ServiceTemplate): BaseResponse {
        return BaseResponse(serviceTemplateService.create(entity))
    }

    @PutMapping("/{serviceTemplateId}")
    fun updateServiceTemplate(
        @PathVariable serviceTemplateId: UUID,
        @RequestBody entity: ServiceTemplate
    ): BaseResponse {
        return BaseResponse(serviceTemplateService.update(serviceTemplateId, entity))
    }

    @DeleteMapping("/{serviceTemplateId}")
    fun deleteServiceTemplate(@PathVariable serviceTemplateId: UUID): BaseResponse {
        return BaseResponse(serviceTemplateService.deleteById(serviceTemplateId))
    }

    @GetMapping("/{serviceTemplateId}/details")
    fun getDetails(@PathVariable serviceTemplateId: UUID) =
        BaseResponse(serviceTemplateDetailService.getByTemplate(serviceTemplateId))

    @PostMapping("/{serviceTemplateId}/details")
    fun saveDetails(
        @PathVariable serviceTemplateId: UUID,
        @RequestBody serviceTemplateDetails: List<ServiceTemplateDetail>
    ) =
        BaseResponse(serviceTemplateDetailService.saveDetails(serviceTemplateId, serviceTemplateDetails))

    @GetMapping("/{serviceTemplateId}/prescribed")
    fun getPrescribedServices(@PathVariable serviceTemplateId: UUID, registerTypeId: UUID) =
        BaseResponse(serviceTemplateDetailService.getPrescribedService(serviceTemplateId, registerTypeId))
}
