package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.core.constant.payment.PaymentTransactionMethodStatus
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType.*
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.service.QRService
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionMethodRequest
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionMethod
import vn.vietlife.paymentservice.business.payment.repository.PaymentTransactionMethodRepository
import vn.vietlife.paymentservice.business.payment.repository.PaymentTransactionRepository
import vn.vietlife.paymentservice.integration.bank.enum.BankType
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Service
class PaymentTransactionMethodService(
    private val paymentTransactionMethodRepository: PaymentTransactionMethodRepository,
    private val qrService: QRService,
    private val paymentTransactionRepository: PaymentTransactionRepository,
) {

    fun getAllByPaymentTransactionId(paymentTransactionId: UUID): List<PaymentTransactionMethod> {
        return paymentTransactionMethodRepository.findAllByPaymentTransactionId(paymentTransactionId)
    }

    fun save(paymentTransactionMethod: PaymentTransactionMethod): PaymentTransactionMethod {
        return paymentTransactionMethodRepository.save(paymentTransactionMethod)
    }

    fun createCashMethod(paymentTransactionId: UUID, amount: BigDecimal): PaymentTransactionMethod {
        return save(
            PaymentTransactionMethod(
                paymentTransactionId = paymentTransactionId,
                amount = amount,
                methodType = PaymentTransactionMethodType.CASH,
                status = PaymentTransactionMethodStatus.CREATED,

                )
        )
    }

    fun createCardMethod(paymentTransactionId: UUID, amount: BigDecimal): PaymentTransactionMethod {
        return save(
            PaymentTransactionMethod(
                paymentTransactionId = paymentTransactionId,
                amount = amount,
                methodType = PaymentTransactionMethodType.CARD,
                status = PaymentTransactionMethodStatus.CREATED,

                )
        )
    }

    fun getByPaymentTransactionIdAndMethodType(
        paymentTransactionId: UUID,
        methodType: PaymentTransactionMethodType,
    ): MutableList<PaymentTransactionMethod> {
        return paymentTransactionMethodRepository.findAllByPaymentTransactionIdAndMethodType(
            paymentTransactionId,
            methodType
        )
    }

    fun createQrMethod(paymentTransactionId: UUID, amount: BigDecimal, bankType: BankType): PaymentTransactionMethod {
        val paymentTransaction = paymentTransactionRepository.findById(paymentTransactionId)
            .orElseThrow { RuntimeException("Payment transaction not found") }

        val qrCodeMethods =
            getByPaymentTransactionIdAndMethodType(paymentTransactionId, PaymentTransactionMethodType.QR)
        if (qrCodeMethods.isNotEmpty()) {
            throw RuntimeException("Đã tồn tại phương thức thanh toán này")
        }

        val qrResponse = qrService.createQr(
            bankType = bankType,
            request = CreateQRRequest(
                transactionAmount = amount,
                isUpdate = false,
                referenceLabelTime = LocalDateTime.now(),
                referenceLabelCode = paymentTransaction.code
            )
        )

        return save(
            PaymentTransactionMethod(
                paymentTransactionId = paymentTransactionId,
                amount = amount,
                methodType = PaymentTransactionMethodType.QR,
                status = PaymentTransactionMethodStatus.CREATED,
                qrCode = qrResponse.qrCode,
                expireAt = qrResponse.expireAt,
                referenceLabelCode = paymentTransaction.code,
                bankType = bankType
            )
        )
    }

    fun refreshQR(paymentTransactionId: UUID): PaymentTransactionMethod {
        val qrExist =
            getByPaymentTransactionIdAndMethodType(paymentTransactionId, PaymentTransactionMethodType.QR).run {
                if (this.size != 1) {
                    throw RuntimeException("Có hai lần thanh toán bằng QR")
                }
                this.first()
            }
        val now = LocalDateTime.now()
        val newQr = qrService.createQr(
            bankType = qrExist.bankType,
            request = CreateQRRequest(
                transactionAmount = qrExist.amount,
                isUpdate = true,
                referenceLabelTime = now,
                referenceLabelCode = qrExist.referenceLabelCode
            )
        )

        qrExist.apply {
            qrCode = newQr.qrCode
            expireAt = newQr.expireAt
            referenceLabelCode = qrExist.referenceLabelCode
            referenceLabelTime = now
        }
        return save(qrExist)
    }

    fun createTransactionMethod(
        methodType: PaymentTransactionMethodType,
        paymentTransactionId: UUID,
        amount: BigDecimal,
    ): PaymentTransactionMethod {
        return when (methodType) {
            QR -> createQrMethod(paymentTransactionId, amount, BankType.MB)
            CASH -> createCashMethod(paymentTransactionId, amount)
            CARD -> createCardMethod(paymentTransactionId, amount)
        }
    }

    fun createTransactionMethod(
        request: PaymentTransactionMethodRequest,
    ): PaymentTransactionMethod {
        return createTransactionMethod(
            paymentTransactionId = request.paymentTransactionId,
            amount = request.amount,
            methodType = request.methodType,
        )
    }

    fun deleteMethodById(paymentTransactionMethodId: UUID) {
        return paymentTransactionMethodRepository.deleteById(paymentTransactionMethodId)
    }
}