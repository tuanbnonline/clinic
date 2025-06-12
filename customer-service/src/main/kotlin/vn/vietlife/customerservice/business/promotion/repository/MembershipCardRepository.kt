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

interface MembershipCardRepository : JpaRepository<MembershipCard, Long> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: Long,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): Optional<MembershipCard>

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardResponse(mc.type,mc.code,mc.name)
        from MembershipCard mc
        where (coalesce(:#{#search.cardId},null) is null or mc.id = :#{#search.cardId})
        and (coalesce(:#{#search.cardCode},null) is null or lower(mc.name) like concat('%',lower(:#{#search.cardCode}) ,'%'))
        and (coalesce(:#{#search.cardTypeId},null) is null or  mc.type= :#{#search.cardTypeId})
        and mc.isActive = true
        group by mc.code,mc.type,mc.name
    """
    )
    fun search(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardResponse>

    @Query(
        """
        select  
                cardType.name as typeName,
                mc.code as code,
                mc.name as name
        from membership_card mc
            left join system.sys_category cardType on cardType.id = mc.type and cardType.is_active = true and cardType.is_deleted = false
        where (coalesce(:#{#search.cardId},null) is null or mc.id = :#{#search.cardId})
        and (coalesce(:#{#search.cardCode},null) is null or lower(mc.code) like concat('%',lower(:#{#search.cardCode}) ,'%'))
        and (coalesce(:#{#search.cardName},null) is null or lower(mc.name) like concat('%',lower(:#{#search.cardName}) ,'%'))
        and (coalesce(:#{#search.cardTypeId},null) is null or mc.type= :#{#search.cardTypeId})
        and mc.is_active = true
        group by mc.code,mc.type,mc.name,cardType.name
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