package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramProjection
import vn.vietlife.customerservice.business.promotion.entity.PromotionProgram
import java.util.*

interface PromotionProgramRepository : JpaRepository<PromotionProgram, UUID> {

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramDTO(pp)
        from PromotionProgram pp
        where (coalesce(:#{#search.programName},null) is null or lower(function('unaccent',pp.name) ) like concat('%',lower(function('unaccent',:#{#search.programName})),'%'))
        and (coalesce(:#{#search.isActive},null) is null or pp.isActive = :#{#search.isActive})
        and (coalesce(:#{#search.siteId},null) is null or pp.siteId = :#{#search.siteId})
        and (coalesce(:#{#search.typeId},null) is null or pp.typeId = :#{#search.typeId})
        and (coalesce(:#{#search.programId},null) is null or pp.id = :#{#search.programId})
        and pp.isDeleted = false
    """
    )
    fun search(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramDTO>

    @Query(
        """
        select pp.id as id,
                pp.type_id as typeId,
                pp.code as code,
                pp.name as name,
                pp.site_id as siteId,
                pp.effective_date as effectiveDate,
                pp.expire_date as expireDate,
                pp.max_usage as maxUsage,
                pp.only_voucher as onlyVoucher,
                pp.only_membershipcard as onlyMembershipcard,
                pp.employee_id as employeeId,
                pp.budget as budget,
                pp.description as description,
                pp.is_active as isActive,
                promoteType.name as typeName,
                site.name as siteName
        from hms.promotion_program pp
            left join system.sys_category promoteType on pp.type_id = promoteType.id and promoteType.is_active = true and promoteType.is_deleted = false
            left join system.sys_site site on pp.site_id = site.id and site.is_deleted = false and site.is_active = true
        where (coalesce(:#{#search.programName},null) is null or unaccent(pp.name) ilike concat('%',unaccent(:#{#search.programName}),'%'))
        and (coalesce(:#{#search.isActive},null) is null or pp.is_active = :#{#search.isActive})
        and (coalesce(:#{#search.siteId},null) is null or pp.site_id = :#{#search.siteId})
        and (coalesce(:#{#search.typeId},null) is null or pp.type_id = :#{#search.typeId})
        and (coalesce(:#{#search.fromDate},null) is null or pp.effective_date >= :#{#search.fromDate})
        and (coalesce(:#{#search.toDate},null) is null or pp.effective_date <= :#{#search.toDate})
        and pp.is_deleted = false
    """, nativeQuery = true
    )
    fun searchDetail(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramProjection>
    fun findFirstByIdAndIsDeletedFalse(
        id: UUID,
    ): PromotionProgram?

    fun findAllByCodeAndIsDeleted(code: String, isDeleted: Boolean = false): List<PromotionProgram>
}