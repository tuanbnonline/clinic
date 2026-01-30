package vn.vietlife.customerservice.business.promotion.service

import org.springframework.data.domain.Page
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionUsageLogSearchResponseDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionUsageLogTotalResponseDTO
import vn.vietlife.customerservice.business.promotion.repository.PromotionProgramRepository
import java.math.BigDecimal
import java.util.*
import org.springframework.data.domain.Pageable
import vn.vietlife.customerservice.business.promotion.dto.projection.PromotionUsageLogSearchProjection
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionUsageLogSearchRequest
import vn.vietlife.customerservice.business.promotion.dto.response.toDto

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

    fun searchPromotionUsageLog(
        search: PromotionUsageLogSearchRequest,
        pageable: Pageable
    ): Page<PromotionUsageLogSearchResponseDTO> {

        return promotionProgramRepository.searchPromotionUsageLog(
            search,
            pageable)
            .map(PromotionUsageLogSearchProjection::toDto)
    }

}