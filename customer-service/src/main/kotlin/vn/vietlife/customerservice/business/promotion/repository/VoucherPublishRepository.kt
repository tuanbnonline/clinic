package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherPublishRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherPublishProjection
import vn.vietlife.customerservice.business.promotion.entity.VoucherPublish

interface VoucherPublishRepository : JpaRepository<VoucherPublish, Long> {
    @Query(
        """
        select coalesce(max(vp.version),0) 
        from VoucherPublish vp
        where :#{#request.voucherId} = vp.voucherId and vp.isActive = true and vp.isDeleted = false 
    """
    )
    fun getCurrentVersionByVoucherId(request: VoucherPublishRequest): Long

    @Query(
        """
        select vp.*
        from voucher_publish vp
        where vp.voucher_id = :voucherId
    """, nativeQuery = true
    )
    fun findAllByVoucherId(voucherId: Long): MutableList<VoucherPublishProjection>
}