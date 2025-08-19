package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.promotion.entity.VoucherHistory
import java.util.*

@Repository
interface VoucherHistoryRepository: JpaRepository<VoucherHistory, UUID> {
}