package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.PromotionUsageLog
import vn.vietlife.paymentservice.business.payment.repository.PromotionUsageLogRepository
import java.util.*

@Service
class PromotionUsageLogService(
    private val promotionUsageLogRepository: PromotionUsageLogRepository,
) {
    fun deletePromotionUsageLogByRegisterIdAndPromotionIdId(registerId: UUID, promotionId: UUID): PromotionUsageLog? {
        return promotionUsageLogRepository.findFirstByPromotionId(promotionId)?.apply {
            isDeleted = true
            promotionUsageLogRepository.save(this)
        }
    }
}