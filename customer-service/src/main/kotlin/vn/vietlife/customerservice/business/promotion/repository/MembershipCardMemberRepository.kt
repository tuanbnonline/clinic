package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardMemberRequest
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardMemberProjection
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardMember
import java.util.*

interface MembershipCardMemberRepository : JpaRepository<MembershipCardMember, UUID> {
    fun existsByMembershipCardSerialIdAndRelationIdAndIsDeleted(
        membershipCardSerialId: UUID,
        relationId: UUID,
        isDeleted: Boolean = false,
    ): Boolean

    @Query(
        """
        select mcm.*,relation.name as relationName,
            p.code as customerCode,
            p.full_name as customerFullName,
            p.date_of_birth as customerDateOfBirth,
            gender.name as customerGenderName,
            p.phone_number as customerPhoneNumber,
            p.full_address as customerFullAddress,
            p.email as customerEmail
        from hms.membership_card_member mcm
            left join system.sys_category relation on mcm.relation_id = relation.id and relation.is_deleted = false
            left join hms.patient p on mcm.customer_id = p.id and p.is_deleted = false
            left join system.sys_category gender on p.gender = gender.id and gender.is_deleted = false
        where mcm.membership_card_serial_id = :#{#search.membershipCardSerialId}
        and mcm.is_deleted = false
        and mcm.relation_id is not null
    """, nativeQuery = true
    )
    fun searchMembershipCardMember(
        search: SearchMembershipCardMemberRequest,
    ): List<MembershipCardMemberProjection>


    fun findByMembershipCardSerialIdAndIsDeletedFalseAndRelationIdNull(membershipCardSerialId: UUID): MembershipCardMember?
}