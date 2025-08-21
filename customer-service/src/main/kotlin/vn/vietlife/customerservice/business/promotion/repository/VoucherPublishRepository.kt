package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherPublishRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherPublishProjection
import vn.vietlife.customerservice.business.promotion.entity.VoucherPublish
import java.util.*

interface VoucherPublishRepository : JpaRepository<VoucherPublish, UUID> {
    @Query(
        """
        select coalesce(max(vp.version),0) 
        from VoucherPublish vp
        where :#{#request.voucherId} = vp.voucherId
    """
    )
    fun getCurrentVersionByVoucherId(request: VoucherPublishRequest): Long

    @Query(
        """
        select vp.*
        from hms.voucher_publish vp
        where vp.voucher_id = :voucherId
    """, nativeQuery = true
    )
    fun findAllByVoucherId(voucherId: UUID): MutableList<VoucherPublishProjection>
}