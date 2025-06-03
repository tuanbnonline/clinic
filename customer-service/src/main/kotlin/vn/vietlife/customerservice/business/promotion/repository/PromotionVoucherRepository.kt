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
            left join (
                select v1.code as code, min(v1.version) AS max_version
                from Voucher v1
                group by v1.code
            ) v_max on pv.voucherCode = v_max.code
        left join Voucher v on v.code = v_max.code and v.version = v_max.max_version
        where pv.programId = :programId
    """
    )
    fun findByProgramId(programId: Long): MutableList<PromotionVoucherResponse>

}