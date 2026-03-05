package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.core.constant.payment.PaymentTransactionMethodStatus
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionMethodRequest
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionMethod
import vn.vietlife.paymentservice.business.payment.service.PaymentTransactionMethodService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/payment-transaction-method")
class PaymentTransactionMethodController(
    private val paymentTransactionMethodService: PaymentTransactionMethodService,
) {

    @PostMapping
    fun createTransactionMethod(@RequestBody request: PaymentTransactionMethodRequest): BaseResponse<PaymentTransactionMethod> {
        return BaseResponse(paymentTransactionMethodService.createTransactionMethod(request))
    }

    @DeleteMapping("/{paymentTransactionMethodId}")
    fun deleteTransactionMethod(@PathVariable paymentTransactionMethodId: UUID): BaseResponse<Unit> {
        return BaseResponse(paymentTransactionMethodService.deleteMethodById(paymentTransactionMethodId))
    }

    @GetMapping
    fun getAllTransactionMethods(@RequestParam paymentTransactionId: UUID): BaseResponse<List<PaymentTransactionMethod>> {
        return BaseResponse(paymentTransactionMethodService.getAllByPaymentTransactionId(paymentTransactionId = paymentTransactionId))
    }

    @PostMapping("/{paymentTransactionMethodId}/complete")
    fun completeTransactionMethod(@PathVariable paymentTransactionMethodId: UUID): BaseResponse<PaymentTransactionMethod> {
        return BaseResponse(paymentTransactionMethodService.completeMethodById(paymentTransactionMethodId))
    }

    @PostMapping("/{paymentTransactionId}/refresh-qr")
    fun refreshQR(@PathVariable paymentTransactionId: UUID): BaseResponse<PaymentTransactionMethod> {
        return BaseResponse(paymentTransactionMethodService.refreshQR(paymentTransactionId))
    }

    @GetMapping("/{paymentTransactionMethodId}/status")
    fun getPaymentMethodStatus(@PathVariable paymentTransactionMethodId: UUID): BaseResponse<PaymentTransactionMethodStatus> {
        return BaseResponse(paymentTransactionMethodService.getPaymentMethodStatus(paymentTransactionMethodId))
    }




}