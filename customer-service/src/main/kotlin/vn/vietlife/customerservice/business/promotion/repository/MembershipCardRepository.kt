package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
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
        where (coalesce(:#{#search.memberCardId},null) is null or mc.id = :#{#search.memberCardId})
        and (coalesce(:#{#search.memberCardCode},null) is null or lower(mc.code) like concat('%',lower(:#{#search.memberCardCode}) ,'%'))
        and mc.isActive = true
        group by mc.code,mc.type,mc.name
    """
    )
    fun search(search: SearchMembershipCardDTO, pageable: Pageable): Page<MembershipCardResponse>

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