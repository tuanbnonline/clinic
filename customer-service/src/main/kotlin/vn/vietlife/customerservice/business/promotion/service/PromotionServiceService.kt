package vn.vietlife.customerservice.business.promotion.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionServiceProjection
import vn.vietlife.customerservice.business.promotion.entity.PromotionService
import vn.vietlife.customerservice.business.promotion.repository.PromotionServiceRepository
import java.util.*

@Service
@Transactional
class PromotionServiceService(
    private val promotionServiceRepository: PromotionServiceRepository
) {
    fun savePromotionServices(programId: UUID, services: List<PromotionService>): List<PromotionService> {
        deletePromotionService(programId)
        return services.map {
            PromotionService(
                programId = programId,
                serviceId = it.serviceId,
                serviceGroupId = it.serviceGroupId,
                discountRate = it.discountRate,
                discountValue = it.discountValue,
            )
        }.run {
            promotionServiceRepository.saveAll(this)
        }
    }

    fun deletePromotionService(programId: UUID) {
        promotionServiceRepository.deleteAllByProgramId(programId)
    }

    fun findAllByProgramId(programId: UUID, pageable: Pageable): Page<PromotionServiceProjection> {
        return promotionServiceRepository.findAllByProgramId(programId, pageable)
    }


}