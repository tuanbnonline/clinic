package vn.vietlife.paymentservice.business.merchant.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paymentservice.business.merchant.entity.PaymentTransaction
import java.util.*

interface PaymentTransactionRepository : JpaRepository<PaymentTransaction, UUID> {
    fun findByCode(code: String): Optional<PaymentTransaction>

    fun findByCodeAndRefId(code: String, refId: UUID): PaymentTransaction?
}