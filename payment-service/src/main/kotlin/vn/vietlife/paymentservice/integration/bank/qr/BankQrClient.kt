package vn.vietlife.paymentservice.integration.bank.qr

import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.request.RefundQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.response.CreateQRResponse
import vn.vietlife.paymentservice.integration.bank.enum.BankType

interface BankQrClient {
    fun getBankType(): BankType = BankType.MB

    fun createQr(request: CreateQRRequest): CreateQRResponse
    fun refundQr(request: RefundQRRequest): CreateQRResponse
}