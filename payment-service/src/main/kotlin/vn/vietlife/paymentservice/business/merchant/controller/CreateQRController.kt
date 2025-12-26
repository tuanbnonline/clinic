package vn.vietlife.paymentservice.business.merchant.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.service.QRService
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/create-qr")
class CreateQRController(
    private val qrService: QRService,
) {
    @PostMapping
    fun createQr(
        @RequestBody request: CreateQRRequest,
        @RequestParam(required = false) bankType: BankType = BankType.MB,
    ) =
        BaseResponse(this.qrService.createQr(request = request, bankType = bankType))


}