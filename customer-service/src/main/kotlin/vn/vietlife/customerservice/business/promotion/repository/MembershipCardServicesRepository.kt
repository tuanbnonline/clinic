package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.projection.MembershipCardServicesProjection
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices

interface MembershipCardServicesRepository : JpaRepository<MembershipCardServices, Long> {
    fun deleteAllByMemcardCode(memcardCode: String)

    @Query(
        """
        select vs.id           as id,
               vs.memcard_code as memcardCode,
               vs.service_id   as serviceId,
               s.code          as serviceCode,
               s.name          as serviceName,
               sg.name         as serviceGroupName
        from membership_card_services vs
         left join system.sys_service s on s.id = vs.service_id and s.is_active = true and s.is_deleted = false
         left join system.sys_service_group sg
                   on sg.id = s.service_group_id and sg.is_active = true and sg.is_deleted = false
        where vs.memcard_code = :code
    """, nativeQuery = true
    )
    fun findAllByMembershipCardCodeDetail(code: String): List<MembershipCardServicesProjection>
}