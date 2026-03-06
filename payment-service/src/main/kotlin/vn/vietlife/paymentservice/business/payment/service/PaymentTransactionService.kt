package vn.vietlife.paymentservice.business.payment.service

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionNotFoundException
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionRequest
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionDetail
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionMethod
import vn.vietlife.paymentservice.business.payment.repository.PaymentTransactionDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.PaymentTransactionRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class PaymentTransactionService(
    private val paymentTransactionRepository: PaymentTransactionRepository,
    private val paymentTransactionDetailRepository: PaymentTransactionDetailRepository,
    private val paymentTransactionMethodService: PaymentTransactionMethodService,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
) {


    fun savePaymentTransaction(paymentTransaction: PaymentTransaction) =
        paymentTransactionRepository.save(paymentTransaction)

    fun getAllPaymentTransactions() = paymentTransactionRepository.findAll()

    fun getPaymentTransactionById(id: UUID) = paymentTransactionRepository.findById(id).orElseThrow {
        PaymentTransactionNotFoundException(
            "notFound", "Không tìm thấy giao dịch"
        )
    }

    fun getPaymentTransactionByCode(code: String) = paymentTransactionRepository.findByCode(code).orElseThrow {
        PaymentTransactionNotFoundException(
            "notFound", "Không tìm thấy giao dịch"
        )
    }

    fun generateCode(type: PaymentTransactionType): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = when (type) {
            PaymentTransactionType.SERVICE -> PaymentTransactionType.SERVICE.prefix
            PaymentTransactionType.PHARMA -> PaymentTransactionType.PHARMA.prefix
        }
        val tableName = when (type) {
            PaymentTransactionType.SERVICE -> "payment_transaction_service"
            PaymentTransactionType.PHARMA -> "payment_transaction_pharma"
        }
        val seq: String = "${jpaUtils.getCurrentSeqByTableName(tableName)}".padStart(4, '0')
        return "${fixCode}${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName(tableName)
        }
    }


    //Phân payment transaction mới
    fun createPharmaTransaction(
        stockDocumentId: UUID?,
        totalAmount: BigDecimal?,
        data: JsonNode?,
    ): PaymentTransaction {
        //Save payment transaction chính
        return this.paymentTransactionRepository.save(
            PaymentTransaction(
                code = generateCode(PaymentTransactionType.PHARMA),
                type = PaymentTransactionType.PHARMA,
                stockDocumentId = stockDocumentId,
                status = PaymentTransactionStatus.PENDING,
                time = LocalDateTime.now(),
                totalAmount = totalAmount,
                data = data
            )
        )
        //Save detail
    }

    fun createPharmaTransaction(
        paymentTransaction: PaymentTransactionRequest,
    ): PaymentTransaction {
        return createPharmaTransaction(
            stockDocumentId = paymentTransaction.stockDocumentId,
            totalAmount = paymentTransaction.totalAmount,
            data = paymentTransaction.data
        )
    }

    //Phân payment transaction mới
    fun createServiceTransaction(
        totalAmount: BigDecimal?,
        data: JsonNode?,
    ): List<PaymentTransactionMethod> {
        //Save payment transaction chính
        val paymentTransaction = PaymentTransaction().apply {
            code = generateCode(PaymentTransactionType.SERVICE)
            type = PaymentTransactionType.SERVICE
            status = PaymentTransactionStatus.PENDING
            time = LocalDateTime.now()
            this.totalAmount = totalAmount
            this.data = data
        }
        paymentTransactionRepository.save(paymentTransaction)

        //Save detail
        data?.get("registerServiceIds")
            ?.takeIf { it.isArray }
            ?.map { UUID.fromString(it.asText()) }
            ?.map { serviceId ->
                PaymentTransactionDetail().apply {
                    paymentTransactionId = paymentTransaction.id
                    this.serviceId = serviceId
                }
            }
            ?.let { paymentTransactionDetailRepository.saveAll(it) }

        //Save method
        val methods = data?.get("lstFeeMethodModel")
            ?.takeIf { it.isArray }
            ?.mapNotNull { node ->

                val methodType =
                    PaymentTransactionMethodType.valueOf(node.get("methodType").asText())
                val amountForMethod = BigDecimal(node.get("amount").asText())

                paymentTransaction.id?.let {
                    paymentTransactionMethodService.createTransactionMethod(
                        methodType,
                        it,
                        amountForMethod
                    )
                }
            } ?: emptyList()

        return methods

    }

    fun createPaymentTransactionByService(
        paymentTransaction: PaymentTransactionRequest,
    ): List<PaymentTransactionMethod> {
        return createServiceTransaction(
            totalAmount = paymentTransaction.totalAmount,
            data = paymentTransaction.data
        )
    }

    fun getPaymentTransactionByStockId(stockId: UUID): PaymentTransaction? {
        return paymentTransactionRepository.findByStockDocumentIdOrderByCreatedAtDesc(stockId)
    }

    fun handlePaymentTransactionAfterPayment(paymentTransactionId: UUID) {
        paymentTransactionMethodService.changePaymentTransactionMethodStatus(paymentTransactionId)
        handlePaymentTransaction(paymentTransactionId)
    }

    fun handlePaymentTransaction(paymentTransactionId: UUID) {
        val paymentTransaction = paymentTransactionRepository.getById(paymentTransactionId)
        paymentTransaction.status = PaymentTransactionStatus.SUCCESS
        paymentTransactionRepository.save(paymentTransaction)
    }
}