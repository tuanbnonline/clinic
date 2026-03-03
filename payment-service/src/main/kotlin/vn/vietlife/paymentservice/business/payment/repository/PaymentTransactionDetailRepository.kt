package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransactionDetail
import java.util.*

interface PaymentTransactionDetailRepository : JpaRepository<PaymentTransactionDetail, UUID> {
}