package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardServicesDTO
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardServices

interface MembershipCardServicesRepository : JpaRepository<MembershipCardServices, Long> {
    fun deleteAllByMemcardId(memcardId: Long)

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardServicesDTO(mcs)
        from MembershipCardServices mcs
        where mcs.memcardId = :memcardId
    """
    )
    fun findAllByMemcardIdDetail(memcardId: Long): List<MembershipCardServicesDTO>


}