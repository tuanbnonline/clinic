package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
import java.util.*

interface PaymentTransactionRepository : JpaRepository<PaymentTransaction, UUID> {
    fun findByCode(code: String): Optional<PaymentTransaction>
    fun findByStockDocumentIdOrderByCreatedAtDesc(stockDocumentId: UUID): PaymentTransaction?

}