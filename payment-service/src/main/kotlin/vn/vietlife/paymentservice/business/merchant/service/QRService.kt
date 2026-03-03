package vn.vietlife.paymentservice.business.merchant.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.request.RefundQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.response.CreateQRResponse
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.bank.qr.BankQrClientFactory

@Service
class QRService(
    private val qrClientFactory: BankQrClientFactory,
) {
    @Transactional
    fun createQr(
        bankType: BankType = BankType.MB,
        request: CreateQRRequest,
    ): CreateQRResponse {

        return qrClientFactory.get(bankType).createQr(request)
    }


    fun refundQr(bankType: BankType = BankType.MB, request: RefundQRRequest): CreateQRResponse {

        return qrClientFactory.get(bankType).refundQr(request)
    }

}