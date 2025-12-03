package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.entity.InvoiceLog
import java.util.*

@Repository
interface InvoiceLogRepository : JpaRepository<InvoiceLog, UUID> {
}