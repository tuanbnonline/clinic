package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardProjection
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardResponse
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipHistoryTotalProjectionDTO
import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import java.util.*

interface MembershipCardRepository : JpaRepository<MembershipCard, UUID>, MembershipCardRepositoryCustom {
    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): Optional<MembershipCard>

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardResponse(mc)
        from MembershipCard mc
        where (coalesce(:#{#search.membershipCardId},null) is null or mc.id = :#{#search.membershipCardId})
        and (coalesce(:#{#search.cardCode},null) is null or lower(mc.name) like concat('%',lower(:#{#search.cardCode}) ,'%'))
        and (coalesce(:#{#search.cardTypeId},null) is null or  mc.type= :#{#search.cardTypeId})
        and mc.isActive = true and mc.isDeleted = false
    """
    )
    fun search(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardResponse>

    @Query(
        """
        select  
                mc.*,
                cardType.name as typeName
        from hms.membership_card mc
            left join system.sys_category cardType on cardType.id = mc.type and cardType.is_active = true and cardType.is_deleted = false
        where (coalesce(:#{#search.membershipCardId},null) is null or mc.id = :#{#search.membershipCardId})
        and (coalesce(:#{#search.cardCode},null) is null or unaccent(mc.code) ilike concat('%',unaccent(:#{#search.cardCode}) ,'%'))
        and (coalesce(:#{#search.cardName},null) is null or unaccent(mc.name) ilike concat('%',unaccent(:#{#search.cardName}) ,'%'))
        and (coalesce(:#{#search.cardTypeId},null) is null or mc.type= :#{#search.cardTypeId})
        and mc.is_active = true and mc.is_deleted = false
    """, nativeQuery = true
    )
    fun searchDetail(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardProjection>

    fun findAllByCodeAndIsActiveAndIsDeleted(
        code: String,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): List<MembershipCard>

    fun findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(
        code: String,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): MembershipCard?

    @Query("""
        SELECT 
          SUM(membership_history.total) AS totalCustomerPay,
          SUM(membership_history.discount) AS totalCustomerDiscount
        FROM hms.membership_history membership_history
        WHERE membership_history.membership_card_id = :membershipCardId
        AND membership_history.is_deleted = FALSE
    """, nativeQuery = true)
    fun getTotalAmount(
        @Param("membershipCardId") membershipCardId: UUID
    ): MembershipHistoryTotalProjectionDTO

}