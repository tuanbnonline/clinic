package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramProjection
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionUsageLogTotalProjectionDTO
import vn.vietlife.customerservice.business.promotion.entity.PromotionProgram
import java.util.*

interface PromotionProgramRepository : JpaRepository<PromotionProgram, UUID> {

    @Query(
        value = """
        SELECT 
            pp.id                    AS id,
            pp.name                  AS name,
            pp.is_active             AS isActive,
            pp.site_id               AS siteId,
            pp.type_id               AS typeId,
            pp.is_deleted            AS isDeleted,
            
            pp.id as id,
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
            pp.is_deleted as isDeleted,
            EXISTS (
                SELECT 1
                FROM hms.promotion_membership pm
                    left join hms.membership_card mc on pm.membership_card_id = mc.id
                    left join system.sys_category closeMember on mc.type = closeMember.id and closeMember.is_active = true and closeMember.is_deleted = false
                WHERE pm.program_id = pp.id
                and closeMember.code = :#{#closeMemberCode.code}
            )                        AS hasCloseMember
        FROM hms.promotion_program pp
        WHERE 
            (coalesce(:#{#search.programName},null) IS NULL 
                OR unaccent(lower(pp.name)) 
                   LIKE concat('%', unaccent(lower(:#{#search.programName})), '%'))
        AND (coalesce(:#{#search.isActive},null) IS NULL 
                OR pp.is_active = :#{#search.isActive})
        AND (coalesce(:#{#search.siteId},null) IS NULL 
                OR pp.site_id = :#{#search.siteId})
        AND (coalesce(:#{#search.typeId},null) IS NULL 
                OR pp.type_id = :#{#search.typeId})
        AND (coalesce(:#{#search.programId},null) IS NULL 
                OR pp.id = :#{#search.programId})
        AND pp.is_deleted = false
        ORDER BY pp.id DESC
    """,
        countQuery = """
        SELECT COUNT(1)
        FROM hms.promotion_program pp
        WHERE (coalesce(:#{#search.programName},null) IS NULL OR lower(unaccent(pp.name)) LIKE concat('%', lower(unaccent(:#{#search.programName})), '%'))
        AND (coalesce(:#{#search.isActive},null) IS NULL 
                OR pp.is_active = :#{#search.isActive})
        AND (coalesce(:#{#search.siteId},null) IS NULL 
                OR pp.site_id = :#{#search.siteId})
        AND (coalesce(:#{#search.typeId},null) IS NULL 
                OR pp.type_id = :#{#search.typeId})
        AND (coalesce(:#{#search.programId},null) IS NULL 
                OR pp.id = :#{#search.programId})
        AND pp.is_deleted = false
    """,
        nativeQuery = true
    )
    fun search(
        search: SearchPromotionProgramDTO, pageable: Pageable,
        closeMemberCode: CategoryGroupCode = CategoryGroupCode.CLOSE_MEMBER
    ): Page<PromotionProgramProjection>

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


    @Query("""
        SELECT 
          SUM(promotion_usage_log.invoice_value) AS totalPay,
          SUM(promotion_usage_log.discount) AS totalDiscount
        FROM hms.promotion_usage_log promotion_usage_log
        WHERE promotion_usage_log.promotion_id = :promotionId
        AND promotion_usage_log.is_deleted = FALSE
        AND promotion_usage_log.is_active = TRUE
    """, nativeQuery = true)
    fun getTotalAmount(
        @Param("promotionId") promotionId: UUID
    ): PromotionUsageLogTotalProjectionDTO
}