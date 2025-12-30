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
        select new vn.vietlife.customerservice.business.promotion.dto.response.PromotionVoucherResponse(pv,v.name)
        from PromotionVoucher pv
        left join Voucher v on v.id = pv.voucherId
        where pv.programId = :programId
    """
    )
    fun findByProgramId(programId: UUID): MutableList<PromotionVoucherResponse>

    @Query(
        """
        select pv
        from PromotionVoucher pv
         left join Voucher v on v.id = pv.voucherId
         left join VoucherSerial vs ON v.id = vs.voucherId
        where vs.serial = :serial
    """
    )
    fun findByVoucherSerial(serial: String): PromotionVoucher

}