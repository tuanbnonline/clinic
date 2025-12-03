package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.projection.VoucherServicesProjection
import vn.vietlife.customerservice.business.promotion.entity.VoucherServices
import java.util.*

interface VoucherServicesRepository : JpaRepository<VoucherServices, UUID> {
    fun deleteAllByVoucherId(voucherId: UUID)

    @Query(
        """
        select vs.id           as id,
               v.code as voucherCode,
               vs.service_id   as serviceId,
               s.code   as serviceCode,
               s.name          as serviceName,
               sg.name         as serviceGroupName,
               vs.discount_amount         as discountAmount,
               vs.discount_percent         as discountPercent
        from hms.voucher_services vs
         left join system.sys_service s on s.id = vs.service_id and s.is_active = true and s.is_deleted = false
         left join hms.voucher v on vs.voucher_id = v.id 
         left join system.sys_service_group sg
                   on sg.id = s.service_group_id and sg.is_active = true and sg.is_deleted = false
        where vs.voucher_id = :voucherId
    """, nativeQuery = true
    )
    fun findAllByVoucherIdDetail(voucherId: UUID): List<VoucherServicesProjection>


}