package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.promotion.entity.PromotionService

interface PromotionServiceRepository : JpaRepository<PromotionService, Long> {
    fun deleteAllByProgramId(programId: Long)
}