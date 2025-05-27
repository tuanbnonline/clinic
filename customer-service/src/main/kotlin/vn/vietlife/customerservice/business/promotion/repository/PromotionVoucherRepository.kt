package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.promotion.entity.PromotionVoucher

interface PromotionVoucherRepository : JpaRepository<PromotionVoucher, Long> {
    fun deleteAllByProgramId(programId: Long)

}