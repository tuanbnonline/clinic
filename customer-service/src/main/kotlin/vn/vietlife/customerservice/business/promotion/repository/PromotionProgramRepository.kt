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
        SELECT new vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramDTO(pp)
        FROM PromotionProgram pp
        WHERE (COALESCE(:#{#search.programName}, NULL) IS NULL OR LOWER(pp.name) ILIKE LOWER(CONCAT('%', :#{#search.programName}, '%')))
        AND (COALESCE(:#{#search.isActive}, NULL) IS NULL OR pp.isActive = :#{#search.isActive})
        AND (COALESCE(:#{#search.siteId}, NULL) IS NULL OR pp.siteId = :#{#search.siteId})
        AND (COALESCE(:#{#search.typeId}, NULL) IS NULL OR pp.typeId = :#{#search.typeId})
        AND pp.isDeleted = false
    """
    )
    fun search(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramDTO>

    @Query(
        """
        SELECT pp.id AS id,
                pp.type_id AS typeId,
                pp.code AS code,
                pp.name AS name,
                pp.site_id AS siteId,
                pp.effective_date AS effectiveDate,
                pp.expire_date AS expireDate,
                pp.max_usage AS maxUsage,
                pp.only_voucher AS onlyVoucher,
                pp.only_membershipcard AS onlyMembershipcard,
                pp.employee_id AS employeeId,
                pp.budget AS budget,
                pp.description AS description,
                pp.is_active AS isActive,
                promoteType.name AS typeName,
                site.name AS siteName
        FROM hms.promotion_program pp
            LEFT JOIN system.sys_category promoteType ON pp.type_id = promoteType.id AND promoteType.is_active = true AND promoteType.is_deleted = false
            LEFT JOIN system.sys_site site ON pp.site_id = site.id AND site.is_deleted = false AND site.is_active = true
        WHERE (COALESCE(:#{#search.programName}, NULL) IS NULL OR LOWER(UNACCENT(pp.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.programName}, '%')))
        AND (COALESCE(:#{#search.isActive}, NULL) IS NULL OR pp.is_active = :#{#search.isActive})
        AND (COALESCE(:#{#search.siteId}, NULL) IS NULL OR pp.site_id = :#{#search.siteId})
        AND (COALESCE(:#{#search.typeId}, NULL) IS NULL OR pp.type_id = :#{#search.typeId})
        AND pp.is_deleted = false
    """, nativeQuery = true
    )
    fun searchDetail(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramProjection>
    fun findFirstByIdAndIsDeletedFalse(
        id: UUID,
    ): PromotionProgram?

    fun findAllByCodeAndIsDeleted(code: String, isDeleted: Boolean = false): List<PromotionProgram>
}