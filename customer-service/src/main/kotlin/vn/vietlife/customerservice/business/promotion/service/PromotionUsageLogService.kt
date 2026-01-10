package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionUsageLogTotalResponseDTO
import vn.vietlife.customerservice.business.promotion.repository.PromotionProgramRepository
import java.math.BigDecimal
import java.util.*

@Service
class PromotionUsageLogService(
    private val promotionProgramRepository: PromotionProgramRepository,
) {
    fun getTotalAmount(promotionId: UUID): PromotionUsageLogTotalResponseDTO {
        val membershipHistoryTotalProjectionDTO = promotionProgramRepository.getTotalAmount(promotionId)

        return PromotionUsageLogTotalResponseDTO(
            totalPay = membershipHistoryTotalProjectionDTO.totalPay ?: BigDecimal.ZERO,
            totalDiscount = membershipHistoryTotalProjectionDTO.totalDiscount ?: BigDecimal.ZERO
        )
    }
}