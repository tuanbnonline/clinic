package vn.vietlife.customerservice.business.promotion.controller

import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.CancelVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherPublishRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherRequest
import vn.vietlife.customerservice.business.promotion.service.VoucherService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/vouchers")
class VoucherController(
    private val voucherService: VoucherService,
) {
    @PostMapping
    fun create(@Valid @RequestBody request: VoucherRequest) = BaseResponse(voucherService.create(request))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Valid @RequestBody request: VoucherRequest) =
        BaseResponse(voucherService.update(id, request))

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(voucherService.getByIdDetail(id))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(voucherService.getById(id))

    @GetMapping
    fun search(search: SearchVoucherRequest, pageable: Pageable) = BaseResponse(voucherService.search(search, pageable))

    @GetMapping("/search-details")
    fun searchDetails(search: SearchVoucherRequest, pageable: Pageable) =
        BaseResponse(voucherService.searchDetail(search, pageable))

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID) = BaseResponse(voucherService.deleteById(id))

    @PostMapping("/issue")
    fun issueVoucher(@RequestBody request: VoucherPublishRequest) = BaseResponse(voucherService.issueVoucher(request))

    @PostMapping("/cancel")
    fun cancelVoucher(@RequestBody request: CancelVoucherRequest) = BaseResponse(voucherService.cancelVoucher(request))

    @GetMapping("/search-details/export")
    fun export(search: SearchVoucherRequest, response: HttpServletResponse) =
        voucherService.exportJdbcStreaming(search, response)
}