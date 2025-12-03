package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.entity.InvoiceFee
import java.util.*

@Repository
interface InvoiceFeeRepository : JpaRepository<InvoiceFee, UUID> {
}