package vn.vietlife.customerservice.business.saleline.controller

import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
import vn.vietlife.customerservice.business.saleline.dto.request.CreateSaleLineRequest
import vn.vietlife.customerservice.business.saleline.dto.request.SearchSaleLineRequest
import vn.vietlife.customerservice.business.saleline.dto.request.SearchViewEmployeeRequest
import vn.vietlife.customerservice.business.saleline.dto.request.UpdateSaleLineRequest
import vn.vietlife.customerservice.business.saleline.service.SaleLineService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/sale-line")
class SaleLineController(
    private val saleLineService: SaleLineService
) {

    @PostMapping
    fun create(@Valid @RequestBody request: CreateSaleLineRequest) = BaseResponse(saleLineService.create(request))

    @GetMapping
    fun search(request: SearchSaleLineRequest, pageable: Pageable)
        = BaseResponse(saleLineService.search(request, pageable))

    @GetMapping("/manager/{managerId}/{type}")
    fun viewEmployee(@PathVariable managerId: UUID?, @PathVariable type: UUID?, search: SearchViewEmployeeRequest, pageable: Pageable)
        = BaseResponse(saleLineService.viewEmployee(managerId, type, search, pageable))

    @PatchMapping("/{id}")
    fun update(@PathVariable id: UUID, @Valid @RequestBody request: UpdateSaleLineRequest)
        = BaseResponse(saleLineService.update(id, request))

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID) = BaseResponse(saleLineService.deleteById(id))

    @PutMapping("/{id}")
    fun addEmployee(@PathVariable id: UUID,
                    @RequestBody request: Set<UUID>,
    ) = BaseResponse(saleLineService.addEmployee(id, request))

    @GetMapping("/export")
    fun export(searchModel: SearchMembershipCardDTO, response: HttpServletResponse) =
        saleLineService.exportJdbcStreaming(searchModel, response)
}