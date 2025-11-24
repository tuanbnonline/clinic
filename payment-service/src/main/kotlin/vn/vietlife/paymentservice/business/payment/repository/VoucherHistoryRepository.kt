package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.entity.VoucherHistory
import java.util.*

@Repository
interface VoucherHistoryRepository : JpaRepository<VoucherHistory, UUID> {
    fun findFirstByRegisterIdAndVoucherSerialId(registerId: UUID, voucherSerialId: UUID): VoucherHistory?
}