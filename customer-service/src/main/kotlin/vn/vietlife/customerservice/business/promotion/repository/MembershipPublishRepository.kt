package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardPublishRequest
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardPublishProjection
import vn.vietlife.customerservice.business.promotion.entity.MembershipPublish
import java.util.*

interface MembershipPublishRepository : JpaRepository<MembershipPublish, UUID> {

    @Query(
        """
        select coalesce(max(mp.version),0) 
        from MembershipPublish mp
        where :#{#request.membershipId} = mp.membershipId
    """
    )
    fun getCurrentVersionByMembershipCardId(request: MembershipCardPublishRequest): Long

    @Query(
        """
        select mp.*
        from hms.membership_publish mp
        where mp.membership_id = :membershipId
    """, nativeQuery = true
    )
    fun findAllByMembershipCardId(membershipId: UUID): MutableList<MembershipCardPublishProjection>

}