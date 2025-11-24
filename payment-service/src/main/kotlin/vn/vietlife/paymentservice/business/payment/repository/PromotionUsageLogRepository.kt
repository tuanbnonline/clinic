package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paymentservice.business.payment.entity.PromotionUsageLog
import java.util.*

interface PromotionUsageLogRepository : JpaRepository<PromotionUsageLog, UUID> {
    fun findFirstByPromotionId(promotionId: UUID): PromotionUsageLog?
}