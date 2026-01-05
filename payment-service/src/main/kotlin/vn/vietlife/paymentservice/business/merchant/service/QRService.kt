package vn.vietlife.paymentservice.business.merchant.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.request.RefundQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.response.CreateQRResponse
import vn.vietlife.paymentservice.business.merchant.entity.PaymentTransaction
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.bank.qr.BankQrClientFactory
import java.time.LocalDateTime

@Service
@Transactional
class QRService(
    private val qrClientFactory: BankQrClientFactory,
    private val paymentTransactionService: PaymentTransactionService,
) {
    fun createQr(bankType: BankType = BankType.MB, request: CreateQRRequest): CreateQRResponse {
        val paymentTransactionType = when {
            request.feeId == null && request.feePharmaId == null ->
                throw RuntimeException("FeeId và FeePharmaId không được đồng thời bằng null")

            request.feeId != null && request.feePharmaId != null ->
                throw RuntimeException("FeeId và FeePharmaId không được đồng thời khác null")

            request.feePharmaId != null -> PaymentTransactionType.PHARMA

            else -> PaymentTransactionType.SERVICE
        }
        val now = LocalDateTime.now()

        val paymentTransaction = PaymentTransaction(
            refId = request.feeId ?: request.feePharmaId,
            type = paymentTransactionType,
            status = PaymentTransactionStatus.INIT,
            time = now,
        )
        paymentTransactionService.savePaymentTransaction(
            paymentTransaction,
        )

        return qrClientFactory.get(bankType).createQr(request.apply {
            referenceLabelCode = paymentTransaction.code
            referenceLabelTime = now
        }).also {
            paymentTransaction.status = PaymentTransactionStatus.PENDING
            paymentTransactionService.savePaymentTransaction(
                paymentTransaction,
            )
        }
    }


    fun refundQr(bankType: BankType = BankType.MB, request: RefundQRRequest): CreateQRResponse {
        paymentTransactionService.getPaymentTransactionByCode(request.referenceLabelCode).apply {
            status = PaymentTransactionStatus.REFUNDING
            paymentTransactionService.savePaymentTransaction(this)
        }
        return qrClientFactory.get(bankType).refundQr(request)
    }

}