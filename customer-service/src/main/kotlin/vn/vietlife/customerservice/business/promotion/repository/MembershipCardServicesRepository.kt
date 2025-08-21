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
        SELECT vs.id           as id,
               vs.membership_id AS membershipId,
               vs.service_id   as serviceId,
               s.code          as serviceCode,
               s.name          as serviceName,
               sg.name         as serviceGroupName
        FROM hms.membership_card_services vs
         LEFT JOIN system.sys_service s ON s.id = vs.service_id AND s.is_active = true AND s.is_deleted = false
         LEFT JOIN system.sys_service_group sg
                   ON sg.id = s.service_group_id AND sg.is_active = true AND sg.is_deleted = false
        WHERE vs.membership_id = :id
    """, nativeQuery = true
    )
    fun findAllByMembershipCardIdDetail(id: UUID): List<MembershipCardServicesProjection>
}