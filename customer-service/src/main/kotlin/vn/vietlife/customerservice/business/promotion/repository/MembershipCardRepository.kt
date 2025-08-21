package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardProjection
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardResponse
import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import java.util.*

interface MembershipCardRepository : JpaRepository<MembershipCard, UUID> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): Optional<MembershipCard>

    @Query(
        """
        SELECT new vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardResponse(mc)
        FROM MembershipCard mc
        WHERE (COALESCE(:#{#search.membershipCardId}, NULL) IS NULL OR mc.id = :#{#search.membershipCardId})
        AND (COALESCE(:#{#search.cardCode}, NULL) IS NULL OR CAST(FUNCTION('unaccent', mc.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.cardCode}, '%')))
        AND (COALESCE(:#{#search.cardTypeId}, NULL) IS NULL or  mc.type= :#{#search.cardTypeId})
        AND mc.isActive = true
    """
    )
    fun search(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardResponse>

    @Query(
        """
        select  
                mc.*,
                cardType.name AS typeName
        FROM hms.membership_card mc
            LEFT JOIN system.sys_category cardType ON cardType.id = mc.type AND cardType.is_active = true AND cardType.is_deleted = false
        WHERE (COALESCE(:#{#search.membershipCardId}, NULL) IS NULL OR mc.id = :#{#search.membershipCardId})
        AND (COALESCE(:#{#search.cardCode}, NULL) IS NULL OR LOWER(UNACCENT(mc.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.cardCode}, '%')))
        AND (COALESCE(:#{#search.cardName}, NULL) IS NULL OR LOWER(UNACCENT(mc.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.cardName}, '%')))
        AND (COALESCE(:#{#search.cardTypeId}, NULL) IS NULL OR mc.type= :#{#search.cardTypeId})
        AND mc.is_active = true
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
}