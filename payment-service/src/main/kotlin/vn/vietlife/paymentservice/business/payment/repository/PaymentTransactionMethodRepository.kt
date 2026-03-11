package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.core.constant.payment.PaymentTransactionMethodStatus
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionMethod
import java.util.*

interface PaymentTransactionMethodRepository : JpaRepository<PaymentTransactionMethod, UUID> {

    fun findAllByPaymentTransactionId(paymentTransactionId: UUID): List<PaymentTransactionMethod>
    fun findAllByPaymentTransactionIdAndMethodType(
        paymentTransactionId: UUID,
        methodType: PaymentTransactionMethodType,
    ): MutableList<PaymentTransactionMethod>


    fun deleteByIdAndStatusNot(
        id: UUID,
        status: PaymentTransactionMethodStatus,
    ): List<PaymentTransactionMethod>

    fun findAllByPaymentTransactionIdIn(transactionIds: List<UUID>): List<PaymentTransactionMethod>
}