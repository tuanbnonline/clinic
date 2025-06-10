package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.CancelVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.service.VoucherService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/vouchers")
class VoucherController(
    private val voucherService: VoucherService
) {
    @PostMapping
    fun create(@RequestBody request: VoucherRequest): BaseResponse {
        return BaseResponse(voucherService.create(request))
    }

    @PutMapping("/{code}")
    fun update(@PathVariable code: String, @RequestBody request: VoucherRequest): BaseResponse {
        return BaseResponse(voucherService.update(code, request))
    }

    @GetMapping("/{code}/details")
    fun getByCodeDetail(@PathVariable code: String): BaseResponse {
        return BaseResponse(voucherService.getByCodeDetail(code))
    }

    @GetMapping("/{code}")
    fun getByCode(@PathVariable code: String): BaseResponse {
        return BaseResponse(voucherService.getByCode(code))
    }

    @GetMapping
    fun search(search: SearchVoucherRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(voucherService.search(search, pageable))
    }

    @GetMapping("/search-details")
    fun searchDetails(search: SearchVoucherRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(voucherService.searchDetail(search, pageable))
    }

    @DeleteMapping("/{code}")
    fun deleteByCode(@PathVariable code: String): BaseResponse {
        return BaseResponse(voucherService.deleteByCode(code))
    }

    @PostMapping("/issue")
    fun issueVoucher(@RequestBody request: VoucherSerialRequest): BaseResponse {
        return BaseResponse(voucherService.issueVoucher(request))
    }

    @PostMapping("/cancel")
    fun cancelVoucher(@RequestBody request: CancelVoucherRequest): BaseResponse {
        return BaseResponse(voucherService.cancelVoucher(request))
    }
}