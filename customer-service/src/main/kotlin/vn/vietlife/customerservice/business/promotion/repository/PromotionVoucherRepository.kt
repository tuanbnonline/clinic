package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionVoucherResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionVoucher

interface PromotionVoucherRepository : JpaRepository<PromotionVoucher, Long> {
    fun deleteAllByProgramId(programId: Long)

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.PromotionVoucherResponse(pv,v.name)
        from PromotionVoucher pv
        left join Voucher v on v.id = pv.voucherId
        where pv.programId = :programId
    """
    )
    fun findByProgramId(programId: Long): MutableList<PromotionVoucherResponse>

}