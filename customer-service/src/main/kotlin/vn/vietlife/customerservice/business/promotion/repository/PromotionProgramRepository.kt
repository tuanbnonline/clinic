package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.customerservice.business.promotion.dto.projection.PromotionUsageLogSearchProjection
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionUsageLogSearchRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramProjection
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionUsageLogTotalProjectionDTO
import vn.vietlife.customerservice.business.promotion.entity.PromotionProgram
import java.util.*

interface PromotionProgramRepository : JpaRepository<PromotionProgram, UUID>, PromotionProgramRepositoryCustom {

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
            left join system.sys_category ppType on pp.type_id = ppType.id and ppType.is_active = true and ppType.is_deleted = false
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
        AND (coalesce(:#{#search.promotionTypeCode},null) IS NULL 
                OR ppType.code = :#{#search.promotionTypeCode})
        AND pp.is_deleted = false
        ORDER BY hasCloseMember
    """,
        countQuery = """
        SELECT COUNT(1)
        FROM hms.promotion_program pp
            left join system.sys_category ppType on pp.type_id = ppType.id and ppType.is_active = true and ppType.is_deleted = false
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
        AND (coalesce(:#{#search.promotionTypeCode},null) IS NULL 
                OR ppType.code = :#{#search.promotionTypeCode})
        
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
        where pp.site_id = :siteIdLogin
        and (coalesce(:#{#search.programName},null) is null or unaccent(pp.name) ilike concat('%',unaccent(:#{#search.programName}),'%'))
        and (coalesce(:#{#search.isActive},null) is null or pp.is_active = :#{#search.isActive})
        and (coalesce(:#{#search.siteId},null) is null or pp.site_id = :#{#search.siteId})
        and (coalesce(:#{#search.typeId},null) is null or pp.type_id = :#{#search.typeId})
        and (coalesce(:#{#search.fromDate},null) is null or pp.effective_date >= :#{#search.fromDate})
        and (coalesce(:#{#search.toDate},null) is null or pp.effective_date <= :#{#search.toDate})
        and pp.is_deleted = false
    """, nativeQuery = true
    )
    fun searchDetail(siteIdLogin: UUID?, search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramProjection>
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


    @Query(
        """
            WITH latest_register AS (
                SELECT DISTINCT ON (patient_id)
                    patient_id,
                    code
                FROM hms.register
                ORDER BY patient_id, created_at DESC
            ),
            latest_membership AS (
                SELECT DISTINCT ON (patient_id)
                    patient_id,
                    membership_card_id
                FROM hms.membership_history
                ORDER BY patient_id, created_at DESC
            )
            
            SELECT
                promotion_usage_log.id                              AS promotionUsageLogId,
                patient.code                                        AS customerCode,
                patient.full_name                                   AS customerFullName,
                patient.date_of_birth                               AS customerBirthDate,
                patient.full_address                                AS customerAddress,
                patient.phone_number                                AS customerPhone,
            
                latest_register.code                                AS registerCode,
                promotion_usage_log.date                            AS usageDate,
                invoice_header.invoice_number                       AS receiveNumber,
                COALESCE(promotion_usage_log.invoice_value, 0)      AS usageValue,
                COALESCE(promotion_usage_log.discount, 0)           AS discountValue,
                COALESCE(promotion_usage_log.invoice_value, 0)
                    - COALESCE(promotion_usage_log.discount, 0)
                                                                    AS realReceiveValue,
            
                voucher.code                                        AS voucherCode,
                membership_card.code                                AS customerCardCode
            
            FROM hms.promotion_usage_log
            
            LEFT JOIN hms.patient
                ON patient.id = promotion_usage_log.customer_id
            
            LEFT JOIN latest_register
                ON latest_register.patient_id = promotion_usage_log.customer_id
            
            LEFT JOIN hms.invoice_header
                ON invoice_header.id = promotion_usage_log.invoice_id
            
            LEFT JOIN hms.voucher_serial
                ON voucher_serial.serial = promotion_usage_log.voucher_serial
            
            LEFT JOIN hms.voucher
                ON voucher.id = voucher_serial.voucher_id
            
            LEFT JOIN latest_membership
                ON latest_membership.patient_id = promotion_usage_log.customer_id
            
            LEFT JOIN hms.membership_card
                ON membership_card.id = latest_membership.membership_card_id
            
        WHERE promotion_usage_log.is_deleted = FALSE
        and promotion_usage_log.is_active = TRUE
        AND promotion_usage_log.promotion_id =
            COALESCE(:#{#search.promotionId}, promotion_usage_log.promotion_id)
        AND (
            unaccent(patient.code)
                ILIKE unaccent(CONCAT('%',
                    COALESCE(CAST(:#{#search.keyword} AS TEXT), patient.code),
                '%'))
            OR unaccent(patient.full_name)
                ILIKE unaccent(CONCAT('%',
                    COALESCE(CAST(:#{#search.keyword} AS TEXT), patient.full_name),
                '%'))
            OR unaccent(patient.phone_number)
                ILIKE unaccent(CONCAT('%',
                    COALESCE(CAST(:#{#search.keyword} AS TEXT), patient.phone_number),
                '%'))
            OR unaccent(patient.full_address)
                ILIKE unaccent(CONCAT('%',
                    COALESCE(CAST(:#{#search.keyword} AS TEXT), patient.full_address),
                '%'))
            OR unaccent(latest_register.code)
                ILIKE unaccent(CONCAT('%',
                    COALESCE(CAST(:#{#search.keyword} AS TEXT), latest_register.code),
                '%'))
            OR unaccent(invoice_header.invoice_number)
                ILIKE unaccent(CONCAT('%',
                    COALESCE(CAST(:#{#search.keyword} AS TEXT), invoice_header.invoice_number),
                '%'))
            OR unaccent(voucher.code)
                ILIKE unaccent(CONCAT('%',
                    COALESCE(CAST(:#{#search.keyword} AS TEXT), voucher.code),
                '%'))
            OR unaccent(membership_card.code)
                ILIKE unaccent(CONCAT('%',
                    COALESCE(CAST(:#{#search.keyword} AS TEXT), membership_card.code),
                '%'))
        )
        AND promotion_usage_log.date::date >=
            COALESCE(:#{#search.usageTimeFrom}, promotion_usage_log.date::date)
        
        AND promotion_usage_log.date::date <=
            COALESCE(:#{#search.usageTimeTo}, promotion_usage_log.date::date)
    """,
        // QC-CRUD #5: query native có CTE (ORDER BY bên trong) + Page nhưng thiếu countQuery
        // -> Spring tự sinh count query bị "syntax error at or near ORDER"
        countQuery = """
            WITH latest_register AS (
                SELECT DISTINCT ON (patient_id) patient_id, code
                FROM hms.register ORDER BY patient_id, created_at DESC
            ),
            latest_membership AS (
                SELECT DISTINCT ON (patient_id) patient_id, membership_card_id
                FROM hms.membership_history ORDER BY patient_id, created_at DESC
            )
            SELECT count(*)
            FROM hms.promotion_usage_log
            LEFT JOIN hms.patient ON patient.id = promotion_usage_log.customer_id
            LEFT JOIN latest_register ON latest_register.patient_id = promotion_usage_log.customer_id
            LEFT JOIN hms.invoice_header ON invoice_header.id = promotion_usage_log.invoice_id
            LEFT JOIN hms.voucher_serial ON voucher_serial.serial = promotion_usage_log.voucher_serial
            LEFT JOIN hms.voucher ON voucher.id = voucher_serial.voucher_id
            LEFT JOIN latest_membership ON latest_membership.patient_id = promotion_usage_log.customer_id
            LEFT JOIN hms.membership_card ON membership_card.id = latest_membership.membership_card_id
            WHERE promotion_usage_log.is_deleted = FALSE
            and promotion_usage_log.is_active = TRUE
            AND promotion_usage_log.promotion_id =
                COALESCE(:#{#search.promotionId}, promotion_usage_log.promotion_id)
            AND (
                unaccent(patient.code) ILIKE unaccent(CONCAT('%', COALESCE(CAST(:#{#search.keyword} AS TEXT), patient.code), '%'))
                OR unaccent(patient.full_name) ILIKE unaccent(CONCAT('%', COALESCE(CAST(:#{#search.keyword} AS TEXT), patient.full_name), '%'))
                OR unaccent(patient.phone_number) ILIKE unaccent(CONCAT('%', COALESCE(CAST(:#{#search.keyword} AS TEXT), patient.phone_number), '%'))
                OR unaccent(patient.full_address) ILIKE unaccent(CONCAT('%', COALESCE(CAST(:#{#search.keyword} AS TEXT), patient.full_address), '%'))
                OR unaccent(latest_register.code) ILIKE unaccent(CONCAT('%', COALESCE(CAST(:#{#search.keyword} AS TEXT), latest_register.code), '%'))
                OR unaccent(invoice_header.invoice_number) ILIKE unaccent(CONCAT('%', COALESCE(CAST(:#{#search.keyword} AS TEXT), invoice_header.invoice_number), '%'))
                OR unaccent(voucher.code) ILIKE unaccent(CONCAT('%', COALESCE(CAST(:#{#search.keyword} AS TEXT), voucher.code), '%'))
                OR unaccent(membership_card.code) ILIKE unaccent(CONCAT('%', COALESCE(CAST(:#{#search.keyword} AS TEXT), membership_card.code), '%'))
            )
            AND promotion_usage_log.date::date >=
                COALESCE(:#{#search.usageTimeFrom}, promotion_usage_log.date::date)
            AND promotion_usage_log.date::date <=
                COALESCE(:#{#search.usageTimeTo}, promotion_usage_log.date::date)
        """,
        nativeQuery = true
    )
    fun searchPromotionUsageLog(search: PromotionUsageLogSearchRequest,
                             pageable: Pageable): Page<PromotionUsageLogSearchProjection>

}