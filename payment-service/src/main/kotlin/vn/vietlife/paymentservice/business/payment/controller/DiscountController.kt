package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.DiscountSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.discount.DiscountRequest
import vn.vietlife.paymentservice.business.payment.service.FeeDiscountService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-discount")
class DiscountController(
    private val feeDiscountService: FeeDiscountService
) {

    @PostMapping("")
    fun createFeeDiscount(
        @RequestBody feeDiscountRequestDTO: FeeDiscountRequestDTO?
    ): BaseResponse {
        return BaseResponse(feeDiscountService.createFeeDiscount(feeDiscountRequestDTO))
    }

    @GetMapping("{registerId}")
    fun getLstFeeDiscountByRegisterId(
        @PathVariable registerId: UUID,
        @RequestParam isPayment: Boolean,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeDiscountService.getLstFeeDiscountByRegisterId(registerId, isPayment, pageable))
    }

    @GetMapping("/{registerId}/register-service")
    fun getLstRegisterServiceByPatientId(@PathVariable registerId: UUID): BaseResponse {
        return BaseResponse(feeDiscountService.getLstRegisterServiceByRegisterId(registerId))
    }

    @PostMapping("/save-list-fee-discount")
    fun saveLstFeeDiscount(
        @RequestBody request: DiscountRequest?
    ): BaseResponse {
        return BaseResponse(feeDiscountService.saveLstFeeDiscount(request))
    }

    @GetMapping("/{registerId}/register-policy")
    fun getLstRegisterPolicyByRegisterId(@PathVariable registerId: UUID): BaseResponse {
        return BaseResponse(feeDiscountService.getLstRegisterPolicyByRegisterId(registerId))
    }

    @GetMapping("")
    fun search(
        search: DiscountSearchModel?, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeDiscountService.search(search, pageable))
    }
}