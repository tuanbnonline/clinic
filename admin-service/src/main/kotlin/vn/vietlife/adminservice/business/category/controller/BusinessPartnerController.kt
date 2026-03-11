package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.BusinessPartnerRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchBusinessPartnerRequest
import vn.vietlife.adminservice.business.category.dto.response.BusinessPartnerResponse
import vn.vietlife.adminservice.business.category.service.BusinessPartnerService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/business-partner")
class BusinessPartnerController(
    private val businessPartnerService: BusinessPartnerService,
) {
    @GetMapping
    fun getAll(
        search: SearchBusinessPartnerRequest,
        pageable: Pageable,
    ): BaseResponse<Page<BusinessPartnerResponse>> {
        return BaseResponse(businessPartnerService.getAll(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(businessPartnerService.getByIdDetail(id))

    @PostMapping
    fun create(@RequestBody request: BusinessPartnerRequest) = BaseResponse(businessPartnerService.create(request))

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: UUID,
        @RequestBody request: BusinessPartnerRequest,
    ) = BaseResponse(businessPartnerService.update(id, request))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): BaseResponse<Unit> {
        return BaseResponse(
            businessPartnerService.delete(id)
        )
    }

}