package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.projection.MembershipCardServicesProjection
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices
import java.util.*

interface MembershipCardServicesRepository : JpaRepository<MembershipCardServices, UUID> {
    fun deleteAllByMembershipId(membershipId: UUID)

    @Query(
        """
        select vs.id           as id,
               vs.membership_id as membershipId,
               vs.service_id   as serviceId,
               s.code          as serviceCode,
               s.name          as serviceName,
               sg.name         as serviceGroupName
        from hms.membership_card_services vs
         left join system.sys_service s on s.id = vs.service_id and s.is_active = true and s.is_deleted = false
         left join system.sys_service_group sg
                   on sg.id = s.service_group_id and sg.is_active = true and sg.is_deleted = false
        where vs.membership_id = :id
    """, nativeQuery = true
    )
    fun findAllByMembershipCardIdDetail(id: UUID): List<MembershipCardServicesProjection>
}