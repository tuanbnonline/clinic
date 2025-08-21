package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionVoucherResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionVoucher
import java.util.*

interface PromotionVoucherRepository : JpaRepository<PromotionVoucher, UUID> {
    fun deleteAllByProgramId(programId: UUID)

    @Query(
        """
        SELECT new vn.vietlife.customerservice.business.promotion.dto.response.PromotionVoucherResponse(pv,v.name)
        FROM PromotionVoucher pv
        LEFT JOIN Voucher v ON v.id = pv.voucherId
        WHERE pv.programId = :programId
    """
    )
    fun findByProgramId(programId: UUID): MutableList<PromotionVoucherResponse>

}