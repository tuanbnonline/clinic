package vn.vietlife.paymentservice.business.payment.service

import com.fasterxml.jackson.databind.JsonNode
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionNotFoundException
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionRequest
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentTransactionResponse
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionDetail
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionMethod
import vn.vietlife.paymentservice.business.payment.repository.PaymentTransactionDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.PaymentTransactionMethodRepository
import vn.vietlife.paymentservice.business.payment.repository.PaymentTransactionRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import org.springframework.data.domain.PageImpl

@Service
@Transactional
class PaymentTransactionService(
    private val paymentTransactionRepository: PaymentTransactionRepository,
    private val paymentTransactionDetailRepository: PaymentTransactionDetailRepository,
    private val paymentTransactionMethodRepository: PaymentTransactionMethodRepository,
    private val paymentTransactionMethodService: PaymentTransactionMethodService,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val modelMapper: ModelMapper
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

//    fun createPaymentTransactionByService(
//        paymentTransaction: PaymentTransactionRequest,
//    ): List<PaymentTransactionMethod> {
//        return createServiceTransaction(
//            totalAmount = paymentTransaction.totalAmount,
//            data = paymentTransaction.data
//        )
//    }

    fun createPaymentTransactionByService(
        request: PaymentTransactionRequest,
    ): List<PaymentTransactionMethod> {
        val paymentTransaction = PaymentTransaction().apply {
            code = generateCode(PaymentTransactionType.SERVICE)
            type = PaymentTransactionType.SERVICE
            registerId = request.registerId
            status = PaymentTransactionStatus.PENDING
            time = LocalDateTime.now()
            this.totalAmount = request.totalAmount
            this.data = request.data
        }
        paymentTransactionRepository.save(paymentTransaction)

        //Save detail
        request.data?.get("registerServiceIds")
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
        val methods = request.data?.get("lstFeeMethodModel")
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

    fun getAllByTypeService(
        searchModel: PaymentTransactionSearchModel,
        pageable: Pageable
    ): Page<PaymentTransactionResponse> {
        searchModel.type = PaymentTransactionType.SERVICE
        searchModel.status = PaymentTransactionStatus.PENDING

        val lstPaymentTransactionPending = paymentTransactionRepository.findAllByTypeAndStatus(
            searchModel,
            pageable
        )

        val lstPaymentTransactionPendingIds = lstPaymentTransactionPending.content.map { it.paymentTransactionId!! }

        val transactionMethods = paymentTransactionMethodRepository.findAllByPaymentTransactionIdIn(lstPaymentTransactionPendingIds)
        val transactionMethodsGroupBy = transactionMethods.groupBy { it.paymentTransactionId!! }
        val paymentTransactions =
            lstPaymentTransactionPending.content.map {
                modelMapper.map(it, PaymentTransactionResponse::class.java).apply {
                    this@apply.paymentTransactionMethods = transactionMethodsGroupBy[it.paymentTransactionId]
                }
            }

        return PageImpl(paymentTransactions, lstPaymentTransactionPending.pageable, lstPaymentTransactionPending.totalElements)
    }
}