package vn.vietlife.paymentservice.business.payment.service

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionException
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionNotFoundException
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionRequest
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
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

    //Đã có ràng buộc code duy nhất trong entity
    fun getOrCreate(
        code: String,
        refId: UUID,
        type: PaymentTransactionType,
        time: LocalDateTime,
        data: JsonNode? = null,
    ): Pair<PaymentTransaction, Boolean> {

        val existing = findByCodeOrRefId(code, refId)

        // 1. Chưa tồn tại → tạo mới
        if (existing == null) {
            val created = paymentTransactionRepository.save(
                PaymentTransaction(
                    code = code,
                    stockDocumentId = refId,
                    type = type,
                    status = PaymentTransactionStatus.PENDING,
                    time = time,
                    data = data,
                )
            )
            return created to true
        }

        // 2. Đã thành công → không cho phép
        if (existing.status == PaymentTransactionStatus.SUCCESS) {
            throw PaymentTransactionException(
                "alreadySuccess",
                "Giao dịch đã thành công"
            )
        }

        // 3. Đã tồn tại nhưng chưa success → update data
        existing.data = data
        val updated = paymentTransactionRepository.save(existing)

        return updated to false
    }


    fun findByCodeOrRefId(code: String, refId: UUID): PaymentTransaction? {
        return paymentTransactionRepository.findByCodeOrRefId(code, refId)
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
    ): PaymentTransaction {
        //Save payment transaction chính
        return this.paymentTransactionRepository.save(
            PaymentTransaction(
                code = generateCode(PaymentTransactionType.PHARMA),
                type = PaymentTransactionType.PHARMA,
                status = PaymentTransactionStatus.PENDING,
                time = LocalDateTime.now(),
                totalAmount = totalAmount,
                data = data
            )
        )
        //Save detail

    }

    fun createServiceTransaction(
        paymentTransaction: PaymentTransactionRequest,
    ): PaymentTransaction {
        return createServiceTransaction(
            totalAmount = paymentTransaction.totalAmount,
            data = paymentTransaction.data
        )
    }


}