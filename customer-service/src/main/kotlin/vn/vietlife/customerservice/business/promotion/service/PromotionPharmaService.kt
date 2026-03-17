package vn.vietlife.customerservice.business.promotion.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionPharmaProjection
import vn.vietlife.customerservice.business.promotion.entity.PromotionPharma
import vn.vietlife.customerservice.business.promotion.repository.PromotionPharmaRepository
import java.util.*

@Service
@Transactional
class PromotionPharmaService(
    private val promotionPharmaRepository: PromotionPharmaRepository,
) {
    fun savePromotionPharmas(programId: UUID, pharmas: List<PromotionPharma>): List<PromotionPharma> {
        deletePromotionPharma(programId)
        return pharmas.map {
            PromotionPharma(
                programId = programId,
                pharmaId = it.pharmaId,
                pharmaGroupId = it.pharmaGroupId,
                discountRate = it.discountRate,
            )
        }.run {
            promotionPharmaRepository.saveAll(this)
        }
    }

    fun deletePromotionPharma(programId: UUID) {
        promotionPharmaRepository.deleteAllByProgramId(programId)
    }

    fun findAllByProgramId(programId: UUID, pageable: Pageable): Page<PromotionPharmaProjection> {
        return promotionPharmaRepository.findAllByProgramId(programId, pageable)
    }


}