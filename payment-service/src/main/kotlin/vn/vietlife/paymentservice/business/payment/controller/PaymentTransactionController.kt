package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionRequest
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentTransactionResponse
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionMethod
import vn.vietlife.paymentservice.business.payment.service.PaymentTransactionService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/payment-transaction")
class PaymentTransactionController(
    private val paymentTransactionService: PaymentTransactionService,
) {

    @PostMapping
    fun createPaymentTransactionByTypePharma(@RequestBody paymentTransaction: PaymentTransactionRequest): BaseResponse<PaymentTransaction> {
        return BaseResponse(
            paymentTransactionService.createPharmaTransaction(
                paymentTransaction
            )
        )
    }

    @PostMapping("services")
    fun createPaymentTransactionByTypeService(@RequestBody paymentTransaction: PaymentTransactionRequest): BaseResponse<List<PaymentTransactionMethod>> {
        return BaseResponse(paymentTransactionService.createPaymentTransactionByService(paymentTransaction))
    }

    @GetMapping("/get-by-stock-id")
    fun getPaymentTransactionByStockId(stockId: UUID): BaseResponse<PaymentTransaction> {
        return BaseResponse(
            paymentTransactionService.getPaymentTransactionByStockId(stockId),
        )
    }

    @GetMapping("/service")
    fun searchByTypeService(searchModel: PaymentTransactionSearchModel, pageable: Pageable) =
        BaseResponse(paymentTransactionService.getAllByTypeService(searchModel, pageable))

}