package vn.vietlife.paymentservice.mb.controller

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.MBBankMerchantOrderUpdateRequest
import vn.vietlife.paymentservice.business.payment.dto.request.QrCodeRequest
import vn.vietlife.paymentservice.business.payment.dto.request.SyncTerminalNonOTPRequest
import vn.vietlife.paymentservice.business.payment.dto.response.MerchantOrderUpdateResponse
import vn.vietlife.paymentservice.business.payment.dto.response.QrCodeResponse


@RestController
@RequestMapping("/api/v1/mb-bank")
class MBController(
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    @PostMapping("notification-transaction")
    fun notificationTransaction(@RequestBody request: MBBankMerchantOrderUpdateRequest): MerchantOrderUpdateResponse {
        logger.info(request.toString())
        return MerchantOrderUpdateResponse("00", "")
    }

    @PostMapping("sync-terminal")
    fun syncTerminal(@RequestBody terminals: List<SyncTerminalNonOTPRequest>): MerchantOrderUpdateResponse {
        logger.info(terminals.toString())
        return MerchantOrderUpdateResponse("00", "")
    }

    @PostMapping("qr-code")
    fun createQrCode(@RequestBody request: QrCodeRequest): QrCodeResponse {
        logger.info(request.toString())
        return QrCodeResponse("1", "2","3","4","5","6","7")
    }
}