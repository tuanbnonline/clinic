package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.promotion.entity.PromotionRegisterType

interface PromotionRegisterTypeRepository : JpaRepository<PromotionRegisterType, Long> {
    fun deleteAllByProgramId(programId: Long)
}