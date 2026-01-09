package vn.vietlife.paymentservice.business.merchant.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.request.RefundQRRequest
import vn.vietlife.paymentservice.business.merchant.service.PaymentTransactionService
import vn.vietlife.paymentservice.business.merchant.service.QRService
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/qr")
class CreateQRController(
    private val qrService: QRService,
    private val paymentTransactionService: PaymentTransactionService
) {
    @PostMapping("/create")
    fun createQr(
        @RequestBody request: CreateQRRequest,
        @RequestParam(required = false) bankType: BankType = BankType.MB,
    ) = BaseResponse(this.qrService.createQr(request = request, bankType = bankType))

    @PostMapping("/refund")
    fun refundQr(
        @RequestBody request: RefundQRRequest,
        @RequestParam(required = false) bankType: BankType = BankType.MB,
    ) = BaseResponse(this.qrService.refundQr(request = request, bankType = bankType))


    @GetMapping("/{paymentTransactionCode}/status")
    fun getStatus(@PathVariable paymentTransactionCode: String) = BaseResponse(
        paymentTransactionService.getPaymentTransactionByCode(paymentTransactionCode)
    )

}