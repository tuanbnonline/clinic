package vn.vietlife.paymentservice.business.merchant.controller

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.merchant.service.MerchantOrderUpdateService
import vn.vietlife.paymentservice.business.payment.dto.response.MerchantOrderUpdateResponse
import vn.vietlife.paymentservice.integration.mb.dto.request.MBBankMerchantOrderUpdateRequest


@RestController
@RequestMapping("/api/v1/mb-bank")
class MBController(
    private val merchantOrderUpdateService: MerchantOrderUpdateService,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @PostMapping("merchant-order-update")
    fun notificationTransaction(@RequestBody request: MBBankMerchantOrderUpdateRequest): MerchantOrderUpdateResponse {
        logger.info(request.toString())
        return merchantOrderUpdateService.updateOrder(request)
    }

//    @PostMapping("sync-terminal")
//    fun syncTerminal(@RequestBody terminals: List<SyncTerminalNonOTPRequest>): MerchantOrderUpdateResponse {
//        logger.info(terminals.toString())
//        return MerchantOrderUpdateResponse("00", "")
//    }
//
//    @PostMapping("qr-code")
//    fun createQrCode(@RequestBody request: Map<String,Any>): QrCodeResponse {
//        logger.info(request.toString())
//        return QrCodeResponse("1", "2","3","4","5","6","7")
//    }
}