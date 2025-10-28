package vn.vietlife.pharmaservice.business.pharmaStandard.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.SearchServicePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.ServicePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.service.ServicePharmaStandardService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*


@RestController
@RequestMapping("/api/v1/service-pharma-standard")
class ServicePharmaStandardController(
    private val servicePharmaStandardService: ServicePharmaStandardService,
) {
    @PostMapping
    fun createServicePharmaStandard(@Validated @RequestBody body: ServicePharmaStandardRequest) =
        BaseResponse(servicePharmaStandardService.createServicePharmaStandard(body))

    @PutMapping("/{id}")
    fun updateServicePharmaStandard(
        @PathVariable id: UUID,
        @Validated @RequestBody body: ServicePharmaStandardRequest,
    ) = BaseResponse(servicePharmaStandardService.updateServicePharmaStandard(id, body))

    @DeleteMapping("/{id}")
    fun deleteServicePharmaStandard(
        @PathVariable id: UUID,
    ) = BaseResponse(servicePharmaStandardService.deleteServicePharmaStandard(id))

    @GetMapping
    fun search(search: SearchServicePharmaStandardRequest, pageable: Pageable) =
        BaseResponse(servicePharmaStandardService.search(search, pageable))

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(servicePharmaStandardService.getByIdDetail(id))
}