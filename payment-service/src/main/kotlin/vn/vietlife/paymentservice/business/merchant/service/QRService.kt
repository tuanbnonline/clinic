package vn.vietlife.paymentservice.business.merchant.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.response.CreateQRResponse
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.bank.qr.BankQrClientFactory

@Service
class QRService(
    private val qrClientFactory: BankQrClientFactory,
) {
    fun createQr(bankType: BankType = BankType.MB, request: CreateQRRequest): CreateQRResponse {
        if (request.feeId == null && request.feePharmaId == null) {
            throw RuntimeException("FeeId hoặc FeePharmaId không được đồng thời bằng null")
        }

        return qrClientFactory.get(bankType).createQr(request)
    }

}