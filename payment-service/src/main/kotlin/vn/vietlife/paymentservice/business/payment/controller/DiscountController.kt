package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.DiscountSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.discount.DiscountRequest
import vn.vietlife.paymentservice.business.payment.service.FeeDiscountService
import vn.vietlife.utils.feign.dto.request.payment.DeleteByRegisterPolicy
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-discount")
class DiscountController(
    private val feeDiscountService: FeeDiscountService,
) {

    @PostMapping("")
    fun createFeeDiscount(
        @RequestBody feeDiscountRequestDTO: FeeDiscountRequestDTO?,
    ) = BaseResponse(feeDiscountService.createFeeDiscount(feeDiscountRequestDTO))

    @GetMapping("{registerId}")
    fun getLstFeeDiscountByRegisterId(
        @PathVariable registerId: UUID,
        @RequestParam isPayment: Boolean,
        pageable: Pageable,
    ) = BaseResponse(feeDiscountService.getLstFeeDiscountByRegisterId(registerId, isPayment, pageable))

    @GetMapping("/{registerId}/register-service")
    fun getLstRegisterServiceByRegisterId(@PathVariable registerId: UUID, pageable: Pageable) =
        BaseResponse(feeDiscountService.getLstRegisterServiceByRegisterId(registerId, pageable))

    @PostMapping("/save-list-fee-discount")
    fun saveLstFeeDiscount(
        @RequestBody request: DiscountRequest?,
    ) = BaseResponse(feeDiscountService.saveLstFeeDiscount(request))

    @GetMapping("/{registerId}/register-policy")
    fun getLstRegisterPolicyByRegisterId(@PathVariable registerId: UUID) =
        BaseResponse(feeDiscountService.getLstRegisterPolicyByRegisterId(registerId))

    @GetMapping("")
    fun search(
        search: DiscountSearchModel?, pageable: Pageable,
    ) = BaseResponse(feeDiscountService.search(search, pageable))

    @PutMapping("{id}/delete")
    fun delete(
        @PathVariable id: UUID,
    ) = BaseResponse(feeDiscountService.delete(id))

    @DeleteMapping("/delete-by-register-policy")
    fun deleteByDiscountRefIdNotAndRegisterId(@RequestBody request: DeleteByRegisterPolicy) =
        BaseResponse(feeDiscountService.deleteByDiscountRefIdNotAndRegisterId(request))

    @PostMapping("/save-fee-discounts")
    fun saveFeeDiscounts(
        @RequestBody request: List<DiscountRequest>,
    ) = BaseResponse(feeDiscountService.saveFeeDiscounts(request))
}