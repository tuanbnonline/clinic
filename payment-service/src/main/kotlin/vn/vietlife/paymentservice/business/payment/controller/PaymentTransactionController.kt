package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionRequest
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
import vn.vietlife.paymentservice.business.payment.service.PaymentTransactionService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/payment-transaction")
class PaymentTransactionController(
    private val paymentTransactionService: PaymentTransactionService,
) {

    @PostMapping
    fun createPaymentTransaction(@RequestBody paymentTransaction: PaymentTransactionRequest): BaseResponse<PaymentTransaction> {
        return BaseResponse(
            when (paymentTransaction.type) {
                PaymentTransactionType.SERVICE -> paymentTransactionService.createPaymentTransactionByService(
                    paymentTransaction
                )

                PaymentTransactionType.PHARMA -> paymentTransactionService.createPharmaTransaction(
                    paymentTransaction
                )
            }
        )
    }
}