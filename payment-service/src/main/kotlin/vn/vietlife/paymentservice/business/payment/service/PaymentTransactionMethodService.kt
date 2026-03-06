package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionMethodStatus
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType.*
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.paymentservice.business.merchant.dto.request.CreateQRRequest
import vn.vietlife.paymentservice.business.merchant.service.QRService
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionMethodRequest
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionMethod
import vn.vietlife.paymentservice.business.payment.exception.PaymentTransactionMethodInvalidException
import vn.vietlife.paymentservice.business.payment.exception.PaymentTransactionMethodNotFoundException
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
                methodType = CASH,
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
        val now = LocalDateTime.now()
        val qrResponse = qrService.createQr(
            bankType = bankType,
            request = CreateQRRequest(
                transactionAmount = amount,
                isUpdate = false,
                referenceLabelTime = now,
                referenceLabelCode = paymentTransaction.code
            )
        )

        return save(
            PaymentTransactionMethod(
                paymentTransactionId = paymentTransactionId,
                amount = amount,
                methodType = QR,
                status = PaymentTransactionMethodStatus.PENDING,
                qrCode = qrResponse.qrCode,
                expireAt = qrResponse.expireAt,
                referenceLabelCode = paymentTransaction.code,
                referenceLabelTime = now,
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
            bankType = qrExist.bankType!!,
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
        //Ktra xem có hình thức này chưa
        if (getByPaymentTransactionIdAndMethodType(paymentTransactionId, methodType).isNotEmpty()) {
            throw PaymentTransactionMethodInvalidException(
                "duplicateMethodType",
                "Đã tồn tại hình thức thanh toán cho giao dịch này"
            )
        }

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

    fun completeMethodById(paymentTransactionMethodId: UUID): PaymentTransactionMethod {
        return paymentTransactionMethodRepository.findById(paymentTransactionMethodId).orElseThrow {
            RuntimeException("Payment transaction method not found")
        }.apply {
            status = PaymentTransactionMethodStatus.SUCCESS
            save(this)
        }.also {
            changePaymentTransactionStatus(it.paymentTransactionId!!)
        }
    }

    fun changePaymentTransactionStatus(paymentTransactionId: UUID) {
        val paymentTransaction = paymentTransactionRepository.findById(paymentTransactionId).get()
        val totalAmountCal = getAllByPaymentTransactionId(paymentTransactionId)
            .sumOf { it.amount ?: BigDecimal.ZERO }
        if (totalAmountCal > BigDecimal.ZERO) {
            paymentTransaction.status = PaymentTransactionStatus.PARTIAL
        }

        if ((paymentTransaction.totalAmount ?: BigDecimal.ZERO) <= totalAmountCal) {
            paymentTransaction.status = PaymentTransactionStatus.SUCCESS
        }
        paymentTransactionRepository.save(paymentTransaction)
    }

    fun getPaymentMethodStatus(paymentTransactionMethodId: UUID): PaymentTransactionMethodStatus {
        return paymentTransactionMethodRepository.findById(paymentTransactionMethodId).orElseThrow {
            PaymentTransactionMethodNotFoundException(
                "notFound",
                "Không tìm thấy giao dịch "
            )
        }.status
    }

    @Transactional
    fun changePaymentTransactionMethodStatus(paymentTransactionId: UUID) {
        val methods = paymentTransactionMethodRepository
            .findAllByPaymentTransactionId(paymentTransactionId)

        methods.forEach {
            it.status = PaymentTransactionMethodStatus.SUCCESS
        }

        paymentTransactionMethodRepository.saveAll(methods)
    }
}