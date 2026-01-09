package vn.vietlife.paymentservice.business.merchant.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.request.RefundQRRequest
import vn.vietlife.paymentservice.business.merchant.dto.response.CreateQRResponse
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import vn.vietlife.paymentservice.integration.bank.qr.BankQrClientFactory
import java.time.LocalDateTime

@Service
class QRService(
    private val qrClientFactory: BankQrClientFactory,
    private val paymentTransactionService: PaymentTransactionService,
) {
    @Transactional
    fun createQr(
        bankType: BankType = BankType.MB,
        request: CreateQRRequest
    ): CreateQRResponse {
        val paymentTransactionType = when {
            request.feeId == null && request.psdId == null ->
                throw RuntimeException("FeeId và FeePharmaId không được đồng thời bằng null")

            request.feeId != null && request.psdId != null ->
                throw RuntimeException("FeeId và FeePharmaId không được đồng thời khác null")

            request.psdId != null -> PaymentTransactionType.PHARMA
            else -> PaymentTransactionType.SERVICE
        }

        val now = LocalDateTime.now()
        val code = request.referenceLabelCode
            ?: paymentTransactionService.generateCode(paymentTransactionType)

        val (paymentTransaction, isCreate) =
            paymentTransactionService.getOrCreate(
                code = code,
                refId = request.feeId ?: request.psdId!!,
                type = paymentTransactionType,
                time = now,
                data = request.data,
            )

        request.isUpdate = !isCreate

        val qrResponse = qrClientFactory.get(bankType).createQr(
            request.copy(
                referenceLabelCode = paymentTransaction.code,
                referenceLabelTime = now
            )
        )

        paymentTransaction.status = PaymentTransactionStatus.PENDING
        paymentTransactionService.savePaymentTransaction(paymentTransaction)

        return qrResponse
    }


    fun refundQr(bankType: BankType = BankType.MB, request: RefundQRRequest): CreateQRResponse {
        paymentTransactionService.getPaymentTransactionByCode(request.referenceLabelCode).apply {
            status = PaymentTransactionStatus.REFUNDING
            paymentTransactionService.savePaymentTransaction(this)
        }
        return qrClientFactory.get(bankType).refundQr(request)
    }

}