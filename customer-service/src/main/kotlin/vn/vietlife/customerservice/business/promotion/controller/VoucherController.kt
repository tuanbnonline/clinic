package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
    private val voucherService: VoucherService
) {
    @PostMapping
    fun create(@RequestBody request: VoucherRequest): BaseResponse {
        return BaseResponse(voucherService.create(request))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody request: VoucherRequest): BaseResponse {
        return BaseResponse(voucherService.update(id, request))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(voucherService.getByIdDetail(id))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(voucherService.getById(id))
    }

    @GetMapping
    fun search(search: SearchVoucherRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(voucherService.search(search, pageable))
    }

    @GetMapping("/search-details")
    fun searchDetails(search: SearchVoucherRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(voucherService.searchDetail(search, pageable))
    }

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(voucherService.deleteById(id))
    }

    @PostMapping("/issue")
    fun issueVoucher(@RequestBody request: VoucherPublishRequest): BaseResponse {
        return BaseResponse(voucherService.issueVoucher(request))
    }

    @PostMapping("/cancel")
    fun cancelVoucher(@RequestBody request: CancelVoucherRequest): BaseResponse {
        return BaseResponse(voucherService.cancelVoucher(request))
    }
}