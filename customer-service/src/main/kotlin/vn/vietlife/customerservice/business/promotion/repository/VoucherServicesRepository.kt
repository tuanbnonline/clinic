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
        SELECT vs.id           as id,
               vs.voucher_code AS voucherCode,
               vs.service_id   as serviceId,
               s.code   as serviceCode,
               s.name          as serviceName,
               sg.name         as serviceGroupName
        FROM hms.voucher_services vs
         LEFT JOIN system.sys_service s ON s.id = vs.service_id AND s.is_active = true AND s.is_deleted = false
         LEFT JOIN system.sys_service_group sg
                   ON sg.id = s.service_group_id AND sg.is_active = true AND sg.is_deleted = false
        WHERE vs.voucher_id = :voucherId
    """, nativeQuery = true
    )
    fun findAllByVoucherIdDetail(voucherId: UUID): List<VoucherServicesProjection>

}