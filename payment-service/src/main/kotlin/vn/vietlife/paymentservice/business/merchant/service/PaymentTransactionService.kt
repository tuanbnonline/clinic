package vn.vietlife.paymentservice.business.merchant.service

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.entity.PaymentTransaction
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionException
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionNotFoundException
import vn.vietlife.paymentservice.business.merchant.repository.PaymentTransactionRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class PaymentTransactionService(
    private val paymentTransactionRepository: PaymentTransactionRepository,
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
                    refId = refId,
                    type = type,
                    status = PaymentTransactionStatus.CREATED,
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


}