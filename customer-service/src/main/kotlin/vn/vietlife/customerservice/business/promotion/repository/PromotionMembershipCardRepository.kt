package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.promotion.entity.PromotionMembership

interface PromotionMembershipCardRepository : JpaRepository<PromotionMembership, Long> {
    fun deleteAllByProgramId(programId: Long)

}